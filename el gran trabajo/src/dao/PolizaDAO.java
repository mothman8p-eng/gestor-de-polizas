package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Aseguradora;
import modelo.Cliente;
import modelo.Marca;
import modelo.Poliza;
import modelo.Vehiculo;

public class PolizaDAO {

    private static final String SELECT_BASE =
            "SELECT p.*, c.nombre, c.apellidos, "
            + "a.nombre AS nombre_aseguradora, "
            + "v.id_cliente AS vehiculo_id_cliente, "
            + "v.modelo, v.placas, m.nombre_marca "
            + "FROM poliza p "
            + "INNER JOIN cliente c ON p.id_cliente = c.id_cliente "
            + "INNER JOIN aseguradora a ON p.id_aseguradora = a.id_aseguradora "
            + "LEFT JOIN vehiculo v ON p.id_vehiculo = v.id_vehiculo "
            + "LEFT JOIN marca m ON v.id_marca = m.id_marca ";

    public boolean insertar(Poliza p) {
        String sql = "INSERT INTO poliza "
                + "(id_cliente, id_vehiculo, id_aseguradora, "
                + "numero_poliza, fecha_inicio, fecha_vencimiento, "
                + "estado, prima) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getIdCliente());
                if (p.getVehiculo() == null) {
                    ps.setNull(2, Types.INTEGER);
                } else {
                    ps.setInt(2, p.getIdVehiculo());
                }
                ps.setInt(3, p.getIdAseguradora());
                ps.setString(4, p.getNumeroPoliza());
                ps.setDate(5, p.getFechaInicio());
                ps.setDate(6, p.getFechaVencimiento());
                ps.setString(7, p.getEstado());
                ps.setDouble(8, p.getPrima());
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            p.setIdPoliza(rs.getInt(1));
                        }
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar poliza: " + e.getMessage());
        }
        return false;
    }

    public List<Poliza> listar() {
        List<Poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY p.fecha_vencimiento";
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
            System.out.println("Error al listar polizas: " + e.getMessage());
        }
        return lista;
    }

    public Poliza buscarPorId(int id) {
        String sql = SELECT_BASE + "WHERE p.id_poliza = ?";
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
            System.out.println("Error al buscar poliza: " + e.getMessage());
        }
        return null;
    }

    public Poliza buscarPorNumero(String numero) {
        String sql = SELECT_BASE + "WHERE p.numero_poliza = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return null;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, numero);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapear(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar poliza: " + e.getMessage());
        }
        return null;
    }

    public List<Poliza> listarPorCliente(int idCliente) {
        List<Poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE p.id_cliente = ? ORDER BY p.fecha_vencimiento";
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
            System.out.println("Error al listar polizas: " + e.getMessage());
        }
        return lista;
    }

    public List<Poliza> listarProximasAVencer() {
        List<Poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + "WHERE p.fecha_vencimiento BETWEEN CURDATE() "
                + "  AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) "
                + "  AND p.estado NOT IN ('CANCELADA', 'RENOVADA') "
                + "ORDER BY p.fecha_vencimiento";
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
            System.out.println("Error al listar vencimientos: " + e.getMessage());
        }
        return lista;
    }

    public List<Poliza> listarVencidas() {
        List<Poliza> lista = new ArrayList<>();
        String sql = SELECT_BASE
                + "WHERE p.fecha_vencimiento < CURDATE() "
                + "  AND p.estado NOT IN ('CANCELADA', 'RENOVADA') "
                + "ORDER BY p.fecha_vencimiento";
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
            System.out.println("Error al listar vencidas: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Poliza p) {
        String sql = "UPDATE poliza SET id_cliente = ?, "
                + "id_vehiculo = ?, id_aseguradora = ?, "
                + "numero_poliza = ?, fecha_inicio = ?, "
                + "fecha_vencimiento = ?, estado = ?, prima = ? "
                + "WHERE id_poliza = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, p.getIdCliente());
                if (p.getVehiculo() == null) {
                    ps.setNull(2, Types.INTEGER);
                } else {
                    ps.setInt(2, p.getIdVehiculo());
                }
                ps.setInt(3, p.getIdAseguradora());
                ps.setString(4, p.getNumeroPoliza());
                ps.setDate(5, p.getFechaInicio());
                ps.setDate(6, p.getFechaVencimiento());
                ps.setString(7, p.getEstado());
                ps.setDouble(8, p.getPrima());
                ps.setInt(9, p.getIdPoliza());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar poliza: " + e.getMessage());
        }
        return false;
    }

    public boolean actualizarEstado(int idPoliza, String estado) {
        String sql = "UPDATE poliza SET estado = ? WHERE id_poliza = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, estado);
                ps.setInt(2, idPoliza);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al actualizar estado: " + e.getMessage());
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM poliza WHERE id_poliza = ?";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al eliminar poliza: " + e.getMessage());
        }
        return false;
    }

    private Poliza mapear(ResultSet rs) throws SQLException {
        Poliza p = new Poliza();
        p.setIdPoliza(rs.getInt("id_poliza"));

        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setApellidos(rs.getString("apellidos"));
        p.setCliente(c);

        int idVehiculo = rs.getInt("id_vehiculo");
        if (!rs.wasNull()) {
            Vehiculo v = new Vehiculo();
            v.setIdVehiculo(idVehiculo);
            Cliente dueno = new Cliente();
            dueno.setIdCliente(rs.getInt("vehiculo_id_cliente"));
            v.setCliente(dueno);
            Marca m = new Marca();
            m.setNombreMarca(rs.getString("nombre_marca"));
            v.setMarca(m);
            v.setModelo(rs.getString("modelo"));
            v.setPlacas(rs.getString("placas"));
            p.setVehiculo(v);
        }

        Aseguradora a = new Aseguradora();
        a.setIdAseguradora(rs.getInt("id_aseguradora"));
        a.setNombre(rs.getString("nombre_aseguradora"));
        p.setAseguradora(a);

        p.setNumeroPoliza(rs.getString("numero_poliza"));
        p.setFechaInicio(rs.getDate("fecha_inicio"));
        p.setFechaVencimiento(rs.getDate("fecha_vencimiento"));
        p.setEstado(rs.getString("estado"));
        p.setPrima(rs.getDouble("prima"));

        // Sincroniza estado calculado si no fue cerrada manualmente
        p.setEstado(p.calcularEstado());
        return p;
    }
}
