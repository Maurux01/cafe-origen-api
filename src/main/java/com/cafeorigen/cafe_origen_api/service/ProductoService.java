package com.cafeorigen.cafe_origen_api.service;

import com.cafeorigen.cafe_origen_api.dto.ProductoRequest;
import com.cafeorigen.cafe_origen_api.dto.ProductoResponse;
import com.cafeorigen.cafe_origen_api.exception.RecursoNoEncontradoException;
import com.cafeorigen.cafe_origen_api.exception.ReglaDeNegocioException;
import com.cafeorigen.cafe_origen_api.model.Categoria;
import com.cafeorigen.cafe_origen_api.model.Producto;
import com.cafeorigen.cafe_origen_api.repository.CategoriaRepository;
import com.cafeorigen.cafe_origen_api.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private static final int LONGITUD_MAXIMA_NOMBRE = 60;

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream()
                .map(ProductoResponse::desdeEntidad)
                .toList();
    }

    public ProductoResponse buscarPorId(Long id) {
        return ProductoResponse.desdeEntidad(productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id)));
    }

    public ProductoResponse crear(ProductoRequest datos) {
        Categoria categoria = obtenerCategoria(datos.categoriaId());
        Producto producto = datos.aEntidad(categoria);
        validar(producto);
        producto.setId(null);
        return ProductoResponse.desdeEntidad(productoRepository.save(producto));
    }

    public ProductoResponse actualizar(Long id, ProductoRequest datos) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));
        Categoria categoria = obtenerCategoria(datos.categoriaId());

        producto.setNombre(datos.nombre());
        producto.setDescripcion(datos.descripcion());
        producto.setPrecio(datos.precio());
        producto.setCategoria(categoria);
        validar(producto);

        return ProductoResponse.desdeEntidad(productoRepository.save(producto));
    }

    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto", id);
        }
        productoRepository.deleteById(id);
    }

    private Categoria obtenerCategoria(Long id) {
        if (id == null) {
            throw new ReglaDeNegocioException("La categoría es obligatoria");
        }
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ReglaDeNegocioException("La categoría con id " + id + " no existe"));
    }

    private void validar(Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ReglaDeNegocioException("El nombre del producto es obligatorio");
        }
        if (producto.getNombre().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ReglaDeNegocioException("El nombre del producto no puede superar los "
                    + LONGITUD_MAXIMA_NOMBRE + " caracteres");
        }
        if (producto.getPrecio() <= 0) {
            throw new ReglaDeNegocioException("El precio debe ser mayor que cero");
        }
    }
}
