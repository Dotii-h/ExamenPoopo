package cl.lamassa.lamassa.Clases;

public class PizzaGourmet extends PedidoPizza {
    private String especialidadAutor;
    private boolean salsaEspecial;

    public PizzaGourmet(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad,
                        String especialidadAutor, boolean salsaEspecial) {
        super(codigo, cliente, tamano, tipoMasa, cantidad);
        this.especialidadAutor = especialidadAutor;
        this.salsaEspecial = salsaEspecial;
    }

    @Override
    public int calcularPrecioTotal() {
        int subtotalBase = obtenerValorBaseTamano() * getCantidad();
        int recargoEspecialidad = 3500;
        int recargoSalsa = salsaEspecial ? 1000 : 0;
        return subtotalBase + recargoEspecialidad + recargoSalsa;
    }

    @Override
    public String getTipoPedido() {
        return "Pizza Gourmet";
    }

    @Override
    public int calcularTiempoPreparacion() {
        int tiempo = 16 + (getCantidad() * 3);
        return tiempo;
    }

    @Override
    public String generarResumenComanda() {
        return "COMANDA [" + getCodigo() + "] - OE LA PIZZA GOURMET LISTA A LA ITALIANI\n" +
                "Tamaño: " + getTamano() + " | Masa: " + getTipoMasa() + " | Cant: " + getCantidad() + "\n" +
                "Especialidad: " + especialidadAutor +
                " | Salsa Especial: " + (salsaEspecial ? "Sí" : "No") + "\n" +
                "Tiempo estimado: " + calcularTiempoPreparacion() + " min | Estado: " + getEstado() + "\n" +
                "MIAJAJAJA ";
    }

    public String getEspecialidadAutor() { return especialidadAutor; }
    public boolean isSalsaEspecial() { return salsaEspecial; }

}