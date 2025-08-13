package br.com.dio.model;

import java.util.HashSet;
import java.util.Set;

public class Space {
    private Integer actual;        // valor inserido (ou fixo)
    private final int expected;    // mantido por compatibilidade; não é usado na validação
    private final boolean fixed;
    private final Set<Integer> notes = new HashSet<>(); // rascunhos (1..9)

    public Space(final int expected, boolean fixed) {
        this.expected = expected;
        this.fixed = fixed;
        if (fixed) {
            actual = expected;
        }
    }

    public Integer getActual() {
        return actual;
    }

    public void setActual(final Integer actual) {
        if (fixed) return;
        this.actual = actual;
    }

    public void clearSpace() {
        if (fixed) return;
        this.actual = null;
        this.notes.clear();
    }

    public int getExpected() {
        return expected;
    }

    public boolean isFixed() {
        return fixed;
    }

    // ---- Rascunhos ----
    public Set<Integer> getNotes() {
        return notes;
    }

    public boolean addNote(int n) {
        if (fixed || (actual != null)) return false;
        if (n < 1 || n > 9) return false;
        return notes.add(n);
    }

    public boolean removeNote(int n) {
        if (fixed) return false;
        return notes.remove(n);
    }

    public void clearNotes() {
        notes.clear();
    }
}