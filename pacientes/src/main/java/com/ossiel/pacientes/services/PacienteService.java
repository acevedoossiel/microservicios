package com.ossiel.pacientes.services;

import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.commons.dto.pacientes.PacienteResponse;

import java.util.List;

public interface PacienteService {
    List<PacienteResponse> listar();

    PacienteResponse obtenerPorId(Long id);

    PacienteResponse registrar(PacienteRequest request);

    PacienteResponse actualizar(PacienteRequest request, Long id);

    void eliminar(Long id);




}
