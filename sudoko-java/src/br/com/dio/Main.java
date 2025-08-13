package br.com.dio;

import br.com.dio.model.Board;
import br.com.dio.model.Space;

import java.util.*;
import java.util.stream.Stream;

import static br.com.dio.util.BoardTemplate.BOARD_TEMPLATE;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.stream.Collectors.toMap;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static Board board;
    private static final int BOARD_LIMIT = 9;

    public static void main(String[] args) {
        final Map<String, String> positions = Stream.of(args)
                .collect(toMap(
                        k -> k.split(";")[0], // "col,row"
                        v -> v.split(";")[1]  // "value,fixed"
                ));

        while (true) {
            System.out.println("\nSelecione uma das opções a seguir");
            System.out.println("1 - Iniciar um novo Jogo");
            System.out.println("2 - Colocar um novo número");
            System.out.println("3 - Remover um número");
            System.out.println("4 - Visualizar jogo atual");
            System.out.println("5 - Verificar status do jogo");
            System.out.println("6 - Limpar jogo");
            System.out.println("7 - Finalizar jogo");
            System.out.println("8 - Rascunho: adicionar");
            System.out.println("9 - Rascunho: remover");
            System.out.println("10 - Rascunho: ver célula");
            System.out.println("11 - Sair");

            int option = readIntSafe();

            switch (option) {
                case 1 -> startGame(positions);
                case 2 -> inputNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGamesStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> addNote();
                case 9 -> removeNote();
                case 10 -> showNotes();
                case 11 -> System.exit(0);
                default -> System.out.println("Opção inválida, selecione uma das opções do menu");
            }
        }
    }

    private static void startGame(Map<String, String> positions) {
        if (nonNull(board)) {
            System.out.println("O jogo já foi iniciado");
            return;
        }
        List<List<Space>> spaces = new ArrayList<>();
        for (int col = 0; col < BOARD_LIMIT; col++) {
            spaces.add(new ArrayList<>());
            for (int row = 0; row < BOARD_LIMIT; row++) {
                String key = "%s,%s".formatted(col, row);
                String cfg = positions.get(key);
                if (cfg == null || !cfg.contains(",")) {
                    // fallback: célula vazia não fixa
                    spaces.get(col).add(new Space(0, false));
                } else {
                    String[] parts = cfg.split(",");
                    int expected = parseIntSafe(parts[0], 0);
                    boolean fixed = parseBooleanSafe(parts[1]);
                    spaces.get(col).add(new Space(expected, fixed));
                }
            }
        }
        board = new Board(spaces);
        System.out.println("O jogo está pronto para começar");
    }

    private static void inputNumber() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }
        System.out.println("Informe a coluna (0..8):");
        int col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0..8):");
        int row = runUntilGetValidNumber(0, 8);
        System.out.printf("Informe o número (1..9) para a posição [%s,%s]:%n", col, row);
        int value = runUntilGetValidNumber(1, 9);

        boolean ok = board.changeValue(col, row, value);
        if (!ok) {
            System.out.println("Não foi possível inserir: célula fixa, já preenchida ou jogada inválida (conflito).");
        } else {
            System.out.println("Número inserido com sucesso!");
        }
    }

    private static void removeNumber() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }
        System.out.println("Informe a coluna (0..8):");
        int col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0..8):");
        int row = runUntilGetValidNumber(0, 8);

        if (!board.clearValue(col, row)) {
            System.out.printf("A posição [%s,%s] é fixa ou está vazia.%n", col, row);
        } else {
            System.out.println("Número removido com sucesso!");
        }
    }

    private static void showCurrentGame() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        Object[] args = new Object[81];
        int argPos = 0;
        for (int row = 0; row < BOARD_LIMIT; row++) {
            for (var colList : board.getSpaces()) {
                Integer v = colList.get(row).getActual();
                args[argPos++] = " " + (isNull(v) ? " " : v);
            }
        }
        System.out.println("Seu jogo se encontra da seguinte forma");
        System.out.printf(BOARD_TEMPLATE, args);
        System.out.println();
    }

    private static void showGamesStatus() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.printf("Status: %s%n", board.getStatus().getLabel());
        System.out.println(board.hasErrors() ? "O jogo contém erros (conflitos)." : "O jogo não contém erros.");
    }

    private static void clearGame() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        System.out.println("Tem certeza que deseja limpar seu jogo e perder todo o seu progresso? (sim/não)");
        String confirm = scanner.next();

        while (!confirm.equalsIgnoreCase("sim") && !confirm.equalsIgnoreCase("não") && !confirm.equalsIgnoreCase("nao")) {
            System.out.println("Informe 'sim' ou 'não':");
            confirm = scanner.next();
        }
        if (confirm.equalsIgnoreCase("sim")) {
            board.reset();
            System.out.println("Jogo limpo. Números fixos foram mantidos.");
        }
    }

    private static void finishGame() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }

        if (board.gameFinished()) {
            System.out.println("Parabéns! Você concluiu o jogo.");
            showCurrentGame();
            board = null; // encerra
        } else if (board.hasErrors()) {
            System.out.println("Seu jogo contém conflitos. Corrija-os antes de finalizar.");
        } else {
            System.out.println("Ainda há espaços vazios.");
        }
    }

    // -------- Rascunhos (incremento 2 no terminal) --------

    private static void addNote() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }
        System.out.println("Informe a coluna (0..8):");
        int col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0..8):");
        int row = runUntilGetValidNumber(0, 8);
        System.out.println("Informe o rascunho (1..9):");
        int n = runUntilGetValidNumber(1, 9);

        boolean ok = board.addNote(col, row, n);
        System.out.println(ok ? "Rascunho adicionado." : "Não foi possível adicionar (célula fixa/preenchida ou valor inválido).");
    }

    private static void removeNote() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }
        System.out.println("Informe a coluna (0..8):");
        int col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0..8):");
        int row = runUntilGetValidNumber(0, 8);
        System.out.println("Informe o rascunho (1..9) a remover:");
        int n = runUntilGetValidNumber(1, 9);

        boolean ok = board.removeNote(col, row, n);
        System.out.println(ok ? "Rascunho removido." : "Não foi possível remover (ausente?).");
    }

    private static void showNotes() {
        if (isNull(board)) {
            System.out.println("O jogo ainda não foi iniciado");
            return;
        }
        System.out.println("Informe a coluna (0..8):");
        int col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha (0..8):");
        int row = runUntilGetValidNumber(0, 8);

        List<Integer> notes = board.getNotes(col, row);
        System.out.printf("Rascunhos em [%s,%s]: %s%n", col, row, notes.isEmpty() ? "(vazio)" : notes.toString());
    }

    // -------- util --------

    private static int runUntilGetValidNumber(final int min, final int max) {
        int current = readIntSafe();
        while (current < min || current > max) {
            System.out.printf("Informe um número entre %s e %s:%n", min, max);
            current = readIntSafe();
        }
        return current;
    }

    private static int readIntSafe() {
        while (!scanner.hasNextInt()) {
            System.out.println("Informe um número inteiro válido:");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static int parseIntSafe(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    private static boolean parseBooleanSafe(String s) {
        return "true".equalsIgnoreCase(s.trim());
    }
}
