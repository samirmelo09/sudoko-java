package br.com.dio.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static br.com.dio.model.GameStatusEnum.*;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

public class Board {

    // Organização: spaces.get(coluna).get(linha) — igual ao seu código
    private final List<List<Space>> spaces;

    public Board(final List<List<Space>> spaces) {
        this.spaces = spaces;
    }

    public List<List<Space>> getSpaces() {
        return spaces;
    }

    public GameStatusEnum getStatus() {
        // não iniciado: nenhuma célula não-fixa possui valor
        boolean nenhumaJogadaFeita = spaces.stream()
                .flatMap(Collection::stream)
                .noneMatch(s -> !s.isFixed() && nonNull(s.getActual()));

        if (nenhumaJogadaFeita) return NON_STARTED;

        // completo: nenhuma célula nula
        boolean algumVazio = spaces.stream()
                .flatMap(Collection::stream)
                .anyMatch(s -> isNull(s.getActual()) && !s.isFixed());

        return algumVazio ? INCOMPLETE : COMPLETE;
    }

    // ---- Validações Sudoku (linha, coluna, bloco 3x3) ----
    public boolean isMoveValid(final int col, final int row, final int value) {
        if (value < 1 || value > 9) return false;

        // coluna (fixa: col)
        for (int r = 0; r < 9; r++) {
            if (r == row) continue;
            Integer v = spaces.get(col).get(r).getActual();
            if (nonNull(v) && v == value) return false;
        }

        // linha (varia col)
        for (int c = 0; c < 9; c++) {
            if (c == col) continue;
            Integer v = spaces.get(c).get(row).getActual();
            if (nonNull(v) && v == value) return false;
        }

        // bloco 3x3
        int boxCol = (col / 3) * 3;
        int boxRow = (row / 3) * 3;
        for (int c = boxCol; c < boxCol + 3; c++) {
            for (int r = boxRow; r < boxRow + 3; r++) {
                if (c == col && r == row) continue;
                Integer v = spaces.get(c).get(r).getActual();
                if (nonNull(v) && v == value) return false;
            }
        }
        return true;
    }

    public boolean hasErrors() {
        if (getStatus() == NON_STARTED) return false;

        // verifica conflitos com base em regras do Sudoku
        for (int c = 0; c < 9; c++) {
            for (int r = 0; r < 9; r++) {
                Integer v = spaces.get(c).get(r).getActual();
                if (isNull(v)) continue;
                // se o mesmo valor não seria permitido aqui, há conflito
                if (!isMoveValidIgnoringSelf(c, r, v)) return true;
            }
        }
        return false;
    }

    // Valida ignorando a própria célula (para usar na varredura de erros)
    private boolean isMoveValidIgnoringSelf(final int col, final int row, final int value) {
        // coluna
        for (int r = 0; r < 9; r++) {
            if (r == row) continue;
            Integer v = spaces.get(col).get(r).getActual();
            if (nonNull(v) && v == value) return false;
        }
        // linha
        for (int c = 0; c < 9; c++) {
            if (c == col) continue;
            Integer v = spaces.get(c).get(row).getActual();
            if (nonNull(v) && v == value) return false;
        }
        // bloco
        int boxCol = (col / 3) * 3;
        int boxRow = (row / 3) * 3;
        for (int c = boxCol; c < boxCol + 3; c++) {
            for (int r = boxRow; r < boxRow + 3; r++) {
                if (c == col && r == row) continue;
                Integer v = spaces.get(c).get(r).getActual();
                if (nonNull(v) && v == value) return false;
            }
        }
        return true;
    }

    public boolean changeValue(final int col, final int row, final int value) {
        final Space space = spaces.get(col).get(row);
        if (space.isFixed()) return false;               // não altera fixo
        if (nonNull(space.getActual())) return false;    // não sobrescreve jogada
        if (!isMoveValid(col, row, value)) return false; // não permite conflito

        space.setActual(value);
        space.clearNotes(); // limpamos rascunhos ao confirmar valor
        return true;
    }

    public boolean clearValue(final int col, final int row) {
        final Space space = spaces.get(col).get(row);
        if (space.isFixed()) return false;
        if (isNull(space.getActual())) return false; // nada a remover
        space.clearSpace();
        return true;
    }

    public void reset() {
        spaces.forEach(col -> col.forEach(Space::clearSpace));
    }

    public boolean gameFinished() {
        boolean cheio = spaces.stream()
                .flatMap(Collection::stream)
                .allMatch(s -> nonNull(s.getActual()));

        return cheio && !hasErrors();
    }

    // ---------- utilidades para rascunhos ----------
    public boolean addNote(int col, int row, int n) {
        return spaces.get(col).get(row).addNote(n);
    }

    public boolean removeNote(int col, int row, int n) {
        return spaces.get(col).get(row).removeNote(n);
    }

    public List<Integer> getNotes(int col, int row) {
        return new ArrayList<>(spaces.get(col).get(row).getNotes());
    }
}
