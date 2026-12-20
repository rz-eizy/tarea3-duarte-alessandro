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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class PrestamoValidator {

    private static final int CAMPOS_ESPERADOS = 5;
    private static final String SEPARADOR = ",";
    private static final String ARCHIVO_CATALOGO = "libros.csv";
    private static final ZoneId ZONA_CHILE = ZoneId.of("America/Santiago");

    private static final Map<String, Integer> PLAZOS_POR_USUARIO = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14
    );

    private static final Pattern PATRON_CODIGO = Pattern.compile("[A-Z]{3}-\\d{4}");
    private static final Pattern PATRON_RUT = Pattern.compile("\\d{2}\\.\\d{3}\\.\\d{3}-[0-9K]");
    private static final Pattern PATRON_FECHA = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private final Set<String> catalogoLibros;
    private final Clock clock;

    public PrestamoValidator() {
        this.catalogoLibros = cargarCatalogo();
        this.clock = Clock.system(ZONA_CHILE);
    }

    public PrestamoResponse validar(String cadena) {
        if (cadena == null) {
            return errorEstructura();
        }

        String[] data = cadena.split(SEPARADOR, -1);
        if (data.length != CAMPOS_ESPERADOS) {
            return errorEstructura();
        }

        List<PrestamoResponse.ErrorDetalle> errores = new ArrayList<>();

        validarCodigoLibro(data[0], errores);
        validarRut(data[1], errores);
        Integer plazoMaximo = validarTipoUsuario(data[2], errores);
        LocalDate fechaPrestamo = validarFechaPrestamo(data[3], errores);
        validarFechaDevolucion(data[4], fechaPrestamo, plazoMaximo, errores);

        return errores.isEmpty()
                ? PrestamoResponse.exito()
                : PrestamoResponse.fallo(errores);
    }

    private PrestamoResponse errorEstructura() {
        return PrestamoResponse.fallo(
                List.of(ErrorValidacion.CADENA_CAMPOS_INVALIDOS.toDetalle())
        );
    }

    private void validarCodigoLibro(String codigoLibro, List<PrestamoResponse.ErrorDetalle> errores) {
        if (!PATRON_CODIGO.matcher(codigoLibro).matches()) {
            errores.add(ErrorValidacion.CODIGO_FORMATO_INVALIDO.toDetalle());
        } else if (!catalogoLibros.contains(codigoLibro)) {
            errores.add(ErrorValidacion.CODIGO_NO_ENCONTRADO.toDetalle());
        }
    }

    private void validarRut(String rut, List<PrestamoResponse.ErrorDetalle> errores) {
        if (!PATRON_RUT.matcher(rut).matches()) {
            errores.add(ErrorValidacion.RUT_FORMATO_INVALIDO.toDetalle());
        } else if (!digitoVerificadorValido(rut)) {
            errores.add(ErrorValidacion.RUT_DV_INCORRECTO.toDetalle());
        }
    }

    private Integer validarTipoUsuario(String tipoUsuario, List<PrestamoResponse.ErrorDetalle> errores) {
        Integer plazoMaximo = PLAZOS_POR_USUARIO.get(tipoUsuario);
        if (plazoMaximo == null) {
            errores.add(ErrorValidacion.TIPO_USUARIO_INVALIDO.toDetalle());
        }
        return plazoMaximo;
    }

    private LocalDate validarFechaPrestamo(String textoFecha, List<PrestamoResponse.ErrorDetalle> errores) {
        LocalDate fecha = parsearFecha(textoFecha);
        if (fecha == null) {
            errores.add(ErrorValidacion.FECHA_PRESTAMO_FORMATO_INVALIDO.toDetalle());
            return null;
        }
        if (fecha.isAfter(LocalDate.now(clock))) {
            errores.add(ErrorValidacion.FECHA_PRESTAMO_FUTURA.toDetalle());
            return null;
        }
        return fecha;
    }

    private void validarFechaDevolucion(
            String textoFecha,
            LocalDate fechaPrestamo,
            Integer plazoMaximo,
            List<PrestamoResponse.ErrorDetalle> errores
    ) {
        LocalDate fechaDevolucion = parsearFecha(textoFecha);
        if (fechaDevolucion == null) {
            errores.add(ErrorValidacion.FECHA_DEVOLUCION_FORMATO_INVALIDO.toDetalle());
            return;
        }
        if (fechaPrestamo == null || plazoMaximo == null) {
            return;
        }
        if (!fechaDevolucion.isAfter(fechaPrestamo)) {
            errores.add(ErrorValidacion.FECHA_DEVOLUCION_ANTERIOR_O_IGUAL.toDetalle());
        } else if (ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion) > plazoMaximo) {
            errores.add(ErrorValidacion.FECHA_DEVOLUCION_PLAZO_EXCEDIDO.toDetalle());
        }
    }

    private boolean digitoVerificadorValido(String rut) {
        String[] partes = rut.split("-");
        String cuerpo = partes[0].replace(".", "");
        char dvIngresado = partes[1].charAt(0);
        return dvIngresado == calcularDigitoVerificador(cuerpo);
    }

    private char calcularDigitoVerificador(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * multiplicador;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resultado = 11 - (suma % 11);
        return switch (resultado) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resultado);
        };
    }

    private LocalDate parsearFecha(String texto) {
        if (!PATRON_FECHA.matcher(texto).matches()) {
            return null;
        }
        try {
            return LocalDate.parse(texto, FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Set<String> cargarCatalogo() {
        ClassPathResource recurso = new ClassPathResource(ARCHIVO_CATALOGO);
        Set<String> codigos = new HashSet<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            boolean esEncabezado = true;
            while ((linea = br.readLine()) != null) {
                if (esEncabezado) {
                    esEncabezado = false;
                    continue;
                }
                if (!linea.isBlank()) {
                    String[] cols = linea.split(SEPARADOR, -1);
                    codigos.add(cols[0].trim());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Error leyendo recurso CSV: " + recurso.getDescription(), e);
        }
        return Set.copyOf(codigos);
    }
}