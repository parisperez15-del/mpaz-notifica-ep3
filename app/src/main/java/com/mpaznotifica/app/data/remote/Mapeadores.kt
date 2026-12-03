package com.mpaznotifica.app.data.remote

import com.mpaznotifica.app.model.AlcanceEnvio
import com.mpaznotifica.app.model.Apoderado
import com.mpaznotifica.app.model.CanalDespacho
import com.mpaznotifica.app.model.EstadoEnvio
import com.mpaznotifica.app.model.Perfil
import com.mpaznotifica.app.model.TipoComunicacion
import com.mpaznotifica.app.model.Comunicacion
import com.mpaznotifica.app.model.EnvioDestinatario
import com.mpaznotifica.app.model.Estudiante
import com.mpaznotifica.app.model.ResumenEnvio
import com.mpaznotifica.app.model.Taller
import com.mpaznotifica.app.model.Usuario

/*
 * EXPERIENCIA 3 - Parte 2 (TODO E3-4: mapeadores DTO <-> modelo de dominio.
 *
 * Los DTO (Dtos.kt) son el contrato con el backend y vienen completos. Aquí se implementa la
 * conversión hacia las clases del dominio (paquete model/) y, en sentido contrario, hacia el cuerpo
 * de POST /comunicaciones.
 *
 * Criterio común: una respuesta incompleta o con un valor de enumeración desconocido NUNCA debe
 * llegar a Room ni a la interfaz. Se rechaza con [RespuestaInvalidaException] (que
 * [ManejadorErrores.desdeExcepcion] convierte en "formato inesperado"). Para eso se entregan dos
 * ayudas ya implementadas: [requerido] y [enumDe].
 */

/** Devuelve [valor] si no está vacío; si lo está lanza [RespuestaInvalidaException] con el nombre del campo. */
internal fun requerido(valor: String, campo: String): String {
    if (valor.isBlank()) throw RespuestaInvalidaException("Falta el campo '$campo'")
    return valor
}

/** Convierte el texto del servidor a la enumeración [E]; un valor desconocido lanza [RespuestaInvalidaException]. */
internal inline fun <reified E : Enum<E>> enumDe(valor: String, campo: String): E =
    enumValues<E>().firstOrNull { it.name == valor }
        ?: throw RespuestaInvalidaException("Valor desconocido '$valor' en '$campo'")

// ---------------------------------------------------------------- usuario

/**
 * E3-4a: [UsuarioDto] -> [Usuario]. Campos obligatorios: id, nombre, usuario y perfil
 * (enumeración `Perfil`). `cursoAsignado` vacío o en blanco = null. El servidor NUNCA entrega la
 * clave: `claveHash` queda en "" (la caché conserva el hash local, ver RoomCache).
 */
fun UsuarioDto.aDominio(): Usuario =
    Usuario(
    id = requerido(id, "id"),
    nombre = requerido(nombre, "nombre"),
    usuario = requerido(usuario, "usuario"),
    claveHash = "",
    perfil = enumDe<Perfil>(perfil, "perfil"),
    cursoAsignado = cursoAsignado?.takeIf { it.isNotBlank() }
)

// ---------------------------------------------------------------- referencia

/** E3-4b: [TallerDto] -> [Taller]. id y nombre obligatorios. */
fun TallerDto.aDominio(): Taller =
    Taller(requerido(id, "id"), requerido(nombre, "nombre"))

/** E3-4c: [EstudianteDto] -> [Estudiante]. id, nombreReferencial y curso obligatorios; talleresIds se copia tal cual. */
fun EstudianteDto.aDominio(): Estudiante =
    Estudiante(
    id = requerido(id, "id"),
    nombreReferencial = requerido(nombreReferencial, "nombreReferencial"),
    curso = requerido(curso, "curso"),
    talleresIds = talleresIds
)

/**
 * E3-4d: [ApoderadoDto] -> [Apoderado]. id y nombreCompleto obligatorios; `canalPreferente`
 * se convierte con `enumDe<CanalDespacho>`; correo y telefono pueden venir vacíos (contacto
 * incompleto es un dato válido: el despacho a ese canal fallará, RF-08).
 */
fun ApoderadoDto.aDominio(): Apoderado =
    Apoderado(
    id = requerido(id, "id"),
    nombreCompleto = requerido(nombreCompleto, "nombreCompleto"),
    correo = correo,
    telefono = telefono,
    canalPreferente = enumDe<CanalDespacho>(canalPreferente, "canalPreferente"),
    pupilosIds = pupilosIds
)

// ---------------------------------------------------------------- bitácora

/**
 * E3-4e: [ComunicacionDto] -> [Comunicacion]. Obligatorios: id, asunto, cuerpo, tipo
 * (`TipoComunicacion`), alcance (`AlcanceEnvio`), autorId, autorNombre y fechaHora.
 * `destinoReferencia` y `adjuntoPdfNombre` vacíos = null. El autor y la fecha/hora los fija el
 * servidor (RF-11): se respetan tal como llegan.
 */
fun ComunicacionDto.aDominio(): Comunicacion =
    Comunicacion(
    id = requerido(id, "id"),
    asunto = requerido(asunto, "asunto"),
    cuerpo = requerido(cuerpo, "cuerpo"),
    tipo = enumDe<TipoComunicacion>(tipo, "tipo"),
    alcance = enumDe<AlcanceEnvio>(alcance, "alcance"),
    destinoReferencia = destinoReferencia?.takeIf { it.isNotBlank() },
    adjuntoPdfNombre = adjuntoPdfNombre?.takeIf { it.isNotBlank() },
    requiereFirmaFisica = requiereFirmaFisica,
    autorId = requerido(autorId, "autorId"),
    autorNombre = requerido(autorNombre, "autorNombre"),
    fechaHora = requerido(fechaHora, "fechaHora")
)

/** E3-4f: [EnvioDto] -> [EnvioDestinatario]. Obligatorios: id, comunicacionId, apoderadoId, canal (`CanalDespacho`) y estado (`EstadoEnvio`). */
fun EnvioDto.aDominio(): EnvioDestinatario =
    EnvioDestinatario(
    id = requerido(id, "id"),
    comunicacionId = requerido(comunicacionId, "comunicacionId"),
    apoderadoId = requerido(apoderadoId, "apoderadoId"),
    canal = enumDe<CanalDespacho>(canal, "canal"),
    estado = enumDe<EstadoEnvio>(estado, "estado"),
    detalle = detalle
)

/** E3-4g: [ResumenDto] -> [ResumenEnvio] (despachados, fallidos, requiereFirmaFisica). */
fun ResumenDto.aDominio(): ResumenEnvio =
    ResumenEnvio(despachados, fallidos, requiereFirmaFisica)

// ---------------------------------------------------------------- hacia el servidor

/**
 * E3-4h: [EnvioDestinatario] -> [NuevoEnvioDto] para el cuerpo de POST /comunicaciones
 * (apoderadoId, canal.name, estado.name, detalle).
 */
fun EnvioDestinatario.aDto(): NuevoEnvioDto =
    NuevoEnvioDto(apoderadoId, canal.name, estado.name, detalle)

/**
 * E3-4i: [Comunicacion] -> [NuevaComunicacionDto] (cuerpo de POST /comunicaciones).
 * Criterios: enumeraciones como `.name`; `destino` es el nombre elegido en el formulario (curso,
 * taller o apoderado), NO `destinoReferencia`, que vale null para colegio completo; `envios` se
 * mapea con [aDto]. El cuerpo de una autorización con firma física ya incluye el aviso (RF-12):
 * no se vuelve a modificar aquí.
 */
fun Comunicacion.aNuevaDto(destino: String?, envios: List<EnvioDestinatario>): NuevaComunicacionDto =
    NuevaComunicacionDto(
        id = id,
        asunto = asunto,
        cuerpo = cuerpo,
        tipo = tipo.name,
        alcance = alcance.name,
        destino = destino,
        adjuntoPdfNombre = adjuntoPdfNombre,
        requiereFirmaFisica = requiereFirmaFisica,
        envios = envios.map { it.aDto() }
    )

/** Comunicado registrado por el servidor, listo para guardarse en Room (ya implementada). */
data class ComunicacionRegistrada(
    val comunicacion: Comunicacion,
    val envios: List<EnvioDestinatario>,
    val resumen: ResumenEnvio
)

/**
 * E3-4j: [ComunicacionRegistradaDto] -> [ComunicacionRegistrada]. Si falta `comunicacion`
 * lanza [RespuestaInvalidaException]. Si falta `resumen`, se calcula con `ResumenEnvio.de(envios,
 * comunicacion.requiereFirmaFisica)`.
 */
fun ComunicacionRegistradaDto.aDominio(): ComunicacionRegistrada =
    run {
    val dto = comunicacion ?: throw RespuestaInvalidaException("Falta el campo 'comunicacion'")
    val modelo = dto.aDominio()
    val enviosModelo = envios.map { it.aDominio() }
    ComunicacionRegistrada(
        comunicacion = modelo,
        envios = enviosModelo,
        resumen = resumen?.aDominio() ?: ResumenEnvio.de(enviosModelo, modelo.requiereFirmaFisica)
    )
}
