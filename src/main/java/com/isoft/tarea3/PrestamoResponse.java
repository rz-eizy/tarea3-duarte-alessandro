package com.isoft.tarea3;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PrestamoResponse(
        boolean valido,
        String mensaje,
        List<ErrorDetalle> errores,
        Instant timestamp
) {
    public static final String MENSAJE_EXITO = "Préstamo validado correctamente";
    public record ErrorDetalle(String campo, String mensaje) {}

    public static PrestamoResponse exito() {
        return new PrestamoResponse(
                true,
                MENSAJE_EXITO,
                null,
                Instant.now().truncatedTo(ChronoUnit.SECONDS)
        );
    }

    public static PrestamoResponse fallo(List<ErrorDetalle> errores) {
        return new PrestamoResponse(
                false,
                null,
                List.copyOf(errores),
                Instant.now().truncatedTo(ChronoUnit.SECONDS)
        );
    }
}