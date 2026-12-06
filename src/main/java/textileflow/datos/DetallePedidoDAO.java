package textileflow.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import textileflow.modelo.DetallePedido;

public class DetallePedidoDAO {
    public void registrar(DetallePedido detalle) throws SQLException {
        String sql = "INSERT INTO detallepedido (id_pedido, id_variante, cantidad) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, detalle.getIdPedido());
            consulta.setString(2, detalle.getIdVariante());
            consulta.setInt(3, detalle.getCantidad());
            consulta.executeUpdate();
        }
    }

    public List<DetallePedido> consultarPorPedido(int idPedido) throws SQLException {
        String sql = "SELECT id_variante, cantidad FROM detallepedido WHERE id_pedido = ? ORDER BY id_variante";
        List<DetallePedido> detalles = new ArrayList<>();

        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idPedido);

            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    detalles.add(new DetallePedido(
                        idPedido, resultado.getString("id_variante"), resultado.getInt("cantidad")
                    ));
                }
            }
        }

        return detalles;
    }

    public boolean actualizar(DetallePedido detalle) throws SQLException {
        String sql = "UPDATE detallepedido SET cantidad = ? WHERE id_pedido = ? AND id_variante = ?";

        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, detalle.getCantidad());
            consulta.setInt(2, detalle.getIdPedido());
            consulta.setString(3, detalle.getIdVariante());
            return consulta.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idPedido, String idVariante) throws SQLException {
        String sql = "DELETE FROM detallepedido WHERE id_pedido = ? AND id_variante = ?";

        try (Connection conexion = ConexionBD.abrir();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setInt(1, idPedido);
            consulta.setString(2, idVariante);
            return consulta.executeUpdate() > 0;
        }
    }
}