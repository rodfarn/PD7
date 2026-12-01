package com.filey.ui;

import com.filey.domain.Editorial;
import com.filey.domain.Pago;
import com.filey.domain.Reserva;
import com.filey.domain.Stand;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VistaListas {
    public void mostrarConexion(String url) {
        System.out.println("Conexión a la base de datos establecida: " + url);
    }

    public void mostrarStands(List<Stand> stands) {
        System.out.println("\n--- Tabla STAND ---");
        for (Stand stand : stands) {
            System.out.println(stand.getIdentificador() + " | " + stand.getEstado()
                    + " | " + stand.metrosCuadrados() + " m² | $" + stand.getPrecio());
        }
    }

    public void mostrarEditoriales(List<Editorial> editoriales) {
        System.out.println("\n--- Tabla EDITORIAL ---");
        for (Editorial editorial : editoriales) {
            System.out.println(editorial.getId() + " | " + editorial.getNombre()
                    + " | " + editorial.getContacto());
        }
    }

    public void mostrarReservas(List<Reserva> reservas) {
        System.out.println("\n--- Tabla RESERVA ---");
        for (Reserva reserva : reservas) {
            System.out.println(reserva.getId() + " | " + reserva.getStand().getIdentificador()
                    + " | Editorial: " + reserva.getEditorial().getNombre()
                    + " | Fecha: " + reserva.getFechaReserva()
                    + " | Vence: " + reserva.getFechaVencimiento());
        }
    }

    public void mostrarPagos(List<Pago> pagos) {
        System.out.println("\n--- Tabla PAGO ---");
        for (Pago pago : pagos) {
            System.out.println(pago.getId() + " | Reserva: " + pago.getReservaId()
                    + " | $" + pago.getImporte() + " | " + pago.getFecha());
        }
    }

    public void mostrarEstadoReservaciones(List<Reserva> reservas, List<Pago> pagos) {
        Map<Integer, BigDecimal> totalPagadoPorReserva = new HashMap<>();
        for (Pago pago : pagos) {
            BigDecimal acumulado = totalPagadoPorReserva.getOrDefault(
                    pago.getReservaId(), BigDecimal.ZERO);
            totalPagadoPorReserva.put(pago.getReservaId(), acumulado.add(pago.getImporte()));
        }

        System.out.println("\n--- Editoriales con reservación liquidada ---");
        boolean hayLiquidadas = false;
        for (Reserva reserva : reservas) {
            BigDecimal pagado = totalPagadoPorReserva.getOrDefault(
                    reserva.getId(), BigDecimal.ZERO);
            if (pagado.compareTo(reserva.getStand().getPrecio()) >= 0) {
                mostrarResumenReserva(reserva, pagado, BigDecimal.ZERO);
                hayLiquidadas = true;
            }
        }
        if (!hayLiquidadas) {
            System.out.println("No hay reservaciones liquidadas.");
        }

        System.out.println("\n--- Saldo pendiente de reservaciones ---");
        boolean hayPendientes = false;
        for (Reserva reserva : reservas) {
            BigDecimal pagado = totalPagadoPorReserva.getOrDefault(
                    reserva.getId(), BigDecimal.ZERO);
            BigDecimal saldo = reserva.getStand().getPrecio().subtract(pagado);
            if (saldo.signum() > 0) {
                mostrarResumenReserva(reserva, pagado, saldo);
                hayPendientes = true;
            }
        }
        if (!hayPendientes) {
            System.out.println("No hay saldos pendientes.");
        }
    }

    private void mostrarResumenReserva(Reserva reserva, BigDecimal pagado, BigDecimal saldo) {
        System.out.printf(
                "Reserva %d | Editorial: %s | Stand: %s | Total: $%s | Pagado: $%s | Saldo: $%s%n",
                reserva.getId(), reserva.getEditorial().getNombre(),
                reserva.getStand().getIdentificador(), reserva.getStand().getPrecio(), pagado, saldo);
    }

    public void mostrarError(String mensaje) {
        System.out.println("Error al leer la base de datos: " + mensaje);
    }
}
