package com.isoft.tarea3;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoValidator validator;

    public PrestamoController(PrestamoValidator validator) {
        this.validator = validator;
    }

    @PostMapping("/validar")
    public ResponseEntity<PrestamoResponse> validar(@RequestBody SolicitudRequest request) {
        PrestamoResponse respuesta = validator.validar(request.cadena());

        boolean esErrorEstructura = !respuesta.valido()
                && respuesta.errores().size() == 1
                && "cadena".equals(respuesta.errores().getFirst().campo());

        return esErrorEstructura
                ? ResponseEntity.badRequest().body(respuesta)
                : ResponseEntity.ok(respuesta);
    }
}