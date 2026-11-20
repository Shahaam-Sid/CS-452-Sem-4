package com.shahaam.equipend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordUpdateRequestDTO(

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password cannot must contain 3 - 128")
    String currentPassword,

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password cannot must contain 3 - 128")
    String newPassword

) {}