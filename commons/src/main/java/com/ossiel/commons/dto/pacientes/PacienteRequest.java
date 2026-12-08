package com.ossiel.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos necesarios para crear o actualizar un paciente")
public record PacienteRequest(
        @Schema(description = "Nombre del paciente")
        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre debe tener máximo 50 caracteres")
        String nombre,

        @Schema(description = "Apellido paterno del paciente")
        @NotBlank(message = "El apellido paterno es requerido")
        @Size(max = 50, message = "El apellido paterno debe tener maximo 50 caracteres")
        String apellidoPaterno,

        @Schema(description = "Apellido materno del paciente")
        @NotBlank(message = "El apellido materno es requerido")
        @Size(max = 50, message = "El apellido materno debe tener maximo 50 caracteres")
        String apellidoMaterno,

        @Schema(description = "Edad del paciente")
        @Min(value = 1, message = "La edad del paciente debe ser mayor que 1")
        @Max(value = 100, message = "La edad del paciente debe ser menor que 100")
        @NotBlank(message = "La edad es requerida")
        @Positive(message = "La edad debe de ser positiva")
        Short edad,

        @Schema(description = "Peso del paciente")
        @NotBlank(message = "El peso del paciente es requerido")
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor o igual a 0.1")
        @DecimalMax(value = "200", message = "El peso debe ser menor o igual a 200")
        @Positive(message = "El peso debe de ser positivo")
        Double peso,

        @Schema(description = "Estatura del paciente")
        @NotBlank(message = "La estatura del paciente es requerida")
        @DecimalMin(value = "1.0", message = "La estatura del paciente debe de ser mayor o igual a 1.0")
        @DecimalMax(value = "2.0", message = "La estatura del paciente debe de ser menor o igual a 2.0")
        Double estatura,

        @Schema(description = "Email del paciente")
        @NotBlank(message = "El email del paciente es requerido")
        @Size(max = 100, message = "El email debe de tener máximo 100 caracteres")
        @Email(message = "El email debe de tener un formato válido")
        String email,

        @Schema(description = "El telefono del paciente")
        @NotBlank(message = "El telefono del paciente es requerida")
        @Pattern(regexp = "^[0-9]{10}", message = "El telefono debe de tener 10 dígitos")
        String telefono,

        @Schema(description = "Direccion del paciente")
        @NotBlank(message = "La direccion del paciente es requerida")
        @Size(max = 150, message = "La direccion del paciente es requerida")
        String direccion

) {
}
