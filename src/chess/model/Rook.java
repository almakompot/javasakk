package chess.model;

public class Rook extends Piece {
    private static final long serialVersionUID = 1L;

    public Rook(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        // Rook moves horizontally or vertically
        if (x != endX && y != endY) return false;

        // Check path is clear
        return board.isPathClear(x, y, endX, endY);
    }

    @Override
    public String getType() {
        return "Rook";
    }
}