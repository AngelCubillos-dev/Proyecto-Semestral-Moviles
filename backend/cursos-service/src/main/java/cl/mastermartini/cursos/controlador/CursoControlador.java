package cl.mastermartini.cursos.controlador;

import cl.mastermartini.cursos.modelo.*;
import cl.mastermartini.cursos.servicio.CursoServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Endpoints que consume CursosServiceApi (Retrofit) en la app. */
@RestController
@RequestMapping("/api/cursos")
public class CursoControlador {

    private final CursoServicio servicio;

    public CursoControlador(CursoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<CursoRespuesta> listar() { return servicio.listar(); }

    @GetMapping("/{id}")
    public CursoRespuesta obtener(@PathVariable Long id) { return servicio.obtener(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CursoRespuesta crear(@Valid @RequestBody CursoSolicitud solicitud) { return servicio.crear(solicitud); }

    @PutMapping("/{id}")
    public CursoRespuesta actualizar(@PathVariable Long id, @Valid @RequestBody CursoSolicitud solicitud) {
        return servicio.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { servicio.eliminar(id); }

    @PostMapping("/{id}/inscripciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Inscripcion inscribir(@PathVariable Long id, @Valid @RequestBody InscripcionSolicitud solicitud) {
        return servicio.inscribir(id, solicitud);
    }
}
