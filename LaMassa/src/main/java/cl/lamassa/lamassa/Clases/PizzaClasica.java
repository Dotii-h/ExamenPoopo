package cl.lamassa.lamassa.Clases;

public class PizzaClasica extends PedidoPizza {
    private String ingredientePrincipal;


    public PizzaClasica(String codigo, Cliente cliente, String tamano, String tipoMasa, int cantidad,
                        String ingredientePrincipal) {
        super(codigo, cliente, tamano, tipoMasa, cantidad);
        this.ingredientePrincipal = ingredientePrincipal;
    }

    @Override
    public int calcularPrecioTotal() {
        int subtotalBase = obtenerValorBaseTamano() * getCantidad();
        return subtotalBase;
    }

    @Override
    public String getTipoPedido() {
        return "Pizza Clásica";
    }

    @Override
    public int calcularTiempoPreparacion() {
        return 12 + (getCantidad() * 2);
    }

    @Override
    public String generarResumenComanda() {
        return " COMANDA [" + getCodigo() + "] - TU PIZZA CLÁSICA no gourmet pq eres pobre\n" +
                "Tamaño: " + getTamano() + " | Masa: " + getTipoMasa() + " | Cant: " + getCantidad() + "\n" +
                "Ingrediente: " + ingredientePrincipal +
                "Tiempo estimado: " + calcularTiempoPreparacion() + " min | Estado: " + getEstado() + "\n" +
                "Pizza lista pa hornear jiji juju";
    }

    public String getIngredientePrincipal() { return ingredientePrincipal; }
}