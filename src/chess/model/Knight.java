package chess.model;

public class Knight extends Piece {
    private static final long serialVersionUID = 1L;

    public Knight(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        int dx = Math.abs(x - endX);
        int dy = Math.abs(y - endY);

        return (dx == 2 && dy == 1) || (dx == 1 && dy == 2);
    }

    @Override
    public String getType() {
        return "Knight";
    }
}