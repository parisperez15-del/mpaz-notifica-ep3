package cl.duoc.mpaz.comunicaciones.config;

import cl.duoc.mpaz.comunicaciones.dto.Dtos.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Convierte las excepciones en JSON { error, campo } con el código HTTP correcto. */
@RestControllerAdvice
public class ManejadorErroresGlobal {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorDto> negocio(ApiException e) {
        return ResponseEntity.status(e.getEstado()).body(new ErrorDto(e.getMessage(), e.getCampo()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> jsonInvalido(HttpMessageNotReadableException e) {
        return ResponseEntity.badRequest().body(new ErrorDto("El cuerpo de la petición no es un JSON válido", null));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDto> metodo(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ErrorDto("Esa operación no está permitida", null));
    }
}
