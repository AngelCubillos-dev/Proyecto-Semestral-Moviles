package cl.mastermartini.recetas.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "recetas")
public class Receta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio.")
    @Size(min = 3, max = 80, message = "El título debe tener entre 3 y 80 caracteres.")
    private String titulo;

    @NotBlank(message = "La categoría es obligatoria.")
    @Size(max = 50, message = "La categoría no puede superar los 50 caracteres.")
    private String categoria;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
    @Column(length = 500)
    private String descripcion;

    @Size(max = 200, message = "La imagen no puede superar los 200 caracteres.")
    private String imagen;

    @NotBlank(message = "La dificultad es obligatoria.")
    @Pattern(regexp = "Fácil|Media|Difícil", message = "La dificultad debe ser Fácil, Media o Difícil.")
    private String dificultad;

    @Min(value = 1, message = "Los minutos deben ser al menos 1.")
    @Max(value = 1440, message = "Los minutos no pueden superar 1440.")
    private int minutos;

    @Min(value = 1, message = "Las porciones deben ser al menos 1.")
    @Max(value = 500, message = "Las porciones no pueden superar 500.")
    private int porciones;

    @NotBlank(message = "Los ingredientes son obligatorios.")
    @Size(max = 4000, message = "Los ingredientes son demasiado largos.")
    @Column(length = 4000)
    private String ingredientes;

    @NotBlank(message = "Los pasos son obligatorios.")
    @Size(max = 4000, message = "Los pasos son demasiado largos.")
    @Column(length = 4000)
    private String pasos;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
    public int getPorciones() { return porciones; }
    public void setPorciones(int porciones) { this.porciones = porciones; }
    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public String getPasos() { return pasos; }
    public void setPasos(String pasos) { this.pasos = pasos; }
}
