package cl.lamassa.lamassa.Clases;

public class ComboPromocional extends PedidoPizza {
    private String bebidaIncluida;
    private String acompanamiento;

    public ComboPromocional() {
        super();
    }

    public ComboPromocional(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad,
                            String bebidaIncluida, String acompanamiento) {
        super(codigo, cliente, tamano, tipoMasa, cantidad);
        this.bebidaIncluida = bebidaIncluida;
        this.acompanamiento = acompanamiento;
    }

    @Override
    public int calcularPrecioTotal() {
        int subtotal = (obtenerValorBaseTamano() * getCantidad()) + 2500;
        return (int) Math.round(subtotal * 0.85);
    }

    @Override
    public String getTipoPedido() {
        return "Combo Promocional";
    }

    @Override
    public int calcularTiempoPreparacion() {
        return 15 + (getCantidad() * 2);
    }

    @Override
    public String generarResumenComanda() {
        return "🎉 COMANDA [" + getCodigo() + "] - COMBO PROMOCIONAL\n" +
                "Tamaño: " + getTamano() + " | Masa: " + getTipoMasa() + " | Cant: " + getCantidad() + "\n" +
                "Bebida: " + bebidaIncluida + " | Acompañamiento: " + acompanamiento + " (15% desc. aplicado)\n" +
                "Tiempo estimado: " + calcularTiempoPreparacion() + " min | Estado: " + getEstado() + "\n" +
                "👉 ¡Combo listo para preparar y despachar!";
    }

    public String getBebidaIncluida() { return bebidaIncluida; }
    public void setBebidaIncluida(String bebidaIncluida) { this.bebidaIncluida = bebidaIncluida; }

    public String getAcompanamiento() { return acompanamiento; }
    public void setAcompanamiento(String acompanamiento) { this.acompanamiento = acompanamiento; }
}