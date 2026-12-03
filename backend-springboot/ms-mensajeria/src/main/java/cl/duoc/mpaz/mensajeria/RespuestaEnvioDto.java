package cl.duoc.mpaz.mensajeria;

/** Resultado del despacho: un contacto inválido NO es error HTTP, es despachado = false. */
public record RespuestaEnvioDto(boolean despachado, String detalle) {
}
