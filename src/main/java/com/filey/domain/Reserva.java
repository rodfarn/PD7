package com.filey.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Reserva {
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final int id;
    private final Stand stand;
    private final Editorial editorial;
    private final LocalDate fechaReserva;
    private final LocalDate fechaVencimiento;
    private final LocalDate fechaLimiteProntoPago;
    private final LocalDate fechaLimiteLiquidacion;
    private final List<Pago> pagos = new ArrayList<>();
    private boolean descuentoAplicado;

    public Reserva(Stand stand, Editorial editorial, LocalDate fecha, Configuracion configuracion) {
        if (stand == null || editorial == null || fecha == null || configuracion == null) {
            throw new IllegalArgumentException("Los datos de la reserva son obligatorios.");
        }
        this.id = 0;
        this.stand = stand;
        this.editorial = editorial;
        this.fechaReserva = fecha;
        this.fechaVencimiento = fecha.plusDays(configuracion.getDiasVigenciaReserva());
        this.fechaLimiteProntoPago = fecha.plusDays(configuracion.getDiasProntoPago());
        this.fechaLimiteLiquidacion = fecha.plusDays(configuracion.getDiasMaximosLiquidacion());
    }

    public Reserva(
            Stand stand,
            Editorial editorial,
            LocalDate fechaReserva,
            LocalDate fechaVencimiento,
            LocalDate fechaLimiteProntoPago,
            LocalDate fechaLimiteLiquidacion) {
        this(0, stand, editorial, fechaReserva, fechaVencimiento,
                fechaLimiteProntoPago, fechaLimiteLiquidacion);
    }

    public Reserva(
            int id,
            Stand stand,
            Editorial editorial,
            LocalDate fechaReserva,
            LocalDate fechaVencimiento,
            LocalDate fechaLimiteProntoPago,
            LocalDate fechaLimiteLiquidacion) {
        if (stand == null || editorial == null || fechaReserva == null
                || fechaVencimiento == null || fechaLimiteProntoPago == null
                || fechaLimiteLiquidacion == null) {
            throw new IllegalArgumentException("Los datos de la reserva son obligatorios.");
        }
        this.id = id;
        this.stand = stand;
        this.editorial = editorial;
        this.fechaReserva = fechaReserva;
        this.fechaVencimiento = fechaVencimiento;
        this.fechaLimiteProntoPago = fechaLimiteProntoPago;
        this.fechaLimiteLiquidacion = fechaLimiteLiquidacion;
    }

    public void registrarPago(BigDecimal importe, LocalDate fecha, Configuracion configuracion) {
        if (importe == null || importe.signum() <= 0) {
            throw new IllegalArgumentException("El importe del pago debe ser mayor que cero.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha del pago es obligatoria.");
        }
        if (fecha.isAfter(fechaLimiteLiquidacion)) {
            throw new IllegalStateException("La fecha máxima para liquidar el stand ya venció.");
        }
        if (pagado().add(importe).compareTo(total(fecha, configuracion)) > 0) {
            throw new IllegalArgumentException("El pago supera el saldo pendiente.");
        }
        pagos.add(new Pago(importe.setScale(2, RoundingMode.HALF_UP), fecha));
        if (!fecha.isAfter(fechaLimiteProntoPago)) {
            descuentoAplicado = true;
        }
    }

    public BigDecimal total(LocalDate fecha, Configuracion configuracion) {
        BigDecimal precio = stand.getPrecio();
        if (descuentoAplicado || !fecha.isAfter(fechaLimiteProntoPago)) {
            BigDecimal descuento = precio
                    .multiply(configuracion.getPorcentajeDescuentoProntoPago())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            return precio.subtract(descuento).setScale(2, RoundingMode.HALF_UP);
        }
        return precio;
    }

    public BigDecimal pagado() {
        BigDecimal totalPagado = BigDecimal.ZERO;
        for (Pago pago : pagos) {
            totalPagado = totalPagado.add(pago.getImporte());
        }
        return totalPagado.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal saldo(LocalDate fecha, Configuracion configuracion) {
        return total(fecha, configuracion).subtract(pagado()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal porcentajePagado(LocalDate fecha, Configuracion configuracion) {
        return pagado()
                .multiply(CIEN)
                .divide(total(fecha, configuracion), 2, RoundingMode.HALF_UP);
    }

    public boolean alcanzaPorcentajeMinimo(LocalDate fecha, Configuracion configuracion) {
        return porcentajePagado(fecha, configuracion)
                .compareTo(configuracion.getPorcentajeMinimoOcupado()) >= 0;
    }

    public Stand getStand() {
        return stand;
    }

    public int getId() {
        return id;
    }

    public Editorial getEditorial() {
        return editorial;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public LocalDate getFechaLimiteProntoPago() {
        return fechaLimiteProntoPago;
    }

    public LocalDate getFechaLimiteLiquidacion() {
        return fechaLimiteLiquidacion;
    }

    public List<Pago> getPagos() {
        return new ArrayList<>(pagos);
    }
}
