package vista;

import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        setTitle("Gestor de Polizas - Menu Principal");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel(
                "Sistema de Gestion de Polizas",
                SwingConstants.CENTER);
        JButton btnClientes = new JButton("Gestion de Clientes");
        JButton btnVehiculos = new JButton("Gestion de Vehiculos");
        JButton btnPolizas = new JButton("Gestion de Polizas");

        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panel.add(titulo);
        panel.add(btnClientes);
        panel.add(btnVehiculos);
        panel.add(btnPolizas);
        add(panel);

        btnClientes.addActionListener(e -> new ClienteForm().setVisible(true));
        btnVehiculos.addActionListener(e -> new VehiculoForm().setVisible(true));
        btnPolizas.addActionListener(e -> new PolizaForm().setVisible(true));
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            new MenuPrincipal().setVisible(true);
        });
    }
}
