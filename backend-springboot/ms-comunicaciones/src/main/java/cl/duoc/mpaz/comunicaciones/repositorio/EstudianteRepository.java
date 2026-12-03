package cl.duoc.mpaz.comunicaciones.repositorio;

import cl.duoc.mpaz.comunicaciones.modelo.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, String> {
    List<Estudiante> findByCurso(String curso);

    List<Estudiante> findByApoderadoId(String apoderadoId);
}
