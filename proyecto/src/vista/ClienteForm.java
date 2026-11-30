package vista;

import controlador.ClienteControlador;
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

public class ClienteForm extends JFrame {

    private final ClienteControlador controlador = new ClienteControlador();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtApellidos = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JComboBox<String> cmbTipo =
            new JComboBox<>(new String[]{"FISICA", "MORAL"});
    private final JTextField txtBuscar = new JTextField();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Apellidos", "Telefono", "Correo", "Tipo"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);

    public ClienteForm() {
        setTitle("Gestion de Clientes");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        txtId.setEditable(false);

        JPanel panelCampos = new JPanel(new GridLayout(8, 2, 5, 5));
        panelCampos.add(new JLabel("ID:"));
        panelCampos.add(txtId);
        panelCampos.add(new JLabel("Nombre:"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Apellidos:"));
        panelCampos.add(txtApellidos);
        panelCampos.add(new JLabel("Telefono:"));
        panelCampos.add(txtTelefono);
        panelCampos.add(new JLabel("Correo:"));
        panelCampos.add(txtCorreo);
        panelCampos.add(new JLabel("Direccion:"));
        panelCampos.add(txtDireccion);
        panelCampos.add(new JLabel("Tipo de cliente:"));
        panelCampos.add(cmbTipo);
        panelCampos.add(new JLabel("Buscar (nombre, apellido o correo):"));
        panelCampos.add(txtBuscar);

        JButton btnNuevo = new JButton("Nuevo");
        JButton btnGuardar = new JButton("Guardar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnBuscar = new JButton("Buscar");
        JButton btnLimpiar = new JButton("Limpiar");

        JPanel panelBotones = new JPanel();
        panelBotones.add(btnNuevo);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnModificar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnBuscar);
        panelBotones.add(btnLimpiar);

        add(panelCampos, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        btnNuevo.addActionListener(e -> {
            limpiar();
            cargarTabla(controlador.listar());
        });
        btnGuardar.addActionListener(e -> guardar());
        btnModificar.addActionListener(e -> cargarSeleccionado());
        btnEliminar.addActionListener(e -> eliminar());
        btnBuscar.addActionListener(e -> cargarTabla(controlador.buscar(txtBuscar.getText())));
        btnLimpiar.addActionListener(e -> {
            limpiar();
            cargarTabla(controlador.listar());
        });

        cargarTabla(controlador.listar());
    }

    private void cargarTabla(List<Cliente> lista) {
        modeloTabla.setRowCount(0);
        for (Cliente c : lista) {
            modeloTabla.addRow(new Object[]{
                    c.getIdCliente(), c.getNombre(),
                    c.getApellidos(), c.getTelefono(),
                    c.getCorreo(), c.getTipoCliente()});
        }
    }

    private Cliente leerFormulario() {
        Cliente c = new Cliente();
        if (!txtId.getText().trim().isEmpty()) {
            c.setIdCliente(Integer.parseInt(txtId.getText().trim()));
        }
        c.setNombre(txtNombre.getText().trim());
        c.setApellidos(txtApellidos.getText().trim());
        c.setTelefono(txtTelefono.getText().trim());
        c.setCorreo(txtCorreo.getText().trim());
        c.setDireccion(txtDireccion.getText().trim());
        c.setTipoCliente((String) cmbTipo.getSelectedItem());
        return c;
    }

    private void guardar() {
        Cliente c = leerFormulario();
        String error = controlador.validar(c);
        if (error != null) {
            JOptionPane.showMessageDialog(this, error,
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (controlador.guardar(c)) {
            JOptionPane.showMessageDialog(this, "Cliente guardado correctamente.");
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar. Verifica la conexion o que el correo no este repetido.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        Cliente c = controlador.buscarPorId(id);
        if (c == null) {
            return;
        }
        txtId.setText(String.valueOf(c.getIdCliente()));
        txtNombre.setText(c.getNombre());
        txtApellidos.setText(c.getApellidos());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtDireccion.setText(c.getDireccion());
        cmbTipo.setSelectedItem(c.getTipoCliente());
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla.");
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar este cliente?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmar != JOptionPane.YES_OPTION) {
            return;
        }
        if (controlador.eliminar(id)) {
            JOptionPane.showMessageDialog(this, "Cliente eliminado.");
            limpiar();
            cargarTabla(controlador.listar());
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se puede eliminar: el cliente tiene vehiculos o polizas registradas.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        txtBuscar.setText("");
        cmbTipo.setSelectedIndex(0);
    }
}
