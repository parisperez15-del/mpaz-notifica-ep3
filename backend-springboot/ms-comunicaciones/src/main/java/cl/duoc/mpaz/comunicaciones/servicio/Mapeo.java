package cl.duoc.mpaz.comunicaciones.servicio;

import cl.duoc.mpaz.comunicaciones.dto.Dtos.ApoderadoDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.ComunicacionDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.EnvioDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.EstudianteDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.TallerDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.UsuarioDto;
import cl.duoc.mpaz.comunicaciones.modelo.Apoderado;
import cl.duoc.mpaz.comunicaciones.modelo.Comunicacion;
import cl.duoc.mpaz.comunicaciones.modelo.Envio;
import cl.duoc.mpaz.comunicaciones.modelo.Estudiante;
import cl.duoc.mpaz.comunicaciones.modelo.Taller;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;

import java.util.List;

/** Conversión entidad JPA -> DTO JSON. */
public final class Mapeo {

    private Mapeo() {
    }

    public static UsuarioDto dto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getUsuario(), u.getPerfil(), u.getCursoAsignado());
    }

    public static TallerDto dto(Taller t) {
        return new TallerDto(t.getId(), t.getNombre());
    }

    public static EstudianteDto dto(Estudiante e) {
        return new EstudianteDto(e.getId(), e.getNombreReferencial(), e.getCurso(), e.getApoderadoId(),
                List.copyOf(e.getTalleresIds()));
    }

    public static ApoderadoDto dto(Apoderado a, List<String> pupilosIds) {
        return new ApoderadoDto(a.getId(), a.getNombreCompleto(), a.getCorreo(), a.getTelefono(),
                a.getCanalPreferente(), pupilosIds);
    }

    public static ComunicacionDto dto(Comunicacion c) {
        return new ComunicacionDto(c.getId(), c.getAsunto(), c.getCuerpo(), c.getTipo(), c.getAlcance(),
                c.getDestinoReferencia(), c.getAdjuntoPdfNombre(), c.isRequiereFirmaFisica(), c.getAutorId(),
                c.getAutorNombre(), c.getFechaHora());
    }

    public static EnvioDto dto(Envio e) {
        return new EnvioDto(e.getId(), e.getComunicacionId(), e.getApoderadoId(), e.getCanal(), e.getEstado(),
                e.getDetalle());
    }
}
