package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Envio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnvioRepository extends JpaRepository<Envio, String> {
    List<Envio> findByComunicacionId(String comunicacionId);
}
