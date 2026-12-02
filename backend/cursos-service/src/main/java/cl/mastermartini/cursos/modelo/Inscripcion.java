package cl.mastermartini.cursos.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inscripciones", uniqueConstraints = @UniqueConstraint(columnNames = {"cursoId", "email"}))
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long cursoId;
    private String nombre;
    private String email;
    private LocalDateTime fecha;

    public Inscripcion() { }

    public Inscripcion(Long cursoId, String nombre, String email) {
        this.cursoId = cursoId;
        this.nombre = nombre;
        this.email = email;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getCursoId() { return cursoId; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    /** Texto ISO-8601 (la app lo recibe como String). */
    public String getFecha() { return fecha.toString(); }
}
