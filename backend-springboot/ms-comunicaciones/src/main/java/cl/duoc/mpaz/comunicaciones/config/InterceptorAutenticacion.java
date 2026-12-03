package cl.duoc.mpaz.comunicaciones.config;

import cl.duoc.mpaz.comunicaciones.servicio.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Exige "Authorization: Bearer <token>" en todas las rutas salvo /health y /auth/login
 * (configurado en WebConfig). Deja el usuario autenticado en el request para los controladores.
 */
@Component
public class InterceptorAutenticacion implements HandlerInterceptor {

    public static final String ATRIBUTO_USUARIO = "usuarioActual";

    private final AuthService auth;

    public InterceptorAutenticacion(AuthService auth) {
        this.auth = auth;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String cabecera = request.getHeader("Authorization");
        String token = (cabecera != null && cabecera.startsWith("Bearer ")) ? cabecera.substring(7) : null;
        var usuario = auth.usuarioDelToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Tu sesión expiró. Ingresa nuevamente."));
        request.setAttribute(ATRIBUTO_USUARIO, usuario);
        return true;
    }
}
