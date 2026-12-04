package com.cafeorigen.cafe_origen_api.exception;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, Object identificador) {
        super("No se encontró " + recurso + " con id " + identificador);
    }

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
