package cl.mastermartini.productos.servicio;

import cl.mastermartini.productos.cliente.CategoriaCliente;
import cl.mastermartini.productos.cliente.CategoriaCliente.CategoriaInfo;
import cl.mastermartini.productos.error.ConflictoException;
import cl.mastermartini.productos.error.RecursoNoEncontradoException;
import cl.mastermartini.productos.error.ValidacionNegocioException;
import cl.mastermartini.productos.modelo.Producto;
import cl.mastermartini.productos.repositorio.ProductoRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Reglas: el nombre no se repite (409), el id debe existir (404) y la categoría debe existir y estar
 * activa en categorias-service (400). Si ese servicio no responde, se devuelve 503.
 */
@Service
public class ProductoServicio {

    private final ProductoRepositorio repositorio;
    private final CategoriaCliente categorias;

    public ProductoServicio(ProductoRepositorio repositorio, CategoriaCliente categorias) {
        this.repositorio = repositorio;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar(Long categoriaId, String busqueda) {
        List<Producto> base = categoriaId == null ? repositorio.findAll() : repositorio.findByCategoriaId(categoriaId);
        if (busqueda == null || busqueda.isBlank()) return base;
        String texto = busqueda.trim().toLowerCase();
        return base.stream().filter(p -> p.getNombre().toLowerCase().contains(texto)).toList();
    }

    @Transactional(readOnly = true)
    public Producto obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id + "."));
    }

    @Transactional
    public Producto crear(Producto producto) {
        String nombre = producto.getNombre().trim();
        if (repositorio.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe un producto con el nombre \"" + nombre + "\".");
        }
        CategoriaInfo categoria = categoriaValida(producto.getCategoriaId());
        producto.setId(null); // el id lo asigna siempre el servidor
        producto.setNombre(nombre);
        producto.setCategoria(categoria.nombre());
        return repositorio.save(producto);
    }

    @Transactional
    public Producto actualizar(Long id, Producto datos) {
        Producto existente = obtener(id);
        String nombre = datos.getNombre().trim();
        if (repositorio.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ConflictoException("Ya existe otro producto con el nombre \"" + nombre + "\".");
        }
        CategoriaInfo categoria = categoriaValida(datos.getCategoriaId());
        existente.setNombre(nombre);
        existente.setDescripcion(datos.getDescripcion());
        existente.setImagen(datos.getImagen());
        existente.setPrecio(datos.getPrecio());
        existente.setStock(datos.getStock());
        existente.setCategoriaId(categoria.id());
        existente.setCategoria(categoria.nombre());
        existente.setActivo(datos.isActivo());
        return repositorio.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }

    private CategoriaInfo categoriaValida(Long categoriaId) {
        CategoriaInfo info = categorias.buscar(categoriaId)
                .orElseThrow(() -> new ValidacionNegocioException("categoriaId", "La categoría indicada no existe."));
        if (!info.activa()) {
            throw new ValidacionNegocioException("categoriaId", "La categoría indicada está inactiva.");
        }
        return info;
    }
}
