package cl.duoc.mpaz.mensajeria;

/** Mensaje hacia UN destinatario (mismo JSON que MensajeDto de la app). */
public record MensajeDto(
        String comunicacionId,
        String asunto,
        String cuerpo,
        String tipo,
        String canal,
        String destinatario,
        String adjunto) {
}
