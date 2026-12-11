package com.example.servicio_biblioteca.dto;

public record MultaAuxResponse(
        String seccion,
        int diasAtraso,
        double multaPorDia,
        double multaTotal
) {}