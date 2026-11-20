package com.shahaam.equipend.auth;

import java.util.UUID;

public record CredentialsUpdateResponseDTO(
    UUID userID,
    String username,
    String fullName,
    String email
) {}