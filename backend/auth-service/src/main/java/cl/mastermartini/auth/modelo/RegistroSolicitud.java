package cl.mastermartini.auth.modelo;

import jakarta.validation.constraints.*;

public record RegistroSolicitud(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(min = 3, max = 60, message = "El nombre debe tener entre 3 y 60 caracteres.")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ' ]*$", message = "El nombre solo puede contener letras.")
        String nombre,
        @NotBlank(message = "Ingresa tu correo.")
        @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                message = "Ingresa un correo válido, por ejemplo nombre@correo.cl.")
        String email,
        /** Opcional. Celular chileno: 9 dígitos que parten con 9 (admite +56). */
        @Pattern(regexp = "^$|^(\\+?56)?9\\d{8}$", message = "Ingresa un celular válido, ej: 912345678.")
        String telefono,
        @NotBlank(message = "Ingresa una contraseña.")
        @Size(max = 72, message = "La contraseña no puede superar los 72 caracteres.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$",
                message = "Debe tener al menos 8 caracteres, una letra y un número.")
        String password
) { }
