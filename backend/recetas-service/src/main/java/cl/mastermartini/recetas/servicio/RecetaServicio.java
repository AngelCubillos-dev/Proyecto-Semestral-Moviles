package cl.mastermartini.recetas.servicio;

import cl.mastermartini.recetas.error.ConflictoException;
import cl.mastermartini.recetas.error.RecursoNoEncontradoException;
import cl.mastermartini.recetas.modelo.Receta;
import cl.mastermartini.recetas.repositorio.RecetaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** título no se puede repetir (409) y los ids deben existir (404). */
@Service
public class RecetaServicio {

    private final RecetaRepositorio repositorio;

    public RecetaServicio(RecetaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<Receta> listar() {
        return repositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Receta obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la receta con id " + id + "."));
    }

    @Transactional
    public Receta crear(Receta receta) {
        if (repositorio.existsByTituloIgnoreCase(receta.getTitulo().trim())) {
            throw new ConflictoException("Ya existe una receta con el título \"" + receta.getTitulo().trim() + "\".");
        }
        receta.setId(null); // el id lo asigna siempre el servidor
        receta.setTitulo(receta.getTitulo().trim());
        return repositorio.save(receta);
    }

    @Transactional
    public Receta actualizar(Long id, Receta datos) {
        Receta existente = obtener(id);
        if (repositorio.existsByTituloIgnoreCaseAndIdNot(datos.getTitulo().trim(), id)) {
            throw new ConflictoException("Ya existe otra receta con el título \"" + datos.getTitulo().trim() + "\".");
        }
        existente.setTitulo(datos.getTitulo().trim());
        existente.setCategoria(datos.getCategoria());
        existente.setDescripcion(datos.getDescripcion());
        existente.setImagen(datos.getImagen());
        existente.setDificultad(datos.getDificultad());
        existente.setMinutos(datos.getMinutos());
        existente.setPorciones(datos.getPorciones());
        existente.setIngredientes(datos.getIngredientes());
        existente.setPasos(datos.getPasos());
        return repositorio.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }
}
