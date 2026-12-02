package cl.mastermartini.categorias.repositorio;

import cl.mastermartini.categorias.modelo.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {
    boolean existsByNombreIgnoreCaseAndTipoIgnoreCase(String nombre, String tipo);
    boolean existsByNombreIgnoreCaseAndTipoIgnoreCaseAndIdNot(String nombre, String tipo, Long id);
    List<Categoria> findByTipoIgnoreCase(String tipo);
}
