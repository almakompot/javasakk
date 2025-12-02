package chess.model;

/**
 * a bástya (Rook) osztálya
 * a 'Piece' osztályból származik
 * vízszintesen vagy függőlegesen bármennyit léphet
 * használja a 'Board' osztály 'isPathClear' metódusát
 */
public class Rook extends Piece {
    private static final long serialVersionUID = 1L;

    public Rook(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (!isCommonValidMove(board, endX, endY)) return false;

        // a bástya vízszintesen vagy függőlegesen mozog
        if (x != endX && y != endY) return false;

        // ellenőrizzük, hogy tiszta-e az út
        return board.isPathClear(x, y, endX, endY);
    }

    @Override
    public String getType() {
        return "Rook";
    }
}