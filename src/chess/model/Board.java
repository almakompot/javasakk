package chess.model;

import java.io.Serializable;

public class Board implements Serializable {
    private static final long serialVersionUID = 1L;

    private Piece[][] grid;
    private Move lastMove;

    public Board() {
        grid = new Piece[8][8];
    }

    public Move getLastMove() {
        return lastMove;
    }

    public void setLastMove(Move lastMove) {
        this.lastMove = lastMove;
    }

    public Piece getPieceAt(int x, int y) {
        if (x < 0 || x > 7 || y < 0 || y > 7) return null;
        return grid[x][y];
    }

    public void setPieceAt(int x, int y, Piece piece) {
        if (x >= 0 && x <= 7 && y >= 0 && y <= 7) {
            grid[x][y] = piece;
            if (piece != null) {
                piece.setPosition(x, y);
            }
        }
    }

    public Piece removePieceAt(int x, int y) {
        if (x < 0 || x > 7 || y < 0 || y > 7) return null;
        Piece p = grid[x][y];
        grid[x][y] = null;
        return p;
    }

    /**
     * Checks if the path between two points is clear of other pieces.
     * Does not check the start or end points themselves, only the squares in between.
     * Useful for Rooks, Bishops, and Queens.
     */
    public boolean isPathClear(int x1, int y1, int x2, int y2) {
        int dx = Integer.compare(x2, x1);
        int dy = Integer.compare(y2, y1);
        
        // If no movement or weird jump (knight-like check should happen elsewhere), just return true here 
        // assuming the caller knows this is for sliding pieces.
        
        int currX = x1 + dx;
        int currY = y1 + dy;
        
        while (currX != x2 || currY != y2) {
            if (getPieceAt(currX, currY) != null) {
                return false;
            }
            currX += dx;
            currY += dy;
        }
        return true;
    }
    
    public void clear() {
        for(int i=0; i<8; i++) {
            for(int j=0; j<8; j++) {
                grid[i][j] = null;
            }
        }
        lastMove = null;
    }
}