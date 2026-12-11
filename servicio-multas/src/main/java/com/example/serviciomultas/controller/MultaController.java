package com.example.serviciomultas.controller;

import com.example.serviciomultas.dto.MultaResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/multas")
public class MultaController {

    @GetMapping
    public ResponseEntity<MultaResponse> calcularMulta(
            @RequestParam String seccion,
            @RequestParam(defaultValue = "1") int dias) {

        if (dias < 0) {
            return ResponseEntity.badRequest().build();
        }

        double tarifaPorDia = switch (seccion.trim().toUpperCase()) {
            case "INFANTIL" -> 5.0;
            case "NOVELA" -> 10.0;
            case "TECNICO" -> 20.0;
            default -> 8.0; // Tarifa general para cualquier otra sección
        };

        double total = tarifaPorDia * dias;

        MultaResponse respuesta = new MultaResponse(
                seccion.trim().toUpperCase(),
                dias,
                tarifaPorDia,
                total
        );

        return ResponseEntity.ok(respuesta);
    }
}