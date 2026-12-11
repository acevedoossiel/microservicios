package com.ossiel.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "citas")
public interface CitaClient {

    @GetMapping("/paciente/{idPaciente}/citas-activas")
    boolean pacienteTieneCitasActivas(@PathVariable Long idPaciente);

    @GetMapping("/medico/{idMedico}/citas-activas")
    boolean medicoTieneCitasActivas(@PathVariable Long idMedico);
}