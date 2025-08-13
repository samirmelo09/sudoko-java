# 🧩 Sudoku Console Game - Java

Este é um jogo de **Sudoku** desenvolvido em **Java**, jogado diretamente no **console/terminal**.  
O objetivo é preencher a grade 9x9 com números de 1 a 9 sem repetir em nenhuma linha, coluna ou bloco 3x3.

---

## 📌 Funcionalidades
- Geração de tabuleiros de Sudoku com dificuldade ajustável.
- Interface no console, simples e interativa.
- Validação de jogadas em tempo real.
- Opção de encerrar o jogo a qualquer momento.
- Verificação automática de vitória.

---
## 🎮 Como Jogar
Ao iniciar, o tabuleiro incompleto será exibido.

Você deve informar:
- Linha (1 a 9)
- Coluna (1 a 9)
- Número (1 a 9)

Se o número for válido, ele será inserido no tabuleiro.

O jogo termina quando todas as posições forem preenchidas corretamente.

## 📂 Estrutura do Projeto
📦 sudoku-console
 ┣ 📜 Main.java           # Classe principal para rodar o jogo
 ┣ 📜 Sudoku.java         # Lógica de verificação e regras do jogo
 ┣ 📜 SudokuGenerator.java # Geração de tabuleiros
 ┗ 📜 README.md           # Este arquivo

## 🛠 Tecnologias Utilizadas
- Java 17+
- IntelliJ IDEA (ou qualquer IDE Java)
- Entrada/saída padrão (System.in / System.out)
