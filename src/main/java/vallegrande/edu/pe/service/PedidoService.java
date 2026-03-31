package vallegrande.edu.pe.service;

import vallegrande.edu.pe.enums.TipoCliente;

public class PedidoService {

    private static final double UMBRAL_DESCUENTO_ADICIONAL = 500.0;
    private static final double DESCUENTO_ADICIONAL = 20.0;

    public double calcularTotal(double precio, int cantidad, TipoCliente tipoCliente) {
        validarEntradas(precio, cantidad, tipoCliente);

        double subtotal = precio * cantidad;
        double totalConDescuentoCliente = aplicarDescuentoPorCliente(subtotal, tipoCliente);
        
        return aplicarDescuentoAdicional(totalConDescuentoCliente);
    }

    private void validarEntradas(double precio, int cantidad, TipoCliente tipoCliente) {
        if (precio < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad no puede ser negativa");
        }
        if (tipoCliente == null) {
            throw new IllegalArgumentException("El tipo de cliente no puede ser nulo");
        }
    }

    private double aplicarDescuentoPorCliente(double subtotal, TipoCliente tipoCliente) {
        return subtotal * (1 - tipoCliente.getDescuento());
    }

    private double aplicarDescuentoAdicional(double total) {
        if (total > UMBRAL_DESCUENTO_ADICIONAL) {
            return total - DESCUENTO_ADICIONAL;
        }
        return total;
    }
}