package com.petfinder.vista;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Utilidades compartidas por las ventanas de la aplicacion.
 *
 * @author Yenny Salas
 */
public final class UtilVista {

    private UtilVista() {
        // Clase utilitaria.
    }

    /**
     * Crea un panel con distribucion de formulario.
     *
     * @return panel configurado con {@code GridBagLayout}
     */
    public static JPanel crearFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return panel;
    }

    /**
     * Agrega una etiqueta y su campo a un formulario.
     *
     * @param panel contenedor del formulario
     * @param fila posicion vertical del campo
     * @param etiqueta texto descriptivo
     * @param campo componente de entrada
     */
    public static void agregarCampo(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.insets = new Insets(4, 4, 4, 4);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        restricciones.gridy = fila;
        restricciones.weightx = 0;
        panel.add(new JLabel(etiqueta), restricciones);

        restricciones.gridx = 1;
        restricciones.weightx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        if (!(campo instanceof JComboBox)) {
            campo.setPreferredSize(new Dimension(220, campo.getPreferredSize().height));
        }
        panel.add(campo, restricciones);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param padre componente propietario del dialogo
     * @param mensaje texto principal
     * @param excepcion detalle tecnico (puede ser {@code null})
     */
    public static void mostrarError(Component padre, String mensaje, Exception excepcion) {
        String detalle = excepcion == null
                ? mensaje
                : mensaje + "\n\nDetalle: " + excepcion.getMessage();
        JOptionPane.showMessageDialog(padre, detalle, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param padre componente propietario del dialogo
     * @param mensaje texto a mostrar
     */
    public static void mostrarInformacion(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Informacion",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Solicita confirmacion al usuario.
     *
     * @param padre componente propietario del dialogo
     * @param mensaje pregunta a confirmar
     * @return {@code true} si el usuario confirma
     */
    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }
}
