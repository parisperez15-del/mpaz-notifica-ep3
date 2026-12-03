package cl.duoc.mpaz.comunicaciones.controlador;

import cl.duoc.mpaz.comunicaciones.dto.Dtos.LoginRequestDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.LoginResponseDto;
import cl.duoc.mpaz.comunicaciones.dto.Dtos.SaludDto;
import cl.duoc.mpaz.comunicaciones.servicio.AuthService;
import cl.duoc.mpaz.comunicaciones.servicio.Mapeo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/** GET /health, POST /auth/login y POST /auth/logout. */
@RestController
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    /** "Probar conexión" de la app: debe responder estado = "ok". */
    @GetMapping("/health")
    public SaludDto salud() {
        return new SaludDto("ok", "1.0.0", LocalDateTime.now().withNano(0).toString());
    }

    @PostMapping("/auth/login")
    public LoginResponseDto login(@RequestBody LoginRequestDto datos) {
        var sesion = auth.login(datos.usuario(), datos.clave());
        return new LoginResponseDto(sesion.getKey(), Mapeo.dto(sesion.getValue()));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String cabecera) {
        if (cabecera != null && cabecera.startsWith("Bearer ")) auth.logout(cabecera.substring(7));
        return ResponseEntity.noContent().build();
    }
}
