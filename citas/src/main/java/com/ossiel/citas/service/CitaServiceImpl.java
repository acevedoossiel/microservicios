package com.ossiel.citas.service;

import com.ossiel.citas.dto.CitaRequest;
import com.ossiel.citas.dto.CitaResponse;
import com.ossiel.citas.entity.Cita;
import com.ossiel.citas.enums.EstadoCita;
import com.ossiel.citas.mapper.CitaMapper;
import com.ossiel.citas.repository.CitaRepository;
import com.ossiel.commons.clients.MedicoClient;
import com.ossiel.commons.clients.PacienteClient;
import com.ossiel.commons.dto.medicos.MedicoResponse;
import com.ossiel.commons.dto.pacientes.PacienteResponse;
import com.ossiel.commons.enums.DisponibilidadMedico;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.exceptions.ConflictoException;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService {

    private static final Set<EstadoCita> ESTADOS_CITA_SIMULTANEA =
            EnumSet.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private static final Set<EstadoCita> ESTADOS_BLOQUEANTES_ENTIDAD =
            EnumSet.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO);

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;
    private final MedicoClient medicoClient;
    private final PacienteClient pacienteClient;

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");
        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        obtenerPacienteSinEstado(cita.getIdPaciente()),
                        obtenerMedicoSinEstado(cita.getIdMedico())
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {
        Cita cita = obtenerCitaOException(id);
        return citaMapper.entidadAResponse(
                cita,
                obtenerPacienteSinEstado(cita.getIdPaciente()),
                obtenerMedicoSinEstado(cita.getIdMedico())
        );
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {
        log.info("Registrando nueva cita...");

        PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
        validarPacienteSinCitaSimultanea(request.idPaciente(), null);

        MedicoResponse medico = obtenerMedicoActivo(request.idMedico());
        validarMedicoActivoDisponible(medico);

        Cita cita = citaMapper.requestAEntidad(request);
        citaRepository.saveAndFlush(cita);
        log.info("Cita registrada con id: {}", cita.getId());

        cambiarDisponibilidadMedicoSegunEstadoCita(medico.id(), cita.getEstadoCita());
        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);

        if (cita.getEstadoCita() != EstadoCita.PENDIENTE && cita.getEstadoCita() != EstadoCita.CONFIRMADA) {
            throw new ConflictoException(
                    "La cita en estado " + cita.getEstadoCita() + " no puede actualizarse");
        }

        PacienteResponse paciente = obtenerPacienteActivo(request.idPaciente());
        validarPacienteSinCitaSimultanea(request.idPaciente(), id);

        Long idMedicoAnterior = cita.getIdMedico();
        boolean cambioMedico = !idMedicoAnterior.equals(request.idMedico());

        MedicoResponse medico;
        if (cambioMedico) {
            medico = obtenerMedicoActivo(request.idMedico());
            validarMedicoActivoDisponible(medico);
        } else {
            medico = obtenerMedicoActivo(idMedicoAnterior);
        }

        log.info("Actualizando cita con id: {}", id);
        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas()
        );
        citaRepository.saveAndFlush(cita);

        if (cambioMedico) {
            actualizarDisponibilidadMedico(idMedicoAnterior, DisponibilidadMedico.DISPONIBLE.getCodigo());
            cambiarDisponibilidadMedicoSegunEstadoCita(request.idMedico(), cita.getEstadoCita());
        }

        log.info("Cita con id {} actualizada", id);
        return citaMapper.entidadAResponse(cita, paciente, medico);
    }

    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {
        Cita cita = obtenerCitaOException(idCita);
        log.info("Actualizando estado de la cita con id: {}", idCita);

        cita.actualizarEstadoCita(EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita));
        citaRepository.saveAndFlush(cita);

        log.info("Estado de la cita con id {} actualizado a {}", idCita, cita.getEstadoCita());
        cambiarDisponibilidadMedicoSegunEstadoCita(cita.getIdMedico(), cita.getEstadoCita());
    }

    @Override
    public void eliminar(Long id) {
        Cita cita = obtenerCitaOException(id);
        log.info("Eliminando cita con id: {}", id);

        EstadoCita estadoPrevio = cita.getEstadoCita();
        cita.eliminar();
        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} ha sido marcada como eliminada", id);

        if (estadoPrevio == EstadoCita.PENDIENTE) {
            actualizarDisponibilidadMedico(
                    cita.getIdMedico(),
                    DisponibilidadMedico.DISPONIBLE.getCodigo()
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean pacienteTieneCitasActivas(Long idPaciente) {
        return citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                idPaciente, EstadoRegistro.ACTIVO, ESTADOS_BLOQUEANTES_ENTIDAD);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean medicoTieneCitasActivas(Long idMedico) {
        return citaRepository.existsByIdMedicoAndEstadoRegistroAndEstadoCitaIn(
                idMedico, EstadoRegistro.ACTIVO, ESTADOS_BLOQUEANTES_ENTIDAD);
    }

    private Cita obtenerCitaOException(Long id) {
        log.info("Buscando cita activa con id: {}", id);
        return citaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cita no encontrada con id: " + id));
    }

    private void validarPacienteSinCitaSimultanea(Long idPaciente, Long idCitaExcluir) {
        boolean tieneCita = (idCitaExcluir == null)
                ? citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaIn(
                idPaciente, EstadoRegistro.ACTIVO, ESTADOS_CITA_SIMULTANEA)
                : citaRepository.existsByIdPacienteAndEstadoRegistroAndEstadoCitaInAndIdNot(
                idPaciente, EstadoRegistro.ACTIVO, ESTADOS_CITA_SIMULTANEA, idCitaExcluir);

        if (tieneCita) {
            throw new ConflictoException(
                    "El paciente con id " + idPaciente + " ya tiene una cita activa en curso o programada");
        }
    }

    private PacienteResponse obtenerPacienteActivo(Long id) {
        log.info("Buscando paciente activo con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacientePorId(id);
    }

    private PacienteResponse obtenerPacienteSinEstado(Long id) {
        log.info("Buscando paciente sin estado con id {} en el servicio remoto...", id);
        return pacienteClient.obtenerPacienteSinEstadoPorId(id);
    }

    private MedicoResponse obtenerMedicoActivo(Long id) {
        log.info("Buscando medico activo con id {} en el servicio remoto...", id);
        return medicoClient.obtenerMedicoActivoPorId(id);
    }

    private MedicoResponse obtenerMedicoSinEstado(Long id) {
        log.info("Buscando medico sin estado con id {} en el servicio remoto...", id);
        return medicoClient.obtenerMedicoSinEstadoPorId(id);
    }

    private void validarMedicoActivoDisponible(MedicoResponse medico) {
        log.info("Validando si el medico activo esta disponible...");
        if (!DisponibilidadMedico.DISPONIBLE.getCodigo().equals(medico.idDisponibilidad())) {
            throw new ConflictoException("El medico activo no esta disponible para consulta");
        }
    }

    private void actualizarDisponibilidadMedico(Long idMedico, Long idDisponibilidad) {
        log.info("Actualizando disponibilidad del medico en el servicio remoto");
        medicoClient.actualizarDisponibilidadMedico(idMedico, idDisponibilidad);
        log.info("Disponibilidad del medico actualizada en el servicio remoto");
    }

    private void cambiarDisponibilidadMedicoSegunEstadoCita(Long idMedico, EstadoCita estadoCita) {
        switch (estadoCita) {
            case PENDIENTE, CONFIRMADA ->
                    actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
            case FINALIZADA, CANCELADA ->
                    actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.DISPONIBLE.getCodigo());
            case EN_CURSO ->
                    actualizarDisponibilidadMedico(idMedico, DisponibilidadMedico.EN_CONSULTA.getCodigo());
        }
    }
}