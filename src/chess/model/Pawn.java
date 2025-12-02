package chess.model;

/**
 * a gyalog (Pawn) osztálya
 * a 'Piece' osztályból származik
 * különleges mozgása van: csak előre léphet (1-et, vagy kezdőpozícióból 2-t), de ütni átlósan tud
 * kezeli az en passant (menet közbeni) ütést is, amihez a 'Board'-tól lekéri az utolsó lépést ('getLastMove')
 * színifüggő mozgás (fehér felfelé, fekete lefelé)
 */
public class Pawn extends Piece {
    private static final long serialVersionUID = 1L;

    public Pawn(int x, int y, boolean isWhite) {
        super(x, y, isWhite);
    }

    @Override
    public boolean isValidMove(Board board, int endX, int endY) {
        if (endX < 0 || endX > 7 || endY < 0 || endY > 7) return false;
        // nem üthetjük a saját bábunkat (a szülőosztályban kezelve, de a biztonság kedvéért ellenőrizzük)
        Piece dest = board.getPieceAt(endX, endY);
        if (dest != null && dest.isWhite() == this.isWhite) return false;

        int direction = isWhite ? -1 : 1; // fehér felfelé (-y), fekete lefelé (+y) mozog
        int startRow = isWhite ? 6 : 1;

        // előre lépés
        if (endX == x) {
            // egy lépés
            if (endY == y + direction) {
                return dest == null;
            }
            // dupla lépés a startról
            if (y == startRow && endY == y + (2 * direction)) {
                return dest == null && board.getPieceAt(x, y + direction) == null;
            }
        }
        // ütés
        else if (Math.abs(endX - x) == 1 && endY == y + direction) {
            // hagyományos ütés
            if (dest != null) {
                return dest.isWhite() != this.isWhite;
            }
            // en passant
            else {
                Move lastMove = board.getLastMove();
                if (lastMove != null) {
                    Piece lastMovedPiece = board.getPieceAt(lastMove.getEndX(), lastMove.getEndY());
                    if (lastMovedPiece != null && lastMovedPiece.getType().equals("Pawn")) {
                        // ellenőrizzük, hogy az utolsó lépés dupla lépés volt-e
                        if (Math.abs(lastMove.getStartY() - lastMove.getEndY()) == 2) {
                            // ellenőrizzük, hogy a gyalog mellé érkezett-e
                            if (lastMove.getEndX() == endX && lastMove.getEndY() == y) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    @Override
    public String getType() {
        return "Pawn";
    }
}