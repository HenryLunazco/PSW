package vallegrande.edu.pe.enums;

public enum TipoCliente {
    VIP(0.20),
    REGULAR(0.10),
    OTRO(0.0);

    private final double descuento;

    TipoCliente(double descuento) {
        this.descuento = descuento;
    }

    public double getDescuento() {
        return descuento;
    }
}
