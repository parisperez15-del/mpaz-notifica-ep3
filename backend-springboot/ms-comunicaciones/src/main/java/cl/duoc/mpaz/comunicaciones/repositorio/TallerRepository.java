package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Taller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TallerRepository extends JpaRepository<Taller, String> {
    Optional<Taller> findByNombre(String nombre);
}
