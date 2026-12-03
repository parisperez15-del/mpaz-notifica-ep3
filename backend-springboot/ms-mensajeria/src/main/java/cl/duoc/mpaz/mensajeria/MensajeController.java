package cl.duoc.mpaz.mensajeria;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** POST /mensajes: despacha UN mensaje. GET /health para comprobar que el servicio está arriba. */
@RestController
public class MensajeController {

    private final DespachoService servicio;

    public MensajeController(DespachoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/mensajes")
    public RespuestaEnvioDto enviar(@RequestBody MensajeDto mensaje) {
        return servicio.despachar(mensaje);
    }

    @GetMapping("/health")
    public Map<String, String> salud() {
        return Map.of("estado", "ok", "servicio", "ms-mensajeria");
    }
}
