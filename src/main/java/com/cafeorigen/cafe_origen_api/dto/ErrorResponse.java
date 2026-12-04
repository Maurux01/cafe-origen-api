package com.cafeorigen.cafe_origen_api.dto;

import java.util.Map;

public record ErrorResponse(int estado, String mensaje, Map<String, String> errores) {

    public static ErrorResponse de(int estado, String mensaje) {
        return new ErrorResponse(estado, mensaje, Map.of());
    }

    public static ErrorResponse de(int estado, String mensaje, Map<String, String> errores) {
        return new ErrorResponse(estado, mensaje, errores);
    }
}
