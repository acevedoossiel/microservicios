package com.ossiel.citas.repository;

import com.ossiel.citas.entity.Cita;
import com.ossiel.commons.enums.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findAllByEstadoRegistro(EstadoRegistro estadoRegistro);
}
