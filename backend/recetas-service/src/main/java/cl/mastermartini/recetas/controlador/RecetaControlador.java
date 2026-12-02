package cl.mastermartini.recetas.controlador;

import cl.mastermartini.recetas.modelo.Receta;
import cl.mastermartini.recetas.servicio.RecetaServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recetas")
public class RecetaControlador {

    private final RecetaServicio servicio;

    public RecetaControlador(RecetaServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Receta> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    public Receta obtener(@PathVariable Long id) { return servicio.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Receta crear(@Valid @RequestBody Receta receta) { return servicio.crear(receta); }

    @PutMapping("/{id}")
    public Receta actualizar(@PathVariable Long id, @Valid @RequestBody Receta receta) {
        return servicio.actualizar(id, receta);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }
}
