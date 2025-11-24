package chess.model;

public class Pawn extends Piece {
    private static final long serialVersionUID = 1L;

    public Pawn(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (endX < 0 || endX > 7 || endY < 0 || endY > 7) return false;
        // Cannot capture own piece (handled in super, but check just in case)
        Piece dest = board.getPieceAt(endX, endY);
        if (dest != null && dest.isWhite() == this.isWhite) return false;

        int direction = isWhite ? -1 : 1; // White moves up (-y), Black moves down (+y)
        int startRow = isWhite ? 6 : 1;

        // Forward move
        if (endX == x) {
            // Single step
            if (endY == y + direction) {
                return dest == null;
            }
            // Double step from start
            if (y == startRow && endY == y + (2 * direction)) {
                return dest == null && board.getPieceAt(x, y + direction) == null;
            }
        }
        // Capture
        else if (Math.abs(endX - x) == 1 && endY == y + direction) {
            return dest != null && dest.isWhite() != this.isWhite;
        }

        return false;
    }

    @Override
    public String getType() {
        return "Pawn";
    }
}