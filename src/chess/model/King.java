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
        if (dx <= 1 && dy <= 1) {
            return true;
        }

        // Castling
        if (!hasMoved && dy == 0 && dx == 2) {
            // Determine direction and rook position
            int direction = (endX - x) > 0 ? 1 : -1;
            int rookX = (direction == 1) ? 7 : 0;
            
            // Check rook
            Piece p = board.getPieceAt(rookX, y);
            if (p instanceof Rook && !p.hasMoved() && p.isWhite() == isWhite) {
                // Check if path to rook is clear (squares between king and rook)
                return board.isPathClear(x, y, rookX, y);
            }
        }

        return false;
    }

    @Override
    public String getType() {
        return "King";
    }
}