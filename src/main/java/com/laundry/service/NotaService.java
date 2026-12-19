package com.laundry.service;

import com.laundry.model.DetalleNota;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class NotaService {

    public static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Suma 2 días hábiles (lunes a sábado, saltando domingos).
     * Hora de entrega: 15:00 si es L-V, 12:00 si es sábado.
      */
    public static LocalDateTime calcularFechaEntregaPrometida(LocalDate fechaRecepcion) {
        LocalDate fecha = fechaRecepcion;
        int diasHabilesSumados = 0;

        while (diasHabilesSumados < 2) {
            fecha = fecha.plusDays(1);
            if (fecha.getDayOfWeek() != DayOfWeek.SUNDAY) {
                diasHabilesSumados++;
            }
        }

        LocalTime hora = (fecha.getDayOfWeek() == DayOfWeek.SATURDAY)
                ? LocalTime.of(12, 0)
                : LocalTime.of(15, 0);

        return LocalDateTime.of(fecha, hora);
    }

    public static String fechaHoraActualTexto() {
        return LocalDateTime.now().format(FORMATO_FECHA_HORA);
    }

    public static double redondearAPeso(double valor) {
        return Math.round(valor);
    }

    public static double redondearDosDecimales(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static double calcularTotal(List<DetalleNota> detalles) {
        double suma = 0.0;
        for (DetalleNota d : detalles) {
            double sub = redondearDosDecimales(d.getCantidad() * d.getPrecioUnitario());
            d.setSubtotal(sub);
            suma += sub;
        }
        return redondearAPeso(suma);
    }

    public static double calcularResta(double total, double aCuenta) {
        double resta = redondearAPeso(total - aCuenta);
        return Math.max(0.0, resta);
    }
}
