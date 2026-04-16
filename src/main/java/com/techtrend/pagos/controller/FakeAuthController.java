package com.techtrend.pagos.controller;

import com.techtrend.pagos.dto.AuthRequest;
import com.techtrend.pagos.dto.AuthResponse;
import com.techtrend.pagos.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Simula el microservicio de Auth (contrato: POST /api/auth/login).
 * En producción este endpoint pertenece al microservicio Auth real.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth (Simulado)")
public class FakeAuthController {

    private static final String VALID_EMAIL = "integracion@techtrend.com";
    private static final String VALID_PASSWORD = "Password123!";
    
    private final JwtUtil jwtUtil;

    public FakeAuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Operation(summary = "Login simulado — retorna token real firmado")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        if (VALID_EMAIL.equals(request.getEmail()) && VALID_PASSWORD.equals(request.getPassword())) {
            // Generamos un token real para el usuario con ID "1"
            String token = jwtUtil.generateToken("1");
            return ResponseEntity.ok(new AuthResponse(token));
        }
        return ResponseEntity.status(401).body("Credenciales inválidas");
    }
}
