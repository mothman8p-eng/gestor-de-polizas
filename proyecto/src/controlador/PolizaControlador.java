package controlador;

import dao.CatalogoDAO;
import dao.ClienteDAO;
import dao.PolizaDAO;
import dao.VehiculoDAO;
import java.util.List;
import modelo.Aseguradora;
import modelo.Cliente;
import modelo.Poliza;
import modelo.Vehiculo;

public class PolizaControlador {

    private final PolizaDAO dao = new PolizaDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final VehiculoDAO vehiculoDao = new VehiculoDAO();
    private final CatalogoDAO catalogoDao = new CatalogoDAO();

    public String validar(Poliza p) {
        if (p.getCliente() == null) {
            return "Selecciona el cliente titular de la poliza.";
        }
        if (p.getVehiculo() != null
                && p.getVehiculo().getIdCliente() != p.getCliente().getIdCliente()) {
            return "El vehiculo seleccionado no pertenece al cliente titular.";
        }
        if (p.getAseguradora() == null) {
            return "Selecciona la aseguradora.";
        }
        if (p.getNumeroPoliza() == null || p.getNumeroPoliza().trim().isEmpty()) {
            return "El numero de poliza es obligatorio.";
        }
        if (p.getFechaInicio() == null || p.getFechaVencimiento() == null) {
            return "Las fechas de inicio y vencimiento son obligatorias (formato aaaa-mm-dd).";
        }
        if (!p.getFechaVencimiento().after(p.getFechaInicio())) {
            return "La fecha de vencimiento debe ser mayor que la fecha de inicio.";
        }
        if (Double.isNaN(p.getPrima())) {
            return "Ingresa un monto valido para la prima.";
        }
        if (p.getPrima() <= 0) {
            return "La prima debe ser mayor a 0.";
        }
        Poliza otra = dao.buscarPorNumero(p.getNumeroPoliza().trim());
        if (otra != null && otra.getIdPoliza() != p.getIdPoliza()) {
            return "Ya existe una poliza con ese numero.";
        }
        return null;
    }

    public boolean guardar(Poliza p) {
        String estado = p.getEstado();
        if (!"CANCELADA".equals(estado) && !"RENOVADA".equals(estado)) {
            p.setEstado(p.calcularEstado());
        }
        if (p.getIdPoliza() == 0) {
            return dao.insertar(p);
        }
        return dao.actualizar(p);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Poliza> listar() {
        return dao.listar();
    }

    public List<Poliza> listarPorCliente(int idCliente) {
        return dao.listarPorCliente(idCliente);
    }

    public List<Poliza> listarProximasAVencer() {
        return dao.listarProximasAVencer();
    }

    public List<Poliza> listarVencidas() {
        return dao.listarVencidas();
    }

    public Poliza buscarPorId(int id) {
        return dao.buscarPorId(id);
    }

    public List<Cliente> listarClientes() {
        return clienteDao.listar();
    }

    public List<Vehiculo> listarVehiculosPorCliente(int idCliente) {
        return vehiculoDao.listarPorCliente(idCliente);
    }

    public List<Aseguradora> listarAseguradoras() {
        return catalogoDao.listarAseguradoras();
    }
}
