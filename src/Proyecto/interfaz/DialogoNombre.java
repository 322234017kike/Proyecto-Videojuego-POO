package Proyecto.interfaz;

import java.awt.Component;
import java.awt.GridLayout;
import java.awt.Toolkit;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import Proyecto.datos.GestorPartida;

/** Pide el nombre con el que se guarda una partida; solo admite letras. */
final class DialogoNombre {
    private DialogoNombre() {
    }

    /** Devuelve el nombre escrito, o null si se cancela. */
    static String pedir(Component padre) {
        JTextField campo = campoSoloLetras();
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 4));
        panel.add(new JLabel("Nombra esta partida:"));
        panel.add(new JLabel("(Solamente se podrá ingresar letras)"));
        panel.add(campo);
        while (true) {
            int respuesta = JOptionPane.showConfirmDialog(padre, panel, "Guardar partida",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (respuesta != JOptionPane.OK_OPTION) {
                return null;
            }
            String nombre = campo.getText();
            if (GestorPartida.esNombreValido(nombre)) {
                return nombre;
            }
            JOptionPane.showMessageDialog(padre,
                    nombre.isEmpty() ? "Escribe un nombre." : "Windows no permite ese nombre. Elige otro.",
                    "Guardar partida", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Campo de texto que descarta todo lo que no sea una letra. */
    static JTextField campoSoloLetras() {
        JTextField campo = new JTextField(20);
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new SoloLetras());
        // Deja el cursor en el campo al abrirse el dialogo.
        campo.addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent e) {
                campo.requestFocusInWindow();
            }

            @Override
            public void ancestorRemoved(AncestorEvent e) {
                // No se necesita.
            }

            @Override
            public void ancestorMoved(AncestorEvent e) {
                // No se necesita.
            }
        });
        return campo;
    }

    /** Filtra lo que se escribe o se pega. */
    private static final class SoloLetras extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int inicio, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(fb, inicio, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass fb, int inicio, int largo, String texto, AttributeSet atributos)
                throws BadLocationException {
            String entrada = texto == null ? "" : texto;
            StringBuilder letras = new StringBuilder();
            int espacio = GestorPartida.LARGO_MAXIMO - (fb.getDocument().getLength() - largo);
            entrada.codePoints()
                    .filter(Character::isLetter)
                    .forEach(c -> {
                        if (letras.length() + Character.charCount(c) <= espacio) {
                            letras.appendCodePoint(c);
                        }
                    });
            if (!letras.toString().equals(entrada)) {
                Toolkit.getDefaultToolkit().beep();
                if (letras.isEmpty()) {
                    return;
                }
            }
            super.replace(fb, inicio, largo, letras.toString(), atributos);
        }
    }
}
