package cl.mastermartini.cursos.modelo;

import jakarta.validation.constraints.*;

public record CursoSolicitud(
        @NotBlank(message = "El título es obligatorio.")
        @Size(min = 3, max = 80, message = "El título debe tener entre 3 y 80 caracteres.")
        String titulo,
        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 50, message = "La categoría no puede superar los 50 caracteres.")
        String categoria,
        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 500, message = "La descripción no puede superar los 500 caracteres.")
        String descripcion,
        @Size(max = 200, message = "La imagen no puede superar los 200 caracteres.")
        String imagen,
        @NotBlank(message = "El nivel es obligatorio.")
        @Pattern(regexp = "Básico|Intermedio|Avanzado", message = "El nivel debe ser Básico, Intermedio o Avanzado.")
        String nivel,
        @Min(value = 1, message = "La duración debe ser al menos 1 minuto.")
        @Max(value = 100000, message = "La duración es demasiado larga.")
        int minutos,
        @Min(value = 1, message = "Los cupos deben ser al menos 1.")
        @Max(value = 1000, message = "Los cupos no pueden superar 1000.")
        int cupos,
        @NotBlank(message = "Indica al menos una modalidad.")
        String modalidades,
        String leccionIds
) { }
