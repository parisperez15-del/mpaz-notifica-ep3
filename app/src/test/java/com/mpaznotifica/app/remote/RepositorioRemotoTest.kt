package com.mpaznotifica.app.remote

import com.mpaznotifica.app.data.MockData
import com.mpaznotifica.app.data.remote.ApiResult
import com.mpaznotifica.app.data.remote.BitacoraRemota
import com.mpaznotifica.app.data.remote.CausaError
import com.mpaznotifica.app.data.remote.ComunicacionRegistrada
import com.mpaznotifica.app.data.remote.FuenteRemota
import com.mpaznotifica.app.data.remote.SesionRemota
import com.mpaznotifica.app.data.repository.CacheLocal
import com.mpaznotifica.app.data.repository.MpazRepository
import com.mpaznotifica.app.data.repository.ReferenciaRemota
import com.mpaznotifica.app.model.CanalDespacho
import com.mpaznotifica.app.model.ResumenEnvio
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * EXPERIENCIA 3 - Parte 4: pruebas del repositorio en modo servidor (E3-6 a E3-8) con dobles MockK.
 * La API (FuenteRemota) y la caché (Room) se reemplazan por mocks: se verifica QUÉ llama el
 * repositorio y en qué orden, sin red ni base de datos.
 */
class RepositorioRemotoTest {

    private lateinit var fuente: FuenteRemota
    private lateinit var cache: CacheLocal
    private lateinit var repo: MpazRepository

    private val referencia = ReferenciaRemota(MockData.usuarios, MockData.talleres, emptyList(), MockData.apoderados)
    private val bitacora = BitacoraRemota(MockData.comunicados, MockData.envios)
    private val comunicacion = MockData.comunicados.first()
    private val enviosDelComunicado = MockData.envios.filter { it.comunicacionId == comunicacion.id }
    private val sinRed = ApiResult.SinConexion()

    @Before
    fun preparar() {
        fuente = mockk()
        cache = mockk(relaxed = true)
        repo = MpazRepository(mockk(relaxed = true), fuente, cache) // db relajada: no se usa en modo API
    }

    // ---- Sincronización (E3-6)

    @Test
    fun sincronizarGuardaReferenciaYBitacora() = runTest {
        coEvery { fuente.descargarReferencia() } returns ApiResult.Success(referencia)
        coEvery { fuente.descargarBitacora() } returns ApiResult.Success(bitacora)

        assertEquals(ApiResult.Success(Unit), repo.sincronizar())
        coVerifyOrder {
            cache.guardarReferencia(referencia)
            cache.reemplazarBitacora(bitacora.comunicaciones, bitacora.envios)
        }
    }

    @Test
    fun sincronizarSinRedNoTocaLaCache() = runTest {
        coEvery { fuente.descargarReferencia() } returns sinRed

        assertEquals(sinRed, repo.sincronizar())
        coVerify(exactly = 0) { cache.guardarReferencia(any()) }
        coVerify(exactly = 0) { cache.reemplazarBitacora(any(), any()) }
    }

    @Test
    fun sincronizarEsTodoONadaSiFallaLaBitacora() = runTest {
        val error500 = ApiResult.Error("El servidor tuvo un problema.", CausaError.SERVIDOR, 500)
        coEvery { fuente.descargarReferencia() } returns ApiResult.Success(referencia)
        coEvery { fuente.descargarBitacora() } returns error500

        assertEquals(error500, repo.sincronizar())
        coVerify(exactly = 0) { cache.guardarReferencia(any()) }
    }

    @Test
    fun sincronizarInformaFalloDeRoomComoLocal() = runTest {
        coEvery { fuente.descargarReferencia() } returns ApiResult.Success(referencia)
        coEvery { fuente.descargarBitacora() } returns ApiResult.Success(bitacora)
        coEvery { cache.guardarReferencia(any()) } throws IllegalStateException("Room falló")

        val resultado = repo.sincronizar()
        assertTrue(resultado is ApiResult.Error && resultado.causa == CausaError.LOCAL)
    }

    // ---- Escritura (E3-7)

    @Test
    fun registrarEnvioGuardaLoQueDevuelveElServidor() = runTest {
        // El servidor fija su propia fecha/hora (RF-11): se guarda la versión del servidor.
        val delServidor = comunicacion.copy(fechaHora = "2026-11-30 12:00:00")
        val registrada = ComunicacionRegistrada(delServidor, enviosDelComunicado, ResumenEnvio.de(enviosDelComunicado))
        coEvery { fuente.crearComunicacion(comunicacion, "4° Básico A", enviosDelComunicado) } returns ApiResult.Success(registrada)

        val resultado = repo.registrarEnvioRemoto(comunicacion, "4° Básico A", enviosDelComunicado)

        assertEquals(ApiResult.Success(registrada), resultado)
        coVerify { cache.guardarRegistro(delServidor, enviosDelComunicado) }
    }

    @Test
    fun registrarEnvioProhibidoNoGuarda() = runTest {
        coEvery { fuente.crearComunicacion(any(), any(), any()) } returns
            ApiResult.Error("Tu perfil no tiene permiso.", CausaError.PROHIBIDO, 403)

        val resultado = repo.registrarEnvioRemoto(comunicacion, null, enviosDelComunicado)

        assertTrue(resultado is ApiResult.Error && resultado.causa == CausaError.PROHIBIDO)
        coVerify(exactly = 0) { cache.guardarRegistro(any(), any()) }
    }

    @Test
    fun registrarEnvioConflictoNoGuarda() = runTest {
        coEvery { fuente.crearComunicacion(any(), any(), any()) } returns
            ApiResult.Error("Id repetido.", CausaError.CONFLICTO, 409)

        val resultado = repo.registrarEnvioRemoto(comunicacion, null, enviosDelComunicado)

        assertTrue(resultado is ApiResult.Error && resultado.causa == CausaError.CONFLICTO)
        coVerify(exactly = 0) { cache.guardarRegistro(any(), any()) }
    }

    @Test
    fun registrarEnvioSinRedNoGuarda() = runTest {
        coEvery { fuente.crearComunicacion(any(), any(), any()) } returns sinRed

        assertEquals(sinRed, repo.registrarEnvioRemoto(comunicacion, null, enviosDelComunicado))
        coVerify(exactly = 0) { cache.guardarRegistro(any(), any()) }
    }

    @Test
    fun cambiarCanalGuardaElCanalDelServidor() = runTest {
        val apoderado = MockData.apoderados.first().copy(canalPreferente = CanalDespacho.SMS)
        coEvery { fuente.actualizarCanal(apoderado.id, CanalDespacho.SMS) } returns ApiResult.Success(apoderado)

        assertEquals(ApiResult.Success(apoderado), repo.actualizarCanalRemoto(apoderado.id, CanalDespacho.SMS))
        coVerify { cache.guardarCanal(apoderado.id, CanalDespacho.SMS) }
    }

    @Test
    fun cambiarCanalRechazadoNoCambiaLaCache() = runTest {
        coEvery { fuente.actualizarCanal(any(), CanalDespacho.WHATSAPP) } returns
            ApiResult.Error("Sin contacto válido.", CausaError.VALIDACION, 422)
        coEvery { fuente.actualizarCanal(any(), CanalDespacho.SMS) } returns
            ApiResult.Error("Sin permiso.", CausaError.PROHIBIDO, 403)

        assertTrue(repo.actualizarCanalRemoto("AP1", CanalDespacho.WHATSAPP) is ApiResult.Error)
        assertTrue(repo.actualizarCanalRemoto("AP1", CanalDespacho.SMS) is ApiResult.Error)
        coVerify(exactly = 0) { cache.guardarCanal(any(), any()) }
    }

    // ---- Sesión (E3-8)

    @Test
    fun loginIncorrectoEsNoAutorizado() = runTest {
        coEvery { fuente.login(any(), any()) } returns
            ApiResult.Error("Correo o clave incorrectos.", CausaError.NO_AUTORIZADO, 401)

        val resultado = repo.iniciarSesionRemoto("inspectoria@mpaznotifica.cl", "mala")

        assertTrue(resultado is ApiResult.Error && resultado.causa == CausaError.NO_AUTORIZADO)
        coVerify(exactly = 0) { cache.guardarReferencia(any()) }
    }

    @Test
    fun loginCorrectoDevuelveUsuarioYToken() = runTest {
        val sesion = SesionRemota(MockData.usuarios.first(), "token-123")
        coEvery { fuente.login("inspectoria@mpaznotifica.cl", "inspectoria123") } returns ApiResult.Success(sesion)

        val resultado = repo.iniciarSesionRemoto("inspectoria@mpaznotifica.cl", "inspectoria123")

        assertEquals(ApiResult.Success(sesion), resultado)
    }

    @Test
    fun cerrarSesionNoLanzaExcepciones() = runTest {
        coEvery { fuente.logout(any()) } returns sinRed
        repo.cerrarSesionRemota("token-123") // no debe lanzar
        coVerify { fuente.logout("token-123") }
    }
}
