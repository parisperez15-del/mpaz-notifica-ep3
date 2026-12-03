package com.mpaznotifica.app.remote

import com.mpaznotifica.app.data.remote.ApiClient
import com.mpaznotifica.app.data.remote.ApiResult
import com.mpaznotifica.app.data.remote.ApiService
import com.mpaznotifica.app.data.remote.CausaError
import com.mpaznotifica.app.data.remote.ConfiguracionServidor
import com.mpaznotifica.app.data.remote.FuenteRemota
import com.mpaznotifica.app.data.remote.LoginRequestDto
import com.mpaznotifica.app.data.remote.ManejadorErrores
import com.mpaznotifica.app.data.remote.SesionApi
import com.mpaznotifica.app.data.remote.aDominio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

/**
 * EXPERIENCIA 3 - Parte 4: pruebas de la capa remota (E3-1, E3-2, E3-3) contra un servidor
 * simulado (MockWebServer). Cada prueba encola una respuesta HTTP, hace la llamada real con
 * Retrofit/OkHttp y comprueba el ApiResult y la petición que llegó al servidor.
 */
class CapaRemotaTest {

    private lateinit var server: MockWebServer
    private lateinit var sesion: SesionApi
    private lateinit var cliente: ApiClient
    private lateinit var api: ApiService

    private val usuarioJson =
        """{"id":"U1","nombre":"Inspectoría","usuario":"inspectoria@mpaznotifica.cl","perfil":"INSPECTORIA_GENERAL","cursoAsignado":null}"""

    @Before
    fun preparar() {
        server = MockWebServer().apply { start() }
        sesion = SesionApi()
        // 127.0.0.1 es local: GuardiaCleartext permite http hacia él.
        cliente = ApiClient(ConfiguracionServidor(AlmacenUrlMemoria(), server.url("/").toString()), sesion, emptyList())
        api = cliente.api()
    }

    @After
    fun cerrar() {
        // Algunas pruebas apagan el servidor a propósito; un segundo apagado no debe fallar.
        runCatching { server.shutdown() }
    }

    private fun json(codigo: Int, cuerpo: String) =
        MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo)

    // Las llamadas de red van en Dispatchers.IO: runTest usa tiempo virtual y no espera a OkHttp.
    private suspend fun <T> llamar(bloque: suspend () -> T): ApiResult<T> =
        withContext(Dispatchers.IO) { ManejadorErrores.llamar(bloque) }

    @Test
    fun loginCorrectoEnviaCuerpoYDevuelveToken() = runTest {
        server.enqueue(json(200, """{"token":"abc","usuario":$usuarioJson}"""))

        val resultado = withContext(Dispatchers.IO) { FuenteRemota { api }.login(" inspectoria@mpaznotifica.cl ", "inspectoria123") }

        val peticion = server.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("/auth/login", peticion.path)
        assertTrue(peticion.body.readUtf8().contains("\"usuario\":\"inspectoria@mpaznotifica.cl\""))
        assertTrue(resultado is ApiResult.Success && resultado.datos.token == "abc")
    }

    @Test
    fun consultaConFiltrosEnviaSoloLosParametrosNoNulos() = runTest {
        server.enqueue(json(200, "[]"))
        llamar { api.comunicaciones("CITACION", "U2", null, null) }
        assertEquals("/comunicaciones?tipo=CITACION&emisorId=U2", server.takeRequest().path)
    }

    @Test
    fun conSesionLaPeticionLlevaBearer() = runTest {
        sesion.iniciar("token-123")
        server.enqueue(json(200, "[]"))
        llamar { api.talleres() }
        assertEquals("Bearer token-123", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun sinSesionLaPeticionNoLlevaAuthorization() = runTest {
        server.enqueue(json(200, "[]"))
        llamar { api.talleres() }
        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun codigo400EsValidacionConCampo() = runTest {
        server.enqueue(json(400, """{"error":"El asunto es obligatorio","campo":"asunto"}"""))
        val r = llamar { api.talleres() } as ApiResult.Error
        assertEquals(CausaError.VALIDACION, r.causa)
        assertEquals("asunto", r.campo)
        assertEquals("El asunto es obligatorio", r.mensaje)
    }

    @Test
    fun codigo401EsNoAutorizado() = runTest {
        server.enqueue(json(401, "{}"))
        assertEquals(CausaError.NO_AUTORIZADO, (llamar { api.talleres() } as ApiResult.Error).causa)
    }

    @Test
    fun codigo403EsProhibido() = runTest {
        server.enqueue(json(403, """{"error":"Un Profesor/a Jefe no puede emitir a colegio completo"}"""))
        val r = llamar { api.talleres() } as ApiResult.Error
        assertEquals(CausaError.PROHIBIDO, r.causa)
        assertEquals(403, r.codigo)
    }

    @Test
    fun codigo404EsNoEncontrado() = runTest {
        server.enqueue(json(404, ""))
        assertEquals(CausaError.NO_ENCONTRADO, (llamar { api.talleres() } as ApiResult.Error).causa)
    }

    @Test
    fun codigo409EsConflicto() = runTest {
        server.enqueue(json(409, """{"error":"Ya existe un comunicado con ese id"}"""))
        assertEquals(CausaError.CONFLICTO, (llamar { api.talleres() } as ApiResult.Error).causa)
    }

    @Test
    fun codigo422EsValidacion() = runTest {
        server.enqueue(json(422, """{"error":"El apoderado no tiene teléfono","campo":"canal"}"""))
        val r = llamar { api.talleres() } as ApiResult.Error
        assertEquals(CausaError.VALIDACION, r.causa)
        assertEquals("canal", r.campo)
    }

    @Test
    fun codigo500ConHtmlNoMuestraElHtml() = runTest {
        server.enqueue(MockResponse().setResponseCode(500).setBody("<html><body>Stack trace</body></html>"))
        val r = llamar { api.talleres() } as ApiResult.Error
        assertEquals(CausaError.SERVIDOR, r.causa)
        assertEquals(ManejadorErrores.MENSAJE_SERVIDOR, r.mensaje)
        assertFalse(r.mensaje.contains("<html>"))
    }

    @Test
    fun servidorApagadoEsSinConexion() = runTest {
        server.shutdown()
        assertTrue(llamar { api.talleres() } is ApiResult.SinConexion)
    }

    @Test
    fun tiempoAgotadoEsSinConexionConBandera() = runTest {
        // "Probar conexión" usa un plazo corto (6 s): el servidor no responde.
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
        val r = withContext(Dispatchers.IO) { cliente.probarConexion(server.url("/").toString()) }
        assertTrue(r is ApiResult.SinConexion && r.tiempoAgotado)
    }

    @Test
    fun cuerpoMalFormadoEsRespuestaInvalida() = runTest {
        server.enqueue(json(200, """[{"id":"T1","nombre":"Rob"""))
        assertEquals(CausaError.RESPUESTA_INVALIDA, (llamar { api.talleres() } as ApiResult.Error).causa)
    }

    @Test
    fun camposFaltantesSonRechazadosPorElMapeador() = runTest {
        server.enqueue(json(200, """[{"id":"T1"}]"""))
        val r = llamar { api.talleres().map { it.aDominio() } } as ApiResult.Error
        assertEquals(CausaError.RESPUESTA_INVALIDA, r.causa)
    }

    @Test
    fun laCancelacionNoSeConvierteEnError() = runTest {
        var cancelada = false
        val tarea = async {
            try {
                ManejadorErrores.llamar { throw CancellationException("cancelada") }
            } catch (e: CancellationException) {
                cancelada = true
                throw e
            }
        }
        try {
            tarea.await()
        } catch (esperada: CancellationException) {
            // correcto: la cancelación se propaga
        }
        assertTrue(cancelada)
    }

    @Test
    fun lasPeticionesLlevanLaCabeceraDelTunel() = runTest {
        server.enqueue(json(200, "[]"))
        llamar { api.talleres() }
        val peticion = server.takeRequest(5, TimeUnit.SECONDS)!!
        assertEquals("true", peticion.getHeader("X-Tunnel-Skip-AntiPhishing-Page"))
        assertEquals("application/json", peticion.getHeader("Accept"))
    }
}
