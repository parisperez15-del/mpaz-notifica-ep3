package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Comunicacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ComunicacionRepository extends JpaRepository<Comunicacion, String> {
    List<Comunicacion> findAllByOrderByFechaHoraDesc();
}
