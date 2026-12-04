package com.cafeorigen.cafe_origen_api.repository;

import com.cafeorigen.cafe_origen_api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // Alias conservados para no romper código que usaba estos nombres
    default List<Producto> buscarTodos() {
        return findAll();
    }

    default Optional<Producto> buscarPorId(Long id) {
        return findById(id);
    }

    default Producto guardar(Producto producto) {
        return save(producto);
    }

    default void eliminar(Long id) {
        deleteById(id);
    }
}
