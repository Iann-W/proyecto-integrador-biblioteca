package com.example.servicio_biblioteca.dto;

public record LibroResponse(
        Long id,
        String titulo,
        String seccion,
        Integer anioPublicacion,
        Long autorId,
        String autorNombre,
        Double multaPorDia
) {}