package com.example.servicio_biblioteca.controller;

import com.example.servicio_biblioteca.dto.LibroRequest;
import com.example.servicio_biblioteca.dto.LibroResponse;
import com.example.servicio_biblioteca.service.BibliotecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/libros")
public class LibroController {

    private final BibliotecaService service;

    public LibroController(BibliotecaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<LibroResponse>> listar() {
        return ResponseEntity.ok(service.listarLibros());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerLibroPorId(id));
    }

    @PostMapping
    public ResponseEntity<LibroResponse> crear(@Valid @RequestBody LibroRequest request) {
        LibroResponse creado = service.crearLibro(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }
}