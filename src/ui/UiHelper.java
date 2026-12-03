package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Small helper methods so that every screen has the same look (colours, fonts, messages). */
public class UiHelper {
    public static final Color PRIMARY = new Color(31, 78, 121);
    public static final Color ACCENT = new Color(46, 134, 193);
    public static final Color DANGER = new Color(176, 58, 46);
    public static final Color BACKGROUND = new Color(244, 246, 248);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font MONO_FONT = new Font("Monospaced", Font.PLAIN, 13);

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(TITLE_FONT);
        l.setForeground(PRIMARY);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY_FONT);
        return l;
    }

    public static JLabel sectionHeader(String text) {
        JLabel l = new JLabel("  " + text);
        l.setFont(HEADER_FONT);
        l.setForeground(Color.WHITE);
        l.setOpaque(true);
        l.setBackground(PRIMARY);
        l.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return l;
    }

    public static JTextField textField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(BODY_FONT);
        return f;
    }

    public static JButton button(String text, ActionListener listener) {
        JButton b = new JButton(text);
        b.setFont(HEADER_FONT);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.addActionListener(listener);
        return b;
    }

    public static JButton dangerButton(String text, ActionListener listener) {
        JButton b = button(text, listener);
        b.setBackground(DANGER);
        return b;
    }

    public static JTextArea textArea(int rows, int cols, boolean monospaced) {
        JTextArea a = new JTextArea(rows, cols);
        a.setFont(monospaced ? MONO_FONT : BODY_FONT);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    /** A table model whose cells cannot be edited by the user. */
    public static DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(BODY_FONT);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setSelectionBackground(new Color(174, 214, 241));
        t.setSelectionForeground(Color.BLACK);
        t.getTableHeader().setFont(HEADER_FONT);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }

    public static void clear(DefaultTableModel model) {
        model.setRowCount(0);
    }

    /** Labels on the left, input components on the right. */
    public static JPanel formGrid(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridLayout(labels.length, 2, 10, 8));
        p.setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            p.add(label(labels[i]));
            p.add(fields[i]);
        }
        return p;
    }

    /** A white card: header on top, form in the middle, buttons at the bottom. */
    public static JPanel card(String header, JPanel content, JButton[] buttons) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.add(sectionHeader(header), BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        middle.add(content, BorderLayout.NORTH);
        card.add(middle, BorderLayout.CENTER);
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        south.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            south.add(buttons[i]);
        }
        card.add(south, BorderLayout.SOUTH);
        return card;
    }

    /** A table with a header label on top. */
    public static JPanel tableBlock(String header, JTable table) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel h = new JLabel(header);
        h.setFont(HEADER_FONT);
        h.setForeground(PRIMARY);
        p.add(h, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    public static JPanel screen() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BACKGROUND);
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        return p;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check your input", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Shows a longer text (receipt, confirmation message) in a dialog. */
    public static void showText(Component parent, String title, String text) {
        JTextArea area = textArea(12, 48, true);
        area.setText(text);
        area.setEditable(false);
        area.setCaretPosition(0);
        JOptionPane.showMessageDialog(parent, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }
}
