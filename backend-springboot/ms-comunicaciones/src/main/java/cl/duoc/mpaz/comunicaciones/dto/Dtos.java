package cl.duoc.mpaz.comunicaciones.dto;

import java.util.List;

/**
 * Objetos JSON del API. Los nombres de campo coinciden letra por letra con Dtos.kt de la app
 * Android: si se cambia uno aquí, hay que cambiarlo también allá.
 */
public final class Dtos {

    private Dtos() {
    }

    public record SaludDto(String estado, String version, String hora) {}

    public record LoginRequestDto(String usuario, String clave) {}

    /** Sin clave ni hash: el servidor nunca los entrega. */
    public record UsuarioDto(String id, String nombre, String usuario, String perfil, String cursoAsignado) {}

    public record LoginResponseDto(String token, UsuarioDto usuario) {}

    public record TallerDto(String id, String nombre) {}

    public record EstudianteDto(String id, String nombreReferencial, String curso, String apoderadoId,
                                List<String> talleresIds) {}

    public record ApoderadoDto(String id, String nombreCompleto, String correo, String telefono,
                               String canalPreferente, List<String> pupilosIds) {}

    public record CanalRequestDto(String canal) {}

    public record ComunicacionDto(String id, String asunto, String cuerpo, String tipo, String alcance,
                                  String destinoReferencia, String adjuntoPdfNombre, boolean requiereFirmaFisica,
                                  String autorId, String autorNombre, String fechaHora) {}

    public record EnvioDto(String id, String comunicacionId, String apoderadoId, String canal, String estado,
                           String detalle) {}

    public record NuevoEnvioDto(String apoderadoId, String canal, String estado, String detalle) {}

    public record NuevaComunicacionDto(String id, String asunto, String cuerpo, String tipo, String alcance,
                                       String destino, String adjuntoPdfNombre, boolean requiereFirmaFisica,
                                       List<NuevoEnvioDto> envios) {}

    public record ResumenDto(int despachados, int fallidos, boolean requiereFirmaFisica) {}

    public record ComunicacionRegistradaDto(ComunicacionDto comunicacion, List<EnvioDto> envios, ResumenDto resumen) {}

    /** Cuerpo de todos los errores: { "error": "...", "campo": "..." }. */
    public record ErrorDto(String error, String campo) {}
}
