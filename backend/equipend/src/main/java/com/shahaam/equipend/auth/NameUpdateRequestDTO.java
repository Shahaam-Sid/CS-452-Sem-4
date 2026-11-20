package com.shahaam.equipend.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NameUpdateRequestDTO(

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 8, max = 128, message = "Password cannot must contain 3 - 128")
    String password,

    @NotBlank(message = "Name cannot be empty")
    @Size(min = 3, max = 100, message="Name must contain 3 - 100 characters")
    String newFullName
) {}