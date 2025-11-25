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
            // Standard Capture
            if (dest != null) {
                return dest.isWhite() != this.isWhite;
            }
            // En Passant
            else {
                Move lastMove = board.getLastMove();
                if (lastMove != null) {
                    Piece lastMovedPiece = board.getPieceAt(lastMove.getEndX(), lastMove.getEndY());
                    if (lastMovedPiece != null && lastMovedPiece.getType().equals("Pawn")) {
                        // Check if last move was a double step
                        if (Math.abs(lastMove.getStartY() - lastMove.getEndY()) == 2) {
                            // Check if it landed adjacent to this pawn
                            if (lastMove.getEndX() == endX && lastMove.getEndY() == y) {
                                return true;
                            } else {
                                System.out.println("DEBUG: En Passant Fail - Not adjacent? LastEnd: " + lastMove.getEndX() + "," + lastMove.getEndY() + " vs " + endX + "," + y);
                            }
                        } else {
                            System.out.println("DEBUG: En Passant Fail - Not double step? Diff: " + Math.abs(lastMove.getStartY() - lastMove.getEndY()));
                        }
                    } else {
                        System.out.println("DEBUG: En Passant Fail - Last piece not pawn or null. Piece: " + (lastMovedPiece==null?"null":lastMovedPiece.getType()));
                        System.out.println("DEBUG: lastMove details: " + lastMove.getStartX() + "," + lastMove.getStartY() + " -> " + lastMove.getEndX() + "," + lastMove.getEndY());
                    }
                } else {
                    System.out.println("DEBUG: En Passant Fail - lastMove is null");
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