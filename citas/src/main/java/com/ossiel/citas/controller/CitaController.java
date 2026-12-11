package com.ossiel.citas.controller;

import com.ossiel.citas.dto.CitaRequest;
import com.ossiel.citas.dto.CitaResponse;
import com.ossiel.citas.service.CitaService;
import com.ossiel.commons.controller.CrudController;
import com.ossiel.commons.docs.ProblemaDoc;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "API Cita", description = "Metodos para la gestion de citas")
public class CitaController extends CrudController<CitaRequest, CitaResponse, CitaService> {
    public CitaController(CitaService service){
        super(service);
    }

    @Operation(summary = "Actualizar estado de la cita",
            description = "Actualiza el estado de una cita utilizando el identificador de la cita y el identificador del nuevo estado")
    @ApiResponse(responseCode = "204", description = "Estado de la cita actualizado")
    @ApiResponse(responseCode = "409", description = "El estado de la cita no puede actualizarse por regla de negocio",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado){
        service.actualizarEstadoCita(idCita, idEstado);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Verificar si el paciente tiene citas en estado CONFIRMADA o EN_CURSO")
    @GetMapping("/paciente/{idPaciente}/citas-activas")
    public ResponseEntity<Boolean> pacienteTieneCitasActivas(
            @PathVariable @Positive(message = "El idPaciente debe ser positivo") Long idPaciente) {
        return ResponseEntity.ok(service.pacienteTieneCitasActivas(idPaciente));
    }

    @Operation(summary = "Verificar si el médico tiene citas en estado CONFIRMADA o EN_CURSO")
    @GetMapping("/medico/{idMedico}/citas-activas")
    public ResponseEntity<Boolean> medicoTieneCitasActivas(
            @PathVariable @Positive(message = "El idMedico debe ser positivo") Long idMedico) {
        return ResponseEntity.ok(service.medicoTieneCitasActivas(idMedico));
    }
}