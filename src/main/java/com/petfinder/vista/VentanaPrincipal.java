package com.petfinder.vista;

import com.petfinder.conexion.ConexionBD;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;

/**
 * Ventana principal de Petfinder.
 *
 * @author Yenny Salas
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    public VentanaPrincipal() {
        super("Petfinder - Sistema de adopciones");
        construirInterfaz();
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setJMenuBar(crearMenu());

        PanelMascotas panelMascotas = new PanelMascotas();
        PanelAdoptantes panelAdoptantes = new PanelAdoptantes();
        PanelSolicitudes panelSolicitudes = new PanelSolicitudes();

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Mascotas", panelMascotas);
        pestanas.addTab("Adoptantes", panelAdoptantes);
        pestanas.addTab("Solicitudes", panelSolicitudes);
        pestanas.addChangeListener(evento -> {
            Component seleccionado = pestanas.getSelectedComponent();
            if (seleccionado instanceof PanelRecargable) {
                ((PanelRecargable) seleccionado).recargar();
            }
        });

        boolean conectado = ConexionBD.obtenerInstancia().probarConexion();
        if (conectado) {
            panelMascotas.recargar();
            panelAdoptantes.recargar();
            panelSolicitudes.recargar();
        }

        add(pestanas, BorderLayout.CENTER);
        add(crearBarraEstado(conectado), BorderLayout.SOUTH);

        if (!conectado) {
            javax.swing.SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    this,
                    "No fue posible conectar con la base de datos petfinder_db.\n"
                    + "Verifique que el servidor MySQL este activo y que los datos de\n"
                    + "conexion en src/main/resources/db.properties sean correctos.",
                    "Conexion",
                    JOptionPane.WARNING_MESSAGE));
        }
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q,
                java.awt.event.InputEvent.CTRL_DOWN_MASK));
        itemSalir.addActionListener(evento -> dispose());
        menuArchivo.add(itemSalir);

        JMenu menuAyuda = new JMenu("Ayuda");
        JMenuItem itemAcerca = new JMenuItem("Acerca de Petfinder");
        itemAcerca.addActionListener(evento -> JOptionPane.showMessageDialog(this,
                "Petfinder 1.0\nSistema de gestion de adopciones de mascotas\n\n"
                + "Evidencia GA7-220501096-AA2-EV01\nAutora: Yenny Salas",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        menuAyuda.add(itemAcerca);

        barra.add(menuArchivo);
        barra.add(menuAyuda);
        return barra;
    }

    private JPanel crearBarraEstado(boolean conectado) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JLabel etiqueta = new JLabel(conectado
                ? "Base de datos: conectada (petfinder_db)"
                : "Base de datos: desconectada");
        barra.add(etiqueta, BorderLayout.WEST);
        return barra;
    }
}
