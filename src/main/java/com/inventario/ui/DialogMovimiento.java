package com.inventario.ui;

import com.inventario.model.*;
import com.inventario.service.ExcelService;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Diálogo para registrar movimientos de materiales
 * Incluye: entradas, salidas a técnicos, devoluciones, ajustes
 */
public class DialogMovimiento extends JDialog {

    private ExcelService excelService;
    private String tipoMovimiento;
    private List<Material> materiales;
    private List<Tecnico> tecnicos;
    private boolean registrado = false;

    private JComboBox<String> cmbMaterial, cmbTecnico, cmbTipoServicio;
    private JSpinner spinnerFecha;
    private JTextField txtCantidad, txtOrden, txtObservaciones, txtUsuario;
    private JLabel lblStockActual, lblStockResultante, lblTipoMov;

    public DialogMovimiento(JFrame parent, ExcelService excelService, String tipoMovimiento,
                            List<Material> materiales, List<Tecnico> tecnicos) {
        super(parent, obtenerTitulo(tipoMovimiento), true);
        this.excelService    = excelService;
        this.tipoMovimiento  = tipoMovimiento;
        this.materiales      = materiales;
        this.tecnicos        = tecnicos;
        initUI();
    }

    private static String obtenerTitulo(String tipo) {
        switch (tipo) {
            case Movimiento.TIPO_ENTRADA:    return "⬆️ Registrar Entrada de Material";
            case Movimiento.TIPO_SALIDA:     return "⬇️ Entrega de Material a Técnico";
            case Movimiento.TIPO_DEVOLUCION: return "↩️ Registrar Devolución";
            case Movimiento.TIPO_AJUSTE:     return "⚙️ Ajuste de Inventario";
            default: return "Movimiento de Material";
        }
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(540, 560);
        setResizable(false);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(MainWindow.COLOR_FONDO);

        // Colores por tipo
        Color colorTipo;
        switch (tipoMovimiento) {
            case Movimiento.TIPO_ENTRADA:    colorTipo = new Color(0, 128, 0); break;
            case Movimiento.TIPO_SALIDA:     colorTipo = MainWindow.COLOR_ALERTA; break;
            case Movimiento.TIPO_DEVOLUCION: colorTipo = MainWindow.COLOR_ADVERTENCIA; break;
            default:                         colorTipo = MainWindow.COLOR_SECUNDARIO;
        }

        // TÍTULO
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(colorTipo);
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        lblTipoMov = new JLabel(obtenerTitulo(tipoMovimiento));
        lblTipoMov.setFont(new Font("Arial", Font.BOLD, 15));
        lblTipoMov.setForeground(Color.WHITE);

        String descripcion = "";
        switch (tipoMovimiento) {
            case Movimiento.TIPO_ENTRADA:    descripcion = "Ingreso de material al inventario"; break;
            case Movimiento.TIPO_SALIDA:     descripcion = "Entrega de material a un técnico para instalación/mantenimiento"; break;
            case Movimiento.TIPO_DEVOLUCION: descripcion = "Devolución de material por el técnico"; break;
            case Movimiento.TIPO_AJUSTE:     descripcion = "Corrección manual del stock actual"; break;
        }
        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 11));
        lblDesc.setForeground(new Color(220, 230, 220));

        panelTitulo.add(lblTipoMov, BorderLayout.NORTH);
        panelTitulo.add(lblDesc, BorderLayout.SOUTH);

        // FORMULARIO
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(MainWindow.COLOR_FONDO);
        panelForm.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Material
        cmbMaterial = new JComboBox<>();
        for (Material m : materiales) {
            if (m.isActivo()) {
                cmbMaterial.addItem(m.getIdMaterial() + " - " + m.getNombre() + " [" + m.getTipo() + "]");
            }
        }
        cmbMaterial.addActionListener(e -> actualizarInfoStock());

        // Stock info
        lblStockActual = new JLabel("Stock actual: --");
        lblStockActual.setFont(new Font("Arial", Font.BOLD, 12));
        lblStockActual.setForeground(MainWindow.COLOR_PRIMARIO);

        lblStockResultante = new JLabel("Stock resultante: --");
        lblStockResultante.setFont(new Font("Arial", Font.BOLD, 12));
        lblStockResultante.setForeground(new Color(80, 80, 80));

        // Fecha
        spinnerFecha = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor edFecha = new JSpinner.DateEditor(spinnerFecha, "dd/MM/yyyy");
        spinnerFecha.setEditor(edFecha);
        spinnerFecha.setPreferredSize(new Dimension(150, 25));

        // Cantidad
        txtCantidad = new JTextField("1", 10);
        txtCantidad.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { actualizarInfoStock(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { actualizarInfoStock(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { actualizarInfoStock(); }
        });

        // Técnico
        cmbTecnico = new JComboBox<>();
        cmbTecnico.addItem("--- Sin asignar ---");
        for (Tecnico t : tecnicos) {
            if (t.isActivo()) {
                cmbTecnico.addItem(t.getIdTecnico() + " - " + t.getNombreCompleto() + " (" + t.getZona() + ")");
            }
        }
        boolean requiereTecnico = Movimiento.TIPO_SALIDA.equals(tipoMovimiento) ||
                                  Movimiento.TIPO_DEVOLUCION.equals(tipoMovimiento);
        cmbTecnico.setEnabled(requiereTecnico);

        // Tipo de servicio
        cmbTipoServicio = new JComboBox<>(new String[]{"INTERNET", "TV", "AMBOS"});

        // Orden de trabajo
        txtOrden = new JTextField(20);

        // Observaciones
        txtObservaciones = new JTextField(20);

        // Usuario
        txtUsuario = new JTextField(System.getProperty("user.name", "SISTEMA"), 20);

        // Agregar campos al formulario
        int row = 0;
        agregarCampo(panelForm, gbc, row++, "Material:*", cmbMaterial);
        agregarCampo(panelForm, gbc, row++, "", lblStockActual);
        agregarCampo(panelForm, gbc, row++, "", lblStockResultante);
        agregarCampo(panelForm, gbc, row++, "Fecha:*", spinnerFecha);
        agregarCampo(panelForm, gbc, row++, "Cantidad:*", txtCantidad);
        agregarCampo(panelForm, gbc, row++, "Técnico" + (requiereTecnico ? ":*" : ":"), cmbTecnico);
        agregarCampo(panelForm, gbc, row++, "Tipo Servicio:", cmbTipoServicio);
        agregarCampo(panelForm, gbc, row++, "Orden Trabajo:", txtOrden);
        agregarCampo(panelForm, gbc, row++, "Observaciones:", txtObservaciones);
        agregarCampo(panelForm, gbc, row++, "Usuario:", txtUsuario);

        actualizarInfoStock();

        // BOTONES
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnRegistrar = new JButton("✅ Registrar Movimiento");
        btnRegistrar.setBackground(colorTipo);
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font("Arial", Font.BOLD, 13));
        btnRegistrar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnRegistrar.setFocusPainted(false);
        btnRegistrar.addActionListener(e -> registrar());

        JButton btnCancelar = new JButton("✖ Cancelar");
        btnCancelar.setBackground(Color.GRAY);
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFont(new Font("Arial", Font.BOLD, 13));
        btnCancelar.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnCancelar);

        add(panelTitulo,  BorderLayout.NORTH);
        add(new JScrollPane(panelForm), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void agregarCampo(JPanel panel, GridBagConstraints gbc, int row, String etiqueta, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void actualizarInfoStock() {
        int idx = cmbMaterial.getSelectedIndex();
        if (idx < 0 || materiales.isEmpty()) return;

        // Buscar el material seleccionado
        String seleccion = (String) cmbMaterial.getSelectedItem();
        if (seleccion == null) return;
        String idMat = seleccion.split(" - ")[0];

        Material matSeleccionado = null;
        for (Material m : materiales) {
            if (m.getIdMaterial().equals(idMat)) { matSeleccionado = m; break; }
        }
        if (matSeleccionado == null) return;

        int stockActual = matSeleccionado.getStockActual();
        lblStockActual.setText("Stock actual: " + stockActual + " " + matSeleccionado.getUnidad());

        try {
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            int stockResultante;
            switch (tipoMovimiento) {
                case Movimiento.TIPO_SALIDA:
                    stockResultante = stockActual - cantidad;
                    lblStockResultante.setForeground(stockResultante < 0 ?
                        MainWindow.COLOR_ALERTA : new Color(0, 100, 0));
                    lblStockResultante.setText("Stock resultante: " + stockResultante +
                        (stockResultante < 0 ? " ⚠️ INSUFICIENTE" : ""));
                    break;
                case Movimiento.TIPO_ENTRADA:
                case Movimiento.TIPO_DEVOLUCION:
                    stockResultante = stockActual + cantidad;
                    lblStockResultante.setForeground(new Color(0, 100, 0));
                    lblStockResultante.setText("Stock resultante: " + stockResultante);
                    break;
                case Movimiento.TIPO_AJUSTE:
                    lblStockResultante.setForeground(MainWindow.COLOR_SECUNDARIO);
                    lblStockResultante.setText("Stock resultante (ajuste): " + cantidad);
                    break;
                default:
                    lblStockResultante.setText("");
            }
        } catch (NumberFormatException ex) {
            lblStockResultante.setText("Stock resultante: --");
        }
    }

    private void registrar() {
        // Validaciones básicas
        if (cmbMaterial.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un material.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            if (cantidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero positivo.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar que haya suficiente stock para salidas
        String selMat = (String) cmbMaterial.getSelectedItem();
        String idMat  = selMat.split(" - ")[0];
        Material matSel = null;
        for (Material m : materiales) { if (m.getIdMaterial().equals(idMat)) { matSel = m; break; } }

        if (Movimiento.TIPO_SALIDA.equals(tipoMovimiento) && matSel != null) {
            if (matSel.getStockActual() < cantidad) {
                int conf = JOptionPane.showConfirmDialog(this,
                    "⚠️ El stock disponible (" + matSel.getStockActual() + ") es insuficiente para la cantidad solicitada (" + cantidad + ").\n¿Desea registrar el movimiento de todas formas?",
                    "Stock Insuficiente", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (conf != JOptionPane.YES_OPTION) return;
            }
        }

        boolean requiereTecnico = Movimiento.TIPO_SALIDA.equals(tipoMovimiento) ||
                                  Movimiento.TIPO_DEVOLUCION.equals(tipoMovimiento);
        if (requiereTecnico && cmbTecnico.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un técnico para este movimiento.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Movimiento mov = new Movimiento();

            // Material
            mov.setIdMaterial(idMat);
            mov.setNombreMaterial(matSel != null ? matSel.getNombre() : "");

            // Técnico
            String selTec = (String) cmbTecnico.getSelectedItem();
            if (selTec != null && cmbTecnico.getSelectedIndex() > 0) {
                mov.setIdTecnico(selTec.split(" - ")[0]);
                String[] partesTec = selTec.split(" - ");
                mov.setNombreTecnico(partesTec.length > 1 ? partesTec[1].split(" \\(")[0] : "");
            } else {
                mov.setIdTecnico("");
                mov.setNombreTecnico("");
            }

            mov.setFecha((Date) spinnerFecha.getValue());
            mov.setHora(new SimpleDateFormat("HH:mm:ss").format(new Date()));
            mov.setTipoMovimiento(tipoMovimiento);
            mov.setCantidad(cantidad);
            mov.setTipoServicio((String) cmbTipoServicio.getSelectedItem());
            mov.setOrdenTrabajo(txtOrden.getText().trim());
            mov.setObservaciones(txtObservaciones.getText().trim());
            mov.setUsuarioRegistro(txtUsuario.getText().trim());

            excelService.registrarMovimiento(mov);
            registrado = true;
            dispose();

            JOptionPane.showMessageDialog(getParent(),
                "✅ Movimiento registrado correctamente.\n" +
                "ID: " + mov.getIdMovimiento() + "\n" +
                "Material: " + mov.getNombreMaterial() + "\n" +
                "Cantidad: " + cantidad + "\n" +
                "Stock anterior: " + mov.getStockAnterior() + " → Stock nuevo: " + mov.getStockNuevo(),
                "Movimiento Registrado", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al registrar: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isRegistrado() { return registrado; }

    // Necesario para la hora
    private static class SimpleDateFormat extends java.text.SimpleDateFormat {
        public SimpleDateFormat(String pattern) { super(pattern); }
    }
}
