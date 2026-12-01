package cl.lamassa.lamassa.Clases;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String direccionEntrega;

    public Cliente() {
    }

    // Constructor de la clase

    public Cliente(String rut, String nombreCompleto, String telefono, String direccionEntrega) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.direccionEntrega = direccionEntrega;
    }

    // Tambien los getters y setters

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    // metodo, Hasta ahora solo este que es el toString que es un metodo nativo de java

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}

