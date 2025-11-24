package chess.view;

import chess.model.Board;
import chess.model.Game;
import chess.model.Piece;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    private Game game;
    private int tileSize = 60;
    private Point selectedSquare = null;
    private List<MoveListener> listeners = new ArrayList<>();

    public interface MoveListener {
        void onMoveRequest(int startX, int startY, int endX, int endY);
    }

    public BoardPanel(Game game) {
        this.game = game;
        this.setPreferredSize(new Dimension(tileSize * 8, tileSize * 8));
        
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }
    
    public void addMoveListener(MoveListener listener) {
        listeners.add(listener);
    }

    private void handleMouseClick(int pixelX, int pixelY) {
        int x = pixelX / tileSize;
        int y = pixelY / tileSize;

        if (x < 0 || x > 7 || y < 0 || y > 7) return;

        if (selectedSquare == null) {
            // Select a piece
            Piece p = game.getBoard().getPieceAt(x, y);
            if (p != null && p.isWhite() == game.isWhiteTurn()) {
                selectedSquare = new Point(x, y);
                repaint();
            }
        } else {
            // Try to move
            if (selectedSquare.x == x && selectedSquare.y == y) {
                // Deselect if clicking same square
                selectedSquare = null;
            } else {
                // Notify listeners (Controller)
                for (MoveListener l : listeners) {
                    l.onMoveRequest(selectedSquare.x, selectedSquare.y, x, y);
                }
                selectedSquare = null;
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        
        // Draw Board
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 0) {
                    g2.setColor(new Color(238, 238, 210)); // Light
                } else {
                    g2.setColor(new Color(118, 150, 86)); // Dark
                }
                g2.fillRect(col * tileSize, row * tileSize, tileSize, tileSize);
                
                // Highlight selection
                if (selectedSquare != null && selectedSquare.x == col && selectedSquare.y == row) {
                    g2.setColor(new Color(255, 255, 0, 100));
                    g2.fillRect(col * tileSize, row * tileSize, tileSize, tileSize);
                }
            }
        }

        // Draw Pieces
        g2.setFont(new Font("Serif", Font.BOLD, tileSize - 10));
        Board board = game.getBoard();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece p = board.getPieceAt(col, row);
                if (p != null) {
                    drawPiece(g2, p, col, row);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2, Piece p, int col, int row) {
        String symbol = "";
        // Unicode Chess Symbols
        // White: ♔♕♖♗♘♙
        // Black: ♚♛♜♝♞♟
        
        if (p.isWhite()) {
            g2.setColor(Color.BLACK); // Outline (or just black text for contrast if simplified) - actually usually white pieces are drawn with white fill and black outline, but font is solid color.
            // Let's just use standard colors.
             switch (p.getType()) {
                case "King": symbol = "\u2654"; break;
                case "Queen": symbol = "\u2655"; break;
                case "Rook": symbol = "\u2656"; break;
                case "Bishop": symbol = "\u2657"; break;
                case "Knight": symbol = "\u2658"; break;
                case "Pawn": symbol = "\u2659"; break;
            }
        } else {
            g2.setColor(Color.BLACK);
             switch (p.getType()) {
                case "King": symbol = "\u265A"; break;
                case "Queen": symbol = "\u265B"; break;
                case "Rook": symbol = "\u265C"; break;
                case "Bishop": symbol = "\u265D"; break;
                case "Knight": symbol = "\u265E"; break;
                case "Pawn": symbol = "\u265F"; break;
            }
        }
        
        // Center text
        FontMetrics fm = g2.getFontMetrics();
        int x = col * tileSize + (tileSize - fm.stringWidth(symbol)) / 2;
        int y = row * tileSize + (tileSize - fm.getHeight()) / 2 + fm.getAscent();
        
        g2.drawString(symbol, x, y);
    }
    
    public void refresh() {
        repaint();
    }
}