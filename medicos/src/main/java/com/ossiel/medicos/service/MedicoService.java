package com.ossiel.medicos.service;

import com.ossiel.commons.dto.medicos.MedicoRequest;
import com.ossiel.commons.dto.medicos.MedicoResponse;
import com.ossiel.commons.service.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse> {

    MedicoResponse obtenerMedicoPorIdSinEstado(Long id);

    void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad);
}