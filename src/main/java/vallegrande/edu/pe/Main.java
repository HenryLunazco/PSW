package vallegrande.edu.pe;

import vallegrande.edu.pe.enums.TipoCliente;
import vallegrande.edu.pe.service.PedidoService;

public class Main {
    public static void main(String[] args) {
        PedidoService service = new PedidoService();

        try {
            double totalVIP = service.calcularTotal(100.0, 10, TipoCliente.VIP);
            System.out.println("Total para cliente VIP (100 * 10 con desc. 20% y -20): " + totalVIP);

            double totalRegular = service.calcularTotal(20.0, 5, TipoCliente.REGULAR);
            System.out.println("Total para cliente REGULAR (20 * 5 con desc. 10%): " + totalRegular);

            // Intento de entrada inválida
            service.calcularTotal(-10.0, 1, TipoCliente.OTRO);
        } catch (IllegalArgumentException e) {
            System.err.println("Error esperado: " + e.getMessage());
        }
    }
}