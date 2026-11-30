package modelo;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class Poliza {

    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Cancun");

    private int idPoliza;
    private Cliente cliente;
    private Vehiculo vehiculo;
    private Aseguradora aseguradora;
    private String numeroPoliza;
    private Date fechaInicio;
    private Date fechaVencimiento;
    private String estado;
    private double prima;

    public Poliza() {
    }

    public Poliza(int idPoliza, Cliente cliente, Vehiculo vehiculo,
                  Aseguradora aseguradora, String numeroPoliza,
                  Date fechaInicio, Date fechaVencimiento,
                  String estado, double prima) {
        this.idPoliza = idPoliza;
        this.cliente = cliente;
        this.vehiculo = vehiculo;
        this.aseguradora = aseguradora;
        this.numeroPoliza = numeroPoliza;
        this.fechaInicio = fechaInicio;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
        this.prima = prima;
    }

    public int getIdPoliza() {
        return idPoliza;
    }

    public void setIdPoliza(int idPoliza) {
        this.idPoliza = idPoliza;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }

    public Aseguradora getAseguradora() {
        return aseguradora;
    }

    public void setAseguradora(Aseguradora aseguradora) {
        this.aseguradora = aseguradora;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public void setNumeroPoliza(String numeroPoliza) {
        this.numeroPoliza = numeroPoliza;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getPrima() {
        return prima;
    }

    public void setPrima(double prima) {
        this.prima = prima;
    }

    public int getIdCliente() {
        return cliente != null ? cliente.getIdCliente() : 0;
    }

    public int getIdVehiculo() {
        return vehiculo != null ? vehiculo.getIdVehiculo() : 0;
    }

    public int getIdAseguradora() {
        return aseguradora != null ? aseguradora.getIdAseguradora() : 0;
    }

    public String calcularEstado() {
        if ("CANCELADA".equals(estado) || "RENOVADA".equals(estado)) {
            return estado;
        }
        if (fechaVencimiento == null) {
            return estado;
        }
        LocalDate hoy = LocalDate.now(ZONA_HORARIA);
        LocalDate vencimiento = fechaVencimiento.toLocalDate();
        if (vencimiento.isBefore(hoy)) {
            return "VENCIDA";
        }
        long dias = ChronoUnit.DAYS.between(hoy, vencimiento);
        if (dias <= 30) {
            return "PROXIMA_A_VENCER";
        }
        return "ACTIVA";
    }

    public long diasParaVencer() {
        if (fechaVencimiento == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(
                LocalDate.now(ZONA_HORARIA),
                fechaVencimiento.toLocalDate());
    }

    @Override
    public String toString() {
        return numeroPoliza != null ? numeroPoliza : "";
    }
}
