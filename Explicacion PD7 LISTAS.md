### Listas de reservaciones liquidadas y saldos pendientes

Al ejecutar el programa, `Main.main()` establece la conexión con la base de datos, inicializa las tablas y carga los datos de ejemplo. Después, `ControladorLecturas.mostrarListas()` consulta y presenta la información en la terminal.

Para obtener los datos, `ControladorLecturas.mostrarListas()` utiliza `ReadQuery.listarReservas()` y `ReadQuery.listarPagos()`. Luego envía ambas listas a `VistaListas`, que se encarga de mostrar las tablas y preparar los resúmenes de pago.

El método `VistaListas.mostrarEstadoReservaciones()` suma los pagos asociados a cada reserva y compara el total pagado con el precio del stand. Según el resultado, muestra las reservas en una de estas dos listas:

- **Reservaciones liquidadas:** el total pagado cubre el precio del stand.
- **Saldos pendientes:** queda un importe por pagar.

Cada registro incluye el ID de la reserva, la editorial, el stand, el total, el importe pagado y el saldo. El método `mostrarResumenReserva()` imprime esos datos. Si una lista no tiene registros, se muestra un mensaje indicándolo.

Los cambios principales están en `ControladorLecturas` y `VistaListas`. También participan `ReadQuery`, que consulta la base de datos, y las entidades `Reserva`, `Pago` y `Stand`, cuyos datos se utilizan para generar los resúmenes.
