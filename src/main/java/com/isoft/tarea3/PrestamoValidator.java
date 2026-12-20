package com.isoft.tarea3;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class PrestamoValidator {

    private static final Map<String, Integer> PLAZOS_POR_USUARIO = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14
    );
    private static final String REGEX_CODIGO = "[A-Z]{3}-\\d{4}";
    private static final String REGEX_RUT = "\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]";
    private static final String REGEX_FECHA = "\\d{4}-\\d{2}-\\d{2}";

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private final Clock clock = Clock.system(ZoneId.of("America/Santiago"));

    public PrestamoResponse validar(String cadena) {
        if (cadena == null) {
            return PrestamoResponse.fallo(List.of(ErrorValidacion.CADENA_CAMPOS_INVALIDOS.toDetalle()));
        }

        String[] data = cadena.split(",", -1);
        if (data.length != 5) {
            return PrestamoResponse.fallo(List.of(ErrorValidacion.CADENA_CAMPOS_INVALIDOS.toDetalle()));
        }

        List<PrestamoResponse.ErrorDetalle> errores = new ArrayList<>();

        // CODIGO
        String codigoLibro = data[0];
        if (!codigoLibro.matches(REGEX_CODIGO)) {
            errores.add(ErrorValidacion.CODIGO_FORMATO_INVALIDO.toDetalle());
        } else if (!leer().contains(codigoLibro)) {
            errores.add(ErrorValidacion.CODIGO_NO_ENCONTRADO.toDetalle());
        }

        // RUT
        String rut = data[1];
        if (!rut.matches(REGEX_RUT)) {
            errores.add(ErrorValidacion.RUT_FORMATO_INVALIDO.toDetalle());
        } else if (!digitoVerificadorValido(rut)) {
            errores.add(ErrorValidacion.RUT_DV_INCORRECTO.toDetalle());
        }

        // TIPO USUARIO
        Integer plazoMaximo = PLAZOS_POR_USUARIO.get(data[2]);
        if (plazoMaximo == null) {
            errores.add(ErrorValidacion.TIPO_USUARIO_INVALIDO.toDetalle());
        }

        // FECHA PRESTAMO
        LocalDate fechaPrestamo = parsearFecha(data[3]);
        boolean fechaPrestamoValida = false;
        if (fechaPrestamo == null) {
            errores.add(ErrorValidacion.FECHA_PRESTAMO_FORMATO_INVALIDO.toDetalle());
        } else if (fechaPrestamo.isAfter(LocalDate.now(clock))) {
            errores.add(ErrorValidacion.FECHA_PRESTAMO_FUTURA.toDetalle());
        } else {
            fechaPrestamoValida = true;
        }

        // FECHA DEVOLUCIÓN
        LocalDate fechaDevolucion = parsearFecha(data[4]);
        if (fechaDevolucion == null) {
            errores.add(ErrorValidacion.FECHA_DEVOLUCION_FORMATO_INVALIDO.toDetalle());
        } else if (fechaPrestamoValida && plazoMaximo != null) {
            if (!fechaDevolucion.isAfter(fechaPrestamo)) {
                errores.add(ErrorValidacion.FECHA_DEVOLUCION_ANTERIOR_O_IGUAL.toDetalle());
            } else if (ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion) > plazoMaximo) {
                errores.add(ErrorValidacion.FECHA_DEVOLUCION_PLAZO_EXCEDIDO.toDetalle());
            }
        }

        return errores.isEmpty()
                ? PrestamoResponse.exito()
                : PrestamoResponse.fallo(errores);
    }

    private boolean digitoVerificadorValido(String rut) {
        String[] partes = rut.split("-");
        String cuerpo = partes[0].replace(".", "");
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        char dvEsperado;
        if (resultado == 11) {
            dvEsperado = '0';
        } else if (resultado == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = (char) ('0' + resultado);
        }

        return dvIngresado == dvEsperado;
    }

    private LocalDate parsearFecha(String texto) {
        if (!texto.matches(REGEX_FECHA)) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public List<String> leer() {
        ClassPathResource recurso = new ClassPathResource("libros.csv");
        List<String> respuesta = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8))) {
            br.readLine();
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] cols = linea.split(",", -1);
                respuesta.add(cols[0].trim());
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo recurso CSV: " + recurso.getDescription(), e);
        }
        return respuesta;
    }
}