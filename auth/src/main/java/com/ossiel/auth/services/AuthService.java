package com.ossiel.auth.services;

import com.ossiel.auth.dto.LoginRequest;
import com.ossiel.auth.dto.TokenResponse;

public interface AuthService {
    TokenResponse autenticar(LoginRequest request) throws Exception;
}
