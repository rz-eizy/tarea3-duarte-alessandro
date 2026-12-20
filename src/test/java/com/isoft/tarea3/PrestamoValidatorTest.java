package com.isoft.tarea3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PrestamoValidatorTest {
    private PrestamoValidator validator;
    private static final String CADENA = "cadena";
    private static final String C_LIBRO = "codigo_libro";
    private static final String RUT = "rut_usuario";
    private static final String TIPO_USUARIO = "tipo_usuario";
    private static final String FECHA_PRESTAMO = "fecha_prestamo";
    private static final String FECHA_DEVOLUCION = "fecha_devolucion";

    @BeforeEach
    void setUp() {
        validator = new PrestamoValidator();
    }

    @Test
    void debeAceptarSolicitudValidaEstudiante() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertTrue(res.valido());
        assertEquals("Préstamo validado correctamente", res.mensaje());
        assertNull(res.errores());
        assertNotNull(res.timestamp());
    }

    @Test
    void debeRechazarCadenaSinCincoCampos() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante");

        assertErrorUnico(res, CADENA, "La cadena debe contener exactamente 5 campos");
    }

    @Test
    void debeRechazarCadenaNull() {
        PrestamoResponse res = validator.validar(null);
        assertErrorUnico(res, CADENA, "La cadena debe contener exactamente 5 campos");
    }

    @Test
    void debeRechazarCodigoLibroFormatoInvalido() {
        PrestamoResponse res = validator.validar("inf-42,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertErrorUnico(res, C_LIBRO, "Formato de código no válido");
    }

    @Test
    void debeRechazarCodigoLibroNoEncontrado() {
        PrestamoResponse res = validator.validar("INF-9999,20.345.678-6,estudiante,2026-11-10,2026-11-17");

        assertErrorUnico(res, C_LIBRO, "Código no encontrado en el catálogo");
    }

    @Test
    void debeRechazarRutFormatoInvalido() {
        PrestamoResponse res = validator.validar("INF-0042,20345678-6,estudiante,2026-11-10,2026-11-17");

        assertErrorUnico(res, RUT, "Formato de RUT no válido");
    }

    @Test
    void debeRechazarRutDigitoVerificadorIncorrecto() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-9,estudiante,2026-11-10,2026-11-17");

        assertErrorUnico(res, RUT, "Dígito verificador incorrecto");
    }

    @Test
    void debeRechazarRutFormatoCero() {
        PrestamoResponse res = validator.validar("INF-0042,10003288-0,estudiante,2026-11-10,2026-11-17");
        assertErrorUnico(res, RUT, "Formato de RUT no válido");
    }

    @Test
    void debeRechazarRutFormatoK() {
        PrestamoResponse res = validator.validar("INF-0042,18191162-K,estudiante,2026-11-10,2026-11-17");
        assertErrorUnico(res, RUT, "Formato de RUT no válido");
    }

    @Test
    void debeRechazarTipoUsuarioInvalido() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,profesor,2026-11-10,2026-11-17");

        assertErrorUnico(res, TIPO_USUARIO, "Tipo de usuario no válido");
    }

    @Test
    void debeRechazarFechaPrestamoInexistente() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante,2026-02-30,2026-11-17");

        assertErrorUnico(res, FECHA_PRESTAMO, "Formato de fecha no válido");
    }

    @Test
    void debeRechazarFechaPrestamoFutura() {
        LocalDate manana = LocalDate.now().plusDays(1);
        LocalDate devolucion = manana.plusDays(3);
        String cadena = "INF-0042,20.345.678-6,estudiante," + manana + "," + devolucion;

        PrestamoResponse res = validator.validar(cadena);

        assertErrorUnico(res, FECHA_PRESTAMO, "La fecha de préstamo no puede ser posterior a la fecha actual");
    }

    @Test
    void debeRechazarFechaDevolucionFormatoInvalido() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,17-11-2026");

        assertErrorUnico(res, FECHA_DEVOLUCION, "Formato de fecha no válido");
    }

    @Test
    void debeRechazarFechaDevolucionIgualAPrestamo() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-10");

        assertErrorUnico(res, FECHA_DEVOLUCION, "La fecha de devolución debe ser posterior a la fecha de préstamo");
    }

    @Test
    void debeRechazarPlazoExcedidoEstudiante() {
        PrestamoResponse res = validator.validar("INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-18");

        assertErrorUnico(res, FECHA_DEVOLUCION, "El plazo excede el máximo permitido para el tipo de usuario");
    }

    private void assertErrorUnico(PrestamoResponse res, String campoEsperado, String mensajeEsperado) {
        assertFalse(res.valido());
        assertNull(res.mensaje());
        assertNotNull(res.errores());
        assertEquals(1, res.errores().size());
        assertEquals(campoEsperado, res.errores().getFirst().campo());
        assertEquals(mensajeEsperado, res.errores().getFirst().mensaje());
        assertNotNull(res.timestamp());
    }
}