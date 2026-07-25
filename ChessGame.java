import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class ChessGame extends JFrame {
    private final JButton[][] squares = new JButton[8][8];
    private final Piece[][] board = new Piece[8][8];
    private PieceColor currentTurn = PieceColor.WHITE;
    private final PieceColor HUMAN_COLOR = PieceColor.WHITE;
    private final PieceColor AI_COLOR = PieceColor.BLACK;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int humanScore = 0;
    private int aiScore = 0;
    private JLabel statusLabel;

    // Board Colors
    private final Color lightSquare = new Color(240, 217, 181);
    private final Color darkSquare = new Color(181, 136, 99);
    private final Color selectedSquare = new Color(173, 216, 230); // Light blue

    public ChessGame() {
        setTitle("Java Chess");
        setSize(600, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        initializeBoard();
        initializeGUI();
        refreshBoardUI();
        updateStatus();

        setVisible(true);
    }

    private void initializeBoard() {
        // Black Pieces
        board[0][0] = new Piece(PieceType.ROOK, PieceColor.BLACK);
        board[0][1] = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
        board[0][2] = new Piece(PieceType.BISHOP, PieceColor.BLACK);
        board[0][3] = new Piece(PieceType.QUEEN, PieceColor.BLACK);
        board[0][4] = new Piece(PieceType.KING, PieceColor.BLACK);
        board[0][5] = new Piece(PieceType.BISHOP, PieceColor.BLACK);
        board[0][6] = new Piece(PieceType.KNIGHT, PieceColor.BLACK);
        board[0][7] = new Piece(PieceType.ROOK, PieceColor.BLACK);
        for (int i = 0; i < 8; i++)
            board[1][i] = new Piece(PieceType.PAWN, PieceColor.BLACK);

        // White Pieces
        board[7][0] = new Piece(PieceType.ROOK, PieceColor.WHITE);
        board[7][1] = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board[7][2] = new Piece(PieceType.BISHOP, PieceColor.WHITE);
        board[7][3] = new Piece(PieceType.QUEEN, PieceColor.WHITE);
        board[7][4] = new Piece(PieceType.KING, PieceColor.WHITE);
        board[7][5] = new Piece(PieceType.BISHOP, PieceColor.WHITE);
        board[7][6] = new Piece(PieceType.KNIGHT, PieceColor.WHITE);
        board[7][7] = new Piece(PieceType.ROOK, PieceColor.WHITE);
        for (int i = 0; i < 8; i++)
            board[6][i] = new Piece(PieceType.PAWN, PieceColor.WHITE);
    }

    private void initializeGUI() {
        Font pieceFont = createPieceFont();
        JPanel boardPanel = new JPanel(new GridLayout(8, 8));

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                JButton button = new JButton();
                button.setFont(pieceFont);
                button.setFocusPainted(false);
                button.setOpaque(true);
                button.setBorderPainted(false);
                button.setHorizontalAlignment(SwingConstants.CENTER);
                button.setPreferredSize(new Dimension(80, 80));
                button.setMargin(new Insets(0, 0, 0, 0));

                final int row = r;
                final int col = c;
                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        handleSquareClick(row, col);
                    }
                });

                squares[r][c] = button;
                boardPanel.add(button);
            }
        }

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(boardPanel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    private Font createPieceFont() {
        Font symbolFont = new Font("Segoe UI Symbol", Font.PLAIN, 42);
        if (symbolFont.canDisplay('♔')) {
            return symbolFont;
        }
        Font fallbackFont = new Font("Dialog", Font.PLAIN, 42);
        if (fallbackFont.canDisplay('♔')) {
            return fallbackFont;
        }
        return new Font("SansSerif", Font.PLAIN, 42);
    }

    private void handleSquareClick(int row, int col) {
        if (currentTurn != HUMAN_COLOR) {
            return; // Ignore clicks while AI is thinking or moving
        }

        // Deselect if clicking the same square
        if (selectedRow == row && selectedCol == col) {
            selectedRow = -1;
            selectedCol = -1;
            refreshBoardUI();
            return;
        }

        // Selecting a piece
        if (selectedRow == -1) {
            Piece clickedPiece = board[row][col];
            if (clickedPiece != null && clickedPiece.color == HUMAN_COLOR) {
                selectedRow = row;
                selectedCol = col;
                refreshBoardUI();
                squares[row][col].setBackground(selectedSquare);
            }
        }
        // Making a move
        else {
            if (isValidMove(selectedRow, selectedCol, row, col)) {
                Piece captured = board[row][col];

                board[row][col] = board[selectedRow][selectedCol];
                board[selectedRow][selectedCol] = null;

                Piece movedPiece = board[row][col];
                if (movedPiece != null && movedPiece.type == PieceType.PAWN && isPromotionRow(movedPiece.color, row)) {
                    PieceType promotionType = promptPromotion();
                    board[row][col] = new Piece(promotionType, movedPiece.color);
                }

                selectedRow = -1;
                selectedCol = -1;
                if (captured != null) {
                    humanScore += getPieceValue(captured.type);
                }
                currentTurn = AI_COLOR;
                refreshBoardUI();
                updateStatus();

                if (captured != null && captured.type == PieceType.KING) {
                    JOptionPane.showMessageDialog(this, "You win!");
                    System.exit(0);
                }

                if (isBoardFull()) {
                    JOptionPane.showMessageDialog(this, "The game is a draw.");
                    System.exit(0);
                }

                makeAiMove();
            } else {
                if (board[row][col] != null && board[row][col].color == HUMAN_COLOR) {
                    selectedRow = row;
                    selectedCol = col;
                    refreshBoardUI();
                    squares[row][col].setBackground(selectedSquare);
                }
            }
        }
    }

    private boolean isValidMove(int startR, int startC, int endR, int endC) {
        Piece piece = board[startR][startC];
        Piece destination = board[endR][endC];

        // Cannot capture your own piece
        if (destination != null && destination.color == piece.color) {
            return false;
        }

        int rowDiff = Math.abs(endR - startR);
        int colDiff = Math.abs(endC - startC);

        switch (piece.type) {
            case PAWN:
                int direction = (piece.color == PieceColor.WHITE) ? -1 : 1;
                int startRow = (piece.color == PieceColor.WHITE) ? 6 : 1;

                // Move forward 1
                if (colDiff == 0 && endR - startR == direction && destination == null)
                    return true;
                // Move forward 2 from start
                if (colDiff == 0 && endR - startR == 2 * direction && startR == startRow && destination == null
                        && board[startR + direction][startC] == null)
                    return true;
                // Capture diagonal
                if (colDiff == 1 && endR - startR == direction && destination != null)
                    return true;
                return false;

            case ROOK:
                if (rowDiff != 0 && colDiff != 0)
                    return false;
                return isPathClear(startR, startC, endR, endC);

            case KNIGHT:
                return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);

            case BISHOP:
                if (rowDiff != colDiff)
                    return false;
                return isPathClear(startR, startC, endR, endC);

            case QUEEN:
                if (rowDiff != 0 && colDiff != 0 && rowDiff != colDiff)
                    return false;
                return isPathClear(startR, startC, endR, endC);

            case KING:
                return rowDiff <= 1 && colDiff <= 1;
        }
        return false;
    }

    private boolean isPathClear(int startR, int startC, int endR, int endC) {
        int rowStep = Integer.compare(endR, startR);
        int colStep = Integer.compare(endC, startC);

        int r = startR + rowStep;
        int c = startC + colStep;

        while (r != endR || c != endC) {
            if (board[r][c] != null) {
                return false; // Path is blocked
            }
            r += rowStep;
            c += colStep;
        }
        return true;
    }

    private void makeAiMove() {
        List<int[]> moves = getValidMoves(AI_COLOR);
        if (moves.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No valid moves for AI. The game is a draw.");
            System.exit(0);
        }

        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = moves.get(0);

        for (int[] move : moves) {
            int fromR = move[0];
            int fromC = move[1];
            int toR = move[2];
            int toC = move[3];

            Piece movingPiece = board[fromR][fromC];
            Piece captured = board[toR][toC];
            board[toR][toC] = movingPiece;
            board[fromR][fromC] = null;

            int score = minimax(3, false, Integer.MIN_VALUE, Integer.MAX_VALUE);

            board[fromR][fromC] = movingPiece;
            board[toR][toC] = captured;

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        int fromR = bestMove[0];
        int fromC = bestMove[1];
        int toR = bestMove[2];
        int toC = bestMove[3];
        Piece captured = board[toR][toC];
        board[toR][toC] = board[fromR][fromC];
        board[fromR][fromC] = null;
        Piece movedPiece = board[toR][toC];
        if (movedPiece != null && movedPiece.type == PieceType.PAWN && isPromotionRow(movedPiece.color, toR)) {
            board[toR][toC] = new Piece(PieceType.QUEEN, movedPiece.color);
        }
        if (captured != null) {
            aiScore += getPieceValue(captured.type);
        }
        currentTurn = HUMAN_COLOR;
        refreshBoardUI();
        updateStatus();

        if (captured != null && captured.type == PieceType.KING) {
            JOptionPane.showMessageDialog(this, "Computer wins!");
            System.exit(0);
        }

        if (isBoardFull()) {
            JOptionPane.showMessageDialog(this, "The game is a draw.");
            System.exit(0);
        }
    }

    private int minimax(int depth, boolean isAiTurn, int alpha, int beta) {
        if (depth == 0) {
            return evaluateBoard();
        }

        PieceColor color = isAiTurn ? AI_COLOR : HUMAN_COLOR;
        List<int[]> moves = getValidMoves(color);
        if (moves.isEmpty()) {
            return evaluateBoard();
        }

        if (isAiTurn) {
            int maxScore = Integer.MIN_VALUE;
            for (int[] move : moves) {
                int fromR = move[0];
                int fromC = move[1];
                int toR = move[2];
                int toC = move[3];

                Piece movingPiece = board[fromR][fromC];
                Piece captured = board[toR][toC];
                board[toR][toC] = movingPiece;
                board[fromR][fromC] = null;

                int score = minimax(depth - 1, false, alpha, beta);

                board[fromR][fromC] = movingPiece;
                board[toR][toC] = captured;

                maxScore = Math.max(maxScore, score);
                alpha = Math.max(alpha, score);
                if (beta <= alpha) {
                    break;
                }
            }
            return maxScore;
        } else {
            int minScore = Integer.MAX_VALUE;
            for (int[] move : moves) {
                int fromR = move[0];
                int fromC = move[1];
                int toR = move[2];
                int toC = move[3];

                Piece movingPiece = board[fromR][fromC];
                Piece captured = board[toR][toC];
                board[toR][toC] = movingPiece;
                board[fromR][fromC] = null;

                int score = minimax(depth - 1, true, alpha, beta);

                board[fromR][fromC] = movingPiece;
                board[toR][toC] = captured;

                minScore = Math.min(minScore, score);
                beta = Math.min(beta, score);
                if (beta <= alpha) {
                    break;
                }
            }
            return minScore;
        }
    }

    private int evaluateBoard() {
        int score = 0;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board[r][c];
                if (piece != null) {
                    int value = getPieceValue(piece.type);
                    score += piece.color == AI_COLOR ? value : -value;
                }
            }
        }
        return score;
    }

    private int getPieceValue(PieceType type) {
        switch (type) {
            case KING:
                return 1000;
            case QUEEN:
                return 9;
            case ROOK:
                return 5;
            case BISHOP:
                return 3;
            case KNIGHT:
                return 3;
            case PAWN:
                return 1;
            default:
                return 0;
        }
    }

    private boolean isPromotionRow(PieceColor color, int row) {
        return (color == PieceColor.WHITE && row == 0) || (color == PieceColor.BLACK && row == 7);
    }

    private PieceType promptPromotion() {
        Object[] options = { "Queen", "Rook", "Bishop", "Knight" };
        int choice = JOptionPane.showOptionDialog(this,
                "Choose a piece to promote your pawn:",
                "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        switch (choice) {
            case 1:
                return PieceType.ROOK;
            case 2:
                return PieceType.BISHOP;
            case 3:
                return PieceType.KNIGHT;
            default:
                return PieceType.QUEEN;
        }
    }

    private void updateStatus() {
        if (statusLabel != null) {
            statusLabel.setText("Your score: " + humanScore + "    Computer score: " + aiScore + "    "
                    + (currentTurn == HUMAN_COLOR ? "Your move" : "Computer's move"));
        }
    }

    private boolean isBoardFull() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                if (board[r][c] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private List<int[]> getValidMoves(PieceColor color) {
        List<int[]> moves = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece piece = board[r][c];
                if (piece != null && piece.color == color) {
                    for (int tr = 0; tr < 8; tr++) {
                        for (int tc = 0; tc < 8; tc++) {
                            if ((tr != r || tc != c) && isValidMove(r, c, tr, tc)) {
                                moves.add(new int[] { r, c, tr, tc });
                            }
                        }
                    }
                }
            }
        }
        return moves;
    }

    private void refreshBoardUI() {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                // Set background
                if ((r + c) % 2 == 0) {
                    squares[r][c].setBackground(lightSquare);
                } else {
                    squares[r][c].setBackground(darkSquare);
                }

                // Set piece symbol and text color
                Piece piece = board[r][c];
                if (piece == null) {
                    squares[r][c].setText("");
                } else {
                    squares[r][c].setText(piece.getUnicode());
                    squares[r][c].setForeground(piece.color == PieceColor.WHITE ? Color.BLACK : Color.DARK_GRAY);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessGame());
    }
}

// --- Supporting Data Structures ---

enum PieceColor {
    WHITE, BLACK
}

enum PieceType {
    PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING
}

class Piece {
    PieceType type;
    PieceColor color;

    public Piece(PieceType type, PieceColor color) {
        this.type = type;
        this.color = color;
    }

    public String getUnicode() {
        switch (type) {
            case KING:
                return color == PieceColor.WHITE ? "♔" : "♚";
            case QUEEN:
                return color == PieceColor.WHITE ? "♕" : "♛";
            case ROOK:
                return color == PieceColor.WHITE ? "♖" : "♜";
            case BISHOP:
                return color == PieceColor.WHITE ? "♗" : "♝";
            case KNIGHT:
                return color == PieceColor.WHITE ? "♘" : "♞";
            case PAWN:
                return color == PieceColor.WHITE ? "♙" : "♟";
            default:
                return "";
        }
    }
}
