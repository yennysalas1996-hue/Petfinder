package com.petfinder.petfinder;

import com.petfinder.vista.VentanaPrincipal;

import java.awt.GraphicsEnvironment;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de la aplicacion Petfinder.
 *
 * @author Yenny Salas
 */
public final class Petfinder {

    private Petfinder() {
        // Clase de arranque.
    }

    /**
     * Inicia la interfaz grafica del sistema.
     *
     * @param args argumentos de linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Petfinder requiere un entorno grafico para ejecutarse.");
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception excepcion) {
            System.err.println("No se pudo aplicar el estilo del sistema: "
                    + excepcion.getMessage());
        }
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
