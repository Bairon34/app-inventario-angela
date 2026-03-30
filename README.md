# 📦 Sistema de Gestión de Inventario de Materiales
### Versión 1.0 | JDK 1.8+ | Apache POI

Sistema de escritorio en Java Swing para gestión de inventario de materiales de telecomunicaciones (Internet y TV), con conexión directa a archivos Microsoft Excel (.xlsx).

---

## 🚀 Funcionalidades Principales

| Módulo | Descripción |
|--------|-------------|
| 📦 **Materiales** | CRUD completo con filtros por tipo (INTERNET/TV), alertas de stock mínimo |
| 👷 **Técnicos** | Registro por zona y especialidad, activación/desactivación |
| 🔄 **Movimientos** | Entradas, salidas a técnicos, devoluciones, ajustes — filtros por fecha y técnico |
| 📊 **Cierre de Mes** | Consolidados mensuales con totales por tipo de servicio |

---

## 📋 Requisitos

- **JDK 1.8** o superior
- **Maven 3.6+** (para compilación automática)
- Windows / macOS / Linux

---

## 🔧 Instalación y Compilación

### Opción A — Maven (Recomendado)
```bash
# En la carpeta del proyecto:
mvn clean package

# Ejecutar:
java -jar target/inventario-app.jar
```

### Opción B — Compilación Manual

1. Descargue las librerías Apache POI 5.x:
   - `poi-5.2.5.jar`
   - `poi-ooxml-5.2.5.jar`
   - `poi-ooxml-full-5.2.5.jar`
   - `xmlbeans-5.2.0.jar`
   - `commons-collections4-4.4.jar`
   - `commons-compress-1.25.0.jar`
   - `log4j-api-2.21.1.jar`
   - `log4j-core-2.21.1.jar`

2. Coloque todos los `.jar` en la carpeta `lib/`

3. Compile:
```bash
chmod +x build.sh
./build.sh
```

4. Ejecute:
```bash
java -jar inventario-app.jar
```

---

## 📂 Estructura del Proyecto

```
inventario-app/
├── src/main/java/com/inventario/
│   ├── InventarioApp.java          # Punto de entrada
│   ├── model/
│   │   ├── Material.java
│   │   ├── Tecnico.java
│   │   ├── Movimiento.java
│   │   └── CierreMes.java
│   ├── service/
│   │   └── ExcelService.java       # Toda la lógica Excel (POI)
│   └── ui/
│       ├── MainWindow.java         # Ventana principal con tabs
│       ├── PanelMateriales.java
│       ├── DialogMaterial.java
│       ├── PanelTecnicos.java
│       ├── DialogTecnico.java
│       ├── PanelMovimientos.java
│       ├── DialogMovimiento.java
│       └── PanelCierreMes.java
├── inventario_materiales.xlsx      # Archivo Excel plantilla (incluido)
├── pom.xml                         # Maven
├── build.sh                        # Compilación manual
└── README.md
```

---

## 📊 Estructura del Archivo Excel

El sistema trabaja directamente sobre un archivo `.xlsx` con 5 hojas:

| Hoja | Descripción |
|------|-------------|
| **MATERIALES** | Catálogo de materiales con ID, nombre, tipo, stock actual/mínimo/máximo |
| **TECNICOS** | Registro de técnicos por zona y especialidad |
| **MOVIMIENTOS** | Histórico de todos los movimientos con fecha, hora, técnico y stock resultante |
| **CIERRE_MES** | Consolidados generados al fin de cada mes |
| **DASHBOARD** | Resumen con fórmulas dinámicas |

---

## 🖥️ Uso del Sistema

### 1. Cargar Archivo
- Al abrir la app, haga clic en **"📂 Cargar Excel"** para abrir un archivo existente
- O use **"➕ Nuevo Archivo"** para crear un inventario desde cero (copia la plantilla)

### 2. Gestión de Materiales
- Agregue materiales con nombre, tipo (INTERNET/TV), unidad y stocks
- Los materiales con stock ≤ mínimo aparecen en **rojo**
- Filtros por tipo y búsqueda por texto

### 3. Registro de Movimientos
| Tipo | Uso |
|------|-----|
| **Entrada** | Recepción de materiales al almacén |
| **Entregar a Técnico** | Salida de material para instalación/servicio |
| **Devolución** | El técnico regresa material no utilizado |
| **Ajuste** | Corrección manual de stock |

- Seleccione material → el sistema muestra stock actual y resultante
- Para salidas/devoluciones, seleccione el técnico responsable
- Ingrese número de orden de trabajo y observaciones

### 4. Filtros por Fecha
- Filtre movimientos por rango de fechas (spinner de fecha)
- Filtre por técnico específico o tipo de movimiento
- El resumen muestra totales de entradas y salidas del período

### 5. Cierre de Mes
1. Ingrese el período en formato `YYYY-MM` (ej: `2025-03`)
2. Haga clic en **"📊 Generar Cierre del Mes"**
3. El sistema calcula automáticamente:
   - Stock inicio del período
   - Total entradas y salidas
   - Stock final
4. Use **"📋 Ver Consolidado"** para ver el reporte en pantalla
5. El archivo Excel queda con la hoja `CIERRE_MES` actualizada

---

## 🎨 Código de Colores

### Materiales
- 🔴 **Rojo claro**: Stock ≤ mínimo (requiere reabastecimiento)
- 🔵 **Azul claro**: Material tipo INTERNET
- 🟢 **Verde claro**: Material tipo TV
- ⚪ **Gris**: Material inactivo

### Movimientos
- 🟢 Verde: Entradas
- 🔴 Rojo claro: Salidas
- 🟡 Amarillo: Devoluciones
- 🔵 Azul: Ajustes

---

## ⚙️ Configuración Avanzada

Para modificar la ruta del archivo por defecto, puede crear un acceso directo:
```
java -jar inventario-app.jar
```

El archivo Excel se puede abrir directamente en Microsoft Excel para revisar, sin necesidad de la aplicación. Los datos son completamente compatibles con Excel.

---

## 📞 Soporte

Desarrollado con:
- **Java Swing** — interfaz gráfica de escritorio
- **Apache POI 5.x** — lectura/escritura de archivos .xlsx
- **JDK 1.8** — compatibilidad máxima

Para reportar problemas o solicitar mejoras, revise los logs en la barra de estado inferior de la aplicación.
