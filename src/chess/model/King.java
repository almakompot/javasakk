package chess.model;

public class King extends Piece {
    private static final long serialVersionUID = 1L;

    public King(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        int dx = Math.abs(x - endX);
        int dy = Math.abs(y - endY);

        // One square in any direction
        return dx <= 1 && dy <= 1;
    }

    @Override
    public String getType() {
        return "King";
    }
}