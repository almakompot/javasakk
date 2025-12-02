package chess.model;

/**
 * a vezér (Queen) sakkfigura osztálya
 * a 'Piece' osztályból származik
 * bármennyit léphet vízszintesen, függőlegesen vagy átlósan (amíg nem ütközik akadályba)
 * kapcsolódik a 'Board' osztályhoz, használja a 'Board' osztály 'isPathClear' metódusát
 */
public class Queen extends Piece {
    private static final long serialVersionUID = 1L;

    public Queen(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        int dx = Math.abs(x - endX);
        int dy = Math.abs(y - endY);

        // vízszintes/függőleges vagy átlós
        boolean straight = (x == endX || y == endY);
        boolean diagonal = (dx == dy);

        if (!straight && !diagonal) return false;

        return board.isPathClear(x, y, endX, endY);
    }

    @Override
    public String getType() {
        return "Queen";
    }
}