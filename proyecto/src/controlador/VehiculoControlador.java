package controlador;

import dao.CatalogoDAO;
import dao.ClienteDAO;
import dao.VehiculoDAO;
import java.util.List;
import modelo.Cliente;
import modelo.Marca;
import modelo.Vehiculo;

public class VehiculoControlador {

    private final VehiculoDAO dao = new VehiculoDAO();
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final CatalogoDAO catalogoDao = new CatalogoDAO();

    public String validar(Vehiculo v) {
        if (v.getCliente() == null) {
            return "Selecciona el cliente dueno del vehiculo.";
        }
        if (v.getMarca() == null) {
            return "Selecciona la marca del vehiculo.";
        }
        if (v.getModelo() == null || v.getModelo().trim().isEmpty()) {
            return "El modelo es obligatorio.";
        }
        if (v.getAnio() < 1950 || v.getAnio() > 2100) {
            return "El ano debe estar entre 1950 y 2100.";
        }
        if (v.getPlacas() == null || v.getPlacas().trim().isEmpty()) {
            return "Las placas son obligatorias.";
        }
        if (v.getNumeroSerieVin() == null || v.getNumeroSerieVin().trim().isEmpty()) {
            return "El numero de serie (VIN) es obligatorio.";
        }
        Vehiculo porPlacas = dao.buscarPorPlacas(v.getPlacas().trim());
        if (porPlacas != null && porPlacas.getIdVehiculo() != v.getIdVehiculo()) {
            return "Ya existe un vehiculo con esas placas.";
        }
        Vehiculo porVin = dao.buscarPorVin(v.getNumeroSerieVin().trim());
        if (porVin != null && porVin.getIdVehiculo() != v.getIdVehiculo()) {
            return "Ya existe un vehiculo con ese numero de serie (VIN).";
        }
        return null;
    }

    public boolean guardar(Vehiculo v) {
        v.setPlacas(v.getPlacas().trim().toUpperCase());
        v.setNumeroSerieVin(v.getNumeroSerieVin().trim().toUpperCase());
        if (v.getIdVehiculo() == 0) {
            return dao.insertar(v);
        }
        return dao.actualizar(v);
    }

    public boolean eliminar(int id) {
        return dao.eliminar(id);
    }

    public List<Vehiculo> listar() {
        return dao.listar();
    }

    public List<Vehiculo> listarPorCliente(int idCliente) {
        return dao.listarPorCliente(idCliente);
    }

    public Vehiculo buscarPorId(int id) {
        return dao.buscarPorId(id);
    }

    public List<Cliente> listarClientes() {
        return clienteDao.listar();
    }

    public List<Marca> listarMarcas() {
        return catalogoDao.listarMarcas();
    }
}
