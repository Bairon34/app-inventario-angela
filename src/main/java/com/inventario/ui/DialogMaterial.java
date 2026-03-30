package com.inventario.ui;

import com.inventario.model.Material;
import com.inventario.service.ExcelService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Diálogo para crear/editar materiales
 */
public class DialogMaterial extends JDialog {

    private ExcelService excelService;
    private Material material;
    private boolean guardado = false;

    private JTextField txtId, txtNombre, txtDescripcion, txtUnidad;
    private JTextField txtStockActual, txtStockMinimo, txtStockMaximo;
    private JComboBox<String> cmbTipo;
    private JCheckBox chkActivo;

    public DialogMaterial(JFrame parent, ExcelService excelService, Material material) {
        super(parent, material == null ? "➕ Nuevo Material" : "✏️ Editar Material", true);
        this.excelService = excelService;
        this.material = material;
        initUI();
        if (material != null) cargarDatos();
        else generarNuevoId();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(480, 480);
        setResizable(false);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(MainWindow.COLOR_FONDO);

        // ===== TÍTULO =====
        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(MainWindow.COLOR_PRIMARIO);
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblTitulo = new JLabel(material == null ? "Registrar Nuevo Material" : "Editar Material");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        panelTitulo.add(lblTitulo);

        // ===== FORMULARIO =====
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(MainWindow.COLOR_FONDO);
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        txtId          = new JTextField(20);
        txtId.setEditable(false);
        txtId.setBackground(new Color(220, 230, 240));
        txtNombre      = new JTextField(20);
        txtDescripcion = new JTextField(20);
        cmbTipo        = new JComboBox<>(new String[]{"INTERNET", "TV"});
        txtUnidad      = new JTextField(20);
        txtStockActual = new JTextField("0", 20);
        txtStockMinimo = new JTextField("0", 20);
        txtStockMaximo = new JTextField("0", 20);
        chkActivo      = new JCheckBox("Activo", true);
        chkActivo.setBackground(MainWindow.COLOR_FONDO);

        String[][] campos = {
            {"ID Material:", null},
            {"Nombre:*", null},
            {"Descripción:", null},
            {"Tipo:*", null},
            {"Unidad de medida:*", null},
            {"Stock Actual:*", null},
            {"Stock Mínimo:*", null},
            {"Stock Máximo:", null},
            {"Estado:", null}
        };
        Component[] componentes = {
            txtId, txtNombre, txtDescripcion, cmbTipo, txtUnidad,
            txtStockActual, txtStockMinimo, txtStockMaximo, chkActivo
        };

        for (int i = 0; i < campos.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0.3;
            JLabel lbl = new JLabel(campos[i][0]);
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            panelForm.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            panelForm.add(componentes[i], gbc);
        }

        JLabel lblObligatorio = new JLabel("* Campos obligatorios");
        lblObligatorio.setFont(new Font("Arial", Font.ITALIC, 10));
        lblObligatorio.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = campos.length; gbc.gridwidth = 2;
        panelForm.add(lblObligatorio, gbc);

        // ===== BOTONES =====
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnGuardar = new JButton("💾 Guardar");
        btnGuardar.setBackground(MainWindow.COLOR_EXITO);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 13));
        btnGuardar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardar());

        JButton btnCancelar = new JButton("✖ Cancelar");
        btnCancelar.setBackground(MainWindow.COLOR_ALERTA);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Arial", Font.BOLD, 13));
        btnCancelar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelTitulo, BorderLayout.NORTH);
        add(panelForm,   BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void generarNuevoId() {
        try {
            txtId.setText(excelService.generarNuevoIdMaterial());
        } catch (Exception ex) {
            txtId.setText("MAT001");
        }
    }

    private void cargarDatos() {
        txtId.setText(material.getIdMaterial());
        txtNombre.setText(material.getNombre());
        txtDescripcion.setText(material.getDescripcion());
        cmbTipo.setSelectedItem(material.getTipo());
        txtUnidad.setText(material.getUnidad());
        txtStockActual.setText(String.valueOf(material.getStockActual()));
        txtStockMinimo.setText(String.valueOf(material.getStockMinimo()));
        txtStockMaximo.setText(String.valueOf(material.getStockMaximo()));
        chkActivo.setSelected(material.isActivo());
    }

    private void guardar() {
        // Validaciones
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus(); return;
        }
        if (txtUnidad.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La unidad de medida es obligatoria.", "Validación", JOptionPane.WARNING_MESSAGE);
            txtUnidad.requestFocus(); return;
        }
        int stockActual, stockMinimo, stockMaximo;
        try {
            stockActual = Integer.parseInt(txtStockActual.getText().trim());
            stockMinimo = Integer.parseInt(txtStockMinimo.getText().trim());
            stockMaximo = Integer.parseInt(txtStockMaximo.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Los valores de stock deben ser números enteros.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (stockActual < 0 || stockMinimo < 0 || stockMaximo < 0) {
            JOptionPane.showMessageDialog(this, "Los valores de stock no pueden ser negativos.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Material m = new Material();
            m.setIdMaterial(txtId.getText());
            m.setNombre(txtNombre.getText().trim());
            m.setDescripcion(txtDescripcion.getText().trim());
            m.setTipo((String) cmbTipo.getSelectedItem());
            m.setUnidad(txtUnidad.getText().trim());
            m.setStockActual(stockActual);
            m.setStockMinimo(stockMinimo);
            m.setStockMaximo(stockMaximo);
            m.setActivo(chkActivo.isSelected());

            excelService.guardarMaterial(m);
            guardado = true;
            dispose();
            JOptionPane.showMessageDialog(getParent(),
                "Material guardado correctamente en el archivo Excel.",
                "✅ Guardado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isGuardado() { return guardado; }
}
