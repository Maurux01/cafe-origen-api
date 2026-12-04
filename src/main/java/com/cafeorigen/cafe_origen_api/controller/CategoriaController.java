package com.cafeorigen.cafe_origen_api.controller;

import com.cafeorigen.cafe_origen_api.dto.CategoriaResponse;
import com.cafeorigen.cafe_origen_api.exception.RecursoNoEncontradoException;
import com.cafeorigen.cafe_origen_api.exception.ReglaDeNegocioException;
import com.cafeorigen.cafe_origen_api.model.Categoria;
import com.cafeorigen.cafe_origen_api.repository.CategoriaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream()
                .map(CategoriaResponse::desdeEntidad)
                .toList();
    }

    @GetMapping("/{id}")
    public CategoriaResponse buscarPorId(@PathVariable Long id) {
        return CategoriaResponse.desdeEntidad(categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crear(@Valid @RequestBody Categoria categoria) {
        if (categoria.getId() != null) {
            throw new ReglaDeNegocioException("No se debe enviar id al crear una categoría");
        }
        return CategoriaResponse.desdeEntidad(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    public CategoriaResponse actualizar(@PathVariable Long id, @Valid @RequestBody Categoria datos) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
        categoria.setNombre(datos.getNombre());
        return CategoriaResponse.desdeEntidad(categoriaRepository.save(categoria));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        if (!categoriaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Categoría", id);
        }
        categoriaRepository.deleteById(id);
    }
}
