package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Apoderado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApoderadoRepository extends JpaRepository<Apoderado, String> {
    Optional<Apoderado> findByNombreCompleto(String nombreCompleto);
}
