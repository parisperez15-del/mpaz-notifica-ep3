package cl.duoc.mpaz.comunicaciones.config;

import org.springframework.http.HttpStatus;

/** Error de negocio con su código HTTP y, si corresponde, el campo del formulario afectado. */
public class ApiException extends RuntimeException {
    private final HttpStatus estado;
    private final String campo;

    public ApiException(HttpStatus estado, String mensaje) {
        this(estado, mensaje, null);
    }

    public ApiException(HttpStatus estado, String mensaje, String campo) {
        super(mensaje);
        this.estado = estado;
        this.campo = campo;
    }

    public HttpStatus getEstado() { return estado; }
    public String getCampo() { return campo; }
}
