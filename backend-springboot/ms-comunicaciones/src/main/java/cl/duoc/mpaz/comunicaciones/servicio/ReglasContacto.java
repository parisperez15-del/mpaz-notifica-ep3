package cl.duoc.mpaz.comunicaciones.servicio;

import cl.duoc.mpaz.comunicaciones.modelo.Apoderado;

import java.util.regex.Pattern;

/** Mismas reglas que ValidadorContacto.kt: correo con formato válido y teléfono +569 + 8 dígitos. */
public final class ReglasContacto {

    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFONO = Pattern.compile("^\\+569\\d{8}$");

    private ReglasContacto() {
    }

    public static boolean valido(Apoderado apoderado, String canal) {
        return switch (canal) {
            case "EMAIL" -> apoderado.getCorreo() != null && CORREO.matcher(apoderado.getCorreo().trim()).matches();
            case "SMS", "WHATSAPP" ->
                    apoderado.getTelefono() != null && TELEFONO.matcher(apoderado.getTelefono().trim()).matches();
            default -> false;
        };
    }
}
