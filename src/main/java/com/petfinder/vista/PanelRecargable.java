package com.petfinder.vista;

/**
 * Contrato para los paneles que recargan informacion desde la base de datos.
 *
 * @author Yenny Salas
 */
public interface PanelRecargable {

    /**
     * Vuelve a consultar los datos y actualiza la interfaz.
     */
    void recargar();
}
