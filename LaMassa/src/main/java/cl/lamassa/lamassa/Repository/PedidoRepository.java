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
                codigo, rut_cliente, cantidad, tamano, tipo_masa, tipo_pedido, estado,
                ingrediente, queso_extra, especialidad, borde_relleno, salsa_especial, total
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getCliente().getRut());
            ps.setInt(3, pedido.getCantidad());
            ps.setString(4, pedido.getTamano());
            ps.setString(5, pedido.getTipoMasa());
            ps.setString(7, pedido.getEstado());
            ps.setInt(13, pedido.calcularPrecioTotal());

            if (pedido instanceof PizzaClasica clasica) {
                ps.setString(6, "CLASICA");
                ps.setString(8, clasica.getIngredientePrincipal());
                ps.setInt(9, clasica.getPorcionesQuesoExtra());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.TINYINT);
            } else if (pedido instanceof PizzaGourmet gourmet) {
                ps.setString(6, "GOURMET");
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setString(10, gourmet.getEspecialidadAutor());
                ps.setString(11, gourmet.getBordeRelleno());
                ps.setBoolean(12, gourmet.isSalsaEspecial());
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
                            rs.getString("ingrediente"),
                            rs.getInt("queso_extra")
                    );
                } else {
                    pedido = new PizzaGourmet(
                            codigo, cliente, tamano, masa, cantidad,
                            rs.getString("especialidad"),
                            rs.getString("borde_relleno"),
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