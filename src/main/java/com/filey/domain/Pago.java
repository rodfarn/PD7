package com.filey.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public class Pago {
    private final int id;
    private final int reservaId;
    private final BigDecimal importe;
    private final LocalDate fecha;

    public Pago(BigDecimal importe, LocalDate fecha) {
        this(0, 0, importe, fecha);
    }

    public Pago(int id, int reservaId, BigDecimal importe, LocalDate fecha) {
        if (id < 0 || reservaId < 0) {
            throw new IllegalArgumentException("Los identificadores del pago no pueden ser negativos.");
        }
        if (importe == null || importe.signum() <= 0) {
            throw new IllegalArgumentException("El importe del pago debe ser mayor que cero.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del pago es obligatoria.");
        }
        this.id = id;
        this.reservaId = reservaId;
        this.importe = importe.setScale(2, RoundingMode.HALF_UP);
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public int getReservaId() {
        return reservaId;
    }

    public BigDecimal getImporte() {
        return importe;
    }

    public LocalDate getFecha() {
        return fecha;
    }
}
