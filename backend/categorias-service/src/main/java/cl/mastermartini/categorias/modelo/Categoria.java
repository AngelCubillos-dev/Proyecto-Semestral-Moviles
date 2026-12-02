package cl.mastermartini.categorias.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres.")
    private String nombre;

    @Size(max = 300, message = "La descripción no puede superar los 300 caracteres.")
    @Column(length = 300)
    private String descripcion;

    /** A qué contenido de la app se aplica la categoría. */
    @NotBlank(message = "El tipo es obligatorio.")
    @Pattern(regexp = "Receta|Video|Curso|Producto", message = "El tipo debe ser Receta, Video, Curso o Producto.")
    private String tipo;

    /** Una categoría inactiva no se puede asignar a productos nuevos. */
    private boolean activa = true;

    public Categoria() { }

    public Categoria(String nombre, String descripcion, String tipo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
