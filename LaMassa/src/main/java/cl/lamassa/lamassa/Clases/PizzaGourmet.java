package cl.lamassa.lamassa.Clases;

public class PizzaGourmet extends PedidoPizza {
    private String especialidadAutor;
    private String bordeRelleno;
    private boolean salsaEspecial;

    public PizzaGourmet() {
        super();
    }

    public PizzaGourmet(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad,
                        String especialidadAutor, String bordeRelleno, boolean salsaEspecial) {
        super(codigo, cliente, tamano, tipoMasa, cantidad);
        this.especialidadAutor = especialidadAutor;
        this.bordeRelleno = bordeRelleno;
        this.salsaEspecial = salsaEspecial;
    }

    @Override
    public int calcularPrecioTotal() {
        int subtotalBase = obtenerValorBaseTamano() * getCantidad();
        int recargoEspecialidad = 3500;
        int recargoBorde = (!"Sin relleno".equalsIgnoreCase(bordeRelleno)) ? 2000 : 0;
        int recargoSalsa = salsaEspecial ? 1000 : 0;
        return subtotalBase + recargoEspecialidad + recargoBorde + recargoSalsa;
    }

    @Override
    public String getTipoPedido() {
        return "Pizza Gourmet";
    }

    @Override
    public int calcularTiempoPreparacion() {
        int tiempo = 16 + (getCantidad() * 3);
        if (!"Sin relleno".equalsIgnoreCase(bordeRelleno)) {
            tiempo += 3;
        }
        return tiempo;
    }

    @Override
    public String generarResumenComanda() {
        return "✨ COMANDA [" + getCodigo() + "] - PIZZA GOURMET\n" +
                "Tamaño: " + getTamano() + " | Masa: " + getTipoMasa() + " | Cant: " + getCantidad() + "\n" +
                "Especialidad: " + especialidadAutor + " | Borde: " + bordeRelleno +
                " | Salsa Especial: " + (salsaEspecial ? "Sí" : "No") + "\n" +
                "Tiempo estimado: " + calcularTiempoPreparacion() + " min | Estado: " + getEstado() + "\n" +
                "👉 ¡Marchando especialidad de autor a cocina!";
    }

    public String getEspecialidadAutor() { return especialidadAutor; }
    public void setEspecialidadAutor(String especialidadAutor) { this.especialidadAutor = especialidadAutor; }

    public String getBordeRelleno() { return bordeRelleno; }
    public void setBordeRelleno(String bordeRelleno) { this.bordeRelleno = bordeRelleno; }

    public boolean isSalsaEspecial() { return salsaEspecial; }
    public void setSalsaEspecial(boolean salsaEspecial) { this.salsaEspecial = salsaEspecial; }
}