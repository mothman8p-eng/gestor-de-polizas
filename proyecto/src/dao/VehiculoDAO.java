package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Cliente;
import modelo.Marca;
import modelo.Vehiculo;

public class VehiculoDAO {

    private static final String SELECT_BASE =
            "SELECT v.*, c.nombre, c.apellidos, m.nombre_marca "
            + "FROM vehiculo v "
            + "INNER JOIN cliente c ON v.id_cliente = c.id_cliente "
            + "INNER JOIN marca m ON v.id_marca = m.id_marca ";

    public boolean insertar(Vehiculo v) {
        String sql = "INSERT INTO vehiculo "
                + "(id_cliente, id_marca, modelo, anio, color, placas, numero_serie_vin) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, v.getIdCliente());
                ps.setInt(2, v.getIdMarca());
                ps.setString(3, v.getModelo());
                ps.setInt(4, v.getAnio());
                ps.setString(5, v.getColor());
                ps.setString(6, v.getPlacas());
                ps.setString(7, v.getNumeroSerieVin());
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            v.setIdVehiculo(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar vehiculo: " + e.getMessage());
        }
        return false;
    }

    public List<Vehiculo> listar() {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY c.apellidos, v.modelo";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar vehiculos: " + e.getMessage());
        }
        return lista;
    }

    public List<Vehiculo> listarPorCliente(int idCliente) {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE v.id_cliente = ? ORDER BY v.modelo";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idCliente);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapear(rs));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar vehiculos: " + e.getMessage());
        }
        return lista;
    }

    public Vehiculo buscarPorId(int id) {
        String sql = SELECT_BASE + "WHERE v.id_vehiculo = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar vehiculo: " + e.getMessage());
        }
        return null;
    }

    public Vehiculo buscarPorPlacas(String placas) {
        String sql = SELECT_BASE + "WHERE v.placas = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, placas);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar vehiculo por placas: " + e.getMessage());
        }
        return null;
    }

    public Vehiculo buscarPorVin(String vin) {
        String sql = SELECT_BASE + "WHERE v.numero_serie_vin = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, vin);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar vehiculo por VIN: " + e.getMessage());
        }
        return null;
    }

    public boolean actualizar(Vehiculo v) {
        String sql = "UPDATE vehiculo SET id_cliente = ?, "
                + "id_marca = ?, modelo = ?, anio = ?, "
                + "color = ?, placas = ?, numero_serie_vin = ? "
                + "WHERE id_vehiculo = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, v.getIdCliente());
                ps.setInt(2, v.getIdMarca());
                ps.setString(3, v.getModelo());
                ps.setInt(4, v.getAnio());
                ps.setString(5, v.getColor());
                ps.setString(6, v.getPlacas());
                ps.setString(7, v.getNumeroSerieVin());
                ps.setInt(8, v.getIdVehiculo());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar vehiculo: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM vehiculo WHERE id_vehiculo = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar vehiculo: " + e.getMessage());
        }
        return false;
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setIdVehiculo(rs.getInt("id_vehiculo"));

        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setApellidos(rs.getString("apellidos"));
        v.setCliente(c);

        Marca m = new Marca();
        m.setIdMarca(rs.getInt("id_marca"));
        m.setNombreMarca(rs.getString("nombre_marca"));
        v.setMarca(m);

        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setColor(rs.getString("color"));
        v.setPlacas(rs.getString("placas"));
        v.setNumeroSerieVin(rs.getString("numero_serie_vin"));
        return v;
    }
}
