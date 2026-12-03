package cl.duoc.mpaz.comunicaciones.servicio;

import cl.duoc.mpaz.comunicaciones.config.ApiException;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ApoderadoDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ComunicacionDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ComunicacionRegistradaDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.EnvioDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.NuevaComunicacionDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.NuevoEnvioDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ResumenDto;
import cl.duoc.mpaz.comunicaciones.modelo.Apoderado;
import cl.duoc.mpaz.comunicaciones.modelo.Comunicacion;
import cl.duoc.mpaz.comunicaciones.modelo.Envio;
import cl.duoc.mpaz.comunicaciones.modelo.Estudiante;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import cl.duoc.mpaz.comunicaciones.repositorio.ApoderadoRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.ComunicacionRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.EnvioRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.EstudianteRepository;
import cl.duoc.mpaz.comunicaciones.repositorio.TallerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Reglas de negocio del servidor. Repite las validaciones de la app (ReglasComunicado.kt) porque
 * el servidor no puede confiar en el cliente: RN-01 (Profesor/a Jefe solo a su curso), RN-03
 * (tipos permitidos por perfil), RN-02 (registro inmutable), RF-11 (autor y fecha los fija el
 * servidor) y RF-13 (canal preferente solo por Inspectoría y con contacto válido).
 */
@Service
public class ComunicacionService {

    static final Set<String> TIPOS = Set.of("INSTITUCIONAL", "PEDAGOGICA", "DISCIPLINARIA", "CITACION",
            "EVENTO", "TALLER", "SALIDA_PEDAGOGICA");
    static final Set<String> TIPOS_PROFESOR = Set.of("PEDAGOGICA", "CITACION", "SALIDA_PEDAGOGICA");
    static final Set<String> ALCANCES = Set.of("APODERADO_INDIVIDUAL", "CURSO", "TALLER", "COLEGIO_COMPLETO");
    static final Set<String> ALCANCES_PROFESOR = Set.of("CURSO", "APODERADO_INDIVIDUAL");
    static final Set<String> CANALES = Set.of("EMAIL", "SMS", "WHATSAPP");
    static final Set<String> ESTADOS = Set.of("DESPACHADO", "FALLIDO");

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ComunicacionRepository comunicaciones;
    private final EnvioRepository envios;
    private final ApoderadoRepository apoderados;
    private final EstudianteRepository estudiantes;
    private final TallerRepository talleres;

    public ComunicacionService(ComunicacionRepository comunicaciones, EnvioRepository envios,
                               ApoderadoRepository apoderados, EstudianteRepository estudiantes,
                               TallerRepository talleres) {
        this.comunicaciones = comunicaciones;
        this.envios = envios;
        this.apoderados = apoderados;
        this.estudiantes = estudiantes;
        this.talleres = talleres;
    }

    // ---------------------------------------------------------------- lectura (RF-09, RF-10)

    public List<ComunicacionDto> listar(String tipo, String emisorId, String desde, String hasta) {
        return comunicaciones.findAllByOrderByFechaHoraDesc().stream()
                .filter(c -> vacio(tipo) || c.getTipo().equals(tipo))
                .filter(c -> vacio(emisorId) || c.getAutorId().equals(emisorId))
                .filter(c -> vacio(desde) || c.getFechaHora().substring(0, 10).compareTo(desde) >= 0)
                .filter(c -> vacio(hasta) || c.getFechaHora().substring(0, 10).compareTo(hasta) <= 0)
                .map(Mapeo::dto)
                .toList();
    }

    public ComunicacionRegistradaDto detalle(String id) {
        Comunicacion c = comunicaciones.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el comunicado " + id));
        return registrada(c);
    }

    public List<EnvioDto> envios(String comunicacionId) {
        List<Envio> lista = vacio(comunicacionId) ? envios.findAll() : envios.findByComunicacionId(comunicacionId);
        return lista.stream().map(Mapeo::dto).toList();
    }

    // ---------------------------------------------------------------- creación (RF-03 a RF-12)

    @Transactional
    public ComunicacionRegistradaDto crear(NuevaComunicacionDto datos, Usuario autor) {
        requerido(datos.id(), "id", "Falta el identificador del comunicado");
        requerido(datos.asunto(), "asunto", "El asunto es obligatorio");
        requerido(datos.cuerpo(), "cuerpo", "El cuerpo del mensaje es obligatorio");
        if (!TIPOS.contains(datos.tipo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tipo de comunicación desconocido", "tipo");
        }
        if (!ALCANCES.contains(datos.alcance())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Alcance desconocido", "alcance");
        }
        validarPermisos(datos, autor);
        String destino = "COLEGIO_COMPLETO".equals(datos.alcance()) ? null : datos.destino();
        validarDestino(datos.alcance(), destino);

        if (comunicaciones.existsById(datos.id())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un comunicado con ese identificador");
        }

        List<NuevoEnvioDto> nuevos = datos.envios() == null ? List.of() : datos.envios();
        for (NuevoEnvioDto e : nuevos) {
            if (!apoderados.existsById(e.apoderadoId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Apoderado desconocido: " + e.apoderadoId(), "envios");
            }
            if (!CANALES.contains(e.canal()) || !ESTADOS.contains(e.estado())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Canal o estado de envío desconocido", "envios");
            }
        }

        // RF-11: autor y fecha/hora los fija el servidor, no el cliente.
        String ahora = ZonedDateTime.now(ZoneId.of("America/Santiago")).format(FORMATO);
        Comunicacion c = comunicaciones.save(new Comunicacion(
                datos.id(), datos.asunto().trim(), datos.cuerpo().trim(), datos.tipo(), datos.alcance(), destino,
                vacio(datos.adjuntoPdfNombre()) ? null : datos.adjuntoPdfNombre(), datos.requiereFirmaFisica(),
                autor.getId(), autor.getNombre(), ahora));
        envios.saveAll(nuevos.stream()
                .map(e -> new Envio("EV-" + UUID.randomUUID(), c.getId(), e.apoderadoId(), e.canal(), e.estado(),
                        e.detalle() == null ? "" : e.detalle()))
                .toList());
        return registrada(c);
    }

    private void validarPermisos(NuevaComunicacionDto datos, Usuario autor) {
        if (autor.esInspectoria()) return;
        if (!TIPOS_PROFESOR.contains(datos.tipo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Este tipo de comunicado no está disponible para tu perfil", "tipo");
        }
        if (!ALCANCES_PROFESOR.contains(datos.alcance())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes enviar comunicados a tu curso", "alcance");
        }
        String curso = autor.getCursoAsignado();
        if (curso == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Tu usuario no tiene un curso asignado");
        }
        if ("CURSO".equals(datos.alcance()) && !curso.equals(datos.destino())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes enviar comunicados a tu curso", "destino");
        }
        if ("APODERADO_INDIVIDUAL".equals(datos.alcance())) {
            Apoderado a = apoderados.findByNombreCompleto(datos.destino()).orElse(null);
            boolean esDeSuCurso = a != null && estudiantes.findByApoderadoId(a.getId()).stream()
                    .map(Estudiante::getCurso).anyMatch(curso::equals);
            if (!esDeSuCurso) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes enviar comunicados a tu curso", "destino");
            }
        }
    }

    private void validarDestino(String alcance, String destino) {
        if ("COLEGIO_COMPLETO".equals(alcance)) return;
        requerido(destino, "destino", "Selecciona el destino");
        boolean existe = switch (alcance) {
            case "CURSO" -> !estudiantes.findByCurso(destino).isEmpty();
            case "TALLER" -> talleres.findByNombre(destino).isPresent();
            case "APODERADO_INDIVIDUAL" -> apoderados.findByNombreCompleto(destino).isPresent();
            default -> false;
        };
        if (!existe) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El destino seleccionado no es válido", "destino");
        }
    }

    // ---------------------------------------------------------------- canal preferente (RF-13)

    @Transactional
    public ApoderadoDto actualizarCanal(String apoderadoId, String canal, Usuario actor) {
        if (!actor.esInspectoria()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo Inspectoría General puede cambiar el canal preferente");
        }
        if (canal == null || !CANALES.contains(canal)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Canal desconocido", "canal");
        }
        Apoderado a = apoderados.findById(apoderadoId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el apoderado " + apoderadoId));
        if (!ReglasContacto.valido(a, canal)) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "El apoderado no tiene un dato de contacto válido para ese canal", "canal");
        }
        a.setCanalPreferente(canal);
        apoderados.save(a);
        return Mapeo.dto(a, pupilosDe(a.getId()));
    }

    public List<String> pupilosDe(String apoderadoId) {
        return estudiantes.findByApoderadoId(apoderadoId).stream().map(Estudiante::getId).toList();
    }

    // ---------------------------------------------------------------- ayudas

    private ComunicacionRegistradaDto registrada(Comunicacion c) {
        List<EnvioDto> lista = envios.findByComunicacionId(c.getId()).stream().map(Mapeo::dto).toList();
        int despachados = (int) lista.stream().filter(e -> "DESPACHADO".equals(e.estado())).count();
        return new ComunicacionRegistradaDto(Mapeo.dto(c), lista,
                new ResumenDto(despachados, lista.size() - despachados, c.isRequiereFirmaFisica()));
    }

    private static void requerido(String valor, String campo, String mensaje) {
        if (vacio(valor)) throw new ApiException(HttpStatus.BAD_REQUEST, mensaje, campo);
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }
}
