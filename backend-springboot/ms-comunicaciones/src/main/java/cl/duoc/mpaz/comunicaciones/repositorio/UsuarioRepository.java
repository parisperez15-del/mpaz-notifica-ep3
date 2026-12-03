package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    Optional<Usuario> findByUsuarioIgnoreCase(String usuario);
}
