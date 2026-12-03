package cl.duoc.mpaz.mensajeria;

import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Simula el envío por correo, SMS o WhatsApp. No se conecta a ningún proveedor real (el caso lo
 * prohíbe): valida el contacto según el canal con las mismas reglas que la app
 * (ValidadorContacto.kt) y responde despachado / fallido.
 */
@Service
public class DespachoService {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+569\\d{8}$");

    public RespuestaEnvioDto despachar(MensajeDto mensaje) {
        String canal = mensaje.canal() == null ? "" : mensaje.canal();
        String contacto = mensaje.destinatario() == null ? "" : mensaje.destinatario().trim();
        return switch (canal) {
            case "EMAIL" -> CORREO.matcher(contacto).matches()
                    ? new RespuestaEnvioDto(true, "Despachado (simulado) por Correo electrónico")
                    : new RespuestaEnvioDto(false, "Correo electrónico inválido o ausente");
            case "SMS", "WHATSAPP" -> {
                String etiqueta = canal.equals("SMS") ? "SMS" : "WhatsApp";
                yield TELEFONO.matcher(contacto).matches()
                        ? new RespuestaEnvioDto(true, "Despachado (simulado) por " + etiqueta)
                        : new RespuestaEnvioDto(false, "Teléfono inválido o ausente para " + etiqueta);
            }
            default -> new RespuestaEnvioDto(false, "Canal desconocido: " + canal);
        };
    }
}
