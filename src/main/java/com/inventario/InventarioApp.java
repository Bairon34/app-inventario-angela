package com.inventario;

import com.inventario.ui.MainWindow;
import javax.swing.*;

/**
 * Sistema de Gestión de Inventario de Materiales
 * Compatible con JDK 1.8
 * Autor: Sistema Inventario v1.0
 */
public class InventarioApp {

    public static void main(String[] args) {
        // Configurar Look and Feel moderno
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            // Mejoras visuales globales
            UIManager.put("Table.alternateRowColor", new java.awt.Color(230, 242, 255));
            UIManager.put("Button.font", new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
            UIManager.put("Label.font", new java.awt.Font("Arial", java.awt.Font.PLAIN, 12));
        } catch (Exception e) {
            // Usar L&F por defecto
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainWindow mainWindow = new MainWindow();
                mainWindow.setVisible(true);
            }
        });
    }
}
