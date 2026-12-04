package cl.lamassa.lamassa.Repository;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Clases.PedidoPizza;
import cl.lamassa.lamassa.Clases.PizzaClasica;
import cl.lamassa.lamassa.Clases.PizzaGourmet;
import cl.lamassa.lamassa.Conexion.ConexionBD;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoRepository {

    private final ConexionBD conexionBD = new ConexionBD();

    public void guardar(PedidoPizza pedido) throws SQLException {
        String sql = """
            INSERT INTO pedidos (
                codigo, rut_cliente, tipo_pedido, tamano, tipo_masa, cantidad, estado,
                precio_total, tiempo_preparacion, ingrediente_principal, porciones_queso_extra,
                especialidad_autor, salsa_especial
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getCliente().getRut());
            ps.setString(4, pedido.getTamano());
            ps.setString(5, pedido.getTipoMasa());
            ps.setInt(6, pedido.getCantidad());
            ps.setString(7, pedido.getEstado());
            ps.setInt(8, pedido.calcularPrecioTotal());
            ps.setInt(9, pedido.calcularTiempoPreparacion());

            if (pedido instanceof PizzaClasica clasica) {
                ps.setString(3, "CLASICA");
                ps.setString(10, clasica.getIngredientePrincipal());
                ps.setInt(11, clasica.getPorcionesQuesoExtra());
                ps.setNull(12, Types.VARCHAR);
                ps.setBoolean(13, false);
            } else if (pedido instanceof PizzaGourmet gourmet) {
                ps.setString(3, "GOURMET");
                ps.setNull(10, Types.VARCHAR);
                ps.setInt(11, 0);
                ps.setString(12, gourmet.getEspecialidadAutor());
                ps.setBoolean(13, gourmet.isSalsaEspecial());
            }

            ps.executeUpdate();
        }
    }

    public List<PedidoPizza> listarTodos() throws SQLException {
        List<PedidoPizza> lista = new ArrayList<>();
        String sql = """
            SELECT p.*, c.nombre_completo, c.telefono, c.direccion_entrega
            FROM pedidos p
            INNER JOIN clientes c ON p.rut_cliente = c.rut
            """;

        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("direccion_entrega")
                );

                String codigo = rs.getString("codigo");
                String tamano = rs.getString("tamano");
                String masa = rs.getString("tipo_masa");
                int cantidad = rs.getInt("cantidad");
                String tipo = rs.getString("tipo_pedido");

                PedidoPizza pedido;
                if ("CLASICA".equalsIgnoreCase(tipo)) {
                    pedido = new PizzaClasica(
                            codigo, cliente, tamano, masa, cantidad,
                            rs.getString("ingrediente_principal"),
                            rs.getInt("porciones_queso_extra")
                    );
                } else {
                    pedido = new PizzaGourmet(
                            codigo, cliente, tamano, masa, cantidad,
                            rs.getString("especialidad_autor"),
                            rs.getBoolean("salsa_especial")
                    );
                }
                pedido.setEstado(rs.getString("estado"));
                lista.add(pedido);
            }
        }
        return lista;
    }

    public void actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE codigo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            ps.executeUpdate();
        }
    }
}