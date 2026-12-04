package com.cafeorigen.cafe_origen_api.dto;

import com.cafeorigen.cafe_origen_api.model.Producto;

public record ProductoResponse(Long id,
                               String nombre,
                               String descripcion,
                               int precio,
                               CategoriaResponse categoria) {

    public static ProductoResponse desdeEntidad(Producto producto) {
        if (producto == null) {
            return null;
        }
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                CategoriaResponse.desdeEntidad(producto.getCategoria()));
    }
}
