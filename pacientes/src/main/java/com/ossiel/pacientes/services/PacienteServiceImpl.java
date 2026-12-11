package com.ossiel.pacientes.services;

import com.ossiel.commons.clients.CitaClient;
import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.commons.dto.pacientes.PacienteResponse;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import com.ossiel.pacientes.entities.Paciente;
import com.ossiel.pacientes.mappers.PacienteMapper;
import com.ossiel.pacientes.repositories.PacienteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PacienteServiceImpl implements PacienteService {

    private final PacienteRepository pacienteRepository;
    private final PacienteMapper pacienteMapper;
    private final CitaClient citaClient;

    @Override
    @Transactional(readOnly = true)
    public List<PacienteResponse> listar() {
        log.info("Listando todos los pacientes activos");
        return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(pacienteMapper::entidadAResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPorId(Long id) {
        return pacienteMapper.entidadAResponse(obtenerPacienteActivoPorId(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PacienteResponse obtenerPacientePorIdSinEstado(Long id) {
        log.info("Buscando paciente sin validar estado con id: {}", id);
        return pacienteRepository.findById(id)
                .map(pacienteMapper::entidadAResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Paciente sin estado no encontrado con id: " + id));
    }

    @Override
    public PacienteResponse registrar(PacienteRequest request) {
        log.info("Registrando nuevo paciente: {}", request.nombre());
        validarDatosUnicos(request);
        Paciente paciente = pacienteMapper.requestAEntidad(request);
        pacienteRepository.saveAndFlush(paciente);
        log.info("Nuevo paciente registrado: {}", paciente.obtenerNombreCompleto());
        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public PacienteResponse actualizar(PacienteRequest request, Long id) {
        Paciente paciente = obtenerPacienteActivoPorId(id);
        validarSinCitasActivas(id, "actualizar");
        validarCambiosUnicos(request, id);

        log.info("Actualizando paciente activo con id: {}", id);
        paciente.actualizar(request);
        pacienteRepository.saveAndFlush(paciente);

        log.info("Paciente con id {} actualizado", id);
        return pacienteMapper.entidadAResponse(paciente);
    }

    @Override
    public void eliminar(Long id) {
        Paciente paciente = obtenerPacienteActivoPorId(id);
        validarSinCitasActivas(id, "eliminar");

        log.info("Eliminando lógicamente al paciente activo con id: {}", id);
        paciente.eliminar();
        pacienteRepository.saveAndFlush(paciente);

        log.info("Paciente activo con id {} marcado como eliminado", id);
    }

    private Paciente obtenerPacienteActivoPorId(Long id) {
        log.info("Buscando paciente activo con id: {}", id);
        return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Paciente activo no encontrado con id: " + id));
    }

    private void validarSinCitasActivas(Long idPaciente, String accion) {
        log.info("Validando si el paciente con id {} tiene citas activas antes de {}", idPaciente, accion);
        if (citaClient.pacienteTieneCitasActivas(idPaciente)) {
            throw new ConflictoException(
                    "No se puede " + accion + " al paciente porque tiene citas en estado CONFIRMADA o EN_CURSO");
        }
    }

    private void validarDatosUnicos(PacienteRequest request) {
        if (pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistro(
                request.email().trim(), EstadoRegistro.ACTIVO)) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el email: " + request.email());
        }

        if (pacienteRepository.existsByTelefonoAndEstadoRegistro(
                request.telefono().trim(), EstadoRegistro.ACTIVO)) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el teléfono: " + request.telefono());
        }
    }

    private void validarCambiosUnicos(PacienteRequest request, Long id) {
        if (pacienteRepository.existsByEmailIgnoreCaseAndEstadoRegistroAndIdNot(
                request.email().trim(), EstadoRegistro.ACTIVO, id)) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el email: " + request.email());
        }

        if (pacienteRepository.existsByTelefonoAndEstadoRegistroAndIdNot(
                request.telefono().trim(), EstadoRegistro.ACTIVO, id)) {
            throw new ConflictoException("Ya existe un paciente activo registrado con el teléfono: " + request.telefono());
        }
    }
}