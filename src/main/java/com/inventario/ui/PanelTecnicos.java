package com.inventario.ui;

import com.inventario.model.Tecnico;
import com.inventario.service.ExcelService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * Panel de gestión de técnicos
 */
public class PanelTecnicos extends JPanel {

    private ExcelService excelService;
    private MainWindow mainWindow;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltroZona;
    private JLabel lblContador;

    private static final String[] COLUMNAS = {
        "ID Técnico", "Nombre", "Apellido", "Cédula", "Teléfono", "Zona", "Especialidad", "Activo"
    };

    public PanelTecnicos(ExcelService excelService, MainWindow mainWindow) {
        this.excelService = excelService;
        this.mainWindow   = mainWindow;
        initUI();
        cargarDatos();
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));
        setBackground(MainWindow.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== TOOLBAR =====
        JPanel panelToolbar = new JPanel(new BorderLayout(5, 5));
        panelToolbar.setBackground(MainWindow.COLOR_FONDO);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelBotones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnNuevo  = crearBoton("➕ Nuevo Técnico", MainWindow.COLOR_EXITO);
        JButton btnEditar = crearBoton("✏️ Editar", MainWindow.COLOR_SECUNDARIO);
        JButton btnAct    = crearBoton("🔁 Actualizar", MainWindow.COLOR_PRIMARIO);

        btnNuevo.addActionListener(e -> abrirFormularioNuevo());
        btnEditar.addActionListener(e -> abrirFormularioEditar());
        btnAct.addActionListener(e -> cargarDatos());

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnAct);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelFiltros.setBackground(MainWindow.COLOR_FONDO);

        panelFiltros.add(new JLabel("Zona:"));
        cmbFiltroZona = new JComboBox<>(new String[]{
            "TODAS", "Norte", "Sur", "Centro", "Oriente", "Occidente"
        });
        cmbFiltroZona.addActionListener(e -> filtrar());
        panelFiltros.add(cmbFiltroZona);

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
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        configurarTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(MainWindow.COLOR_SECUNDARIO));

        add(panelToolbar, BorderLayout.NORTH);
        add(scroll,       BorderLayout.CENTER);
    }

    private void configurarTabla() {
        tabla.setRowHeight(26);
        tabla.setFont(new Font("Arial", Font.PLAIN, 12));
        tabla.setSelectionBackground(MainWindow.COLOR_ACENTO);
        tabla.setSelectionForeground(Color.WHITE);
        tabla.setGridColor(new Color(200, 215, 230));

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(MainWindow.COLOR_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));

        int[] anchos = {90, 120, 120, 110, 110, 100, 150, 70};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setHorizontalAlignment(CENTER);
                if (!isSelected) {
                    String activo = tbl.getValueAt(row, 7) != null ? tbl.getValueAt(row, 7).toString() : "NO";
                    if (!"SI".equals(activo)) {
                        c.setBackground(new Color(245, 245, 245));
                        c.setForeground(Color.GRAY);
                    } else {
                        c.setBackground(row % 2 == 0 ? new Color(240, 248, 255) : Color.WHITE);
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

    public void cargarDatos() {
        try {
            List<Tecnico> tecnicos = excelService.listarTecnicos();
            modeloTabla.setRowCount(0);
            for (Tecnico t : tecnicos) {
                modeloTabla.addRow(new Object[]{
                    t.getIdTecnico(), t.getNombre(), t.getApellido(),
                    t.getCedula(), t.getTelefono(), t.getZona(),
                    t.getEspecialidad(), t.isActivo() ? "SI" : "NO"
                });
            }
            lblContador.setText("  " + tecnicos.size() + " registros");
            mainWindow.setEstado("Técnicos cargados: " + tecnicos.size(), MainWindow.COLOR_EXITO);
            filtrar();
        } catch (Exception ex) {
            mainWindow.setEstado("Error al cargar técnicos: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void filtrar() {
        String busq = txtBuscar.getText().toLowerCase().trim();
        String zona = (String) cmbFiltroZona.getSelectedItem();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modeloTabla);
        tabla.setRowSorter(sorter);
        List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();
        if (!busq.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + busq));
        if (!"TODAS".equals(zona)) filters.add(RowFilter.regexFilter("(?i)" + zona, 5));
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        lblContador.setText("  " + tabla.getRowCount() + " registros");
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

    private void abrirFormularioNuevo() {
        DialogTecnico dialog = new DialogTecnico((JFrame) SwingUtilities.getWindowAncestor(this), excelService, null);
        dialog.setVisible(true);
        if (dialog.isGuardado()) cargarDatos();
    }

    private void abrirFormularioEditar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un técnico para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tabla.convertRowIndexToModel(fila);
        String id = (String) modeloTabla.getValueAt(modelRow, 0);
        try {
            Tecnico tec = null;
            for (Tecnico t : excelService.listarTecnicos()) {
                if (t.getIdTecnico().equals(id)) { tec = t; break; }
            }
            DialogTecnico dialog = new DialogTecnico((JFrame) SwingUtilities.getWindowAncestor(this), excelService, tec);
            dialog.setVisible(true);
            if (dialog.isGuardado()) cargarDatos();
        } catch (Exception ex) {
            mainWindow.setEstado("Error: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }
}
