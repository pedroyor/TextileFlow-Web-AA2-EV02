package textileflow.modelo;

public class DetallePedido {
    private final int idPedido;
    private final String idVariante;
    private final int cantidad;

    public DetallePedido(int idPedido, String idVariante, int cantidad) {
        this.idPedido = idPedido;
        this.idVariante = idVariante;
        this.cantidad = cantidad;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public String getIdVariante() {
        return idVariante;
    }

    public int getCantidad() {
        return cantidad;
    }
}