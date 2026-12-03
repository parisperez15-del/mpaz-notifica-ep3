package com.mpaznotifica.app.remote

import com.mpaznotifica.app.data.externa.FeriadoDto
import com.mpaznotifica.app.data.externa.FeriadosApi
import com.mpaznotifica.app.data.externa.FuenteFeriados
import com.mpaznotifica.app.data.remote.ApiResult
import com.mpaznotifica.app.data.remote.CausaError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** API externa (IE 3.1.4): la API de feriados se reemplaza por un mock de MockK. */
class FeriadosTest {

    private val api = mockk<FeriadosApi>()
    private val fuente = FuenteFeriados(api)

    @Test
    fun devuelveSoloLosProximosOrdenados() = runTest {
        coEvery { api.feriados(2026, any()) } returns listOf(
            FeriadoDto("2026-09-18", "Independencia Nacional"),
            FeriadoDto("2026-12-25", "Navidad"),
            FeriadoDto("2026-12-08", "Inmaculada Concepción"),
            FeriadoDto("2026-10-12", "Encuentro de Dos Mundos")
        )
        coEvery { api.feriados(2027, any()) } returns listOf(FeriadoDto("2027-01-01", "Año Nuevo"))

        val r = fuente.proximos(hoy = "2026-12-01", cantidad = 3) as ApiResult.Success

        assertEquals(listOf("2026-12-08", "2026-12-25", "2027-01-01"), r.datos.map { it.fecha })
    }

    @Test
    fun noConsultaElAnioSiguienteSiAlcanzan() = runTest {
        coEvery { api.feriados(2026, any()) } returns listOf(
            FeriadoDto("2026-05-01", "Día del Trabajo"),
            FeriadoDto("2026-05-21", "Glorias Navales")
        )
        val r = fuente.proximos(hoy = "2026-04-01", cantidad = 2)
        assertTrue(r is ApiResult.Success)
        coVerify(exactly = 0) { api.feriados(2027, any()) }
    }

    @Test
    fun feriadoSinNombreEsRespuestaInvalida() = runTest {
        coEvery { api.feriados(any(), any()) } returns listOf(FeriadoDto("2026-12-25", "", ""))
        val r = fuente.proximos(hoy = "2026-12-01", cantidad = 1) as ApiResult.Error
        assertEquals(CausaError.RESPUESTA_INVALIDA, r.causa)
    }

    @Test
    fun sinRedEsSinConexion() = runTest {
        coEvery { api.feriados(any(), any()) } throws IOException("sin red")
        assertTrue(fuente.proximos(hoy = "2026-12-01") is ApiResult.SinConexion)
    }
}
