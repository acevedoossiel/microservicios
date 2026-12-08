package com.ossiel.pacientes.mappers;

import com.ossiel.commons.dto.pacientes.PacienteRequest;
import com.ossiel.commons.dto.pacientes.PacienteResponse;
import com.ossiel.pacientes.entities.Paciente;
import org.springframework.stereotype.Component;

@Component
public class PacienteMapper{

    public Paciente requestAEntidad(PacienteRequest request) {
        return request == null
                ? null
                : Paciente.crear(request);
    }

    public PacienteResponse entidadAResponse(Paciente entidad) {

        return entidad == null
                ? null
                : new PacienteResponse(
                entidad.getId(),
                entidad.obtenerNombreCompleto(),
                entidad.getEdad(),
                entidad.getPeso(),
                entidad.getEstatura(),
                entidad.calcularIMC(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getDireccion(),
                entidad.generarNumExpediente()
        );
    }

}
