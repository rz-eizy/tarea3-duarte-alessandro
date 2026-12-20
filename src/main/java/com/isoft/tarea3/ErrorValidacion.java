package com.isoft.tarea3;

public enum ErrorValidacion {
    CODIGO_FORMATO_INVALIDO("codigo_libro", "Formato de código no válido"),
    CODIGO_NO_ENCONTRADO("codigo_libro", "Código no encontrado en el catálogo"),
    RUT_FORMATO_INVALIDO("rut_usuario", "Formato de RUT no válido"),
    RUT_DV_INCORRECTO("rut_usuario", "Dígito verificador incorrecto"),
    TIPO_USUARIO_INVALIDO("tipo_usuario", "Tipo de usuario no válido"),
    FECHA_PRESTAMO_FORMATO_INVALIDO("fecha_prestamo", "Formato de fecha no válido"),
    FECHA_PRESTAMO_FUTURA("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"),
    FECHA_DEVOLUCION_FORMATO_INVALIDO("fecha_devolucion", "Formato de fecha no válido"),
    FECHA_DEVOLUCION_ANTERIOR_O_IGUAL("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"),
    FECHA_DEVOLUCION_PLAZO_EXCEDIDO("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"),
    CADENA_CAMPOS_INVALIDOS("cadena", "La cadena debe contener exactamente 5 campos");

    private final String campo;
    private final String mensaje;

    ErrorValidacion(String campo, String mensaje) {
        this.campo = campo;
        this.mensaje = mensaje;
    }

    public PrestamoResponse.ErrorDetalle toDetalle() {
        return new PrestamoResponse.ErrorDetalle(campo, mensaje);
    }
}