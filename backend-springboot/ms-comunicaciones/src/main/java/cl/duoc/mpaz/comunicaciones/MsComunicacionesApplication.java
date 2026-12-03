package cl.duoc.mpaz.comunicaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservicio principal de MPAZ Notifica (puerto 3000): autenticación, datos de referencia,
 * canal preferente y bitácora de comunicados. Es el que consume la app Android (ApiService.kt).
 * El despacho de mensajes lo resuelve el microservicio ms-mensajeria (puerto 3001).
 */
@SpringBootApplication
public class MsComunicacionesApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsComunicacionesApplication.class, args);
    }
}
