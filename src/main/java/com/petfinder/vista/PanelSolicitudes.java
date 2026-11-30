package com.petfinder.vista;

import com.petfinder.dao.AdoptanteDAO;
import com.petfinder.dao.MascotaDAO;
import com.petfinder.dao.SolicitudAdopcionDAO;
import com.petfinder.modelo.Adoptante;
import com.petfinder.modelo.EstadoSolicitud;
import com.petfinder.modelo.Mascota;
import com.petfinder.modelo.SolicitudAdopcion;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de gestion de solicitudes de adopcion.
 *
 * @author Yenny Salas
 */
public class PanelSolicitudes extends JPanel implements PanelRecargable {

    private static final long serialVersionUID = 1L;

    private final transient SolicitudAdopcionDAO solicitudDao = new SolicitudAdopcionDAO();
    private final transient MascotaDAO mascotaDao = new MascotaDAO();
    private final transient AdoptanteDAO adoptanteDao = new AdoptanteDAO();

    private final JTextField campoId = new JTextField();
    private final JComboBox<Mascota> comboMascota = new JComboBox<>();
    private final JComboBox<Adoptante> comboAdoptante = new JComboBox<>();
    private final JTextField campoFecha = new JTextField();
    private final JComboBox<EstadoSolicitud> comboEstado = new JComboBox<>(EstadoSolicitud.values());
    private final JTextField campoObservaciones = new JTextField();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Mascota", "Adoptante", "Fecha", "Estado", "Observaciones"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelSolicitudes() {
        construirInterfaz();
        configurarEventos();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formulario = UtilVista.crearFormulario();
        campoId.setEditable(false);
        UtilVista.agregarCampo(formulario, 0, "ID:", campoId);
        UtilVista.agregarCampo(formulario, 1, "Mascota:", comboMascota);
        UtilVista.agregarCampo(formulario, 2, "Adoptante:", comboAdoptante);
        UtilVista.agregarCampo(formulario, 3, "Fecha (aaaa-mm-dd):", campoFecha);
        UtilVista.agregarCampo(formulario, 4, "Estado:", comboEstado);
        UtilVista.agregarCampo(formulario, 5, "Observaciones:", campoObservaciones);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(new JLabel("Gestion de solicitudes de adopcion"), BorderLayout.NORTH);
        panelSuperior.add(formulario, BorderLayout.CENTER);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setFillsViewportHeight(true);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton botonInsertar = new JButton("Insertar");
        JButton botonActualizar = new JButton("Actualizar");
        JButton botonEliminar = new JButton("Eliminar");
        JButton botonLimpiar = new JButton("Limpiar");
        JButton botonRefrescar = new JButton("Refrescar");
        botones.add(botonInsertar);
        botones.add(botonActualizar);
        botones.add(botonEliminar);
        botones.add(botonLimpiar);
        botones.add(botonRefrescar);

        botonInsertar.addActionListener(evento -> insertar());
        botonActualizar.addActionListener(evento -> actualizar());
        botonEliminar.addActionListener(evento -> eliminar());
        botonLimpiar.addActionListener(evento -> limpiarFormulario());
        botonRefrescar.addActionListener(evento -> recargar());

        add(panelSuperior, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarSeleccion();
            }
        });
        campoFecha.setText(LocalDate.now().toString());
    }

    private void insertar() {
        SolicitudAdopcion solicitud = leerFormulario(false);
        if (solicitud == null) {
            return;
        }
        try {
            solicitudDao.insertar(solicitud);
            UtilVista.mostrarInformacion(this,
                    "Solicitud registrada con ID " + solicitud.getIdSolicitud() + ".");
            limpiarFormulario();
            recargar();
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo registrar la solicitud.", excepcion);
        }
    }

    private void actualizar() {
        SolicitudAdopcion solicitud = leerFormulario(true);
        if (solicitud == null) {
            return;
        }
        try {
            if (solicitudDao.actualizar(solicitud)) {
                UtilVista.mostrarInformacion(this, "Solicitud actualizada correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro la solicitud a actualizar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo actualizar la solicitud.", excepcion);
        }
    }

    private void eliminar() {
        if (campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione una solicitud de la tabla.");
            return;
        }
        int idSolicitud = Integer.parseInt(campoId.getText().trim());
        if (!UtilVista.confirmar(this, "Desea eliminar la solicitud con ID " + idSolicitud + "?")) {
            return;
        }
        try {
            if (solicitudDao.eliminar(idSolicitud)) {
                UtilVista.mostrarInformacion(this, "Solicitud eliminada correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro la solicitud a eliminar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo eliminar la solicitud.", excepcion);
        }
    }

    private SolicitudAdopcion leerFormulario(boolean requiereIdentificador) {
        if (requiereIdentificador && campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione una solicitud de la tabla.");
            return null;
        }
        Mascota mascota = (Mascota) comboMascota.getSelectedItem();
        Adoptante adoptante = (Adoptante) comboAdoptante.getSelectedItem();
        if (mascota == null || adoptante == null) {
            UtilVista.mostrarInformacion(this,
                    "Debe registrar al menos una mascota y un adoptante.");
            return null;
        }
        LocalDate fecha;
        String textoFecha = campoFecha.getText().trim();
        if (textoFecha.isEmpty()) {
            fecha = LocalDate.now();
        } else {
            try {
                fecha = LocalDate.parse(textoFecha);
            } catch (DateTimeParseException excepcion) {
                UtilVista.mostrarInformacion(this, "La fecha debe tener el formato aaaa-mm-dd.");
                return null;
            }
        }

        SolicitudAdopcion solicitud = new SolicitudAdopcion();
        if (!campoId.getText().isBlank()) {
            solicitud.setIdSolicitud(Integer.valueOf(campoId.getText().trim()));
        }
        solicitud.setIdMascota(mascota.getIdMascota());
        solicitud.setIdAdoptante(adoptante.getIdAdoptante());
        solicitud.setFechaSolicitud(fecha);
        solicitud.setEstado((EstadoSolicitud) comboEstado.getSelectedItem());
        solicitud.setObservaciones(vacioANulo(campoObservaciones.getText()));
        return solicitud;
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int idSolicitud = Integer.parseInt(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        try {
            solicitudDao.buscarPorId(idSolicitud).ifPresent(solicitud -> {
                campoId.setText(String.valueOf(solicitud.getIdSolicitud()));
                seleccionarMascota(solicitud.getIdMascota());
                seleccionarAdoptante(solicitud.getIdAdoptante());
                campoFecha.setText(solicitud.getFechaSolicitud() == null
                        ? "" : solicitud.getFechaSolicitud().toString());
                comboEstado.setSelectedItem(solicitud.getEstado());
                campoObservaciones.setText(solicitud.getObservaciones());
            });
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar la solicitud.", excepcion);
        }
    }

    private void seleccionarMascota(Integer idMascota) {
        for (int indice = 0; indice < comboMascota.getItemCount(); indice++) {
            Mascota mascota = comboMascota.getItemAt(indice);
            if (mascota.getIdMascota().equals(idMascota)) {
                comboMascota.setSelectedIndex(indice);
                return;
            }
        }
    }

    private void seleccionarAdoptante(Integer idAdoptante) {
        for (int indice = 0; indice < comboAdoptante.getItemCount(); indice++) {
            Adoptante adoptante = comboAdoptante.getItemAt(indice);
            if (adoptante.getIdAdoptante().equals(idAdoptante)) {
                comboAdoptante.setSelectedIndex(indice);
                return;
            }
        }
    }

    private void limpiarFormulario() {
        campoId.setText("");
        if (comboMascota.getItemCount() > 0) {
            comboMascota.setSelectedIndex(0);
        }
        if (comboAdoptante.getItemCount() > 0) {
            comboAdoptante.setSelectedIndex(0);
        }
        campoFecha.setText(LocalDate.now().toString());
        comboEstado.setSelectedIndex(0);
        campoObservaciones.setText("");
        tabla.clearSelection();
    }

    @Override
    public void recargar() {
        cargarCombos();
        modeloTabla.setRowCount(0);
        try {
            List<SolicitudAdopcion> solicitudes = solicitudDao.listar();
            for (SolicitudAdopcion solicitud : solicitudes) {
                modeloTabla.addRow(new Object[]{
                    solicitud.getIdSolicitud(),
                    solicitud.getNombreMascota(),
                    solicitud.getNombreAdoptante(),
                    solicitud.getFechaSolicitud(),
                    solicitud.getEstado(),
                    solicitud.getObservaciones()
                });
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar la lista de solicitudes.", excepcion);
        }
    }

    private void cargarCombos() {
        try {
            Mascota seleccionada = (Mascota) comboMascota.getSelectedItem();
            comboMascota.removeAllItems();
            for (Mascota mascota : mascotaDao.listar()) {
                comboMascota.addItem(mascota);
            }
            if (seleccionada != null) {
                seleccionarMascota(seleccionada.getIdMascota());
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo cargar la lista de mascotas.", excepcion);
        }
        try {
            Adoptante seleccionado = (Adoptante) comboAdoptante.getSelectedItem();
            comboAdoptante.removeAllItems();
            for (Adoptante adoptante : adoptanteDao.listar()) {
                comboAdoptante.addItem(adoptante);
            }
            if (seleccionado != null) {
                seleccionarAdoptante(seleccionado.getIdAdoptante());
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo cargar la lista de adoptantes.", excepcion);
        }
    }

    private String vacioANulo(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
