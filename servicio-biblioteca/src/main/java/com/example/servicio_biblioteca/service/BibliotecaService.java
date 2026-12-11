package com.example.servicio_biblioteca.service;

import com.example.servicio_biblioteca.dto.*;
import com.example.servicio_biblioteca.model.Autor;
import com.example.servicio_biblioteca.model.Libro;
import com.example.servicio_biblioteca.repository.AutorRepository;
import com.example.servicio_biblioteca.repository.LibroRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BibliotecaService {

    private final AutorRepository autorRepository;
    private final LibroRepository libroRepository;
    private final RestClient restClient;

    public BibliotecaService(
            AutorRepository autorRepository,
            LibroRepository libroRepository,
            @Value("${auxiliar.multas.url}") String urlAuxiliar) {
        this.autorRepository = autorRepository;
        this.libroRepository = libroRepository;
        this.restClient = RestClient.builder()
                .baseUrl(urlAuxiliar)
                .build();
    }

    // Consulta la multa por dia al servicio auxiliar (si se cae, regresa null sin tronar)
    private Double obtenerMultaPorDia(String seccion) {
        try {
            MultaAuxResponse res = restClient.get()
                    .uri("/multas?seccion={seccion}", seccion)
                    .retrieve()
                    .body(MultaAuxResponse.class);
            return res != null ? res.multaPorDia() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private LibroResponse toLibroResponse(Libro libro) {
        Double multa = obtenerMultaPorDia(libro.getSeccion());
        return new LibroResponse(
                libro.getId(),
                libro.getTitulo(),
                libro.getSeccion(),
                libro.getAnioPublicacion(),
                libro.getAutor().getId(),
                libro.getAutor().getNombre(),
                multa
        );
    }

    // --- LIBROS ---

    public List<LibroResponse> listarLibros() {
        return libroRepository.findAll().stream()
                .map(this::toLibroResponse)
                .toList();
    }

    public LibroResponse obtenerLibroPorId(Long id) {
        Libro libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado"));
        return toLibroResponse(libro);
    }

    public List<LibroResponse> obtenerLibrosPorAutor(Long autorId) {
        if (!autorRepository.existsById(autorId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor no encontrado");
        }
        return libroRepository.findByAutorId(autorId).stream()
                .map(this::toLibroResponse)
                .toList();
    }

    public LibroResponse crearLibro(LibroRequest req) {
        Autor autor = autorRepository.findById(req.autorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Autor no encontrado"));

        Libro libro = new Libro();
        libro.setTitulo(req.titulo());
        libro.setSeccion(req.seccion().trim().toUpperCase());
        libro.setAnioPublicacion(req.anioPublicacion());
        libro.setAutor(autor);

        Libro guardado = libroRepository.save(libro);
        return toLibroResponse(guardado);
    }

    // --- AUTORES ---

    public List<AutorResponse> listarAutoresConLibros() {
        return autorRepository.findAll().stream()
                .map(autor -> new AutorResponse(
                        autor.getId(),
                        autor.getNombre(),
                        autor.getNacionalidad(),
                        autor.getLibros().stream().map(this::toLibroResponse).toList()
                ))
                .toList();
    }

    public AutorResponse crearAutor(AutorRequest req) {
        Autor autor = new Autor();
        autor.setNombre(req.nombre());
        autor.setNacionalidad(req.nacionalidad());

        Autor guardado = autorRepository.save(autor);
        return new AutorResponse(
                guardado.getId(),
                guardado.getNombre(),
                guardado.getNacionalidad(),
                List.of()
        );
    }
}