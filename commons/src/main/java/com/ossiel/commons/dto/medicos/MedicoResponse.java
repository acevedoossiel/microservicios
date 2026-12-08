package com.ossiel.commons.dto.medicos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de un médico")
public record MedicoResponse(
        @Schema(description = "Identificador único del médico", example = "1")
        Long id,

        @Schema(description = "Nombre del médico", example = "Christian")
        String nombre,

        @Schema(description = "Edad del médico. Debe estar entre 18 y 100 años.", example = "35")
        Short edad,

        @Schema(description = "Correo electrónico del médico", example = "christian.garcia@example.com")
        String email,

        @Schema(description = "Número telefónico de contacto. Debe contener exactamente 10 dígitos")
        String telefono,

        @Schema(description = "Cédula profesional del médico. Debe contener exactamente 12 caracteres")
        String cedulaProfesional,

        @Schema(description = "Nombre de la especialidad médica del médico", example = "Cardiología")
        String especialidad,

        @Schema(description = "Descripcion de a disponibilidad del médico", example = "Disponibilidad para atender pacientes")
        String disponibilidad,

        @Schema(description = "Identificador de la disponibilidad asociada al médico", example = "1")
        Long idDisponibilidad

) {
}
