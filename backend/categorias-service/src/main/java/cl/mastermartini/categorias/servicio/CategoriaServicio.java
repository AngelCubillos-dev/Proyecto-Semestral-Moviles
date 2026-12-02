package cl.mastermartini.categorias.servicio;

import cl.mastermartini.categorias.error.ConflictoException;
import cl.mastermartini.categorias.error.RecursoNoEncontradoException;
import cl.mastermartini.categorias.modelo.Categoria;
import cl.mastermartini.categorias.repositorio.CategoriaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaServicio {

    private final CategoriaRepositorio repositorio;

    public CategoriaServicio(CategoriaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listar(String tipo) {
        return (tipo == null || tipo.isBlank()) ? repositorio.findAll() : repositorio.findByTipoIgnoreCase(tipo.trim());
    }

    @Transactional(readOnly = true)
    public Categoria obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id + "."));
    }

    @Transactional
    public Categoria crear(Categoria categoria) {
        String nombre = categoria.getNombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndTipoIgnoreCase(nombre, categoria.getTipo())) {
            throw new ConflictoException("Ya existe la categoría \"" + nombre + "\" para el tipo " + categoria.getTipo() + ".");
        }
        categoria.setId(null); // el id lo asigna siempre el servidor
        categoria.setNombre(nombre);
        return repositorio.save(categoria);
    }

    @Transactional
    public Categoria actualizar(Long id, Categoria datos) {
        Categoria existente = obtener(id);
        String nombre = datos.getNombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndTipoIgnoreCaseAndIdNot(nombre, datos.getTipo(), id)) {
            throw new ConflictoException("Ya existe otra categoría \"" + nombre + "\" para el tipo " + datos.getTipo() + ".");
        }
        existente.setNombre(nombre);
        existente.setDescripcion(datos.getDescripcion());
        existente.setTipo(datos.getTipo());
        existente.setActiva(datos.isActiva());
        return repositorio.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
