package cl.mastermartini.auth.modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String email;
    private String telefono;
    private String passwordHash;
    /** USER o ADMIN. */
    private String rol;
    private LocalDateTime creadoEn;

    public Usuario() { }

    public Usuario(String nombre, String email, String telefono, String passwordHash, String rol) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.creadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getTelefono() { return telefono; }
    public String getPasswordHash() { return passwordHash; }
    public String getRol() { return rol; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}
