package cl.mastermartini.cursos.servicio;

import cl.mastermartini.cursos.error.ConflictoException;
import cl.mastermartini.cursos.error.RecursoNoEncontradoException;
import cl.mastermartini.cursos.modelo.*;
import cl.mastermartini.cursos.repositorio.CursoRepositorio;
import cl.mastermartini.cursos.repositorio.InscripcionRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CursoServicio {

    private final CursoRepositorio cursos;
    private final InscripcionRepositorio inscripciones;

    public CursoServicio(CursoRepositorio cursos, InscripcionRepositorio inscripciones) {
        this.cursos = cursos;
        this.inscripciones = inscripciones;
    }

    @Transactional(readOnly = true)
    public List<CursoRespuesta> listar() {
        return cursos.findAll().stream().map(this::aRespuesta).toList();
    }

    @Transactional(readOnly = true)
    public CursoRespuesta obtener(Long id) {
        return aRespuesta(buscar(id));
    }

    @Transactional
    public CursoRespuesta crear(CursoSolicitud s) {
        if (cursos.existsByTituloIgnoreCase(s.titulo().trim())) {
            throw new ConflictoException("Ya existe un curso con el título \"" + s.titulo().trim() + "\".");
        }
        return aRespuesta(cursos.save(copiar(new Curso(), s)));
    }

    @Transactional
    public CursoRespuesta actualizar(Long id, CursoSolicitud s) {
        Curso curso = buscar(id);
        if (cursos.existsByTituloIgnoreCaseAndIdNot(s.titulo().trim(), id)) {
            throw new ConflictoException("Ya existe otro curso con el título \"" + s.titulo().trim() + "\".");
        }
        long inscritos = inscripciones.countByCursoId(id);
        if (s.cupos() < inscritos) {
            throw new ConflictoException("No puedes dejar " + s.cupos() + " cupos: ya hay " + inscritos + " inscritos.");
        }
        return aRespuesta(cursos.save(copiar(curso, s)));
    }

    @Transactional
    public void eliminar(Long id) {
        Curso curso = buscar(id);
        inscripciones.deleteByCursoId(id);
        cursos.delete(curso);
    }

    @Transactional
    public Inscripcion inscribir(Long cursoId, InscripcionSolicitud s) {
        Curso curso = buscar(cursoId);
        String email = s.email().trim().toLowerCase();
        if (inscripciones.existsByCursoIdAndEmailIgnoreCase(cursoId, email)) {
            throw new ConflictoException("Ese correo ya está inscrito en el curso.");
        }
        if (inscripciones.countByCursoId(cursoId) >= curso.getCupos()) {
            throw new ConflictoException("El curso no tiene cupos disponibles.");
        }
        return inscripciones.save(new Inscripcion(cursoId, s.nombre().trim(), email));
    }

    private Curso buscar(Long id) {
        return cursos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el curso con id " + id + "."));
    }

    private CursoRespuesta aRespuesta(Curso c) {
        return CursoRespuesta.de(c, inscripciones.countByCursoId(c.getId()));
    }

    private Curso copiar(Curso c, CursoSolicitud s) {
        c.setTitulo(s.titulo().trim());
        c.setCategoria(s.categoria());
        c.setDescripcion(s.descripcion());
        c.setImagen(s.imagen());
        c.setNivel(s.nivel());
        c.setMinutos(s.minutos());
        c.setCupos(s.cupos());
        c.setModalidades(s.modalidades());
        c.setLeccionIds(s.leccionIds() == null ? "" : s.leccionIds());
        return c;
    }
}
