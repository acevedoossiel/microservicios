package com.ossiel.citas.service;

import com.ossiel.citas.dto.CitaRequest;
import com.ossiel.citas.dto.CitaResponse;
import com.ossiel.commons.service.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse> {
    void actualizarEstadoCita(Long idCita, Long idEstadoCita);
    boolean pacienteTieneCitasActivas(Long idPaciente);
    boolean medicoTieneCitasActivas(Long idMedico);
}