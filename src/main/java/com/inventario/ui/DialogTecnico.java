package com.inventario.ui;

import com.inventario.model.Tecnico;
import com.inventario.service.ExcelService;
import javax.swing.*;
import java.awt.*;

public class DialogTecnico extends JDialog {

    private ExcelService excelService;
    private Tecnico tecnico;
    private boolean guardado = false;

    private JTextField txtId, txtNombre, txtApellido, txtCedula, txtTelefono;
    private JComboBox<String> cmbZona, cmbEspecialidad;
    private JCheckBox chkActivo;

    public DialogTecnico(JFrame parent, ExcelService excelService, Tecnico tecnico) {
        super(parent, tecnico == null ? "➕ Nuevo Técnico" : "✏️ Editar Técnico", true);
        this.excelService = excelService;
        this.tecnico = tecnico;
        initUI();
        if (tecnico != null) cargarDatos();
        else generarNuevoId();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(460, 430);
        setResizable(false);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(MainWindow.COLOR_FONDO);

        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(MainWindow.COLOR_PRIMARIO);
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitulo = new JLabel(tecnico == null ? "Registrar Nuevo Técnico" : "Editar Técnico");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        panelTitulo.add(lblTitulo);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(MainWindow.COLOR_FONDO);
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        txtId           = new JTextField(20); txtId.setEditable(false);
        txtId.setBackground(new Color(220, 230, 240));
        txtNombre       = new JTextField(20);
        txtApellido     = new JTextField(20);
        txtCedula       = new JTextField(20);
        txtTelefono     = new JTextField(20);
        cmbZona         = new JComboBox<>(new String[]{"Norte","Sur","Centro","Oriente","Occidente"});
        cmbEspecialidad = new JComboBox<>(new String[]{"INTERNET","TV","INTERNET,TV"});
        chkActivo       = new JCheckBox("Activo", true);
        chkActivo.setBackground(MainWindow.COLOR_FONDO);

        String[] etiquetas = {"ID Técnico:","Nombre:*","Apellido:*","Cédula:","Teléfono:","Zona:","Especialidad:","Estado:"};
        Component[] comps  = {txtId, txtNombre, txtApellido, txtCedula, txtTelefono, cmbZona, cmbEspecialidad, chkActivo};

        for (int i = 0; i < etiquetas.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.35;
            JLabel lbl = new JLabel(etiquetas[i]);
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            panelForm.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.65;
            panelForm.add(comps[i], gbc);
        }

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnGuardar  = crearBoton("💾 Guardar", MainWindow.COLOR_EXITO);
        JButton btnCancelar = crearBoton("✖ Cancelar", MainWindow.COLOR_ALERTA);
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelTitulo, BorderLayout.NORTH);
        add(panelForm,   BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color); btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btn.setFocusPainted(false);
        return btn;
    }

    private void generarNuevoId() {
        try { txtId.setText(excelService.generarNuevoIdTecnico()); }
        catch (Exception ex) { txtId.setText("TEC001"); }
    }

    private void cargarDatos() {
        txtId.setText(tecnico.getIdTecnico());
        txtNombre.setText(tecnico.getNombre());
        txtApellido.setText(tecnico.getApellido());
        txtCedula.setText(tecnico.getCedula());
        txtTelefono.setText(tecnico.getTelefono());
        cmbZona.setSelectedItem(tecnico.getZona());
        cmbEspecialidad.setSelectedItem(tecnico.getEspecialidad());
        chkActivo.setSelected(tecnico.isActivo());
    }

    private void guardar() {
        if (txtNombre.getText().trim().isEmpty() || txtApellido.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nombre y apellido son obligatorios.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Tecnico t = new Tecnico();
            t.setIdTecnico(txtId.getText());
            t.setNombre(txtNombre.getText().trim());
            t.setApellido(txtApellido.getText().trim());
            t.setCedula(txtCedula.getText().trim());
            t.setTelefono(txtTelefono.getText().trim());
            t.setZona((String) cmbZona.getSelectedItem());
            t.setEspecialidad((String) cmbEspecialidad.getSelectedItem());
            t.setActivo(chkActivo.isSelected());
            excelService.guardarTecnico(t);
            guardado = true;
            dispose();
            JOptionPane.showMessageDialog(getParent(), "Técnico guardado correctamente.", "✅ Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isGuardado() { return guardado; }
}
