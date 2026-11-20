package com.shahaam.equipend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsernameUpdateRequestDTO(

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password cannot must contain 3 - 128")
    String password,

    @NotBlank(message = "Username cannot be empty")
    @Size(min = 3, max = 50, message = "Username must contain 3 - 50 characters")
    String newUsername
    
) {}