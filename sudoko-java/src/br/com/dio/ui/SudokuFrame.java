package br.com.dio.ui;

import br.com.dio.model.Board;
import br.com.dio.model.Space;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class SudokuFrame extends JFrame {

    private final Board board;
    private final JTextField[][] fields = new JTextField[9][9];

    public SudokuFrame(Board board) {
        super("Sudoku - Visual");
        this.board = board;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(9, 9, 2, 2));
        initGrid();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initGrid() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Space s = board.getSpaces().get(col).get(row);
                JTextField tf = new JTextField();
                tf.setHorizontalAlignment(SwingConstants.CENTER);
                tf.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
                tf.setPreferredSize(new Dimension(45, 45));

                if (s.isFixed()) {
                    tf.setText(String.valueOf(s.getActual()));
                    tf.setEditable(false);
                    tf.setBackground(new Color(230, 230, 230));
                } else {
                    Integer v = s.getActual();
                    tf.setText(v == null ? "" : String.valueOf(v));
                    tf.getDocument().addDocumentListener(new CellListener(col, row, tf));
                }

                // bordas dos blocos 3x3
                int top = (row % 3 == 0) ? 3 : 1;
                int left = (col % 3 == 0) ? 3 : 1;
                int bottom = (row == 8) ? 3 : ((row % 3 == 2) ? 3 : 1);
                int right = (col == 8) ? 3 : ((col % 3 == 2) ? 3 : 1);
                tf.setBorder(BorderFactory.createMatteBorder(top, left, bottom, right, Color.GRAY));

                fields[row][col] = tf;
                add(tf);
            }
        }
    }

    private class CellListener implements DocumentListener {
        private final int col, row;
        private final JTextField tf;

        CellListener(int col, int row, JTextField tf) {
            this.col = col;
            this.row = row;
            this.tf = tf;
        }

        @Override public void insertUpdate(DocumentEvent e) { apply(); }
        @Override public void removeUpdate(DocumentEvent e) { apply(); }
        @Override public void changedUpdate(DocumentEvent e) { apply(); }

        private void apply() {
            String text = tf.getText().trim();
            if (text.isEmpty()) {
                // permite apagar (volta a null se já tinha algo)
                board.clearValue(col, row);
                tf.setBackground(Color.WHITE);
                return;
            }
            if (text.length() > 1 || !text.matches("[1-9]")) {
                SwingUtilities.invokeLater(() -> tf.setText(""));
                return;
            }
            int v = Integer.parseInt(text);
            if (board.changeValue(col, row, v)) {
                tf.setBackground(Color.WHITE);
            } else {
                tf.setBackground(new Color(255, 200, 200)); // conflito ou célula ocupada
            }
        }
    }
}
