package com.petfinder.vista;

import com.petfinder.dao.AdoptanteDAO;
import com.petfinder.modelo.Adoptante;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Panel de gestion de adoptantes (insertar, consultar, actualizar y eliminar).
 *
 * @author Yenny Salas
 */
public class PanelAdoptantes extends JPanel implements PanelRecargable {

    private static final long serialVersionUID = 1L;

    private final transient AdoptanteDAO adoptanteDao = new AdoptanteDAO();

    private final JTextField campoId = new JTextField();
    private final JTextField campoDocumento = new JTextField();
    private final JTextField campoNombres = new JTextField();
    private final JTextField campoApellidos = new JTextField();
    private final JTextField campoTelefono = new JTextField();
    private final JTextField campoCorreo = new JTextField();
    private final JTextField campoDireccion = new JTextField();
    private final JTextField campoFecha = new JTextField();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Documento", "Nombres", "Apellidos", "Telefono", "Correo", "Direccion", "Registro"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelAdoptantes() {
        construirInterfaz();
        configurarEventos();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formulario = UtilVista.crearFormulario();
        campoId.setEditable(false);
        UtilVista.agregarCampo(formulario, 0, "ID:", campoId);
        UtilVista.agregarCampo(formulario, 1, "Documento:", campoDocumento);
        UtilVista.agregarCampo(formulario, 2, "Nombres:", campoNombres);
        UtilVista.agregarCampo(formulario, 3, "Apellidos:", campoApellidos);
        UtilVista.agregarCampo(formulario, 4, "Telefono:", campoTelefono);
        UtilVista.agregarCampo(formulario, 5, "Correo:", campoCorreo);
        UtilVista.agregarCampo(formulario, 6, "Direccion:", campoDireccion);
        UtilVista.agregarCampo(formulario, 7, "Fecha registro (aaaa-mm-dd):", campoFecha);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(new JLabel("Gestion de adoptantes"), BorderLayout.NORTH);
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
        Adoptante adoptante = leerFormulario(false);
        if (adoptante == null) {
            return;
        }
        try {
            adoptanteDao.insertar(adoptante);
            UtilVista.mostrarInformacion(this,
                    "Adoptante registrado con ID " + adoptante.getIdAdoptante() + ".");
            limpiarFormulario();
            recargar();
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this,
                    "No se pudo registrar el adoptante. Verifique que el documento no este repetido.",
                    excepcion);
        }
    }

    private void actualizar() {
        Adoptante adoptante = leerFormulario(true);
        if (adoptante == null) {
            return;
        }
        try {
            if (adoptanteDao.actualizar(adoptante)) {
                UtilVista.mostrarInformacion(this, "Adoptante actualizado correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro el adoptante a actualizar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo actualizar el adoptante.", excepcion);
        }
    }

    private void eliminar() {
        if (campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione un adoptante de la tabla.");
            return;
        }
        int idAdoptante = Integer.parseInt(campoId.getText().trim());
        if (!UtilVista.confirmar(this, "Desea eliminar el adoptante con ID " + idAdoptante + "?")) {
            return;
        }
        try {
            if (adoptanteDao.eliminar(idAdoptante)) {
                UtilVista.mostrarInformacion(this, "Adoptante eliminado correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro el adoptante a eliminar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this,
                    "No se pudo eliminar el adoptante. Verifique si tiene solicitudes asociadas.",
                    excepcion);
        }
    }

    private Adoptante leerFormulario(boolean requiereIdentificador) {
        if (requiereIdentificador && campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione un adoptante de la tabla.");
            return null;
        }
        String documento = campoDocumento.getText().trim();
        String nombres = campoNombres.getText().trim();
        String apellidos = campoApellidos.getText().trim();
        if (documento.isEmpty() || nombres.isEmpty() || apellidos.isEmpty()) {
            UtilVista.mostrarInformacion(this,
                    "Documento, nombres y apellidos son obligatorios.");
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

        Adoptante adoptante = new Adoptante();
        if (!campoId.getText().isBlank()) {
            adoptante.setIdAdoptante(Integer.valueOf(campoId.getText().trim()));
        }
        adoptante.setDocumento(documento);
        adoptante.setNombres(nombres);
        adoptante.setApellidos(apellidos);
        adoptante.setTelefono(vacioANulo(campoTelefono.getText()));
        adoptante.setCorreo(vacioANulo(campoCorreo.getText()));
        adoptante.setDireccion(vacioANulo(campoDireccion.getText()));
        adoptante.setFechaRegistro(fecha);
        return adoptante;
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int idAdoptante = Integer.parseInt(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        try {
            adoptanteDao.buscarPorId(idAdoptante).ifPresent(adoptante -> {
                campoId.setText(String.valueOf(adoptante.getIdAdoptante()));
                campoDocumento.setText(adoptante.getDocumento());
                campoNombres.setText(adoptante.getNombres());
                campoApellidos.setText(adoptante.getApellidos());
                campoTelefono.setText(adoptante.getTelefono());
                campoCorreo.setText(adoptante.getCorreo());
                campoDireccion.setText(adoptante.getDireccion());
                campoFecha.setText(adoptante.getFechaRegistro() == null
                        ? "" : adoptante.getFechaRegistro().toString());
            });
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar el adoptante.", excepcion);
        }
    }

    private void limpiarFormulario() {
        campoId.setText("");
        campoDocumento.setText("");
        campoNombres.setText("");
        campoApellidos.setText("");
        campoTelefono.setText("");
        campoCorreo.setText("");
        campoDireccion.setText("");
        campoFecha.setText(LocalDate.now().toString());
        tabla.clearSelection();
    }

    @Override
    public void recargar() {
        modeloTabla.setRowCount(0);
        try {
            List<Adoptante> adoptantes = adoptanteDao.listar();
            for (Adoptante adoptante : adoptantes) {
                modeloTabla.addRow(new Object[]{
                    adoptante.getIdAdoptante(),
                    adoptante.getDocumento(),
                    adoptante.getNombres(),
                    adoptante.getApellidos(),
                    adoptante.getTelefono(),
                    adoptante.getCorreo(),
                    adoptante.getDireccion(),
                    adoptante.getFechaRegistro()
                });
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar la lista de adoptantes.", excepcion);
        }
    }

    private String vacioANulo(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
