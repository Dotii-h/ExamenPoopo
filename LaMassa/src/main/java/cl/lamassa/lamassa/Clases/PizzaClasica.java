package cl.lamassa.lamassa.Clases;

public class PizzaClasica extends PedidoPizza {
    private String ingredientePrincipal;
    private int porcionesQuesoExtra;

    public PizzaClasica() {
        super();
    }

    public PizzaClasica(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad,
                        String ingredientePrincipal, int porcionesQuesoExtra) {
        super(codigo, cliente, tamano, tipoMasa, cantidad);
        this.ingredientePrincipal = ingredientePrincipal;
        this.porcionesQuesoExtra = porcionesQuesoExtra;
    }

    @Override
    public int calcularPrecioTotal() {
        int subtotalBase = obtenerValorBaseTamano() * getCantidad();
        int extraQueso = porcionesQuesoExtra * 1200;
        return subtotalBase + extraQueso;
    }

    @Override
    public String getTipoPedido() {
        return "Pizza Clásica";
    }

    @Override
    public int calcularTiempoPreparacion() {
        return 12 + (getCantidad() * 2) + porcionesQuesoExtra;
    }

    @Override
    public String generarResumenComanda() {
        return " COMANDA [" + getCodigo() + "] - TU PIZZA CLÁSICA LISTA PARA EL SERVICIO\n" +
                "Tamaño: " + getTamano() + " | Masa: " + getTipoMasa() + " | Cant: " + getCantidad() + "\n" +
                "Ingrediente: " + ingredientePrincipal + " | Queso Extra: " + porcionesQuesoExtra + " porciones\n" +
                "Tiempo estimado: " + calcularTiempoPreparacion() + " min | Estado: " + getEstado() + "\n" +
                "Pizza lista pa hornear jiji juju";
    }

    public String getIngredientePrincipal() { return ingredientePrincipal; }
    public void setIngredientePrincipal(String ingredientePrincipal) { this.ingredientePrincipal = ingredientePrincipal; }

    public int getPorcionesQuesoExtra() { return porcionesQuesoExtra; }
    public void setPorcionesQuesoExtra(int porcionesQuesoExtra) { this.porcionesQuesoExtra = porcionesQuesoExtra; }
}