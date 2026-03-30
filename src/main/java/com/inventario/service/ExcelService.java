package com.inventario.service;

import com.inventario.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Servicio principal de acceso al archivo Excel
 * Maneja todas las operaciones CRUD sobre el archivo .xlsx
 */
public class ExcelService {

    private String rutaArchivo;
    private static final SimpleDateFormat SDF_FECHA = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat SDF_HORA  = new SimpleDateFormat("HH:mm:ss");

    // Nombres de hojas
    private static final String HOJA_MATERIALES  = "MATERIALES";
    private static final String HOJA_TECNICOS    = "TECNICOS";
    private static final String HOJA_MOVIMIENTOS = "MOVIMIENTOS";
    private static final String HOJA_CIERRE      = "CIERRE_MES";

    public ExcelService(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    // =========================================================
    //  UTILIDADES INTERNAS
    // =========================================================

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell))
                    return SDF_FECHA.format(cell.getDateCellValue());
                double d = cell.getNumericCellValue();
                return (d == Math.floor(d)) ? String.valueOf((int) d) : String.valueOf(d);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return String.valueOf(cell.getNumericCellValue()); }
                catch (Exception e) { return cell.getStringCellValue(); }
            default: return "";
        }
    }

    private int getCellInt(Cell cell) {
        try { return Integer.parseInt(getCellValue(cell)); }
        catch (Exception e) { return 0; }
    }

    private double getCellDouble(Cell cell) {
        try { return Double.parseDouble(getCellValue(cell)); }
        catch (Exception e) { return 0.0; }
    }

    private Date getCellDate(Cell cell) {
        if (cell == null) return new Date();
        try {
            if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell))
                return cell.getDateCellValue();
            return SDF_FECHA.parse(getCellValue(cell));
        } catch (Exception e) { return new Date(); }
    }

    private CellStyle crearEstiloEncabezado(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontName("Arial");
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle crearEstiloDato(Workbook wb, boolean alternate) {
        CellStyle style = wb.createCellStyle();
        if (alternate) {
            style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        Font font = wb.createFont();
        font.setFontName("Arial");
        style.setFont(font);
        return style;
    }

    private CellStyle crearEstiloAlerta(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(IndexedColors.ROSE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    // =========================================================
    //  MATERIALES
    // =========================================================

    public List<Material> listarMateriales() throws Exception {
        List<Material> lista = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_MATERIALES);
            if (sheet == null) return lista;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || getCellValue(row.getCell(0)).isEmpty()) continue;
                Material m = new Material();
                m.setIdMaterial(getCellValue(row.getCell(0)));
                m.setNombre(getCellValue(row.getCell(1)));
                m.setDescripcion(getCellValue(row.getCell(2)));
                m.setTipo(getCellValue(row.getCell(3)));
                m.setUnidad(getCellValue(row.getCell(4)));
                m.setStockActual(getCellInt(row.getCell(5)));
                m.setStockMinimo(getCellInt(row.getCell(6)));
                m.setStockMaximo(getCellInt(row.getCell(7)));
                m.setActivo("SI".equalsIgnoreCase(getCellValue(row.getCell(8))));
                lista.add(m);
            }
        }
        return lista;
    }

    public void guardarMaterial(Material material) throws Exception {
        List<Material> materiales = listarMateriales();
        boolean found = false;
        for (int i = 0; i < materiales.size(); i++) {
            if (materiales.get(i).getIdMaterial().equals(material.getIdMaterial())) {
                materiales.set(i, material);
                found = true;
                break;
            }
        }
        if (!found) materiales.add(material);
        escribirMateriales(materiales);
    }

    private void escribirMateriales(List<Material> materiales) throws Exception {
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_MATERIALES);
            // Limpiar filas existentes (excepto encabezado)
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row r = sheet.getRow(i);
                if (r != null) sheet.removeRow(r);
            }
            CellStyle estiloNormal = crearEstiloDato(wb, false);
            CellStyle estiloAlt    = crearEstiloDato(wb, true);
            String[] cols = {"ID_MATERIAL","NOMBRE","DESCRIPCION","TIPO","UNIDAD",
                             "STOCK_ACTUAL","STOCK_MINIMO","STOCK_MAXIMO","ACTIVO"};
            for (int i = 0; i < materiales.size(); i++) {
                Material m = materiales.get(i);
                Row row = sheet.createRow(i + 1);
                CellStyle cs = (i % 2 == 0) ? estiloNormal : estiloAlt;
                String[] vals = {
                    m.getIdMaterial(), m.getNombre(), m.getDescripcion(), m.getTipo(),
                    m.getUnidad(), String.valueOf(m.getStockActual()),
                    String.valueOf(m.getStockMinimo()), String.valueOf(m.getStockMaximo()),
                    m.isActivo() ? "SI" : "NO"
                };
                for (int j = 0; j < vals.length; j++) {
                    Cell cell = row.createCell(j);
                    try { cell.setCellValue(Integer.parseInt(vals[j])); }
                    catch (NumberFormatException e) { cell.setCellValue(vals[j]); }
                    cell.setCellStyle(cs);
                }
            }
            try (FileOutputStream fos = new FileOutputStream(rutaArchivo)) {
                wb.write(fos);
            }
        }
    }

    public void actualizarStock(String idMaterial, int nuevoStock) throws Exception {
        List<Material> materiales = listarMateriales();
        for (Material m : materiales) {
            if (m.getIdMaterial().equals(idMaterial)) {
                m.setStockActual(nuevoStock);
                break;
            }
        }
        escribirMateriales(materiales);
    }

    public String generarNuevoIdMaterial() throws Exception {
        List<Material> materiales = listarMateriales();
        int max = 0;
        for (Material m : materiales) {
            try {
                int num = Integer.parseInt(m.getIdMaterial().replace("MAT", ""));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("MAT%03d", max + 1);
    }

    // =========================================================
    //  TECNICOS
    // =========================================================

    public List<Tecnico> listarTecnicos() throws Exception {
        List<Tecnico> lista = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_TECNICOS);
            if (sheet == null) return lista;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || getCellValue(row.getCell(0)).isEmpty()) continue;
                Tecnico t = new Tecnico();
                t.setIdTecnico(getCellValue(row.getCell(0)));
                t.setNombre(getCellValue(row.getCell(1)));
                t.setApellido(getCellValue(row.getCell(2)));
                t.setCedula(getCellValue(row.getCell(3)));
                t.setTelefono(getCellValue(row.getCell(4)));
                t.setZona(getCellValue(row.getCell(5)));
                t.setEspecialidad(getCellValue(row.getCell(6)));
                t.setActivo("SI".equalsIgnoreCase(getCellValue(row.getCell(7))));
                lista.add(t);
            }
        }
        return lista;
    }

    public void guardarTecnico(Tecnico tecnico) throws Exception {
        List<Tecnico> tecnicos = listarTecnicos();
        boolean found = false;
        for (int i = 0; i < tecnicos.size(); i++) {
            if (tecnicos.get(i).getIdTecnico().equals(tecnico.getIdTecnico())) {
                tecnicos.set(i, tecnico);
                found = true;
                break;
            }
        }
        if (!found) tecnicos.add(tecnico);
        escribirTecnicos(tecnicos);
    }

    private void escribirTecnicos(List<Tecnico> tecnicos) throws Exception {
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_TECNICOS);
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row r = sheet.getRow(i);
                if (r != null) sheet.removeRow(r);
            }
            CellStyle estiloNormal = crearEstiloDato(wb, false);
            CellStyle estiloAlt    = crearEstiloDato(wb, true);
            for (int i = 0; i < tecnicos.size(); i++) {
                Tecnico t = tecnicos.get(i);
                Row row = sheet.createRow(i + 1);
                CellStyle cs = (i % 2 == 0) ? estiloNormal : estiloAlt;
                String[] vals = {
                    t.getIdTecnico(), t.getNombre(), t.getApellido(), t.getCedula(),
                    t.getTelefono(), t.getZona(), t.getEspecialidad(),
                    t.isActivo() ? "SI" : "NO"
                };
                for (int j = 0; j < vals.length; j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(vals[j]);
                    cell.setCellStyle(cs);
                }
            }
            try (FileOutputStream fos = new FileOutputStream(rutaArchivo)) {
                wb.write(fos);
            }
        }
    }

    public String generarNuevoIdTecnico() throws Exception {
        List<Tecnico> tecnicos = listarTecnicos();
        int max = 0;
        for (Tecnico t : tecnicos) {
            try {
                int num = Integer.parseInt(t.getIdTecnico().replace("TEC", ""));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("TEC%03d", max + 1);
    }

    // =========================================================
    //  MOVIMIENTOS
    // =========================================================

    public List<Movimiento> listarMovimientos() throws Exception {
        List<Movimiento> lista = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_MOVIMIENTOS);
            if (sheet == null) return lista;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || getCellValue(row.getCell(0)).isEmpty()) continue;
                Movimiento mov = new Movimiento();
                mov.setIdMovimiento(getCellValue(row.getCell(0)));
                mov.setFecha(getCellDate(row.getCell(1)));
                mov.setHora(getCellValue(row.getCell(2)));
                mov.setIdMaterial(getCellValue(row.getCell(3)));
                mov.setNombreMaterial(getCellValue(row.getCell(4)));
                mov.setTipoMovimiento(getCellValue(row.getCell(5)));
                mov.setCantidad(getCellInt(row.getCell(6)));
                mov.setIdTecnico(getCellValue(row.getCell(7)));
                mov.setNombreTecnico(getCellValue(row.getCell(8)));
                mov.setTipoServicio(getCellValue(row.getCell(9)));
                mov.setOrdenTrabajo(getCellValue(row.getCell(10)));
                mov.setObservaciones(getCellValue(row.getCell(11)));
                mov.setStockAnterior(getCellInt(row.getCell(12)));
                mov.setStockNuevo(getCellInt(row.getCell(13)));
                mov.setUsuarioRegistro(getCellValue(row.getCell(14)));
                lista.add(mov);
            }
        }
        return lista;
    }

    public List<Movimiento> listarMovimientosPorFecha(Date desde, Date hasta) throws Exception {
        List<Movimiento> todos = listarMovimientos();
        List<Movimiento> filtrados = new ArrayList<>();
        Calendar calDesde = Calendar.getInstance();
        calDesde.setTime(desde);
        calDesde.set(Calendar.HOUR_OF_DAY, 0);
        calDesde.set(Calendar.MINUTE, 0);
        calDesde.set(Calendar.SECOND, 0);

        Calendar calHasta = Calendar.getInstance();
        calHasta.setTime(hasta);
        calHasta.set(Calendar.HOUR_OF_DAY, 23);
        calHasta.set(Calendar.MINUTE, 59);
        calHasta.set(Calendar.SECOND, 59);

        for (Movimiento m : todos) {
            if (m.getFecha() != null) {
                Calendar calMov = Calendar.getInstance();
                calMov.setTime(m.getFecha());
                if (!calMov.before(calDesde) && !calMov.after(calHasta)) {
                    filtrados.add(m);
                }
            }
        }
        return filtrados;
    }

    public List<Movimiento> listarMovimientosPorTecnico(String idTecnico) throws Exception {
        List<Movimiento> todos = listarMovimientos();
        List<Movimiento> filtrados = new ArrayList<>();
        for (Movimiento m : todos) {
            if (idTecnico.equals(m.getIdTecnico())) filtrados.add(m);
        }
        return filtrados;
    }

    public void registrarMovimiento(Movimiento movimiento) throws Exception {
        // 1. Actualizar stock en hoja MATERIALES
        List<Material> materiales = listarMateriales();
        for (Material m : materiales) {
            if (m.getIdMaterial().equals(movimiento.getIdMaterial())) {
                int stockAnterior = m.getStockActual();
                int stockNuevo;
                switch (movimiento.getTipoMovimiento()) {
                    case Movimiento.TIPO_SALIDA:
                        stockNuevo = stockAnterior - movimiento.getCantidad();
                        break;
                    case Movimiento.TIPO_ENTRADA:
                    case Movimiento.TIPO_DEVOLUCION:
                        stockNuevo = stockAnterior + movimiento.getCantidad();
                        break;
                    default: // AJUSTE
                        stockNuevo = movimiento.getCantidad();
                        break;
                }
                movimiento.setStockAnterior(stockAnterior);
                movimiento.setStockNuevo(stockNuevo);
                m.setStockActual(stockNuevo);
                break;
            }
        }
        escribirMateriales(materiales);

        // 2. Agregar registro en hoja MOVIMIENTOS
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_MOVIMIENTOS);
            int newRow = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(newRow);

            // Generar ID
            String idMov = String.format("MOV%06d", newRow);
            movimiento.setIdMovimiento(idMov);

            CellStyle csNormal = crearEstiloDato(wb, newRow % 2 == 0);

            // Estilo especial por tipo de movimiento
            CellStyle csMovimiento = wb.createCellStyle();
            csMovimiento.cloneStyleFrom(csNormal);
            Font fontMov = wb.createFont();
            fontMov.setFontName("Arial");
            fontMov.setBold(true);
            if (Movimiento.TIPO_SALIDA.equals(movimiento.getTipoMovimiento())) {
                csMovimiento.setFillForegroundColor(IndexedColors.ROSE.getIndex());
                csMovimiento.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            } else if (Movimiento.TIPO_ENTRADA.equals(movimiento.getTipoMovimiento())) {
                csMovimiento.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                csMovimiento.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            }
            csMovimiento.setFont(fontMov);

            // Estilo fecha
            CellStyle csDate = wb.createCellStyle();
            csDate.cloneStyleFrom(csNormal);
            CreationHelper createHelper = wb.getCreationHelper();
            csDate.setDataFormat(createHelper.createDataFormat().getFormat("dd/MM/yyyy"));

            Object[] valores = {
                movimiento.getIdMovimiento(),
                movimiento.getFecha(),
                movimiento.getHora(),
                movimiento.getIdMaterial(),
                movimiento.getNombreMaterial(),
                movimiento.getTipoMovimiento(),
                movimiento.getCantidad(),
                movimiento.getIdTecnico(),
                movimiento.getNombreTecnico(),
                movimiento.getTipoServicio(),
                movimiento.getOrdenTrabajo(),
                movimiento.getObservaciones(),
                movimiento.getStockAnterior(),
                movimiento.getStockNuevo(),
                movimiento.getUsuarioRegistro()
            };

            for (int j = 0; j < valores.length; j++) {
                Cell cell = row.createCell(j);
                CellStyle style = (j == 5) ? csMovimiento : csNormal;
                if (j == 1 && valores[j] instanceof Date) {
                    cell.setCellValue((Date) valores[j]);
                    cell.setCellStyle(csDate);
                } else if (valores[j] instanceof Integer) {
                    cell.setCellValue((Integer) valores[j]);
                    cell.setCellStyle(style);
                } else {
                    cell.setCellValue(valores[j] != null ? valores[j].toString() : "");
                    cell.setCellStyle(style);
                }
            }

            try (FileOutputStream fos = new FileOutputStream(rutaArchivo)) {
                wb.write(fos);
            }
        }
    }

    // =========================================================
    //  CIERRE DE MES
    // =========================================================

    public List<CierreMes> listarCierres() throws Exception {
        List<CierreMes> lista = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_CIERRE);
            if (sheet == null) return lista;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || getCellValue(row.getCell(0)).isEmpty()) continue;
                CierreMes c = new CierreMes();
                c.setIdCierre(getCellValue(row.getCell(0)));
                c.setPeriodo(getCellValue(row.getCell(1)));
                c.setFechaCierre(getCellDate(row.getCell(2)));
                c.setIdMaterial(getCellValue(row.getCell(3)));
                c.setNombreMaterial(getCellValue(row.getCell(4)));
                c.setTipo(getCellValue(row.getCell(5)));
                c.setStockInicio(getCellInt(row.getCell(6)));
                c.setEntradas(getCellInt(row.getCell(7)));
                c.setSalidas(getCellInt(row.getCell(8)));
                c.setStockFinal(getCellInt(row.getCell(9)));
                c.setValorUnitario(getCellDouble(row.getCell(10)));
                c.setValorTotal(getCellDouble(row.getCell(11)));
                c.setEstado(getCellValue(row.getCell(12)));
                c.setUsuarioCierre(getCellValue(row.getCell(13)));
                lista.add(c);
            }
        }
        return lista;
    }

    public void generarCierreMes(String periodo, String usuario) throws Exception {
        // Calcular fechas del periodo
        int anio  = Integer.parseInt(periodo.substring(0, 4));
        int mes   = Integer.parseInt(periodo.substring(5, 7));

        Calendar calInicio = Calendar.getInstance();
        calInicio.set(anio, mes - 1, 1, 0, 0, 0);
        Date fechaInicio = calInicio.getTime();

        Calendar calFin = Calendar.getInstance();
        calFin.set(anio, mes - 1, calInicio.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        Date fechaFin = calFin.getTime();

        // Obtener movimientos del periodo
        List<Movimiento> movsPeriodo = listarMovimientosPorFecha(fechaInicio, fechaFin);
        List<Material> materiales    = listarMateriales();

        // Calcular entradas/salidas por material
        Map<String, int[]> resumen = new HashMap<>(); // [0]=entradas, [1]=salidas
        for (Movimiento mov : movsPeriodo) {
            String id = mov.getIdMaterial();
            if (!resumen.containsKey(id)) resumen.put(id, new int[]{0, 0});
            if (Movimiento.TIPO_ENTRADA.equals(mov.getTipoMovimiento()) ||
                Movimiento.TIPO_DEVOLUCION.equals(mov.getTipoMovimiento())) {
                resumen.get(id)[0] += mov.getCantidad();
            } else if (Movimiento.TIPO_SALIDA.equals(mov.getTipoMovimiento())) {
                resumen.get(id)[1] += mov.getCantidad();
            }
        }

        // Eliminar cierres anteriores del mismo periodo
        List<CierreMes> cierresExistentes = listarCierres();
        List<CierreMes> cierresFiltrados  = new ArrayList<>();
        for (CierreMes c : cierresExistentes) {
            if (!periodo.equals(c.getPeriodo())) cierresFiltrados.add(c);
        }

        // Crear nuevos registros de cierre
        int seq = cierresFiltrados.size() + 1;
        for (Material m : materiales) {
            CierreMes cierre = new CierreMes();
            cierre.setIdCierre(String.format("CIE%05d", seq++));
            cierre.setPeriodo(periodo);
            cierre.setFechaCierre(new Date());
            cierre.setIdMaterial(m.getIdMaterial());
            cierre.setNombreMaterial(m.getNombre());
            cierre.setTipo(m.getTipo());

            int[] entradasSalidas = resumen.getOrDefault(m.getIdMaterial(), new int[]{0, 0});
            int entradas = entradasSalidas[0];
            int salidas  = entradasSalidas[1];
            int stockFinal = m.getStockActual();
            int stockInicio = stockFinal - entradas + salidas;

            cierre.setStockInicio(Math.max(stockInicio, 0));
            cierre.setEntradas(entradas);
            cierre.setSalidas(salidas);
            cierre.setStockFinal(stockFinal);
            cierre.setValorUnitario(0.0);
            cierre.setValorTotal(0.0);
            cierre.setEstado("CERRADO");
            cierre.setUsuarioCierre(usuario);
            cierresFiltrados.add(cierre);
        }

        escribirCierres(cierresFiltrados);
    }

    private void escribirCierres(List<CierreMes> cierres) throws Exception {
        try (FileInputStream fis = new FileInputStream(rutaArchivo);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet(HOJA_CIERRE);
            for (int i = sheet.getLastRowNum(); i >= 1; i--) {
                Row r = sheet.getRow(i);
                if (r != null) sheet.removeRow(r);
            }
            CellStyle csNormal = crearEstiloDato(wb, false);
            CellStyle csAlt    = crearEstiloDato(wb, true);
            CreationHelper ch  = wb.getCreationHelper();
            CellStyle csDate   = wb.createCellStyle();
            csDate.cloneStyleFrom(csNormal);
            csDate.setDataFormat(ch.createDataFormat().getFormat("dd/MM/yyyy"));

            for (int i = 0; i < cierres.size(); i++) {
                CierreMes c = cierres.get(i);
                Row row = sheet.createRow(i + 1);
                CellStyle cs = (i % 2 == 0) ? csNormal : csAlt;

                row.createCell(0).setCellValue(c.getIdCierre());
                row.createCell(1).setCellValue(c.getPeriodo());
                Cell cellFecha = row.createCell(2);
                cellFecha.setCellValue(c.getFechaCierre()); cellFecha.setCellStyle(csDate);
                row.createCell(3).setCellValue(c.getIdMaterial());
                row.createCell(4).setCellValue(c.getNombreMaterial());
                row.createCell(5).setCellValue(c.getTipo());
                row.createCell(6).setCellValue(c.getStockInicio());
                row.createCell(7).setCellValue(c.getEntradas());
                row.createCell(8).setCellValue(c.getSalidas());
                row.createCell(9).setCellValue(c.getStockFinal());
                row.createCell(10).setCellValue(c.getValorUnitario());
                row.createCell(11).setCellValue(c.getValorTotal());
                row.createCell(12).setCellValue(c.getEstado());
                row.createCell(13).setCellValue(c.getUsuarioCierre());

                for (int j = 0; j < 14; j++) {
                    if (row.getCell(j) != null && j != 2) row.getCell(j).setCellStyle(cs);
                }
            }
            try (FileOutputStream fos = new FileOutputStream(rutaArchivo)) {
                wb.write(fos);
            }
        }
    }

    public List<CierreMes> listarCierresPorPeriodo(String periodo) throws Exception {
        List<CierreMes> todos = listarCierres();
        List<CierreMes> filtrados = new ArrayList<>();
        for (CierreMes c : todos) {
            if (periodo.equals(c.getPeriodo())) filtrados.add(c);
        }
        return filtrados;
    }

    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }
}
