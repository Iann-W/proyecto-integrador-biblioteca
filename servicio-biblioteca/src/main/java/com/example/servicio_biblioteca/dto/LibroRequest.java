package com.example.servicio_biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LibroRequest(
        @NotBlank(message = "El titulo es obligatorio")
        String titulo,
        @NotBlank(message = "La seccion es obligatoria")
        String seccion,
        Integer anioPublicacion,
        @NotNull(message = "El autorId es obligatorio")
        Long autorId
) {}