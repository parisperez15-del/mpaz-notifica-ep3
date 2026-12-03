package com.mpaznotifica.app.data.externa

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * API EXTERNA (IE 3.1.4): feriados públicos de Chile desde Nager.Date (https://date.nager.at),
 * servicio gratuito y sin clave. NO es parte de los microservicios propios: usa su propio cliente
 * Retrofit y su propia URL base (ClienteFeriados), así una caída de esta API no afecta la bitácora.
 *
 * Uso en el caso: Inspectoría y profesores ven en el Panel los próximos feriados, que suelen
 * motivar comunicados de suspensión de clases o cambios de actividades.
 */
interface FeriadosApi {
    @GET("api/v3/PublicHolidays/{anio}/{pais}")
    suspend fun feriados(@Path("anio") anio: Int, @Path("pais") pais: String = "CL"): List<FeriadoDto>
}

/** JSON de Nager.Date: date = "AAAA-MM-DD", localName = nombre en español. */
data class FeriadoDto(
    val date: String = "",
    val localName: String = "",
    val name: String = ""
)

/** Feriado ya validado, listo para la interfaz. */
data class Feriado(
    val fecha: String,
    val nombre: String
)

/** Estado de la tarjeta "Próximos feriados" del Panel. */
sealed interface EstadoFeriados {
    data object Cargando : EstadoFeriados
    data class Listo(val feriados: List<Feriado>) : EstadoFeriados
    data class Error(val mensaje: String) : EstadoFeriados
}
