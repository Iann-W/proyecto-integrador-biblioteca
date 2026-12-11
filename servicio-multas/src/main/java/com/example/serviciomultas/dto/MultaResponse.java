package com.example.serviciomultas.dto;

public record MultaResponse(
        String seccion,
        int diasAtraso,
        double multaPorDia,
        double multaTotal
) {}