package com.ossiel.pacientes.services;

import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.commons.dto.pacientes.PacienteResponse;
import com.ossiel.pacientes.entities.Paciente;
import com.ossiel.pacientes.exceptions.RecursoNoEncontradoException;
import com.ossiel.pacientes.mappers.PacienteMapper;
import com.ossiel.pacientes.repositories.PacienteRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService{

    private final PacienteRepository pacienteRepository;
    private final PacienteMapper pacienteMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
        return pacienteRepository.findAll().stream()
                .map(pacienteMapper::entidadAResponse)
                .toList();
    }

    @Override
    public PacienteResponse obtenerPorId(Long id) {
        return pacienteRepository.findById(id)
                .map(pacienteMapper::entidadAResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado con ID: " + id));
    }

    @Override
    public PacienteResponse registrar(PacienteRequest request) {
        Paciente paciente= pacienteMapper.requestAEntidad(request);
        pacienteRepository.saveAndFlush(paciente);
        return pacienteMapper.entidadAResponse(paciente);
    }


    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {
        Paciente pacienteExistente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado con ID: " + id));

        pacienteExistente.actualizar(request);

        Paciente pacienteActualizado = pacienteRepository.save(pacienteExistente);
        return pacienteMapper.entidadAResponse(pacienteActualizado);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado con ID: " + id));

        pacienteRepository.delete(paciente);
    }
}
