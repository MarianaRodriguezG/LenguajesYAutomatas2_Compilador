package vistas;

import com.formdev.flatlaf.FlatDarkLaf;
import controlador.Controlador;
import Utils.Token;
import Utils.Simbolo;
import Utils.Cuadruplo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class PrincipalGUI extends JFrame {

    private JTextArea txtCodigoOriginal;
    private JTextArea txtCodigoDepurado;
    private DefaultTableModel modeloTablaTokens, modeloTablaErrores, modeloTablaSimbolos, modeloTablaCuadruplos;
    private JLabel lblASTStatus; 
    private JFileChooser fileChooser;
    private final Controlador controlador;

    public PrincipalGUI() {
        this.controlador = new Controlador();
        this.fileChooser = new JFileChooser();
        inicializarComponentes();
        configurarDiseno();
    }
    
    private void inicializarComponentes() {
        // ... (Inicialización de modelos de tablas y JTextAreas)
        modeloTablaTokens = new DefaultTableModel(new Object[]{"TIPO ID", "LEXEMA", "CÓDIGO"}, 0);
        modeloTablaErrores = new DefaultTableModel(new Object[]{"LÍNEA", "TIPO", "MENSAJE"}, 0);
        modeloTablaSimbolos = new DefaultTableModel(new Object[]{"ID", "TIPO DATO", "VALOR", "LÍNEA"}, 0);
        modeloTablaCuadruplos = new DefaultTableModel(new Object[]{"OP", "OP1", "OP2", "RES."}, 0);
        
        txtCodigoOriginal = new JTextArea();
        txtCodigoDepurado = new JTextArea();
        txtCodigoDepurado.setEditable(false);
        lblASTStatus = new JLabel("AST Status: Listo | Comentarios: 0");

        JButton btnCompilar = new JButton("Compilar");
        JButton btnAbrirArchivo = new JButton("Abrir Archivo");
        
        btnCompilar.addActionListener(this::btnCompilarActionPerformed);
        btnAbrirArchivo.addActionListener(this::btnAbrirArchivoActionPerformed);
    }
    
    private void configurarDiseno() {
        // ... (Configuración del JFrame, BorderLayout, SplitPane, TabbedPane)
        setTitle("LyA2 - Compilador");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        
        // Panel Norte: Controles
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelControles.add(getComponentByName("Abrir Archivo"));
        panelControles.add(getComponentByName("Compilar"));
        panelControles.add(lblASTStatus); 
        add(panelControles, BorderLayout.NORTH);

        // Panel Central: Código y Tablas (CardLayout/SplitPane design)
        JPanel panelCodigo = new JPanel(new GridLayout(1, 2, 10, 0));
        panelCodigo.setBorder(BorderFactory.createTitledBorder("Código Fuente (Original / Depurado)"));
        panelCodigo.add(new JScrollPane(txtCodigoOriginal));
        panelCodigo.add(new JScrollPane(txtCodigoDepurado)); // Espacio para el código depurado

        JTabbedPane pestañasResultados = new JTabbedPane();
        pestañasResultados.addTab("Tokens (Léxico)", new JScrollPane(new JTable(modeloTablaTokens)));
        pestañasResultados.addTab("Errores (Sintáctico/Semántico)", new JScrollPane(new JTable(modeloTablaErrores)));
        pestañasResultados.addTab("Tabla de Símbolos", new JScrollPane(new JTable(modeloTablaSimbolos)));
        pestañasResultados.addTab("Cuádruplos", new JScrollPane(new JTable(modeloTablaCuadruplos)));

        JSplitPane splitVertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelCodigo, pestañasResultados);
        splitVertical.setResizeWeight(0.4); 
        add(splitVertical, BorderLayout.CENTER);
    }
    
    // --- Lógica del Controlador (Conexión) ---
    private void btnAbrirArchivoActionPerformed(ActionEvent e) {
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                txtCodigoOriginal.setText(sb.toString());
                txtCodigoDepurado.setText(""); 
                // Actualizar conteo de comentarios
                 // Llamar al método de conteo y actualizar la etiqueta
    int count = controlador.contarComentarios(txtCodigoOriginal.getText()); 
    lblASTStatus.setText("AST Status: Listo | Comentarios: " + count); // <--- Corregido
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al leer el archivo: " + ex.getMessage(), "Error I/O", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void btnCompilarActionPerformed(ActionEvent e) {
        String codigoOriginal = txtCodigoOriginal.getText();
        if (codigoOriginal.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El código está vacío.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 1. Iniciar compilación (ejecuta todo el modelo)
        controlador.iniciarCompilacion(codigoOriginal);

        // 2. MOSTRAR CÓDIGO DEPURADO (Solución al problema de visualización)
        txtCodigoDepurado.setText(controlador.getCodigoDepurado()); 
        
        // 3. Mostrar Resultados Generales y Tablas
        lblASTStatus.setText("AST Status: " + controlador.getASTStatus());
        
        mostrarTokens(controlador.getTokensGenerados());
        mostrarErrores(controlador.getErroresGlobales());
        
        if (controlador.getTablaSimbolos() != null) {
            mostrarTablaSimbolos(controlador.getTablaSimbolos().getListaSimbolos());
        } else {
            modeloTablaSimbolos.setRowCount(0);
        }
        
        mostrarCuadruplos(controlador.getCuadruplosGenerados());

        // 4. Feedback final
        if (!controlador.getErroresGlobales().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Compilación finalizada. Verifique la pestaña 'Errores'.", "Compilación Terminada", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Compilación exitosa. Cuádruplos y AST generados.", "Compilación Exitosa", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    // Asegúrate de que estos métodos están en tu clase vistas.PrincipalGUI

private void mostrarTokens(ArrayList<Token> tokens) {
    // modeloTablaTokens debe ser un atributo de la clase
    modeloTablaTokens.setRowCount(0);
    for (Token token : tokens) {
        modeloTablaTokens.addRow(new Object[]{
            token.getTipo(), 
            token.getLexema(), 
            token.getLexema() 
        });
    }
}

private void mostrarErrores(ArrayList<String> errores) {
    // modeloTablaErrores debe ser un atributo de la clase
    modeloTablaErrores.setRowCount(0);
    for (String error : errores) {
        // Lógica para separar el error y añadirlo a la tabla
        String[] partes = error.split(":", 2);
        String tipo = (partes.length > 0) ? partes[0].trim() : "ERROR";
        String mensaje = (partes.length > 1) ? partes[1].trim() : error;
        
        // Asumiendo que el campo 'LÍNEA' es el primer índice (0)
        String linea = (mensaje.contains("Línea")) ? mensaje.split("Línea ")[1].split(",")[0].trim() : "-";

        modeloTablaErrores.addRow(new Object[]{linea, tipo, mensaje}); 
    }
}

private void mostrarTablaSimbolos(ArrayList<Simbolo> simbolos) {
    // modeloTablaSimbolos debe ser un atributo de la clase
    modeloTablaSimbolos.setRowCount(0);
    for (Simbolo simbolo : simbolos) {
        modeloTablaSimbolos.addRow(new Object[]{
            simbolo.getIdentificador(),
            simbolo.getTipoDato(),
            simbolo.getValor(),
            simbolo.getPosicion()
        });
    }
}

private void mostrarCuadruplos(ArrayList<Cuadruplo> cuadruplos) {
    // modeloTablaCuadruplos debe ser un atributo de la clase
    modeloTablaCuadruplos.setRowCount(0);
    for (Cuadruplo c : cuadruplos) {
        modeloTablaCuadruplos.addRow(new Object[]{
            c.getOperador(),
            c.getOperando1(),
            c.getOperando2(),
            c.getResultado()
        });
    }
}
    
    // Métodos de Visualización (mostrarTokens, mostrarErrores, etc.) se mantienen.

    // Método auxiliar para la migración
    private Component getComponentByName(String name) {
        return switch (name) {
            case "Compilar" -> { JButton b = new JButton("Compilar"); b.addActionListener(this::btnCompilarActionPerformed); yield b; }
            case "Abrir Archivo" -> { JButton b = new JButton("Abrir Archivo"); b.addActionListener(this::btnAbrirArchivoActionPerformed); yield b; }
            default -> new JLabel("ERROR");
        };
    }

    // --- MAIN (Punto de Entrada) ---
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf: " + ex);
        }
        SwingUtilities.invokeLater(() -> new PrincipalGUI().setVisible(true));
    }
}