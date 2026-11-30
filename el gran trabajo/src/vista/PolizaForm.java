package vista;

import controlador.PolizaControlador;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import modelo.Aseguradora;
import modelo.Cliente;
import modelo.Poliza;
import modelo.Vehiculo;

public class PolizaForm extends JFrame {

    private final PolizaControlador controlador = new PolizaControlador();

    private final JTextField txtId = new JTextField();
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Object> cmbVehiculo = new JComboBox<>();
    private final JComboBox<Aseguradora> cmbAseguradora = new JComboBox<>();
    private final JTextField txtNumero = new JTextField();
    private final JTextField txtFechaInicio = new JTextField();
    private final JTextField txtFechaVencimiento = new JTextField();
    private final JComboBox<String> cmbEstado = new JComboBox<>(
            new String[]{"AUTOMATICO", "CANCELADA", "RENOVADA"});
    private final JTextField txtPrima = new JTextField();
    private final JComboBox<String> cmbFiltro = new JComboBox<>(
            new String[]{"Todas", "Proximas a vencer", "Vencidas"});

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Numero", "Cliente", "Vehiculo",
                    "Aseguradora", "Inicio", "Vencimiento", "Estado", "Prima"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);

    public PolizaForm() {
        setTitle("Gestion de Polizas");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        txtId.setEditable(false);
        txtFechaInicio.setToolTipText("Formato: aaaa-mm-dd");
        txtFechaVencimiento.setToolTipText("Formato: aaaa-mm-dd");

        cmbCliente.addActionListener(e -> actualizarVehiculosCliente());
        cargarCombos();

        JPanel panelCampos = new JPanel(new GridLayout(9, 2, 5, 5));
        panelCampos.add(new JLabel("ID:"));
        panelCampos.add(txtId);
        panelCampos.add(new JLabel("Cliente:"));
        panelCampos.add(cmbCliente);
        panelCampos.add(new JLabel("Vehiculo del cliente:"));
        panelCampos.add(cmbVehiculo);
        panelCampos.add(new JLabel("Aseguradora:"));
        panelCampos.add(cmbAseguradora);
        panelCampos.add(new JLabel("Numero de poliza:"));
        panelCampos.add(txtNumero);
        panelCampos.add(new JLabel("Fecha inicio (aaaa-mm-dd):"));
        panelCampos.add(txtFechaInicio);
        panelCampos.add(new JLabel("Fecha vencimiento (aaaa-mm-dd):"));
        panelCampos.add(txtFechaVencimiento);
        panelCampos.add(new JLabel("Estado:"));
        panelCampos.add(cmbEstado);
        panelCampos.add(new JLabel("Prima:"));
        panelCampos.add(txtPrima);

        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnFiltrar = new JButton("Filtrar vencimientos");
        JButton btnLimpiar = new JButton("Limpiar");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(new JLabel("Ver:"));
        panelBotones.add(cmbFiltro);
        panelBotones.add(btnFiltrar);
        panelBotones.add(btnLimpiar);

        add(panelCampos, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> cargarSeleccionado());
        btnEliminar.addActionListener(e -> eliminar());
        btnFiltrar.addActionListener(e -> filtrar());
        btnLimpiar.addActionListener(e -> {
            cargarCombos();
            limpiar();
            cargarTabla(controlador.listar());
        });

        cargarTabla(controlador.listar());
    }

    private void cargarCombos() {
        cmbCliente.removeAllItems();
        for (Cliente c : controlador.listarClientes()) {
            cmbCliente.addItem(c);
        }
        cmbAseguradora.removeAllItems();
        for (Aseguradora a : controlador.listarAseguradoras()) {
            cmbAseguradora.addItem(a);
        }
        actualizarVehiculosCliente();
    }

    private void actualizarVehiculosCliente() {
        cmbVehiculo.removeAllItems();
        cmbVehiculo.addItem("Sin vehiculo");
        Cliente clienteSel = (Cliente) cmbCliente.getSelectedItem();
        if (clienteSel != null) {
            for (Vehiculo v : controlador.listarVehiculosPorCliente(clienteSel.getIdCliente())) {
                cmbVehiculo.addItem(v);
            }
        }
    }

    private void cargarTabla(List<Poliza> lista) {
        modeloTabla.setRowCount(0);
        for (Poliza p : lista) {
            String cliente = p.getCliente() != null ? p.getCliente().getNombreCompleto() : "";
            String vehiculo = p.getVehiculo() == null ? "Sin vehiculo" : p.getVehiculo().toString();
            String aseguradora = p.getAseguradora() != null ? p.getAseguradora().getNombre() : "";
            modeloTabla.addRow(new Object[]{
                    p.getIdPoliza(), p.getNumeroPoliza(), cliente, vehiculo,
                    aseguradora, p.getFechaInicio(), p.getFechaVencimiento(),
                    p.getEstado(), p.getPrima()});
        }
    }

    private void filtrar() {
        String opcion = (String) cmbFiltro.getSelectedItem();
        if ("Proximas a vencer".equals(opcion)) {
            cargarTabla(controlador.listarProximasAVencer());
        } else if ("Vencidas".equals(opcion)) {
            cargarTabla(controlador.listarVencidas());
        } else {
            cargarTabla(controlador.listar());
        }
    }

    private Poliza leerFormulario() {
        Poliza p = new Poliza();
        if (!txtId.getText().trim().isEmpty()) {
            p.setIdPoliza(Integer.parseInt(txtId.getText().trim()));
        }
        p.setCliente((Cliente) cmbCliente.getSelectedItem());
        Object vehiculoSel = cmbVehiculo.getSelectedItem();
        if (vehiculoSel instanceof Vehiculo) {
            p.setVehiculo((Vehiculo) vehiculoSel);
        } else {
            p.setVehiculo(null);
        }
        p.setAseguradora((Aseguradora) cmbAseguradora.getSelectedItem());
        p.setNumeroPoliza(txtNumero.getText().trim());
        try {
            p.setFechaInicio(Date.valueOf(txtFechaInicio.getText().trim()));
        } catch (IllegalArgumentException e) {
            p.setFechaInicio(null);
        }
        try {
            p.setFechaVencimiento(Date.valueOf(txtFechaVencimiento.getText().trim()));
        } catch (IllegalArgumentException e) {
            p.setFechaVencimiento(null);
        }
        p.setEstado((String) cmbEstado.getSelectedItem());
        try {
            p.setPrima(Double.parseDouble(txtPrima.getText().trim()));
        } catch (NumberFormatException e) {
            p.setPrima(Double.NaN);
        }
        return p;
    }

    private void guardar() {
        Poliza p = leerFormulario();
        String error = controlador.validar(p);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controlador.guardar(p)) {
            JOptionPane.showMessageDialog(this,
                    "Poliza guardada correctamente. Estado: " + p.getEstado());
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar. Revisa la conexion o que el numero de poliza no este repetido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una poliza de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        Poliza p = controlador.buscarPorId(id);
        if (p == null) {
            return;
        }
        txtId.setText(String.valueOf(p.getIdPoliza()));
        seleccionarCliente(p.getIdCliente());
        seleccionarVehiculo(p.getIdVehiculo());
        seleccionarAseguradora(p.getIdAseguradora());
        txtNumero.setText(p.getNumeroPoliza());
        txtFechaInicio.setText(String.valueOf(p.getFechaInicio()));
        txtFechaVencimiento.setText(String.valueOf(p.getFechaVencimiento()));
        if ("CANCELADA".equals(p.getEstado()) || "RENOVADA".equals(p.getEstado())) {
            cmbEstado.setSelectedItem(p.getEstado());
        } else {
            cmbEstado.setSelectedItem("AUTOMATICO");
        }
        txtPrima.setText(String.valueOf(p.getPrima()));
    }

    private void seleccionarCliente(int id) {
        for (int i = 0; i < cmbCliente.getItemCount(); i++) {
            if (cmbCliente.getItemAt(i).getIdCliente() == id) {
                cmbCliente.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarVehiculo(int id) {
        if (id == 0) {
            cmbVehiculo.setSelectedIndex(0);
            return;
        }
        for (int i = 0; i < cmbVehiculo.getItemCount(); i++) {
            Object item = cmbVehiculo.getItemAt(i);
            if (item instanceof Vehiculo && ((Vehiculo) item).getIdVehiculo() == id) {
                cmbVehiculo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarAseguradora(int id) {
        for (int i = 0; i < cmbAseguradora.getItemCount(); i++) {
            if (cmbAseguradora.getItemAt(i).getIdAseguradora() == id) {
                cmbAseguradora.setSelectedIndex(i);
                return;
            }
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una poliza de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar esta poliza?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }
        if (controlador.eliminar(id)) {
            JOptionPane.showMessageDialog(this, "Poliza eliminada.");
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar: la poliza tiene pagos o coberturas registradas.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNumero.setText("");
        txtFechaInicio.setText("");
        txtFechaVencimiento.setText("");
        txtPrima.setText("");
        cmbEstado.setSelectedIndex(0);
        cmbFiltro.setSelectedIndex(0);
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        cmbVehiculo.setSelectedIndex(0);
        if (cmbAseguradora.getItemCount() > 0) {
            cmbAseguradora.setSelectedIndex(0);
        }
    }
}
