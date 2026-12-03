package cl.duoc.mpaz.comunicaciones.controlador;

import cl.duoc.mpaz.comunicaciones.config.ApiException;
import cl.duoc.mpaz.comunicaciones.config.InterceptorAutenticacion;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ComunicacionDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ComunicacionRegistradaDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.EnvioDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.NuevaComunicacionDto;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import cl.duoc.mpaz.comunicaciones.servicio.ComunicacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Bitácora (RF-09 a RF-11) y emisión de comunicados (RF-03 a RF-12). */
@RestController
public class ComunicacionController {

    private final ComunicacionService servicio;

    public ComunicacionController(ComunicacionService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/comunicaciones")
    public List<ComunicacionDto> listar(@RequestParam(required = false) String tipo,
                                        @RequestParam(required = false) String emisorId,
                                        @RequestParam(required = false) String desde,
                                        @RequestParam(required = false) String hasta) {
        return servicio.listar(tipo, emisorId, desde, hasta);
    }

    @GetMapping("/comunicaciones/{id}")
    public ComunicacionRegistradaDto detalle(@PathVariable String id) {
        return servicio.detalle(id);
    }

    @PostMapping("/comunicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public ComunicacionRegistradaDto crear(@RequestBody NuevaComunicacionDto datos,
                                           @RequestAttribute(InterceptorAutenticacion.ATRIBUTO_USUARIO) Usuario autor) {
        return servicio.crear(datos, autor);
    }

    /** RN-02: lo enviado no se edita ni se borra. */
    @RequestMapping(value = "/comunicaciones/{id}",
            method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE})
    public void inmutable(@PathVariable String id) {
        throw new ApiException(HttpStatus.METHOD_NOT_ALLOWED, "Los comunicados enviados no se pueden modificar ni eliminar");
    }

    @GetMapping("/envios")
    public List<EnvioDto> envios(@RequestParam(required = false) String comunicacionId) {
        return servicio.envios(comunicacionId);
    }
}
