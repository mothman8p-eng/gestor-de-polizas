package modelo;

public class Vehiculo {

    private int idVehiculo;
    private Cliente cliente;
    private Marca marca;
    private String modelo;
    private int anio;
    private String color;
    private String placas;
    private String numeroSerieVin;

    public Vehiculo() {
    }

    public Vehiculo(int idVehiculo, Cliente cliente, Marca marca,
                    String modelo, int anio, String color,
                    String placas, String numeroSerieVin) {
        this.idVehiculo = idVehiculo;
        this.cliente = cliente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.color = color;
        this.placas = placas;
        this.numeroSerieVin = numeroSerieVin;
    }

    public int getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(int idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Marca getMarca() {
        return marca;
    }

    public void setMarca(Marca marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getPlacas() {
        return placas;
    }

    public void setPlacas(String placas) {
        this.placas = placas;
    }

    public String getNumeroSerieVin() {
        return numeroSerieVin;
    }

    public void setNumeroSerieVin(String numeroSerieVin) {
        this.numeroSerieVin = numeroSerieVin;
    }

    public int getIdCliente() {
        return cliente != null ? cliente.getIdCliente() : 0;
    }

    public int getIdMarca() {
        return marca != null ? marca.getIdMarca() : 0;
    }

    @Override
    public String toString() {
        String marcaTxt = (marca != null && marca.getNombreMarca() != null)
                ? marca.getNombreMarca() + " " : "";
        String modeloTxt = modelo != null ? modelo : "";
        String placasTxt = placas != null ? " (" + placas + ")" : "";
        return (marcaTxt + modeloTxt + placasTxt).trim();
    }
}
