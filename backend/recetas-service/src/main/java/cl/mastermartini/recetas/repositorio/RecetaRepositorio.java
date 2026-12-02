package cl.mastermartini.recetas.repositorio;

import cl.mastermartini.recetas.modelo.Receta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepositorio extends JpaRepository<Receta, Long> {
    boolean existsByTituloIgnoreCase(String titulo);
    boolean existsByTituloIgnoreCaseAndIdNot(String titulo, Long id);
}
