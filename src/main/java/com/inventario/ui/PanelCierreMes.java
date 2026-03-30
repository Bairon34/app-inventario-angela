package com.inventario.ui;

import com.inventario.model.CierreMes;
import com.inventario.service.ExcelService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Panel de cierre de mes y reportes consolidados
 */
public class PanelCierreMes extends JPanel {

    private ExcelService excelService;
    private MainWindow mainWindow;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cmbPeriodo;
    private JLabel lblResumen, lblTotalInternet, lblTotalTV, lblTotalGeneral;

    private static final String[] COLUMNAS = {
        "ID Cierre", "Período", "Fecha Cierre", "ID Material", "Material",
        "Tipo", "Stock Inicio", "Entradas", "Salidas", "Stock Final",
        "Val. Unitario", "Val. Total", "Estado"
    };

    public PanelCierreMes(ExcelService excelService, MainWindow mainWindow) {
        this.excelService = excelService;
        this.mainWindow   = mainWindow;
        initUI();
        cargarPeriodos();
    }

    private void initUI() {
        setLayout(new BorderLayout(5, 5));
        setBackground(MainWindow.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== PANEL SUPERIOR =====
        JPanel panelSup = new JPanel(new GridLayout(2, 1, 3, 3));
        panelSup.setBackground(MainWindow.COLOR_FONDO);

        // Botones de acción
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        panelAcciones.setBackground(new Color(220, 235, 250));
        panelAcciones.setBorder(BorderFactory.createTitledBorder("Gestión de Cierre de Mes"));

        JButton btnGenerarCierre = crearBoton("📊 Generar Cierre del Mes", MainWindow.COLOR_PRIMARIO);
        JButton btnVerConsolidado = crearBoton("📋 Ver Consolidado", MainWindow.COLOR_SECUNDARIO);
        JButton btnActualizar    = crearBoton("🔁 Actualizar", new Color(80, 80, 80));

        btnGenerarCierre.addActionListener(e -> generarCierre());
        btnVerConsolidado.addActionListener(e -> verConsolidado());
        btnActualizar.addActionListener(e -> {
            cargarPeriodos();
            cargarDatosDelPeriodo();
        });

        panelAcciones.add(btnGenerarCierre);
        panelAcciones.add(btnVerConsolidado);
        panelAcciones.add(btnActualizar);

        // Selector de período
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        panelFiltro.setBackground(MainWindow.COLOR_FONDO);

        panelFiltro.add(new JLabel("📅 Período (YYYY-MM):"));
        cmbPeriodo = new JComboBox<>();
        cmbPeriodo.setEditable(true);
        cmbPeriodo.setPreferredSize(new Dimension(130, 28));
        // Agregar mes actual como opción por defecto
        String mesActual = new SimpleDateFormat("yyyy-MM").format(new Date());
        cmbPeriodo.addItem(mesActual);
        cmbPeriodo.setSelectedItem(mesActual);
        cmbPeriodo.addActionListener(e -> cargarDatosDelPeriodo());
        panelFiltro.add(cmbPeriodo);

        lblResumen = new JLabel("  Seleccione un período para ver el consolidado");
        lblResumen.setFont(new Font("Arial", Font.ITALIC, 12));
        lblResumen.setForeground(Color.GRAY);
        panelFiltro.add(lblResumen);

        panelSup.add(panelAcciones);
        panelSup.add(panelFiltro);

        // ===== TABLA =====
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        configurarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(MainWindow.COLOR_SECUNDARIO));

        // ===== PANEL RESUMEN =====
        JPanel panelResumen = new JPanel(new GridLayout(1, 4, 10, 5));
        panelResumen.setBackground(new Color(220, 235, 250));
        panelResumen.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        lblTotalInternet  = crearLabelResumen("📡 Total INTERNET: 0 items", new Color(0, 80, 160));
        lblTotalTV        = crearLabelResumen("📺 Total TV: 0 items", new Color(0, 120, 50));
        lblTotalGeneral   = crearLabelResumen("📦 Total General: 0 items", MainWindow.COLOR_PRIMARIO);
        JLabel lblLeyenda = crearLabelResumen("🟢 Verde=OK  🔴 Rojo=Sin movimiento", Color.DARK_GRAY);

        panelResumen.add(lblTotalInternet);
        panelResumen.add(lblTotalTV);
        panelResumen.add(lblTotalGeneral);
        panelResumen.add(lblLeyenda);

        add(panelSup,      BorderLayout.NORTH);
        add(scroll,        BorderLayout.CENTER);
        add(panelResumen,  BorderLayout.SOUTH);
    }

    private JLabel crearLabelResumen(String texto, Color color) {
        JLabel lbl = new JLabel(texto, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(color);
        return lbl;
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
        header.setFont(new Font("Arial", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 30));

        int[] anchos = {100, 80, 100, 90, 160, 80, 90, 80, 80, 90, 90, 90, 80};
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
                    Object salObj = tbl.getValueAt(row, 8);
                    int salidas = 0;
                    try { salidas = Integer.parseInt(salObj != null ? salObj.toString() : "0"); } catch (Exception e) {}
                    String tipo = tbl.getValueAt(row, 5) != null ? tbl.getValueAt(row, 5).toString() : "";
                    if (salidas == 0) {
                        c.setBackground(new Color(255, 245, 245)); // sin movimiento
                        c.setForeground(Color.GRAY);
                    } else if ("INTERNET".equals(tipo)) {
                        c.setBackground(new Color(230, 245, 255));
                        c.setForeground(Color.BLACK);
                    } else if ("TV".equals(tipo)) {
                        c.setBackground(new Color(230, 255, 235));
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(row % 2 == 0 ? new Color(248, 248, 248) : Color.WHITE);
                        c.setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });
    }

    private void cargarPeriodos() {
        try {
            List<CierreMes> cierres = excelService.listarCierres();
            Set<String> periodos = new LinkedHashSet<>();
            // Agregar últimos 12 meses
            Calendar cal = Calendar.getInstance();
            for (int i = 0; i < 12; i++) {
                periodos.add(new SimpleDateFormat("yyyy-MM").format(cal.getTime()));
                cal.add(Calendar.MONTH, -1);
            }
            for (CierreMes c : cierres) {
                if (c.getPeriodo() != null) periodos.add(c.getPeriodo());
            }
            String selected = cmbPeriodo.getSelectedItem() != null ?
                cmbPeriodo.getSelectedItem().toString() : new SimpleDateFormat("yyyy-MM").format(new Date());
            cmbPeriodo.removeAllItems();
            for (String p : periodos) cmbPeriodo.addItem(p);
            cmbPeriodo.setSelectedItem(selected);
        } catch (Exception ex) {
            mainWindow.setEstado("Error al cargar períodos: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void cargarDatosDelPeriodo() {
        Object selObj = cmbPeriodo.getSelectedItem();
        if (selObj == null) return;
        String periodo = selObj.toString().trim();
        if (periodo.isEmpty()) return;

        try {
            List<CierreMes> cierres = excelService.listarCierresPorPeriodo(periodo);
            modeloTabla.setRowCount(0);

            int totalInternet = 0, totalTV = 0, totalGeneral = 0;
            for (CierreMes c : cierres) {
                modeloTabla.addRow(new Object[]{
                    c.getIdCierre(), c.getPeriodo(),
                    c.getFechaCierre() != null ? new SimpleDateFormat("dd/MM/yyyy").format(c.getFechaCierre()) : "",
                    c.getIdMaterial(), c.getNombreMaterial(), c.getTipo(),
                    c.getStockInicio(), c.getEntradas(), c.getSalidas(),
                    c.getStockFinal(),
                    String.format("%.2f", c.getValorUnitario()),
                    String.format("%.2f", c.getValorTotal()),
                    c.getEstado()
                });
                totalGeneral++;
                if ("INTERNET".equals(c.getTipo())) totalInternet++;
                else if ("TV".equals(c.getTipo())) totalTV++;
            }

            lblTotalInternet.setText("📡 Total INTERNET: " + totalInternet + " materiales");
            lblTotalTV.setText("📺 Total TV: " + totalTV + " materiales");
            lblTotalGeneral.setText("📦 Total: " + totalGeneral + " materiales");

            if (cierres.isEmpty()) {
                lblResumen.setText("  No hay cierre para el período " + periodo + ". Genere un cierre primero.");
                lblResumen.setForeground(MainWindow.COLOR_ADVERTENCIA);
            } else {
                lblResumen.setText("  Consolidado del período " + periodo + " — " + totalGeneral + " materiales");
                lblResumen.setForeground(MainWindow.COLOR_EXITO);
            }
            mainWindow.setEstado("Cierre cargado: " + totalGeneral + " materiales para " + periodo,
                MainWindow.COLOR_EXITO);
        } catch (Exception ex) {
            mainWindow.setEstado("Error al cargar cierre: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void generarCierre() {
        Object selObj = cmbPeriodo.getSelectedItem();
        if (selObj == null || selObj.toString().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un período en formato YYYY-MM (ej: 2024-03).",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String periodo = selObj.toString().trim();
        if (!periodo.matches("\\d{4}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Formato de período inválido. Use YYYY-MM (ej: 2025-01).",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar mes válido
        int mes = Integer.parseInt(periodo.substring(5));
        if (mes < 1 || mes > 12) {
            JOptionPane.showMessageDialog(this, "El mes debe estar entre 01 y 12.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
            "¿Desea generar el cierre consolidado para el período " + periodo + "?\n\n" +
            "Esto calculará entradas, salidas y stock final de todos los materiales\n" +
            "basado en los movimientos registrados en ese período.",
            "Confirmar Cierre de Mes", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (conf != JOptionPane.YES_OPTION) return;

        String usuario = JOptionPane.showInputDialog(this, "Usuario que realiza el cierre:",
            System.getProperty("user.name", "ADMIN"));
        if (usuario == null || usuario.trim().isEmpty()) usuario = "SISTEMA";

        try {
            mainWindow.setEstado("Generando cierre del período " + periodo + "...", MainWindow.COLOR_ADVERTENCIA);
            excelService.generarCierreMes(periodo, usuario);
            cargarPeriodos();
            cmbPeriodo.setSelectedItem(periodo);
            cargarDatosDelPeriodo();
            JOptionPane.showMessageDialog(this,
                "✅ Cierre del período " + periodo + " generado correctamente.\n" +
                "Los datos están disponibles en la hoja CIERRE_MES del archivo Excel.",
                "Cierre Generado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar cierre: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            mainWindow.setEstado("Error al generar cierre.", MainWindow.COLOR_ALERTA);
        }
    }

    private void verConsolidado() {
        Object selObj = cmbPeriodo.getSelectedItem();
        if (selObj == null) return;
        String periodo = selObj.toString().trim();

        try {
            List<CierreMes> cierres = excelService.listarCierresPorPeriodo(periodo);
            if (cierres.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay datos de cierre para el período " + periodo + ".\nGenere un cierre primero.",
                    "Sin datos", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Construir reporte
            StringBuilder sb = new StringBuilder();
            sb.append("════════════════════════════════════════════════\n");
            sb.append("   CONSOLIDADO DE INVENTARIO — PERÍODO: ").append(periodo).append("\n");
            sb.append("════════════════════════════════════════════════\n\n");

            int totalEntradas = 0, totalSalidas = 0;
            int countInternet = 0, countTV = 0;

            // Sección INTERNET
            sb.append("── MATERIALES INTERNET ──────────────────────────\n");
            for (CierreMes c : cierres) {
                if ("INTERNET".equals(c.getTipo())) {
                    sb.append(String.format("  %-30s Inicio:%4d  Ent:%4d  Sal:%4d  Final:%4d\n",
                        c.getNombreMaterial(), c.getStockInicio(),
                        c.getEntradas(), c.getSalidas(), c.getStockFinal()));
                    totalEntradas += c.getEntradas();
                    totalSalidas  += c.getSalidas();
                    countInternet++;
                }
            }
            sb.append("\n── MATERIALES TV ────────────────────────────────\n");
            for (CierreMes c : cierres) {
                if ("TV".equals(c.getTipo())) {
                    sb.append(String.format("  %-30s Inicio:%4d  Ent:%4d  Sal:%4d  Final:%4d\n",
                        c.getNombreMaterial(), c.getStockInicio(),
                        c.getEntradas(), c.getSalidas(), c.getStockFinal()));
                    totalEntradas += c.getEntradas();
                    totalSalidas  += c.getSalidas();
                    countTV++;
                }
            }
            sb.append("\n════════════════════════════════════════════════\n");
            sb.append(String.format("  Materiales INTERNET: %d  |  TV: %d  |  Total: %d\n",
                countInternet, countTV, cierres.size()));
            sb.append(String.format("  Total Entradas: %d  |  Total Salidas: %d\n",
                totalEntradas, totalSalidas));
            sb.append("════════════════════════════════════════════════\n");
            sb.append("  Generado: ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date())).append("\n");

            JTextArea area = new JTextArea(sb.toString());
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            area.setBackground(new Color(245, 250, 255));
            JScrollPane sp = new JScrollPane(area);
            sp.setPreferredSize(new Dimension(600, 400));

            JOptionPane.showMessageDialog(this, sp,
                "📊 Consolidado Período " + periodo, JOptionPane.PLAIN_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar consolidado: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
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
}
