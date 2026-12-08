package com.ossiel.commons.dto.pacientes;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un paciente")
public record PacienteResponse(
        @Schema(description = "Id del paciente")
        Long id,

        @Schema(description = "Nombre del paciente")
        String nombre,

        @Schema(description = "Edad del paciente")
        Short edad,

        @Schema(description = "Peso del paciente")
        Double peso,

        @Schema(description = "Estatura del paciente")
        Double estatura,

        @Schema(description = "IMC del paciente")
        Double imc,

        @Schema(description = "Email del paciente")
        String email,

        @Schema(description = "El telefono del paciente")
        String telefono,

        @Schema(description = "Direccion del paciente")
        String direccion,

        @Schema(description = "Número de expediente del paciente")
        String numExpediente
) {
}
