package cl.lamassa.lamassa.Repository;

import cl.lamassa.lamassa.Clases.Cliente;
import cl.lamassa.lamassa.Clases.ComboPromocional;
import cl.lamassa.lamassa.Clases.PedidoPizza;
import cl.lamassa.lamassa.Clases.PizzaClasica;
import cl.lamassa.lamassa.Clases.PizzaGourmet;
import cl.lamassa.lamassa.Conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoRepository {

    private final ConexionBD conexionBD;

    public PedidoRepository() {
        this.conexionBD = new ConexionBD();
    }

    public boolean guardar(PedidoPizza pedido) throws SQLException {
        String sql = "INSERT INTO pedidos (codigo, rut_cliente, tipo_pedido, tamano, tipo_masa, cantidad, estado, " +
                "precio_total, tiempo_preparacion, ingrediente_principal, porciones_queso_extra, " +
                "especialidad_autor, borde_relleno, salsa_especial, bebida_incluida, acompanamiento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getCliente().getRut());
            ps.setString(3, pedido.getTipoPedido());
            ps.setString(4, pedido.getTamano());
            ps.setString(5, pedido.getTipoMasa());
            ps.setInt(6, pedido.getCantidad());
            ps.setString(7, pedido.getEstado());
            ps.setInt(8, pedido.calcularPrecioTotal());
            ps.setInt(9, pedido.calcularTiempoPreparacion());

            // Limpiar campos específicos por defecto
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.INTEGER);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.VARCHAR);
            ps.setNull(14, Types.TINYINT);
            ps.setNull(15, Types.VARCHAR);
            ps.setNull(16, Types.VARCHAR);

            if (pedido instanceof PizzaClasica clasica) {
                ps.setString(10, clasica.getIngredientePrincipal());
                ps.setInt(11, clasica.getPorcionesQuesoExtra());
            } else if (pedido instanceof PizzaGourmet gourmet) {
                ps.setString(12, gourmet.getEspecialidadAutor());
                ps.setString(13, gourmet.getBordeRelleno());
                ps.setBoolean(14, gourmet.isSalsaEspecial());
            } else if (pedido instanceof ComboPromocional combo) {
                ps.setString(15, combo.getBebidaIncluida());
                ps.setString(16, combo.getAcompanamiento());
            }

            return ps.executeUpdate() > 0;
        }
    }

    public List<PedidoPizza> listarTodos() throws SQLException {
        List<PedidoPizza> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre_completo, c.telefono, c.direccion_entrega " +
                "FROM pedidos p " +
                "INNER JOIN clientes c ON p.rut_cliente = c.rut " +
                "ORDER BY p.codigo ASC";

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
                String tipoPedido = rs.getString("tipo_pedido");
                String tamano = rs.getString("tamano");
                String tipoMasa = rs.getString("tipo_masa");
                int cantidad = rs.getInt("cantidad");
                String estado = rs.getString("estado");

                PedidoPizza pedido = switch (tipoPedido) {
                    case "Pizza Clásica" -> new PizzaClasica(
                            codigo, cliente, tamano, tipoMasa, cantidad,
                            rs.getString("ingrediente_principal"),
                            rs.getInt("porciones_queso_extra")
                    );
                    case "Pizza Gourmet" -> new PizzaGourmet(
                            codigo, cliente, tamano, tipoMasa, cantidad,
                            rs.getString("especialidad_autor"),
                            rs.getString("borde_relleno"),
                            rs.getBoolean("salsa_especial")
                    );
                    case "Combo Promocional" -> new ComboPromocional(
                            codigo, cliente, tamano, tipoMasa, cantidad,
                            rs.getString("bebida_incluida"),
                            rs.getString("acompanamiento")
                    );
                    default -> null;
                };

                if (pedido != null) {
                    pedido.setEstado(estado);
                    lista.add(pedido);
                }
            }
        }
        return lista;
    }

    public boolean actualizarEstado(String codigo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE codigo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM pedidos WHERE codigo = ?";
        try (Connection conn = conexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        }
    }
}