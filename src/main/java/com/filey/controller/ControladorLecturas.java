package com.filey.controller;

import com.filey.data.ReadQuery;
import com.filey.domain.Pago;
import com.filey.domain.Reserva;
import com.filey.ui.VistaListas;
import java.util.List;

public class ControladorLecturas {
    private final ReadQuery readQuery;
    private final VistaListas vista;

    public ControladorLecturas(ReadQuery readQuery, VistaListas vista) {
        this.readQuery = readQuery;
        this.vista = vista;
    }

    public void mostrarListas() {
        vista.mostrarStands(readQuery.listarStands());
        vista.mostrarEditoriales(readQuery.listarEditoriales());
        List<Reserva> reservas = readQuery.listarReservas();
        List<Pago> pagos = readQuery.listarPagos();
        vista.mostrarReservas(reservas);
        vista.mostrarPagos(pagos);
        vista.mostrarEstadoReservaciones(reservas, pagos);
    }

}
