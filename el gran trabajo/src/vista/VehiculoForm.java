package vista;

import controlador.VehiculoControlador;
import java.awt.BorderLayout;
import java.awt.GridLayout;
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
import modelo.Cliente;
import modelo.Marca;
import modelo.Vehiculo;

public class VehiculoForm extends JFrame {

    private final VehiculoControlador controlador = new VehiculoControlador();

    private final JTextField txtId = new JTextField();
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Marca> cmbMarca = new JComboBox<>();
    private final JTextField txtModelo = new JTextField();
    private final JTextField txtAnio = new JTextField();
    private final JTextField txtColor = new JTextField();
    private final JTextField txtPlacas = new JTextField();
    private final JTextField txtVin = new JTextField();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Cliente", "Marca", "Modelo", "Año", "Placas"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);

    public VehiculoForm() {
        setTitle("Gestion de Vehiculos");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        txtId.setEditable(false);
        cargarCombos();

        JPanel panelCampos = new JPanel(new GridLayout(8, 2, 5, 5));
        panelCampos.add(new JLabel("ID:"));
        panelCampos.add(txtId);
        panelCampos.add(new JLabel("Cliente:"));
        panelCampos.add(cmbCliente);
        panelCampos.add(new JLabel("Marca:"));
        panelCampos.add(cmbMarca);
        panelCampos.add(new JLabel("Modelo:"));
        panelCampos.add(txtModelo);
        panelCampos.add(new JLabel("Año:"));
        panelCampos.add(txtAnio);
        panelCampos.add(new JLabel("Color:"));
        panelCampos.add(txtColor);
        panelCampos.add(new JLabel("Placas:"));
        panelCampos.add(txtPlacas);
        panelCampos.add(new JLabel("Numero de serie (VIN):"));
        panelCampos.add(txtVin);

        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        add(panelCampos, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> limpiar());
        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> cargarSeleccionado());
        btnEliminar.addActionListener(e -> eliminar());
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
        cmbMarca.removeAllItems();
        for (Marca m : controlador.listarMarcas()) {
            cmbMarca.addItem(m);
        }
    }

    private void cargarTabla(List<Vehiculo> lista) {
        modeloTabla.setRowCount(0);
        for (Vehiculo v : lista) {
            String cliente = v.getCliente() != null ? v.getCliente().getNombreCompleto() : "";
            String marca = v.getMarca() != null ? v.getMarca().getNombreMarca() : "";
            modeloTabla.addRow(new Object[]{
                    v.getIdVehiculo(), cliente, marca,
                    v.getModelo(), v.getAnio(), v.getPlacas()});
        }
    }

    private Vehiculo leerFormulario() {
        Vehiculo v = new Vehiculo();
        if (!txtId.getText().trim().isEmpty()) {
            v.setIdVehiculo(Integer.parseInt(txtId.getText().trim()));
        }
        v.setCliente((Cliente) cmbCliente.getSelectedItem());
        v.setMarca((Marca) cmbMarca.getSelectedItem());
        v.setModelo(txtModelo.getText().trim());
        try {
            v.setAnio(Integer.parseInt(txtAnio.getText().trim()));
        } catch (NumberFormatException e) {
            v.setAnio(0);
        }
        v.setColor(txtColor.getText().trim());
        v.setPlacas(txtPlacas.getText().trim());
        v.setNumeroSerieVin(txtVin.getText().trim());
        return v;
    }

    private void guardar() {
        Vehiculo v = leerFormulario();
        String error = controlador.validar(v);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controlador.guardar(v)) {
            JOptionPane.showMessageDialog(this, "Vehiculo guardado correctamente.");
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar. Revisa la conexion o que las placas y el VIN no esten repetidos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un vehiculo de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        Vehiculo v = controlador.buscarPorId(id);
        if (v == null) {
            return;
        }
        txtId.setText(String.valueOf(v.getIdVehiculo()));
        seleccionarCombo(cmbCliente, v.getIdCliente());
        seleccionarComboMarca(cmbMarca, v.getIdMarca());
        txtModelo.setText(v.getModelo());
        txtAnio.setText(String.valueOf(v.getAnio()));
        txtColor.setText(v.getColor());
        txtPlacas.setText(v.getPlacas());
        txtVin.setText(v.getNumeroSerieVin());
    }

    private void seleccionarCombo(JComboBox<Cliente> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getIdCliente() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void seleccionarComboMarca(JComboBox<Marca> combo, int id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getIdMarca() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un vehiculo de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar este vehiculo?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }
        if (controlador.eliminar(id)) {
            JOptionPane.showMessageDialog(this, "Vehiculo eliminado.");
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar: el vehiculo tiene polizas registradas.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtModelo.setText("");
        txtAnio.setText("");
        txtColor.setText("");
        txtPlacas.setText("");
        txtVin.setText("");
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        if (cmbMarca.getItemCount() > 0) {
            cmbMarca.setSelectedIndex(0);
        }
    }
}
