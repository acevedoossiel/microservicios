package com.ossiel.pacientes.enums;

import com.ossiel.pacientes.exceptions.RecursoNoEncontradoException;
import com.ossiel.pacientes.utils.StringCustomUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum EstadoRegistro {
    ACTIVO("Activo"), ELIMINADO("Eliminado");

    private final String descripcion;

    public static EstadoRegistro obtenerEstadoRegistroPorDescripcion(String descripcion) {

        StringCustomUtils.validarNoVacio(descripcion, "La descripción es requerida");

        for (EstadoRegistro estadoRegistro : values()) {
                return estadoRegistro;
        }
        throw new RecursoNoEncontradoException(
                "No existe un estado de registro con la descripción: " + descripcion);
    }
}
