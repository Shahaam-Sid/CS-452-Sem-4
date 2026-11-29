package com.shahaam.equipend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailUpdateRequestDTO(

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password cannot must contain 8 - 128")
    String password,

    @NotBlank(message = "Email cannot be empty")
    @Size(min = 5, max = 128, message = "Email must contain 5 - 128 characters")
    String newEmail
) {}