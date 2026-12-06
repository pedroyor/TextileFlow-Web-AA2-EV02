package textileflow.web;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import textileflow.datos.DetallePedidoDAO;

@WebServlet("/detalles")
public class DetallePedidoServlet extends HttpServlet {
    private final DetallePedidoDAO dao = new DetallePedidoDAO();

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException error) {
            throw new ServletException("Falta MySQL Connector/J.", error);
        }
    }

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        var sesion = solicitud.getSession();
        if (sesion.getAttribute("tokenFormulario") == null) {
            sesion.setAttribute("tokenFormulario", java.util.UUID.randomUUID().toString());
        }

        Object aviso = sesion.getAttribute("aviso");
        sesion.removeAttribute("aviso");
        solicitud.setAttribute("mensaje", aviso);

        String numero = solicitud.getParameter("pedido");

        if (numero != null) {
            try {
                int pedido = Integer.parseInt(numero.trim());
                if (pedido <= 0) {
                    throw new NumberFormatException();
                }
                solicitud.setAttribute("pedido", pedido);
                solicitud.setAttribute("detalles", dao.consultarPorPedido(pedido));
            } catch (NumberFormatException error) {
                solicitud.setAttribute("mensaje", "Escribe un número de pedido válido.");
            } catch (SQLException error) {
                log("Error al consultar el pedido", error);
                solicitud.setAttribute("mensaje", "No se pudo consultar MySQL. Revisa la terminal de Tomcat.");
            }
        }

        solicitud.getRequestDispatcher("/index.jsp").forward(solicitud, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws IOException {
        solicitud.setCharacterEncoding("UTF-8");
        var sesion = solicitud.getSession(false);
        String token = solicitud.getParameter("token");

        if (sesion == null || token == null || !token.equals(sesion.getAttribute("tokenFormulario"))) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Vuelve a abrir el formulario.");
            return;
        }

        int pedido = 0;
        String aviso;
        try {
            pedido = enteroPositivo(solicitud.getParameter("pedido"), "El número de pedido");
            String variante = solicitud.getParameter("variante");
            if (variante == null || variante.isBlank() || variante.trim().length() > 10) {
                throw new IllegalArgumentException("Escribe un código de variante de 1 a 10 caracteres.");
            }
            variante = variante.trim();

            String accion = solicitud.getParameter("accion");
            if ("eliminar".equals(accion)) {
                aviso = dao.eliminar(pedido, variante) ? "Detalle eliminado." : "No se encontró el detalle.";
            } else if ("registrar".equals(accion) || "actualizar".equals(accion)) {
                int cantidad = enteroPositivo(solicitud.getParameter("cantidad"), "La cantidad");
                var detalle = new textileflow.modelo.DetallePedido(pedido, variante, cantidad);
                if ("registrar".equals(accion)) {
                    dao.registrar(detalle);
                    aviso = "Detalle registrado.";
                } else {
                    aviso = dao.actualizar(detalle) ? "Cantidad actualizada." : "No se encontró el detalle.";
                }
            } else {
                aviso = "La operación no es válida.";
            }
        } catch (IllegalArgumentException error) {
            aviso = error.getMessage();
        } catch (SQLException error) {
            aviso = switch (error.getErrorCode()) {
                case 1062 -> "Esa variante ya está registrada en este pedido.";
                case 1452 -> "El pedido o la variante no existe.";
                default -> {
                    log("Error al modificar el detalle", error);
                    yield "No se pudo guardar el cambio. Revisa la terminal de Tomcat.";
                }
            };
        }

        sesion.setAttribute("aviso", aviso);
        String ruta = solicitud.getContextPath() + "/detalles";
        if (pedido > 0) {
            ruta += "?pedido=" + pedido;
        }
        respuesta.setStatus(HttpServletResponse.SC_SEE_OTHER);
        respuesta.setHeader("Location", respuesta.encodeRedirectURL(ruta));
    }

    private int enteroPositivo(String texto, String campo) {
        try {
            int numero = Integer.parseInt(texto);
            if (numero > 0) {
                return numero;
            }
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(campo + " debe ser un entero mayor que cero.");
        }
        throw new IllegalArgumentException(campo + " debe ser un entero mayor que cero.");
    }
}