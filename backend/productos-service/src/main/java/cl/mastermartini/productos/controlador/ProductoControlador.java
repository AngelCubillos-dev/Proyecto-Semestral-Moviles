package cl.mastermartini.productos.controlador;

import cl.mastermartini.productos.modelo.Producto;
import cl.mastermartini.productos.servicio.ProductoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoControlador {

    private final ProductoServicio servicio;

    public ProductoControlador(ProductoServicio servicio) {
        this.servicio = servicio;
    }

    /** GET /api/productos, con filtros opcionales: ?categoriaId=3 y ?q=chocolate */
    @GetMapping
    public List<Producto> listar(@RequestParam(required = false) Long categoriaId,
                                 @RequestParam(name = "q", required = false) String busqueda) {
        return servicio.listar(categoriaId, busqueda);
    }

    @GetMapping("/{id}")
    public Producto obtener(@PathVariable Long id) { return servicio.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Producto crear(@Valid @RequestBody Producto producto) { return servicio.crear(producto); }

    @PutMapping("/{id}")
    public Producto actualizar(@PathVariable Long id, @Valid @RequestBody Producto producto) {
        return servicio.actualizar(id, producto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
}
