package com.ossiel.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para crear o actualizar un paciente")
public record PacienteRequest(
        @Schema(description = "Nombre del paciente")
        @NotBlank(message = "El nombre es requerido")
        @Size(min = 1, max = 50, message = "El nombre debe tener entre 1 y 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del paciente")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(min = 1, max = 50, message = "El apellido paterno debe tener entre 1 y 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del paciente")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(min = 1, max = 50, message = "El apellido materno debe tener entre 1 y 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Edad del paciente")
        @NotNull(message = "La edad es requerida")
        @Min(value = 1, message = "La edad del paciente debe ser mayor o igual a 1")
        @Max(value = 100, message = "La edad del paciente debe ser menor o igual a 100")
        Short edad,

        @Schema(description = "Peso del paciente")
        @NotNull(message = "El peso del paciente es requerido")
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor o igual a 0.1")
        @DecimalMax(value = "200.0", message = "El peso debe ser menor o igual a 200")
        Double peso,

        @Schema(description = "Estatura del paciente")
        @NotNull(message = "La estatura del paciente es requerida")
        @DecimalMin(value = "1.0", message = "La estatura del paciente debe ser mayor o igual a 1.0")
        @DecimalMax(value = "2.0", message = "La estatura del paciente debe ser menor o igual a 2.0")
        Double estatura,

        @Schema(description = "Email del paciente")
        @NotBlank(message = "El email del paciente es requerido")
        @Size(min = 1, max = 100, message = "El email debe tener entre 1 y 100 caracteres")
        @Email(message = "El email debe tener un formato válido")
        String email,

        @Schema(description = "El telefono del paciente")
        @NotBlank(message = "El telefono del paciente es requerido")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono debe de tener exactamente 10 dígitos numéricos")
        String telefono,

        @Schema(description = "Direccion del paciente")
        @NotBlank(message = "La direccion del paciente es requerida")
        @Size(min = 1, max = 150, message = "La direccion debe tener entre 1 y 150 caracteres")
        String direccion
) {
}