package com.mpaznotifica.app.remote

import com.mpaznotifica.app.data.remote.AlmacenUrl
import com.mpaznotifica.app.data.remote.ApoderadoDto
import com.mpaznotifica.app.data.remote.ComunicacionDto
import com.mpaznotifica.app.data.remote.ComunicacionRegistradaDto
import com.mpaznotifica.app.data.remote.ConfiguracionServidor
import com.mpaznotifica.app.data.remote.EnvioDto
import com.mpaznotifica.app.data.remote.RespuestaInvalidaException
import com.mpaznotifica.app.data.remote.UrlServidor
import com.mpaznotifica.app.data.remote.UsuarioDto
import com.mpaznotifica.app.data.remote.aDominio
import com.mpaznotifica.app.data.remote.aDto
import com.mpaznotifica.app.data.remote.aNuevaDto
import com.mpaznotifica.app.model.AlcanceEnvio
import com.mpaznotifica.app.model.CanalDespacho
import com.mpaznotifica.app.model.Comunicacion
import com.mpaznotifica.app.model.EnvioDestinatario
import com.mpaznotifica.app.model.EstadoEnvio
import com.mpaznotifica.app.model.Perfil
import com.mpaznotifica.app.model.TipoComunicacion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Almacén de URL en memoria (reemplaza a SharedPreferences en JVM). */
class AlmacenUrlMemoria(var valor: String? = null) : AlmacenUrl {
    var escrituras = 0
    override fun leer(): String? = valor
    override fun guardar(url: String) {
        escrituras++
        valor = url
    }
    override fun borrar() {
        valor = null
    }
}

/**
 * EXPERIENCIA 3 - Parte 4: pruebas JVM puras de los mapeadores (E3-4) y de la configuración del
 * servidor (E3-9). Sin red ni Android: los DTO se construyen a mano.
 */
class MapeadoresYServidorTest {

    private fun comunicacionDto(
        autorId: String = "U1",
        destinoReferencia: String? = "4° Básico A"
    ) = ComunicacionDto(
        id = "C9", asunto = "Reunión", cuerpo = "Se cita a reunión", tipo = "CITACION",
        alcance = "CURSO", destinoReferencia = destinoReferencia, autorId = autorId,
        autorNombre = "Inspectoría", fechaHora = "2026-11-30 10:00:00"
    )

    private fun envioDto(estado: String) = EnvioDto(
        id = "E-$estado", comunicacionId = "C9", apoderadoId = "AP1", canal = "EMAIL", estado = estado
    )

    // ---- Mapeadores

    @Test
    fun usuarioDtoValidoSeConvierteSinClave() {
        val usuario = UsuarioDto("U2", "Profesor", "profe@mpaz.cl", "PROFESOR_JEFE", "4° Básico A").aDominio()
        assertEquals(Perfil.PROFESOR_JEFE, usuario.perfil)
        assertEquals("", usuario.claveHash)
        assertEquals("4° Básico A", usuario.cursoAsignado)
    }

    @Test(expected = RespuestaInvalidaException::class)
    fun perfilDesconocidoEsRespuestaInvalida() {
        UsuarioDto("U9", "Raíz", "root@mpaz.cl", "ROOT").aDominio()
    }

    @Test
    fun apoderadoConContactoIncompletoEsValido() {
        val apoderado = ApoderadoDto("AP4", "Apoderado 4", correo = "", telefono = "", canalPreferente = "SMS").aDominio()
        assertEquals(CanalDespacho.SMS, apoderado.canalPreferente)
        assertEquals("", apoderado.correo)
        assertEquals("", apoderado.telefono)
    }

    @Test(expected = RespuestaInvalidaException::class)
    fun comunicacionSinAutorEsRespuestaInvalida() {
        comunicacionDto(autorId = "").aDominio()
    }

    @Test
    fun destinoReferenciaVacioPasaANulo() {
        assertNull(comunicacionDto(destinoReferencia = "").aDominio().destinoReferencia)
        assertEquals(TipoComunicacion.CITACION, comunicacionDto().aDominio().tipo)
    }

    @Test
    fun envioSeConvierteAlDtoDelServidor() {
        val dto = EnvioDestinatario("E1", "C1", "AP2", CanalDespacho.WHATSAPP, EstadoEnvio.FALLIDO, "sin número").aDto()
        assertEquals("AP2", dto.apoderadoId)
        assertEquals("WHATSAPP", dto.canal)
        assertEquals("FALLIDO", dto.estado)
        assertEquals("sin número", dto.detalle)
    }

    @Test
    fun nuevaComunicacionUsaElDestinoDelFormulario() {
        val comunicacion = Comunicacion(
            id = "C1", asunto = "Aviso", cuerpo = "Cuerpo", tipo = TipoComunicacion.EVENTO,
            alcance = AlcanceEnvio.COLEGIO_COMPLETO, destinoReferencia = null,
            autorId = "U1", autorNombre = "Inspectoría", fechaHora = "2026-11-30 10:00:00"
        )
        val envio = EnvioDestinatario("E1", "C1", "AP1", CanalDespacho.EMAIL, EstadoEnvio.DESPACHADO)
        val dto = comunicacion.aNuevaDto("Colegio completo", listOf(envio))
        assertEquals("Colegio completo", dto.destino)
        assertEquals("EVENTO", dto.tipo)
        assertEquals("COLEGIO_COMPLETO", dto.alcance)
        assertEquals(1, dto.envios.size)
        assertEquals("DESPACHADO", dto.envios[0].estado)
    }

    @Test
    fun respuestaRegistradaExigeComunicacionYCalculaResumen() {
        try {
            ComunicacionRegistradaDto(comunicacion = null).aDominio()
            throw AssertionError("Debió rechazar la respuesta sin comunicación")
        } catch (esperada: RespuestaInvalidaException) {
            // correcto
        }
        val registrada = ComunicacionRegistradaDto(
            comunicacion = comunicacionDto(),
            envios = listOf(envioDto("DESPACHADO"), envioDto("FALLIDO")),
            resumen = null
        ).aDominio()
        assertEquals(1, registrada.resumen.despachados)
        assertEquals(1, registrada.resumen.fallidos)
    }

    // ---- UrlServidor y ConfiguracionServidor

    @Test
    fun validarUrlAceptaYRechazaLosCasosDelEnunciado() {
        assertNull(UrlServidor.validar("http://10.0.2.2:3000/"))
        assertNull(UrlServidor.validar("https://ejemplo.cl"))
        assertEquals(UrlServidor.MSG_VACIA, UrlServidor.validar("   "))
        assertEquals(UrlServidor.MSG_ESQUEMA, UrlServidor.validar("ftp://x"))
        assertEquals(UrlServidor.MSG_FORMATO, UrlServidor.validar("http://a b"))
        assertEquals(UrlServidor.MSG_PUERTO, UrlServidor.validar("http://localhost:99999"))
        assertEquals(UrlServidor.MSG_CLEARTEXT, UrlServidor.validar("http://sitio.publico.cl"))
    }

    @Test
    fun normalizarAgregaLaBarraFinalSoloSiFalta() {
        assertEquals("http://10.0.2.2:3000/", UrlServidor.normalizar("http://10.0.2.2:3000"))
        assertEquals("http://10.0.2.2:3000/", UrlServidor.normalizar(" http://10.0.2.2:3000/ "))
    }

    @Test
    fun urlBaseRespetaLaPrioridadGuardadaCompilacionDefecto() {
        val almacen = AlmacenUrlMemoria()
        val configuracion = ConfiguracionServidor(almacen, "http://192.168.1.10:3000")
        assertEquals("http://192.168.1.10:3000/", configuracion.urlBase())

        almacen.valor = "https://mi-tunel.example.com/"
        assertEquals("https://mi-tunel.example.com/", configuracion.urlBase())

        almacen.valor = "http://sitio.publico.cl/" // ya no es válida
        assertEquals("http://192.168.1.10:3000/", configuracion.urlBase())

        assertEquals(UrlServidor.DEFECTO, ConfiguracionServidor(AlmacenUrlMemoria(), "no-es-url").urlBase())
    }

    @Test
    fun guardarUrlInvalidaNoEscribeEnElAlmacen() {
        val almacen = AlmacenUrlMemoria()
        val configuracion = ConfiguracionServidor(almacen, UrlServidor.DEFECTO)
        assertNotNull(configuracion.guardar("ftp://x"))
        assertEquals(0, almacen.escrituras)
        assertNull(configuracion.guardar("http://192.168.1.20:3000"))
        assertEquals("http://192.168.1.20:3000/", almacen.valor)
    }

    @Test
    fun restaurarBorraLaUrlGuardada() {
        val almacen = AlmacenUrlMemoria("https://otro.example.com/")
        val configuracion = ConfiguracionServidor(almacen, UrlServidor.DEFECTO)
        configuracion.restaurar()
        assertNull(almacen.valor)
        assertTrue(configuracion.urlBase() == UrlServidor.DEFECTO)
    }
}
