package com.ossiel.citas.controller;

import com.ossiel.citas.dto.CitaRequest;
import com.ossiel.citas.dto.CitaResponse;
import com.ossiel.citas.repository.CitaRepository;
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
    description = "Actualiza el estado de una cita utilizando el identificador de la cita y el indentificador del nuevo estado")
    @ApiResponse(responseCode = "204", description = "Estado de la cita ctualizado")
    @ApiResponse(responseCode = "409", description = "El estado de la cita no puede actualizarse por regla de negocio",
    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemaDoc.class)))
    @PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<Void> actualizarEstadoCita(
            @PathVariable @Positive(message = "El idCita debe ser positivo") Long idCita,
            @PathVariable @Positive(message = "El idEstado debe ser positivo") Long idEstado){
                service.actualizarEstadoCita(idCita, idEstado);
                return ResponseEntity.noContent().build();
    }
}
