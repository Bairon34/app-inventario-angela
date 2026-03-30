package com.inventario.ui;

import com.inventario.model.*;
import com.inventario.service.ExcelService;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

/**
 * Panel de movimientos de materiales
 * Permite registrar entregas a técnicos, entradas, devoluciones y ajustes
 */
public class PanelMovimientos extends JPanel {

    private ExcelService excelService;
    private MainWindow mainWindow;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JSpinner spinnerDesde, spinnerHasta;
    private JComboBox<String> cmbFiltroTipo, cmbFiltroTecnico;
    private JLabel lblContador, lblTotalEntradas, lblTotalSalidas;
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd/MM/yyyy");

    private static final String[] COLUMNAS = {
        "ID Movimiento", "Fecha", "Hora", "Material", "Tipo Mov.", "Cantidad",
        "Técnico", "Tipo Servicio", "Orden Trabajo", "Stock Ant.", "Stock Nuevo"
    };

    public PanelMovimientos(ExcelService excelService, MainWindow mainWindow) {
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
        JPanel panelToolbar = new JPanel(new GridLayout(2, 1, 3, 3));
        panelToolbar.setBackground(MainWindow.COLOR_FONDO);

        // Fila 1: Acciones
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        panelAcciones.setBackground(MainWindow.COLOR_FONDO);

        JButton btnNuevaEntrada   = crearBoton("⬆️ Registrar Entrada", new Color(0, 128, 0));
        JButton btnNuevaSalida    = crearBoton("⬇️ Entregar a Técnico", MainWindow.COLOR_ALERTA);
        JButton btnDevolucion     = crearBoton("↩️ Devolución", MainWindow.COLOR_ADVERTENCIA);
        JButton btnAjuste         = crearBoton("⚙️ Ajuste", MainWindow.COLOR_SECUNDARIO);
        JButton btnActualizar     = crearBoton("🔁 Actualizar", MainWindow.COLOR_PRIMARIO);

        btnNuevaEntrada.addActionListener(e -> abrirDialogoMovimiento(Movimiento.TIPO_ENTRADA));
        btnNuevaSalida.addActionListener(e -> abrirDialogoMovimiento(Movimiento.TIPO_SALIDA));
        btnDevolucion.addActionListener(e -> abrirDialogoMovimiento(Movimiento.TIPO_DEVOLUCION));
        btnAjuste.addActionListener(e -> abrirDialogoMovimiento(Movimiento.TIPO_AJUSTE));
        btnActualizar.addActionListener(e -> cargarDatos());

        panelAcciones.add(btnNuevaEntrada);
        panelAcciones.add(btnNuevaSalida);
        panelAcciones.add(btnDevolucion);
        panelAcciones.add(btnAjuste);
        panelAcciones.add(btnActualizar);

        // Fila 2: Filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        panelFiltros.setBackground(new Color(235, 243, 255));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros"));

        // Filtro por fechas
        Calendar calInicio = Calendar.getInstance();
        calInicio.set(Calendar.DAY_OF_MONTH, 1);
        SpinnerDateModel modelDesde = new SpinnerDateModel(calInicio.getTime(), null, new Date(), Calendar.DAY_OF_MONTH);
        spinnerDesde = new JSpinner(modelDesde);
        JSpinner.DateEditor edDesde = new JSpinner.DateEditor(spinnerDesde, "dd/MM/yyyy");
        spinnerDesde.setEditor(edDesde);
        spinnerDesde.setPreferredSize(new Dimension(120, 25));

        SpinnerDateModel modelHasta = new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH);
        spinnerHasta = new JSpinner(modelHasta);
        JSpinner.DateEditor edHasta = new JSpinner.DateEditor(spinnerHasta, "dd/MM/yyyy");
        spinnerHasta.setEditor(edHasta);
        spinnerHasta.setPreferredSize(new Dimension(120, 25));

        cmbFiltroTipo = new JComboBox<>(new String[]{"TODOS", "ENTRADA", "SALIDA", "DEVOLUCION", "AJUSTE"});
        cmbFiltroTecnico = new JComboBox<>();
        cmbFiltroTecnico.addItem("TODOS");
        cmbFiltroTecnico.setPreferredSize(new Dimension(180, 25));

        JButton btnFiltrar = crearBoton("🔍 Filtrar", MainWindow.COLOR_PRIMARIO);
        btnFiltrar.addActionListener(e -> aplicarFiltros());

        panelFiltros.add(new JLabel("Desde:"));
        panelFiltros.add(spinnerDesde);
        panelFiltros.add(new JLabel("  Hasta:"));
        panelFiltros.add(spinnerHasta);
        panelFiltros.add(new JLabel("  Tipo:"));
        panelFiltros.add(cmbFiltroTipo);
        panelFiltros.add(new JLabel("  Técnico:"));
        panelFiltros.add(cmbFiltroTecnico);
        panelFiltros.add(btnFiltrar);

        lblContador = new JLabel("  0 movimientos");
        lblContador.setFont(new Font("Arial", Font.BOLD, 12));
        lblContador.setForeground(MainWindow.COLOR_PRIMARIO);
        panelFiltros.add(lblContador);

        panelToolbar.add(panelAcciones);
        panelToolbar.add(panelFiltros);

        // ===== TABLA =====
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        configurarTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(MainWindow.COLOR_SECUNDARIO));

        // ===== RESUMEN =====
        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panelResumen.setBackground(new Color(220, 235, 250));
        panelResumen.setBorder(BorderFactory.createTitledBorder("Resumen del período"));

        lblTotalEntradas = new JLabel("Total Entradas: 0");
        lblTotalEntradas.setFont(new Font("Arial", Font.BOLD, 12));
        lblTotalEntradas.setForeground(new Color(0, 128, 0));

        lblTotalSalidas = new JLabel("Total Salidas: 0");
        lblTotalSalidas.setFont(new Font("Arial", Font.BOLD, 12));
        lblTotalSalidas.setForeground(MainWindow.COLOR_ALERTA);

        panelResumen.add(new JLabel("📊 "));
        panelResumen.add(lblTotalEntradas);
        panelResumen.add(new JLabel("  |  "));
        panelResumen.add(lblTotalSalidas);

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

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(MainWindow.COLOR_PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));

        int[] anchos = {110, 90, 70, 160, 100, 70, 160, 90, 100, 80, 80};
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
                    String tipo = tbl.getValueAt(row, 4) != null ? tbl.getValueAt(row, 4).toString() : "";
                    switch (tipo) {
                        case "ENTRADA":
                            c.setBackground(new Color(220, 255, 220)); break;
                        case "SALIDA":
                            c.setBackground(new Color(255, 220, 220)); break;
                        case "DEVOLUCION":
                            c.setBackground(new Color(255, 250, 205)); break;
                        case "AJUSTE":
                            c.setBackground(new Color(220, 220, 255)); break;
                        default:
                            c.setBackground(row % 2 == 0 ? new Color(248, 248, 248) : Color.WHITE);
                    }
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
    }

    public void cargarDatos() {
        try {
            // Cargar combo de técnicos
            List<Tecnico> tecnicos = excelService.listarTecnicos();
            cmbFiltroTecnico.removeAllItems();
            cmbFiltroTecnico.addItem("TODOS");
            for (Tecnico t : tecnicos) {
                if (t.isActivo()) {
                    cmbFiltroTecnico.addItem(t.getIdTecnico() + " - " + t.getNombreCompleto());
                }
            }
            aplicarFiltros();
        } catch (Exception ex) {
            mainWindow.setEstado("Error al cargar movimientos: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void aplicarFiltros() {
        try {
            Date desde = (Date) spinnerDesde.getValue();
            Date hasta = (Date) spinnerHasta.getValue();
            List<Movimiento> movimientos = excelService.listarMovimientosPorFecha(desde, hasta);

            // Filtro por tipo
            String tipoFiltro = (String) cmbFiltroTipo.getSelectedItem();
            // Filtro por técnico
            String tecFiltro = (String) cmbFiltroTecnico.getSelectedItem();
            String idTecFiltro = "";
            if (tecFiltro != null && !"TODOS".equals(tecFiltro)) {
                idTecFiltro = tecFiltro.split(" - ")[0];
            }

            modeloTabla.setRowCount(0);
            int totalEntradas = 0, totalSalidas = 0;

            for (Movimiento m : movimientos) {
                if (!"TODOS".equals(tipoFiltro) && !tipoFiltro.equals(m.getTipoMovimiento())) continue;
                if (!idTecFiltro.isEmpty() && !idTecFiltro.equals(m.getIdTecnico())) continue;

                modeloTabla.addRow(new Object[]{
                    m.getIdMovimiento(),
                    m.getFecha() != null ? SDF.format(m.getFecha()) : "",
                    m.getHora(),
                    m.getNombreMaterial(),
                    m.getTipoMovimiento(),
                    m.getCantidad(),
                    m.getNombreTecnico(),
                    m.getTipoServicio(),
                    m.getOrdenTrabajo(),
                    m.getStockAnterior(),
                    m.getStockNuevo()
                });

                if (Movimiento.TIPO_ENTRADA.equals(m.getTipoMovimiento()) ||
                    Movimiento.TIPO_DEVOLUCION.equals(m.getTipoMovimiento())) {
                    totalEntradas += m.getCantidad();
                } else if (Movimiento.TIPO_SALIDA.equals(m.getTipoMovimiento())) {
                    totalSalidas += m.getCantidad();
                }
            }

            lblContador.setText("  " + modeloTabla.getRowCount() + " movimientos");
            lblTotalEntradas.setText("Total Entradas/Devoluciones: " + totalEntradas + " unidades");
            lblTotalSalidas.setText("Total Salidas: " + totalSalidas + " unidades");
            mainWindow.setEstado("Movimientos cargados: " + modeloTabla.getRowCount(), MainWindow.COLOR_EXITO);

        } catch (Exception ex) {
            mainWindow.setEstado("Error al filtrar: " + ex.getMessage(), MainWindow.COLOR_ALERTA);
        }
    }

    private void abrirDialogoMovimiento(String tipoMovimiento) {
        try {
            List<Material> materiales = excelService.listarMateriales();
            List<Tecnico> tecnicos    = excelService.listarTecnicos();
            DialogMovimiento dialog = new DialogMovimiento(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                excelService, tipoMovimiento, materiales, tecnicos);
            dialog.setVisible(true);
            if (dialog.isRegistrado()) {
                cargarDatos();
                mainWindow.setEstado("Movimiento registrado correctamente.", MainWindow.COLOR_EXITO);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
