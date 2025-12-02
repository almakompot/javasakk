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

/**
 * a sakktábla grafikus megjelenítéséért felelős
 * kirajzolja a mezőket és a bábukat a 'Game' állapota alapján
 * kezeli az egérkattintásokat (bábukra kattintás, lépés), és értesíti a figyelőket ('MoveListener' - azaz a kontrollert) a lépési szándékról
 * MoveListener: ha valaki figyelni akar, ezt a metódust valósítsa meg
 * ez intézi a tábla megfordítását ('setFlipped')
 */
public class BoardPanel extends JPanel {
    private Game game;
    private int tileSize = 60;
    private Point selectedSquare = null;
    private boolean isFlipped = false;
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

    public void setFlipped(boolean flipped) {
        this.isFlipped = flipped;
        repaint();
    }

    private int transformToBoard(int screenCoord) {
        return isFlipped ? 7 - screenCoord : screenCoord;
    }

    private void handleMouseClick(int pixelX, int pixelY) {
        int screenCol = pixelX / tileSize;
        int screenRow = pixelY / tileSize;

        if (screenCol < 0 || screenCol > 7 || screenRow < 0 || screenRow > 7) return;

        int x = transformToBoard(screenCol);
        int y = transformToBoard(screenRow);
        
        System.out.println("DEBUG: Clicked screen(" + screenCol + "," + screenRow + ") -> board(" + x + "," + y + ")");

        if (selectedSquare == null) {
            // bábu kiválasztása
            Piece p = game.getBoard().getPieceAt(x, y);
            if (p != null && p.isWhite() == game.isWhiteTurn()) {
                selectedSquare = new Point(x, y);
                repaint();
            }
        } else {
            // ellenőrizzük, hogy másik saját bábura kattintott-e (kiválasztás váltása)
            Piece p = game.getBoard().getPieceAt(x, y);
            if (p != null && p.isWhite() == game.isWhiteTurn()) {
                if (selectedSquare.x == x && selectedSquare.y == y) {
                    // ugyanarra a bábura kattintott -> kiválasztás megszüntetése
                    selectedSquare = null;
                } else {
                    // másik saját bábura kattintott -> kiválasztás váltása
                    selectedSquare = new Point(x, y);
                }
            } else {
                // megpróbálunk üres mezőre lépni vagy ellenséget ütni
                for (MoveListener l : listeners) {
                    System.out.println("DEBUG: Requesting move " + selectedSquare.x + "," + selectedSquare.y + " -> " + x + "," + y);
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
        
        // tábla kirajzolása
        for (int screenRow = 0; screenRow < 8; screenRow++) {
            for (int screenCol = 0; screenCol < 8; screenCol++) {
                int boardRow = transformToBoard(screenRow);
                int boardCol = transformToBoard(screenCol);

                // a szín a logikai tábla pozíciójától függ a sakktábla minta helyes fenntartása érdekében
                if ((boardRow + boardCol) % 2 == 0) {
                    g2.setColor(new Color(238, 238, 210)); // világos
                } else {
                    g2.setColor(new Color(118, 150, 86)); // sötét
                }
                g2.fillRect(screenCol * tileSize, screenRow * tileSize, tileSize, tileSize);
                
                // kiválasztás kiemelése
                if (selectedSquare != null && selectedSquare.x == boardCol && selectedSquare.y == boardRow) {
                    g2.setColor(new Color(255, 255, 0, 100));
                    g2.fillRect(screenCol * tileSize, screenRow * tileSize, tileSize, tileSize);
                }
            }
        }

        // bábuk kirajzolása
        g2.setFont(new Font("Serif", Font.BOLD, tileSize - 10));
        Board board = game.getBoard();
        for (int screenRow = 0; screenRow < 8; screenRow++) {
            for (int screenCol = 0; screenCol < 8; screenCol++) {
                int boardRow = transformToBoard(screenRow);
                int boardCol = transformToBoard(screenCol);
                
                Piece p = board.getPieceAt(boardCol, boardRow);
                if (p != null) {
                    drawPiece(g2, p, screenCol, screenRow);
                }
            }
        }
    }

    private void drawPiece(Graphics2D g2, Piece p, int col, int row) {
        String symbol = "";
        // Unicode Chess Symbols
        // White: \u2654 \u2655 \u2656 \u2657 \u2658 \u2659
        // Black: \u265A \u265B \u265C \u265D \u265E \u265F
        
        if (p.isWhite()) {
            g2.setColor(Color.BLACK); // körvonal (vagy csak fekete szöveg a kontraszt miatt, ha egyszerűsített)
            // maradjunk a szabványos színeknél.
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
        
        // szöveg középre igazítása
        FontMetrics fm = g2.getFontMetrics();
        int x = col * tileSize + (tileSize - fm.stringWidth(symbol)) / 2;
        int y = row * tileSize + (tileSize - fm.getHeight()) / 2 + fm.getAscent();
        
        g2.drawString(symbol, x, y);
    }
    
    public void refresh() {
        repaint();
    }
}