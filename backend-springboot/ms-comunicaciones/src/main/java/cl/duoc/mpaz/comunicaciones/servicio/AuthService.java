package cl.duoc.mpaz.comunicaciones.servicio;

import cl.duoc.mpaz.comunicaciones.config.ApiException;
import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import cl.duoc.mpaz.comunicaciones.repositorio.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RF-01: inicio y cierre de sesión. La clave se compara como SHA-256 de (sal + clave), igual que
 * Credenciales.kt de la app. Los tokens viven en memoria: al reiniciar el servicio hay que volver
 * a ingresar (la app muestra "Tu sesión expiró").
 */
@Service
public class AuthService {

    private static final String SAL_DEMO = "mpaz-demo-2026|";

    private final UsuarioRepository usuarios;
    private final Map<String, String> tokens = new ConcurrentHashMap<>(); // token -> id de usuario

    public AuthService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public static String hash(String clave) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest((SAL_DEMO + clave).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format("%02x", b & 0xFF));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Devuelve el token y el usuario, o 401 si las credenciales no coinciden. */
    public Map.Entry<String, Usuario> login(String correo, String clave) {
        if (correo == null || correo.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ingresa tu correo institucional", "usuario");
        }
        if (clave == null || clave.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ingresa tu clave", "clave");
        }
        Usuario usuario = usuarios.findByUsuarioIgnoreCase(correo.trim())
                .filter(u -> u.getClaveHash().equals(hash(clave)))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));
        String token = UUID.randomUUID().toString();
        tokens.put(token, usuario.getId());
        return Map.entry(token, usuario);
    }

    public void logout(String token) {
        if (token != null) tokens.remove(token);
    }

    public Optional<Usuario> usuarioDelToken(String token) {
        if (token == null) return Optional.empty();
        String id = tokens.get(token);
        return id == null ? Optional.empty() : usuarios.findById(id);
    }
}
