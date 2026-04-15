package com.techtrend.pagos.controller;

import com.techtrend.pagos.dto.AuthRequest;
import com.techtrend.pagos.dto.AuthResponse;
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
    // Token fijo que representa un JWT válido para pruebas
    private static final String FAKE_TOKEN =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9" +
            ".eyJzdWIiOiJpbnRlZ3JhY2lvbkB0ZWNodHJlbmQuY29tIiwicm9sZSI6IlVTRVIifQ" +
            ".fake-signature-for-integration-tests";

    @Operation(summary = "Login simulado — retorna token fijo para integración")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        if (VALID_EMAIL.equals(request.getEmail()) && VALID_PASSWORD.equals(request.getPassword())) {
            return ResponseEntity.ok(new AuthResponse(FAKE_TOKEN));
        }
        return ResponseEntity.status(401).body("Credenciales inválidas");
    }
}
