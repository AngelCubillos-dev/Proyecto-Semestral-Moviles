package cl.mastermartini.auth.modelo;

import jakarta.validation.constraints.NotBlank;

public record LoginSolicitud(
        @NotBlank(message = "Ingresa tu correo.") String email,
        @NotBlank(message = "Ingresa tu contraseña.") String password
) { }
