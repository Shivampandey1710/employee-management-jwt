package com.employee.service;

import com.employee.request.LoginRequest;
import com.employee.request.RegisterRequest;
import com.employee.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
