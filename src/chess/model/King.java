package chess.model;

/**
 * A király (King) sakkfigurát reprezentáló osztály.
 * A 'Piece' osztályból származik.
 * Felelős a király speciális lépési szabályainak ellenőrzéséért:
 * - Bármely irányba egyet léphet.
 * - Képes a sáncolásra (castling) bizonyos feltételek mellett.
 * Kapcsolódik a 'Board' osztályhoz a lépések validálásához és a sáncolás ellenőrzéséhez (bástya keresése, út ellenőrzése).
 */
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

        // egy mező bármelyik irányba
        if (dx <= 1 && dy <= 1) {
            return true;
        }

        // sáncolás
        if (!hasMoved && dy == 0 && dx == 2) {
            // irány és a bástya pozíciójának meghatározása
            int direction = (endX - x) > 0 ? 1 : -1;
            int rookX = (direction == 1) ? 7 : 0;
            
            // bástya ellenőrzése
            Piece p = board.getPieceAt(rookX, y);
            if (p instanceof Rook && !p.hasMoved() && p.isWhite() == isWhite) {
                // ellenőrizzük, hogy tiszta-e az út a bástyáig (a király és a bástya közötti mezők)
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