package cl.mastermartini.productos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres.")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria.")
    @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
    @Column(length = 500)
    private String descripcion;

    @Size(max = 200, message = "La imagen no puede superar los 200 caracteres.")
    private String imagen;

    /** Precio en pesos chilenos (sin decimales). */
    @Min(value = 1, message = "El precio debe ser al menos $1.")
    @Max(value = 100000000, message = "El precio es demasiado alto.")
    private int precio;

    @Min(value = 0, message = "El stock no puede ser negativo.")
    @Max(value = 100000, message = "El stock no puede superar 100000.")
    private int stock;

    /** Id de la categoría en categorias-service (se comprueba que exista al guardar). */
    @NotNull(message = "Selecciona una categoría.")
    private Long categoriaId;

    /** Nombre de la categoría. Lo completa el servidor a partir de categoriaId (se ignora lo que envíe el cliente). */
    private String categoria;

    private boolean activo = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getPrecio() { return precio; }
    public void setPrecio(int precio) { this.precio = precio; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
