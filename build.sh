#!/bin/bash
# =====================================================
#  Script de compilación y empaquetado
#  Sistema de Gestión de Inventario v1.0
#  Requiere JDK 1.8+ y Maven o compilación manual
# =====================================================

echo "======================================"
echo "  BUILD - Sistema de Inventario v1.0"
echo "======================================"

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SRC_DIR="$SCRIPT_DIR/src/main/java"
OUT_DIR="$SCRIPT_DIR/target/classes"
LIB_DIR="$SCRIPT_DIR/lib"
JAR_NAME="inventario-app.jar"

# 1. Crear directorios
mkdir -p "$OUT_DIR"

# 2. Verificar Java
if ! command -v javac &> /dev/null; then
    echo "[ERROR] javac no encontrado. Instale JDK 1.8+"
    exit 1
fi

JAVA_VERSION=$(javac -version 2>&1 | awk '{print $2}' | cut -d. -f1-2)
echo "[INFO] Usando Java: $JAVA_VERSION"

# 3. Construir classpath con las librerías
CP=""
for jar in "$LIB_DIR"/*.jar; do
    if [ -f "$jar" ]; then
        CP="$CP:$jar"
    fi
done

if [ -z "$CP" ]; then
    echo "[WARN] No se encontraron librerías en $LIB_DIR"
    echo "       Descargue apache-poi-5.x.x.jar y sus dependencias"
    echo "       Colóquelas en la carpeta lib/"
    echo ""
    echo "  Librerías necesarias:"
    echo "  - poi-5.x.x.jar"
    echo "  - poi-ooxml-5.x.x.jar"
    echo "  - poi-ooxml-full-5.x.x.jar"
    echo "  - xmlbeans-5.x.x.jar"
    echo "  - commons-compress-1.x.x.jar"
    echo "  - commons-collections4-4.x.x.jar"
    echo "  - log4j-api-2.x.x.jar"
    echo ""
fi

# 4. Compilar
echo "[INFO] Compilando..."
find "$SRC_DIR" -name "*.java" > /tmp/sources.txt

if [ -n "$CP" ]; then
    javac -cp ".${CP}" -d "$OUT_DIR" @/tmp/sources.txt 2>&1
else
    javac -d "$OUT_DIR" @/tmp/sources.txt 2>&1
fi

if [ $? -ne 0 ]; then
    echo "[ERROR] Compilación fallida"
    exit 1
fi
echo "[OK] Compilación exitosa"

# 5. Crear MANIFEST
mkdir -p "$OUT_DIR/META-INF"
echo "Manifest-Version: 1.0" > "$OUT_DIR/META-INF/MANIFEST.MF"
echo "Main-Class: com.inventario.InventarioApp" >> "$OUT_DIR/META-INF/MANIFEST.MF"
if [ -n "$CP" ]; then
    MANIFEST_CP=""
    for jar in "$LIB_DIR"/*.jar; do
        if [ -f "$jar" ]; then
            MANIFEST_CP="$MANIFEST_CP lib/$(basename $jar)"
        fi
    done
    echo "Class-Path: .$MANIFEST_CP" >> "$OUT_DIR/META-INF/MANIFEST.MF"
fi
echo "" >> "$OUT_DIR/META-INF/MANIFEST.MF"

# 6. Empaquetar JAR
echo "[INFO] Empaquetando JAR..."
cd "$OUT_DIR"
jar cfm "$SCRIPT_DIR/$JAR_NAME" META-INF/MANIFEST.MF .
cd "$SCRIPT_DIR"

if [ -f "$JAR_NAME" ]; then
    echo "[OK] JAR creado: $JAR_NAME"
    echo ""
    echo "======================================"
    echo "  Para ejecutar:"
    echo "  java -jar $JAR_NAME"
    echo "======================================"
else
    echo "[ERROR] No se pudo crear el JAR"
    exit 1
fi
