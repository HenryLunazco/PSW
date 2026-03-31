package service;

import org.junit.jupiter.api.Test;
import vallegrande.edu.pe.enums.TipoCliente;
import vallegrande.edu.pe.service.PedidoService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class PedidoServiceTest {

    @Test
    public void testClienteVIP() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(100, 2, TipoCliente.VIP);
        assertEquals(160, total);
    }

    @Test
    public void testClienteRegular() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(100, 2, TipoCliente.REGULAR);
        assertEquals(180, total);
    }

    @Test
    public void testSinDescuento() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(100, 2, TipoCliente.OTRO);
        assertEquals(200, total);
    }

    @Test
    public void testDescuentoAdicional() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(100, 6, TipoCliente.REGULAR);
        assertEquals(520, total);
    }

    @Test
    public void testTotalExactamente500() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(500, 1, TipoCliente.OTRO);
        assertEquals(500, total);
    }

    @Test
    public void testTotalLigeramenteMasDe500() {
        PedidoService service = new PedidoService();
        double total = service.calcularTotal(501, 1, TipoCliente.OTRO);
        assertEquals(481, total);
    }

    @Test
    public void testErrorPrecioNegativo() {
        PedidoService service = new PedidoService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.calcularTotal(-100, 2, TipoCliente.VIP);
        });
    }

    @Test
    public void testErrorCantidadNegativa() {
        PedidoService service = new PedidoService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.calcularTotal(100, -2, TipoCliente.VIP);
        });
    }

    @Test
    public void testErrorTipoClienteNull() {
        PedidoService service = new PedidoService();
        assertThrows(IllegalArgumentException.class, () -> {
            service.calcularTotal(100, 2, null);
        });
    }
}