package com.inventario.ui;

import com.inventario.service.ExcelService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * Ventana principal del sistema de inventario
 */
public class MainWindow extends JFrame {

    private ExcelService excelService;
    private JTabbedPane tabbedPane;
    private JLabel lblArchivo;
    private JLabel lblEstado;

    // Colores del tema
    public static final Color COLOR_PRIMARIO   = new Color(31, 78, 121);
    public static final Color COLOR_SECUNDARIO = new Color(46, 117, 182);
    public static final Color COLOR_ACENTO     = new Color(0, 176, 240);
    public static final Color COLOR_FONDO      = new Color(240, 248, 255);
    public static final Color COLOR_EXITO      = new Color(0, 128, 0);
    public static final Color COLOR_ALERTA     = new Color(200, 0, 0);
    public static final Color COLOR_ADVERTENCIA= new Color(255, 140, 0);

    public MainWindow() {
        initComponents();
        configurarVentana();
    }

    private void configurarVentana() {
        setTitle("📦 Sistema de Gestión de Inventario v1.0");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int r = JOptionPane.showConfirmDialog(MainWindow.this,
                    "¿Desea cerrar el sistema de inventario?",
                    "Confirmar salida", JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
                if (r == JOptionPane.YES_OPTION) System.exit(0);
            }
        });

        // Icono de la aplicación (usando texto como icono)
        try {
            Image img = createAppIcon();
            setIconImage(img);
        } catch (Exception ignored) {}
    }

    private Image createAppIcon() {
        java.awt.image.BufferedImage img =
            new java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(COLOR_PRIMARIO);
        g.fillRect(0, 0, 32, 32);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("I", 10, 24);
        g.dispose();
        return img;
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // ===== BARRA SUPERIOR =====
        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(COLOR_PRIMARIO);
        panelTop.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        JLabel lblTitulo = new JLabel("  📦 SISTEMA DE GESTIÓN DE INVENTARIO");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);

        JPanel panelArchivo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelArchivo.setBackground(COLOR_PRIMARIO);

        lblArchivo = new JLabel("Sin archivo cargado");
        lblArchivo.setFont(new Font("Arial", Font.PLAIN, 11));
        lblArchivo.setForeground(new Color(180, 220, 255));

        JButton btnCargar = crearBotonTop("📂 Cargar Excel", COLOR_SECUNDARIO);
        JButton btnNuevo  = crearBotonTop("➕ Nuevo Archivo", new Color(0, 120, 80));

        btnCargar.addActionListener(e -> cargarArchivo());
        btnNuevo.addActionListener(e -> crearNuevoArchivo());

        panelArchivo.add(lblArchivo);
        panelArchivo.add(btnNuevo);
        panelArchivo.add(btnCargar);

        panelTop.add(lblTitulo, BorderLayout.WEST);
        panelTop.add(panelArchivo, BorderLayout.EAST);

        // ===== PANEL CENTRAL CON TABS =====
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));
        tabbedPane.setBackground(COLOR_FONDO);

        // Mostrar pantalla de bienvenida hasta cargar archivo
        JPanel panelBienvenida = crearPanelBienvenida();
        tabbedPane.addTab("🏠 Inicio", panelBienvenida);

        // ===== BARRA DE ESTADO =====
        JPanel panelEstado = new JPanel(new BorderLayout());
        panelEstado.setBackground(new Color(220, 230, 240));
        panelEstado.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));

        lblEstado = new JLabel("Listo - Cargue o cree un archivo Excel para comenzar");
        lblEstado.setFont(new Font("Arial", Font.PLAIN, 11));
        lblEstado.setForeground(Color.DARK_GRAY);

        JLabel lblVersion = new JLabel("v1.0 | JDK 1.8 | Apache POI");
        lblVersion.setFont(new Font("Arial", Font.PLAIN, 10));
        lblVersion.setForeground(Color.GRAY);

        panelEstado.add(lblEstado, BorderLayout.WEST);
        panelEstado.add(lblVersion, BorderLayout.EAST);

        add(panelTop, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(panelEstado, BorderLayout.SOUTH);
    }

    private JButton crearBotonTop(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            Color orig = color;
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(orig.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(orig);
            }
        });
        return btn;
    }

    private JPanel crearPanelBienvenida() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(COLOR_FONDO);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel lblIcono = new JLabel("📦", SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 72));

        JLabel lblTit = new JLabel("Sistema de Gestión de Inventario", SwingConstants.CENTER);
        lblTit.setFont(new Font("Arial", Font.BOLD, 24));
        lblTit.setForeground(COLOR_PRIMARIO);

        JLabel lblSub = new JLabel("Gestión de Materiales · Movimientos · Técnicos · Cierres de Mes",
                                    SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSub.setForeground(COLOR_SECUNDARIO);

        JLabel lblInst = new JLabel("▸ Use '➕ Nuevo Archivo' para crear un inventario desde cero", SwingConstants.CENTER);
        lblInst.setFont(new Font("Arial", Font.PLAIN, 13));
        lblInst.setForeground(Color.DARK_GRAY);

        JLabel lblInst2 = new JLabel("▸ Use '📂 Cargar Excel' para abrir un inventario existente", SwingConstants.CENTER);
        lblInst2.setFont(new Font("Arial", Font.PLAIN, 13));
        lblInst2.setForeground(Color.DARK_GRAY);

        // Features
        String[] features = {
            "✅ Inventario de materiales Internet y TV",
            "✅ Registro de técnicos por zona y especialidad",
            "✅ Movimientos: Entradas, Salidas, Devoluciones, Ajustes",
            "✅ Filtros por fecha y técnico",
            "✅ Cierres consolidados a fin de mes",
            "✅ Alertas de stock mínimo"
        };
        JPanel panelFeatures = new JPanel(new GridLayout(3, 2, 20, 5));
        panelFeatures.setBackground(COLOR_FONDO);
        for (String f : features) {
            JLabel lbl = new JLabel(f);
            lbl.setFont(new Font("Arial", Font.PLAIN, 13));
            lbl.setForeground(new Color(40, 40, 40));
            panelFeatures.add(lbl);
        }

        panel.add(lblIcono, gbc);
        panel.add(lblTit, gbc);
        panel.add(lblSub, gbc);
        gbc.insets = new Insets(15, 8, 5, 8);
        panel.add(lblInst, gbc);
        gbc.insets = new Insets(0, 8, 15, 8);
        panel.add(lblInst2, gbc);
        gbc.insets = new Insets(10, 30, 10, 30);
        panel.add(panelFeatures, gbc);

        return panel;
    }

    private void cargarArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar archivo de inventario Excel");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Archivos Excel (*.xlsx)", "xlsx"));
        chooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            inicializarConArchivo(archivo.getAbsolutePath());
        }
    }

    private void crearNuevoArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar nuevo archivo de inventario");
        chooser.setSelectedFile(new File("inventario_materiales.xlsx"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Archivos Excel (*.xlsx)", "xlsx"));
        chooser.setCurrentDirectory(new File(System.getProperty("user.home")));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            String ruta = archivo.getAbsolutePath();
            if (!ruta.toLowerCase().endsWith(".xlsx")) ruta += ".xlsx";

            // Copiar archivo de plantilla si existe junto al JAR
            try {
                File plantilla = new File("inventario_materiales.xlsx");
                if (plantilla.exists()) {
                    java.nio.file.Files.copy(plantilla.toPath(),
                        new File(ruta).toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    inicializarConArchivo(ruta);
                } else {
                    crearArchivoNuevoVacio(ruta);
                    inicializarConArchivo(ruta);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error al crear el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void crearArchivoNuevoVacio(String ruta) throws Exception {
        org.apache.poi.xssf.usermodel.XSSFWorkbook wb =
            new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        wb.createSheet("MATERIALES");
        wb.createSheet("TECNICOS");
        wb.createSheet("MOVIMIENTOS");
        wb.createSheet("CIERRE_MES");
        wb.createSheet("DASHBOARD");

        // Encabezados básicos
        String[] headMat = {"ID_MATERIAL","NOMBRE","DESCRIPCION","TIPO","UNIDAD",
                             "STOCK_ACTUAL","STOCK_MINIMO","STOCK_MAXIMO","ACTIVO"};
        org.apache.poi.ss.usermodel.Row rowMat =
            wb.getSheet("MATERIALES").createRow(0);
        for (int i = 0; i < headMat.length; i++) rowMat.createCell(i).setCellValue(headMat[i]);

        String[] headTec = {"ID_TECNICO","NOMBRE","APELLIDO","CEDULA","TELEFONO",
                             "ZONA","ESPECIALIDAD","ACTIVO"};
        org.apache.poi.ss.usermodel.Row rowTec =
            wb.getSheet("TECNICOS").createRow(0);
        for (int i = 0; i < headTec.length; i++) rowTec.createCell(i).setCellValue(headTec[i]);

        String[] headMov = {"ID_MOVIMIENTO","FECHA","HORA","ID_MATERIAL","NOMBRE_MATERIAL",
                             "TIPO_MOVIMIENTO","CANTIDAD","ID_TECNICO","NOMBRE_TECNICO",
                             "TIPO_SERVICIO","ORDEN_TRABAJO","OBSERVACIONES",
                             "STOCK_ANTERIOR","STOCK_NUEVO","USUARIO_REGISTRO"};
        org.apache.poi.ss.usermodel.Row rowMov =
            wb.getSheet("MOVIMIENTOS").createRow(0);
        for (int i = 0; i < headMov.length; i++) rowMov.createCell(i).setCellValue(headMov[i]);

        String[] headCie = {"ID_CIERRE","PERIODO","FECHA_CIERRE","ID_MATERIAL","NOMBRE_MATERIAL",
                             "TIPO","STOCK_INICIO","ENTRADAS","SALIDAS","STOCK_FINAL",
                             "VALOR_UNITARIO","VALOR_TOTAL","ESTADO","USUARIO_CIERRE"};
        org.apache.poi.ss.usermodel.Row rowCie =
            wb.getSheet("CIERRE_MES").createRow(0);
        for (int i = 0; i < headCie.length; i++) rowCie.createCell(i).setCellValue(headCie[i]);

        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(ruta)) {
            wb.write(fos);
        }
        wb.close();
    }

    private void inicializarConArchivo(String ruta) {
        try {
            excelService = new ExcelService(ruta);
            // Verificar que el archivo sea accesible
            excelService.listarMateriales();

            String nombreArchivo = new File(ruta).getName();
            lblArchivo.setText("📄 " + nombreArchivo);
            setEstado("Archivo cargado: " + ruta, COLOR_EXITO);

            // Cargar módulos
            cargarModulos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar el archivo:\n" + ex.getMessage() +
                "\n\nAsegúrese de que sea un archivo .xlsx válido.",
                "Error al cargar", JOptionPane.ERROR_MESSAGE);
            setEstado("Error al cargar el archivo", COLOR_ALERTA);
        }
    }

    private void cargarModulos() {
        tabbedPane.removeAll();

        // Instanciar paneles
        PanelMateriales panelMat = new PanelMateriales(excelService, this);
        PanelTecnicos   panelTec = new PanelTecnicos(excelService, this);
        PanelMovimientos panelMov = new PanelMovimientos(excelService, this);
        PanelCierreMes  panelCie = new PanelCierreMes(excelService, this);

        tabbedPane.addTab("📦 Materiales",   panelMat);
        tabbedPane.addTab("👷 Técnicos",     panelTec);
        tabbedPane.addTab("🔄 Movimientos",  panelMov);
        tabbedPane.addTab("📊 Cierre de Mes",panelCie);

        tabbedPane.setForegroundAt(0, COLOR_PRIMARIO);
        tabbedPane.setForegroundAt(1, COLOR_PRIMARIO);
        tabbedPane.setForegroundAt(2, COLOR_PRIMARIO);
        tabbedPane.setForegroundAt(3, COLOR_PRIMARIO);

        revalidate(); repaint();
    }

    public void setEstado(String mensaje, Color color) {
        lblEstado.setText(mensaje);
        lblEstado.setForeground(color != null ? color : Color.DARK_GRAY);
    }

    public ExcelService getExcelService() { return excelService; }
}
