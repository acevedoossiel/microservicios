package com.ossiel.auth.services;

import com.ossiel.auth.dto.UsuarioRequest;
import com.ossiel.auth.dto.UsuarioResponse;
import com.ossiel.auth.dto.UsuarioUpdateRequest;

import java.util.Set;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse actualizar(String username, UsuarioUpdateRequest request);

    void eliminar(String username);
}
