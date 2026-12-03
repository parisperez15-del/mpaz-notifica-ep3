package cl.duoc.mpaz.mensajeria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio de despacho simulado de MPAZ Notifica (RF-07). Puerto 3001. */
@SpringBootApplication
public class MsMensajeriaApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsMensajeriaApplication.class, args);
    }
}
