package com.example.servicio_biblioteca.dto;

import jakarta.validation.constraints.NotBlank;

public record AutorRequest(
        @NotBlank(message = "El nombre del autor es obligatorio")
        String nombre,
        String nacionalidad
) {}