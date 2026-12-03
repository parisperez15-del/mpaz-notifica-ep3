package com.mpaznotifica.app.data.externa

import com.mpaznotifica.app.data.remote.ApiResult
import com.mpaznotifica.app.data.remote.ManejadorErrores
import com.mpaznotifica.app.data.remote.RespuestaInvalidaException
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.mpaznotifica.app.domain.Fechas
import java.util.concurrent.TimeUnit

/**
 * Consume la API externa de feriados con Retrofit. Reutiliza [ManejadorErrores] para que los
 * errores lleguen como [ApiResult] (sin excepciones hacia la interfaz).
 *
 * [api] se recibe como parámetro para poder reemplazarla por un doble en las pruebas JVM.
 */
class FuenteFeriados(private val api: FeriadosApi = crearApi()) {

    /**
     * Próximos [cantidad] feriados desde [hoy]. Consulta el año actual y, si quedan pocos, también
     * el siguiente (para que en diciembre se vean los de enero).
     */
    suspend fun proximos(hoy: String = Fechas.ahora().take(10), cantidad: Int = 3): ApiResult<List<Feriado>> =
        ManejadorErrores.llamar {
            // hoy = "AAAA-MM-DD": las fechas ISO se comparan bien como texto.
            val anio = hoy.take(4).toInt()
            val delAnio = api.feriados(anio)
            val lista = if (delAnio.count { it.date >= hoy } < cantidad) {
                delAnio + api.feriados(anio + 1)
            } else {
                delAnio
            }
            lista.map { it.aDominio() }
                .filter { it.fecha >= hoy }
                .distinctBy { it.fecha }
                .sortedBy { it.fecha }
                .take(cantidad)
        }

    companion object {
        const val URL_BASE = "https://date.nager.at/"

        fun crearApi(): FeriadosApi {
            val cliente = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl(URL_BASE)
                .client(cliente)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(FeriadosApi::class.java)
        }
    }
}

/** Un feriado sin fecha o sin nombre se rechaza (mismo criterio que Mapeadores.kt). */
internal fun FeriadoDto.aDominio(): Feriado {
    if (date.length != 10) throw RespuestaInvalidaException("Fecha de feriado inválida")
    val nombre = localName.ifBlank { name }
    if (nombre.isBlank()) throw RespuestaInvalidaException("Feriado sin nombre")
    return Feriado(fecha = date, nombre = nombre)
}
