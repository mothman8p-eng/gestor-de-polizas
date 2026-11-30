package dao;

import conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Aseguradora;
import modelo.Marca;

public class CatalogoDAO {

    public List<Marca> listarMarcas() {
        List<Marca> lista = new ArrayList<>();
        String sql = "SELECT * FROM marca ORDER BY nombre_marca";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Marca m = new Marca();
                    m.setIdMarca(rs.getInt("id_marca"));
                    m.setNombreMarca(rs.getString("nombre_marca"));
                    lista.add(m);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar marcas: " + e.getMessage());
        }
        return lista;
    }

    public List<Aseguradora> listarAseguradoras() {
        List<Aseguradora> lista = new ArrayList<>();
        String sql = "SELECT * FROM aseguradora ORDER BY nombre";
        try (Connection con = ConexionBD.conectar()) {
            if (con == null) {
                return lista;
            }
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Aseguradora a = new Aseguradora();
                    a.setIdAseguradora(rs.getInt("id_aseguradora"));
                    a.setNombre(rs.getString("nombre"));
                    a.setTelefono(rs.getString("telefono"));
                    a.setCorreo(rs.getString("correo"));
                    lista.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar aseguradoras: " + e.getMessage());
        }
        return lista;
    }
}
