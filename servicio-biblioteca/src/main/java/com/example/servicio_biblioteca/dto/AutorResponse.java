package com.example.servicio_biblioteca.dto;

import java.util.List;

public record AutorResponse(
        Long id,
        String nombre,
        String nacionalidad,
        List<LibroResponse> libros
) {}