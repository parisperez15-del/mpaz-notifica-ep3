package cl.duoc.mpaz.comunicaciones.controlador;

import cl.duoc.mpaz.comunicaciones.config.InterceptorAutenticacion;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ApoderadoDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.CanalRequestDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.EstudianteDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.TallerDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.UsuarioDto;
import cl.duoc.mpaz.comunicaciones.modelo.Estudiante;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import cl.duoc.mpaz.comunicaciones.repositorio.ApoderadoRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.EstudianteRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.TallerRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.UsuarioRepository;
import cl.duoc.mpaz.comunicaciones.servicio.ComunicacionService;
import cl.duoc.mpaz.comunicaciones.servicio.Mapeo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Datos de referencia (RF-04) y canal preferente del apoderado (RF-13). */
@RestController
public class ReferenciaController {

    private final UsuarioRepository usuarios;
    private final TallerRepository talleres;
    private final EstudianteRepository estudiantes;
    private final ApoderadoRepository apoderados;
    private final ComunicacionService servicio;

    public ReferenciaController(UsuarioRepository usuarios, TallerRepository talleres, EstudianteRepository estudiantes,
                                ApoderadoRepository apoderados, ComunicacionService servicio) {
        this.usuarios = usuarios;
        this.talleres = talleres;
        this.estudiantes = estudiantes;
        this.apoderados = apoderados;
        this.servicio = servicio;
    }

    @GetMapping("/usuarios")
    public List<UsuarioDto> usuarios() {
        return usuarios.findAll().stream().map(Mapeo::dto).toList();
    }

    @GetMapping("/talleres")
    public List<TallerDto> talleres() {
        return talleres.findAll().stream().map(Mapeo::dto).toList();
    }

    @GetMapping("/estudiantes")
    public List<EstudianteDto> estudiantes(@RequestParam(required = false) String curso) {
        List<Estudiante> lista = (curso == null || curso.isBlank()) ? estudiantes.findAll() : estudiantes.findByCurso(curso);
        return lista.stream().map(Mapeo::dto).toList();
    }

    @GetMapping("/apoderados")
    public List<ApoderadoDto> apoderados(@RequestParam(required = false) String curso) {
        Set<String> delCurso = (curso == null || curso.isBlank()) ? null
                : estudiantes.findByCurso(curso).stream().map(Estudiante::getApoderadoId).collect(Collectors.toSet());
        return apoderados.findAll().stream()
                .filter(a -> delCurso == null || delCurso.contains(a.getId()))
                .map(a -> Mapeo.dto(a, servicio.pupilosDe(a.getId())))
                .toList();
    }

    @PatchMapping("/apoderados/{id}/canal")
    public ApoderadoDto actualizarCanal(@PathVariable String id, @RequestBody CanalRequestDto datos,
                                        @RequestAttribute(InterceptorAutenticacion.ATRIBUTO_USUARIO) Usuario actor) {
        return servicio.actualizarCanal(id, datos.canal(), actor);
    }
}
