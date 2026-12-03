package cl.duoc.mpaz.mensajeria;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DespachoServiceTest {

    private final DespachoService servicio = new DespachoService();

    private MensajeDto mensaje(String canal, String contacto) {
        return new MensajeDto("C1", "Asunto", "Cuerpo", "CITACION", canal, contacto, null);
    }

    @Test
    void correoValidoSeDespacha() {
        assertTrue(servicio.despachar(mensaje("EMAIL", "apoderado1@ejemplo.cl")).despachado());
    }

    @Test
    void telefonoIncompletoFalla() {
        assertFalse(servicio.despachar(mensaje("SMS", "+5690000")).despachado());
    }

    @Test
    void whatsappConTelefonoValidoSeDespacha() {
        assertTrue(servicio.despachar(mensaje("WHATSAPP", "+56900000002")).despachado());
    }

    @Test
    void canalDesconocidoFalla() {
        assertFalse(servicio.despachar(mensaje("FAX", "123")).despachado());
    }
}
