package com.ossiel.citas.service;

import com.ossiel.citas.dto.CitaRequest;
import com.ossiel.citas.dto.CitaResponse;
import com.ossiel.citas.entity.Cita;
import com.ossiel.citas.enums.EstadoCita;
import com.ossiel.citas.mapper.CitaMapper;
import com.ossiel.citas.repository.CitaRepository;
import com.ossiel.commons.enums.EstadoRegistro;
import com.ossiel.commons.exceptions.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class CitaServiceImpl implements CitaService {

    private final CitaRepository citaRepository;
    private final CitaMapper citaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CitaResponse> listar() {
        log.info("Listando todas las citas activas");
        return citaRepository.findAllByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
                .map(cita -> citaMapper.entidadAResponse(
                        cita,
                        null,
                        null
                )).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CitaResponse obtenerPorId(Long id) {
        return citaMapper.entidadAResponse(obtenerCitaOException(id));
    }

    @Override
    public CitaResponse registrar(CitaRequest request) {
        log.info("Registrando nueva cita...");

        Cita cita = citaMapper.requestAEntidad(request);

        citaRepository.saveAndFlush(cita);
        log.info("Cita registrada");
        return citaMapper.entidadAResponse(cita, null, null);
    }

    @Override
    public CitaResponse actualizar(CitaRequest request, Long id) {
        Cita cita = obtenerCitaOException(id);

        log.info("Actualizando cita con id: {}", id);

        cita.actualizar(
                request.idPaciente(),
                request.idMedico(),
                request.fechaCita(),
                request.sintomas()
        );
        log.info("Cita con id {} actualizada", id);
        return citaMapper.entidadAResponse(cita, null, null);
    }


    @Override
    public void actualizarEstadoCita(Long idCita, Long idEstadoCita) {

        Cita cita = obtenerCitaOException(idCita);

        log.info("Actualizando estado de la cota con id: {}", idCita);

        cita.actualizarEstadoCita(EstadoCita.obtenerEstadoCitaPorCodigo(idEstadoCita));

        log.info("Estado de la cita con id {} actualizar", idCita);

    }


    @Override
    public void eliminar(Long id) {
        Cita cita = obtenerCitaOException(id);
        log.info("Eliminando cita con id: {}", id);

        cita.eliminar();

        citaRepository.saveAndFlush(cita);

        log.info("Cita con id {} ha sido marcada como eliminada", id);

    }


    private Cita obtenerCitaOException(Long id){
        log.info("Buscando cita con id: {}", id);
        return citaRepository.findById(id).orElseThrow(() ->
                new RecursoNoEncontradoException(
                        "Cita con encontrada con id: " + id
                ));
    }
}
