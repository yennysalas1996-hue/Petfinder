package com.petfinder.vista;

import com.petfinder.dao.MascotaDAO;
import com.petfinder.modelo.EstadoMascota;
import com.petfinder.modelo.Especie;
import com.petfinder.modelo.Mascota;
import com.petfinder.modelo.Sexo;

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
 * Panel de gestion de mascotas (insertar, consultar, actualizar y eliminar).
 *
 * @author Yenny Salas
 */
public class PanelMascotas extends JPanel implements PanelRecargable {

    private static final long serialVersionUID = 1L;

    private final transient MascotaDAO mascotaDao = new MascotaDAO();

    private final JTextField campoId = new JTextField();
    private final JTextField campoNombre = new JTextField();
    private final JComboBox<Especie> comboEspecie = new JComboBox<>(Especie.values());
    private final JTextField campoRaza = new JTextField();
    private final JTextField campoEdad = new JTextField();
    private final JComboBox<Sexo> comboSexo = new JComboBox<>(Sexo.values());
    private final JComboBox<EstadoMascota> comboEstado = new JComboBox<>(EstadoMascota.values());
    private final JTextField campoDescripcion = new JTextField();
    private final JTextField campoFecha = new JTextField();

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Especie", "Raza", "Edad (meses)", "Sexo", "Estado", "Ingreso"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modeloTabla);

    public PanelMascotas() {
        construirInterfaz();
        configurarEventos();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel formulario = UtilVista.crearFormulario();
        campoId.setEditable(false);
        UtilVista.agregarCampo(formulario, 0, "ID:", campoId);
        UtilVista.agregarCampo(formulario, 1, "Nombre:", campoNombre);
        UtilVista.agregarCampo(formulario, 2, "Especie:", comboEspecie);
        UtilVista.agregarCampo(formulario, 3, "Raza:", campoRaza);
        UtilVista.agregarCampo(formulario, 4, "Edad (meses):", campoEdad);
        UtilVista.agregarCampo(formulario, 5, "Sexo:", comboSexo);
        UtilVista.agregarCampo(formulario, 6, "Estado:", comboEstado);
        UtilVista.agregarCampo(formulario, 7, "Descripcion:", campoDescripcion);
        UtilVista.agregarCampo(formulario, 8, "Fecha ingreso (aaaa-mm-dd):", campoFecha);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(new JLabel("Gestion de mascotas"), BorderLayout.NORTH);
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
        Mascota mascota = leerFormulario(false);
        if (mascota == null) {
            return;
        }
        try {
            mascotaDao.insertar(mascota);
            UtilVista.mostrarInformacion(this,
                    "Mascota registrada con ID " + mascota.getIdMascota() + ".");
            limpiarFormulario();
            recargar();
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo registrar la mascota.", excepcion);
        }
    }

    private void actualizar() {
        Mascota mascota = leerFormulario(true);
        if (mascota == null) {
            return;
        }
        try {
            if (mascotaDao.actualizar(mascota)) {
                UtilVista.mostrarInformacion(this, "Mascota actualizada correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro la mascota a actualizar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo actualizar la mascota.", excepcion);
        }
    }

    private void eliminar() {
        if (campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione una mascota de la tabla.");
            return;
        }
        int idMascota = Integer.parseInt(campoId.getText().trim());
        if (!UtilVista.confirmar(this, "Desea eliminar la mascota con ID " + idMascota + "?")) {
            return;
        }
        try {
            if (mascotaDao.eliminar(idMascota)) {
                UtilVista.mostrarInformacion(this, "Mascota eliminada correctamente.");
                limpiarFormulario();
                recargar();
            } else {
                UtilVista.mostrarInformacion(this, "No se encontro la mascota a eliminar.");
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this,
                    "No se pudo eliminar la mascota. Verifique si tiene solicitudes asociadas.",
                    excepcion);
        }
    }

    private Mascota leerFormulario(boolean requiereIdentificador) {
        if (requiereIdentificador && campoId.getText().isBlank()) {
            UtilVista.mostrarInformacion(this, "Seleccione una mascota de la tabla.");
            return null;
        }
        String nombre = campoNombre.getText().trim();
        if (nombre.isEmpty()) {
            UtilVista.mostrarInformacion(this, "El nombre de la mascota es obligatorio.");
            return null;
        }
        Integer edad = null;
        String textoEdad = campoEdad.getText().trim();
        if (!textoEdad.isEmpty()) {
            try {
                edad = Integer.valueOf(textoEdad);
                if (edad < 0) {
                    throw new NumberFormatException("Edad negativa");
                }
            } catch (NumberFormatException excepcion) {
                UtilVista.mostrarInformacion(this, "La edad debe ser un numero entero positivo.");
                return null;
            }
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

        Mascota mascota = new Mascota();
        if (!campoId.getText().isBlank()) {
            mascota.setIdMascota(Integer.valueOf(campoId.getText().trim()));
        }
        mascota.setNombre(nombre);
        mascota.setEspecie((Especie) comboEspecie.getSelectedItem());
        mascota.setRaza(vacioANulo(campoRaza.getText()));
        mascota.setEdadMeses(edad);
        mascota.setSexo((Sexo) comboSexo.getSelectedItem());
        mascota.setEstado((EstadoMascota) comboEstado.getSelectedItem());
        mascota.setDescripcion(vacioANulo(campoDescripcion.getText()));
        mascota.setFechaIngreso(fecha);
        return mascota;
    }

    private void cargarSeleccion() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return;
        }
        int idMascota = Integer.parseInt(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        try {
            mascotaDao.buscarPorId(idMascota).ifPresent(mascota -> {
                campoId.setText(String.valueOf(mascota.getIdMascota()));
                campoNombre.setText(mascota.getNombre());
                comboEspecie.setSelectedItem(mascota.getEspecie());
                campoRaza.setText(mascota.getRaza());
                campoEdad.setText(mascota.getEdadMeses() == null
                        ? "" : String.valueOf(mascota.getEdadMeses()));
                comboSexo.setSelectedItem(mascota.getSexo());
                comboEstado.setSelectedItem(mascota.getEstado());
                campoDescripcion.setText(mascota.getDescripcion());
                campoFecha.setText(mascota.getFechaIngreso() == null
                        ? "" : mascota.getFechaIngreso().toString());
            });
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar la mascota.", excepcion);
        }
    }

    private void limpiarFormulario() {
        campoId.setText("");
        campoNombre.setText("");
        comboEspecie.setSelectedIndex(0);
        campoRaza.setText("");
        campoEdad.setText("");
        comboSexo.setSelectedIndex(0);
        comboEstado.setSelectedIndex(0);
        campoDescripcion.setText("");
        campoFecha.setText(LocalDate.now().toString());
        tabla.clearSelection();
    }

    @Override
    public void recargar() {
        modeloTabla.setRowCount(0);
        try {
            List<Mascota> mascotas = mascotaDao.listar();
            for (Mascota mascota : mascotas) {
                modeloTabla.addRow(new Object[]{
                    mascota.getIdMascota(),
                    mascota.getNombre(),
                    mascota.getEspecie(),
                    mascota.getRaza(),
                    mascota.getEdadMeses(),
                    mascota.getSexo(),
                    mascota.getEstado(),
                    mascota.getFechaIngreso()
                });
            }
        } catch (SQLException excepcion) {
            UtilVista.mostrarError(this, "No se pudo consultar la lista de mascotas.", excepcion);
        }
    }

    private String vacioANulo(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
