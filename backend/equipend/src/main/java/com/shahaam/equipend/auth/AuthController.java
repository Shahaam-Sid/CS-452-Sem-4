package com.shahaam.equipend.auth;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("api/v1")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/auth/register")
    public ResponseEntity<AuthenticationResponseDTO> register(
        @RequestBody @Valid RegisterRequestDTO req
    ) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/auth/authenticate")
    public ResponseEntity<AuthenticationResponseDTO> authenticate(
        @RequestBody @Valid AuthenticateRequestDTO req
    ) {        
        return ResponseEntity.ok(authService.authenticate(req));
    }

    @PatchMapping("/user/update/username/{id}")
    public ResponseEntity<CredentialsUpdateResponseDTO> updateUsername(
        @PathVariable UUID id,
        @RequestBody @Valid UsernameUpdateRequestDTO req,
        @AuthenticationPrincipal User loggedInUser
    ) {
        return  ResponseEntity.ok(authService.updateUsername(id, req, loggedInUser));
    }

    @PatchMapping("/user/update/fullname/{id}")
    public ResponseEntity<CredentialsUpdateResponseDTO> updateFullName(
        @PathVariable UUID id,
        @RequestBody @Valid NameUpdateRequestDTO req,
        @AuthenticationPrincipal User loggedInUser
    ) {
        return  ResponseEntity.ok(authService.updateName(id, req, loggedInUser));
    }

    @PatchMapping("/user/update/email/{id}")
    public ResponseEntity<CredentialsUpdateResponseDTO> updateEmail(
        @PathVariable UUID id,
        @RequestBody @Valid EmailUpdateRequestDTO req,
        @AuthenticationPrincipal User loggedInUser
    ) {
        return  ResponseEntity.ok(authService.updateEmail(id, req, loggedInUser));
    }
    @PatchMapping("/user/update/password/{id}")
    public ResponseEntity<CredentialsUpdateResponseDTO> updatePassword(
        @PathVariable UUID id,
        @RequestBody @Valid PasswordUpdateRequestDTO req,
        @AuthenticationPrincipal User loggedInUser
    ) {
        return  ResponseEntity.ok(authService.updatePassword(id, req, loggedInUser));
    }
    
}