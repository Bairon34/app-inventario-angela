package com.inventario.ui;

import com.inventario.model.Material;
import com.inventario.service.ExcelService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Panel de gestión de materiales
 */
public class PanelMateriales extends JPanel {

    private ExcelService excelService;
    private MainWindow mainWindow;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltroTipo;
    private JLabel lblContador;

    private static final String[] COLUMNAS = {
        "ID", "Nombre", "Descripción", "Tipo", "Unidad",
        "Stock Actual", "Stock Mín", "Stock Máx", "Estado"
    };

    public PanelMateriales(ExcelService excelService, MainWindow mainWindow) {
        this.excelService = excelService;
        this.mainWindow   = mainWindow;
        initUI();
        cargarDatos();
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));
        setBackground(MainWindow.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== BARRA DE HERRAMIENTAS =====
        JPanel panelToolbar = new JPanel(new BorderLayout(5, 5));
        panelToolbar.setBackground(MainWindow.COLOR_FONDO);

        // Botones de acción
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelBotones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnNuevo     = crearBoton("➕ Nuevo Material", MainWindow.COLOR_EXITO);
        JButton btnEditar    = crearBoton("✏️ Editar", MainWindow.COLOR_SECUNDARIO);
        JButton btnActivar   = crearBoton("🔄 Activar/Desactivar", MainWindow.COLOR_ADVERTENCIA);
        JButton btnActualizar= crearBoton("🔁 Actualizar", MainWindow.COLOR_PRIMARIO);

        btnNuevo.addActionListener(e -> abrirFormularioNuevo());
        btnEditar.addActionListener(e -> abrirFormularioEditar());
        btnActivar.addActionListener(e -> toggleActivar());
        btnActualizar.addActionListener(e -> cargarDatos());

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnActivar);
        panelBotones.add(btnActualizar);

        // Filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelFiltros.setBackground(MainWindow.COLOR_FONDO);

        panelFiltros.add(new JLabel("Tipo:"));
        cmbFiltroTipo = new JComboBox<>(new String[]{"TODOS", "INTERNET", "TV"});
        cmbFiltroTipo.addActionListener(e -> filtrar());

        panelFiltros.add(cmbFiltroTipo);
        panelFiltros.add(new JLabel("  Buscar:"));
        txtBuscar = new JTextField(18);
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });
        panelFiltros.add(txtBuscar);

        lblContador = new JLabel("  0 registros");
        lblContador.setFont(new Font("Arial", Font.BOLD, 12));
        lblContador.setForeground(MainWindow.COLOR_PRIMARIO);
        panelFiltros.add(lblContador);

        panelToolbar.add(panelBotones, BorderLayout.WEST);
        panelToolbar.add(panelFiltros, BorderLayout.EAST);

        // ===== TABLA =====
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        configurarTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(MainWindow.COLOR_SECUNDARIO));

        // ===== PANEL RESUMEN =====
        JPanel panelResumen = crearPanelResumen();

        add(panelToolbar, BorderLayout.NORTH);
        add(scroll,       BorderLayout.CENTER);
        add(panelResumen, BorderLayout.SOUTH);
    }

    private void configurarTabla() {
        tabla.setRowHeight(26);
        tabla.setFont(new Font("Arial", Font.PLAIN, 12));
        tabla.setSelectionBackground(MainWindow.COLOR_ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(new Color(200, 215, 230));
        tabla.setShowGrid(true);

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(MainWindow.COLOR_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));

        // Anchos de columnas
        int[] anchos = {80, 160, 200, 90, 90, 90, 80, 80, 70};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // Renderer personalizado para colorear por stock y tipo
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setHorizontalAlignment(CENTER);

                if (!isSelected) {
                    String tipo = (String) tbl.getValueAt(row, 3);
                    String stockStr = tbl.getValueAt(row, 5) != null ? tbl.getValueAt(row, 5).toString() : "0";
                    String stockMinStr = tbl.getValueAt(row, 6) != null ? tbl.getValueAt(row, 6).toString() : "0";
                    String estado = (String) tbl.getValueAt(row, 8);

                    try {
                        int stock = Integer.parseInt(stockStr);
                        int stockMin = Integer.parseInt(stockMinStr);
                        if (!"SI".equals(estado)) {
                            c.setBackground(new Color(245, 245, 245));
                            c.setForeground(Color.GRAY);
                        } else if (stock <= stockMin) {
                            c.setBackground(new Color(255, 200, 200));
                            c.setForeground(new Color(180, 0, 0));
                        } else if ("INTERNET".equals(tipo)) {
                            c.setBackground(row % 2 == 0 ? new Color(230, 245, 255) : Color.WHITE);
                            c.setForeground(Color.BLACK);
                        } else if ("TV".equals(tipo)) {
                            c.setBackground(row % 2 == 0 ? new Color(230, 255, 230) : Color.WHITE);
                            c.setForeground(Color.BLACK);
                        } else {
                            c.setBackground(row % 2 == 0 ? new Color(248, 248, 248) : Color.WHITE);
                            c.setForeground(Color.BLACK);
                        }
                    } catch (Exception ex) {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) abrirFormularioEditar();
            }
        });
    }

    private JPanel crearPanelResumen() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panel.setBackground(new Color(220, 235, 250));
        panel.setBorder(BorderFactory.createTitledBorder("Leyenda de colores"));

        agregarLeyenda(panel, new Color(255, 200, 200), "Stock bajo (≤ mínimo)");
        agregarLeyenda(panel, new Color(230, 245, 255), "Material INTERNET");
        agregarLeyenda(panel, new Color(230, 255, 230), "Material TV");
        agregarLeyenda(panel, new Color(245, 245, 245), "Material inactivo");

        return panel;
    }

    private void agregarLeyenda(JPanel panel, Color color, String texto) {
        JPanel cuadro = new JPanel();
        cuadro.setBackground(color);
        cuadro.setPreferredSize(new Dimension(20, 16));
        cuadro.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.add(cuadro);
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lbl);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void cargarDatos() {
        try {
            List<Material> materiales = excelService.listarMateriales();
            modeloTabla.setRowCount(0);
            for (Material m : materiales) {
                modeloTabla.addRow(new Object[]{
                    m.getIdMaterial(), m.getNombre(), m.getDescripcion(),
                    m.getTipo(), m.getUnidad(), m.getStockActual(),
                    m.getStockMinimo(), m.getStockMaximo(),
                    m.isActivo() ? "SI" : "NO"
                });
            }
            lblContador.setText("  " + materiales.size() + " registros");
            mainWindow.setEstado("Materiales cargados: " + materiales.size() + " registros",
                                 MainWindow.COLOR_EXITO);
            filtrar();
        } catch (Exception ex) {
            mainWindow.setEstado("Error al cargar materiales: " + ex.getMessage(),
                                 MainWindow.COLOR_ALERTA);
        }
    }

    private void filtrar() {
        String busqueda = txtBuscar.getText().toLowerCase().trim();
        String tipoFiltro = (String) cmbFiltroTipo.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(sorter);

        List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();
        if (!busqueda.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + busqueda));
        }
        if (!"TODOS".equals(tipoFiltro)) {
            filters.add(RowFilter.regexFilter("(?i)" + tipoFiltro, 3));
        }
        if (!filters.isEmpty()) {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        } else {
            sorter.setRowFilter(null);
        }
        lblContador.setText("  " + tabla.getRowCount() + " registros");
    }

    private void abrirFormularioNuevo() {
        DialogMaterial dialog = new DialogMaterial(mainWindow, excelService, null);
        dialog.setVisible(true);
        if (dialog.isGuardado()) cargarDatos();
    }

    private void abrirFormularioEditar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un material para editar.",
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabla.convertRowIndexToModel(fila);
        String id = (String) modeloTabla.getValueAt(modelRow, 0);
        try {
            Material material = null;
            for (Material m : excelService.listarMateriales()) {
                if (m.getIdMaterial().equals(id)) { material = m; break; }
            }
            DialogMaterial dialog = new DialogMaterial(mainWindow, excelService, material);
            dialog.setVisible(true);
            if (dialog.isGuardado()) cargarDatos();
        } catch (Exception ex) {
            mainWindow.setEstado("Error: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void toggleActivar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un material.",
                "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabla.convertRowIndexToModel(fila);
        String id = (String) modeloTabla.getValueAt(modelRow, 0);
        String estadoActual = (String) modeloTabla.getValueAt(modelRow, 8);
        String nuevoEstado = "SI".equals(estadoActual) ? "inactivo" : "activo";

        int conf = JOptionPane.showConfirmDialog(this,
            "¿Cambiar el material a " + nuevoEstado + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            for (Material m : excelService.listarMateriales()) {
                if (m.getIdMaterial().equals(id)) {
                    m.setActivo(!m.isActivo());
                    excelService.guardarMaterial(m);
                    break;
                }
            }
            cargarDatos();
            mainWindow.setEstado("Material actualizado correctamente.", MainWindow.COLOR_EXITO);
        } catch (Exception ex) {
            mainWindow.setEstado("Error: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }
}
