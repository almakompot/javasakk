package chess.model;

/**
 * a huszár (Knight) osztálya
 * a 'Piece' osztályból származik
 * "L" alakban lép (2-t egy irányba, majd 1-et merőlegesen)
 * az egyetlen figura, amely átugorhat más bábukat, ezért NEM használja az 'isPathClear'-t!
 *          ^^ ez nagyon gigachad move, beengedném Aghartába is
 */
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