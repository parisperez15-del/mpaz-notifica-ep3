package cl.duoc.mpaz.comunicaciones.controlador;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * POST /mensajes: la app despacha cada mensaje aquí y este microservicio lo reenvía al
 * microservicio ms-mensajeria (comunicación entre microservicios por HTTP).
 */
@RestController
public class MensajeriaProxyController {

    private final RestTemplate http;
    private final String urlMensajeria;

    public MensajeriaProxyController(RestTemplate http, @Value("${mpaz.mensajeria.url}") String urlMensajeria) {
        this.http = http;
        this.urlMensajeria = urlMensajeria;
    }

    @PostMapping("/mensajes")
    public ResponseEntity<Object> enviar(@RequestBody Map<String, Object> mensaje) {
        try {
            Object respuesta = http.postForObject(urlMensajeria + "/mensajes", mensaje, Object.class);
            return ResponseEntity.ok(respuesta);
        } catch (RestClientException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "El servicio de mensajería no está disponible"));
        }
    }
}
