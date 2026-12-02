package cl.mastermartini.cursos.repositorio;

import cl.mastermartini.cursos.modelo.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscripcionRepositorio extends JpaRepository<Inscripcion, Long> {
    long countByCursoId(Long cursoId);
    boolean existsByCursoIdAndEmailIgnoreCase(Long cursoId, String email);
    void deleteByCursoId(Long cursoId);
}
