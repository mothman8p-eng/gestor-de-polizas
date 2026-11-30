package modelo;

public class Aseguradora {

    private int idAseguradora;
    private String nombre;
    private String telefono;
    private String correo;

    public Aseguradora() {
    }

    public Aseguradora(int idAseguradora, String nombre,
                       String telefono, String correo) {
        this.idAseguradora = idAseguradora;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public Aseguradora(String nombre, String telefono, String correo) {
        this(0, nombre, telefono, correo);
    }

    public int getIdAseguradora() {
        return idAseguradora;
    }

    public void setIdAseguradora(int idAseguradora) {
        this.idAseguradora = idAseguradora;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}
