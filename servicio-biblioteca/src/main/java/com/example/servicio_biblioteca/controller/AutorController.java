package com.example.servicio_biblioteca.controller;

import com.example.servicio_biblioteca.dto.AutorRequest;
import com.example.servicio_biblioteca.dto.AutorResponse;
import com.example.servicio_biblioteca.dto.LibroResponse;
import com.example.servicio_biblioteca.service.BibliotecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/autores")
public class AutorController {

    private final BibliotecaService service;

    public AutorController(BibliotecaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AutorResponse>> listar() {
        return ResponseEntity.ok(service.listarAutoresConLibros());
    }

    @GetMapping("/{id}/libros")
    public ResponseEntity<List<LibroResponse>> listarLibrosDeAutor(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerLibrosPorAutor(id));
    }

    @PostMapping
    public ResponseEntity<AutorResponse> crear(@Valid @RequestBody AutorRequest request) {
        AutorResponse creado = service.crearAutor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}