package cl.lamassa.lamassa.Clases;

public abstract class PedidoPizza implements Comandable {
    private String codigo;
    private Cliente cliente;
    private String tamano;
    private String tipoMasa;
    private int cantidad;
    private String estado;

    public PedidoPizza() {
        this.estado = "Recibido";
    }

    public PedidoPizza(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.tamano = tamano;
        this.tipoMasa = tipoMasa;
        this.cantidad = cantidad;
        this.estado = "Recibido";
    }

    protected int obtenerValorBaseTamano() {
        return switch (tamano) {
            case "Personal" -> 6000;
            case "Mediana" -> 9500;
            case "Familiar" -> 13000;
            default -> 0;
        };
    }

    public abstract int calcularPrecioTotal();

    public abstract String getTipoPedido();

    public String obtenerDetallePrecio() {
        return "$" + calcularPrecioTotal();
    }

    public String obtenerDetallePrecio(boolean incluirUnidades) {
        if (incluirUnidades) {
            return "$" + calcularPrecioTotal() + " (" + cantidad + " unid. - Tamaño " + tamano + ")";
        }
        return obtenerDetallePrecio();
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public String getTamano() { return tamano; }
    public void setTamano(String tamano) { this.tamano = tamano; }

    public String getTipoMasa() { return tipoMasa; }
    public void setTipoMasa(String tipoMasa) { this.tipoMasa = tipoMasa; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}