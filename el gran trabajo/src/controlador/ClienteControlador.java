package controlador;

import dao.ClienteDAO;
import java.util.List;
import modelo.Cliente;

public class ClienteControlador {

    private final ClienteDAO dao = new ClienteDAO();

    public String validar(Cliente c) {
        if (c.getNombre() == null || c.getNombre().trim().isEmpty()) {
            return "El nombre es obligatorio.";
        }
        if (c.getApellidos() == null || c.getApellidos().trim().isEmpty()) {
            return "Los apellidos son obligatorios.";
        }
        if (c.getTelefono() == null || c.getTelefono().trim().isEmpty()) {
            return "El telefono es obligatorio.";
        }
        if (!c.getTelefono().trim().matches("\\d{7,15}")) {
            return "El telefono debe contener solo numeros (7 a 15 digitos).";
        }
        if (c.getCorreo() == null || c.getCorreo().trim().isEmpty()
                || !c.getCorreo().trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            return "Escribe un correo electronico valido.";
        }
        if (c.getTipoCliente() == null) {
            return "Selecciona el tipo de cliente.";
        }
        Cliente existente = dao.buscarPorCorreo(c.getCorreo().trim());
        if (existente != null && existente.getIdCliente() != c.getIdCliente()) {
            return "Ya existe un cliente registrado con ese correo.";
        }
        return null;
    }

    public boolean guardar(Cliente c) {
        if (c.getIdCliente() == 0) {
            return dao.insertar(c);
        }
        return dao.actualizar(c);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Cliente> listar() {
        return dao.listar();
    }

    public List<Cliente> buscar(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return dao.listar();
        }
        return dao.buscarPorNombre(texto.trim());
    }

    public Cliente buscarPorId(int id) {
        return dao.buscarPorId(id);
    }
}
