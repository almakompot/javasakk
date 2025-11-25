package chess.controller;

import chess.model.Game;
import chess.util.Settings;
import chess.util.GameStorage;
import chess.view.BoardPanel;
import chess.view.ChessFrame;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GameController implements BoardPanel.MoveListener {
    private Game game;
    private ChessFrame view;
    private Settings settings;

    public GameController() {
        this.settings = new Settings();
        this.game = new Game();
        this.view = new ChessFrame();
        
        // mindent összekötünk
        this.view.setController(this);
        updateBoardOrientation();
        this.view.setVisible(true);
        this.view.refresh();
    }

    public Settings getSettings() {
        return settings;
    }

    public void toggleAutoFlip() {
        settings.setAutoFlip(!settings.isAutoFlip());
        updateBoardOrientation();
    }

    private void updateBoardOrientation() {
        if (settings.isAutoFlip()) {
            view.getBoardPanel().setFlipped(!game.isWhiteTurn());
        } else {
            view.getBoardPanel().setFlipped(false);
        }
    }

    public Game getGame() {
        return game;
    }

    @Override
    public void onMoveRequest(int startX, int startY, int endX, int endY) {
        boolean success = game.makeMove(startX, startY, endX, endY);
        if (success) {
            updateBoardOrientation();
            view.refresh();
            checkGameState();
        } else {
            // érvénytelen lépés - esetleg hang lejátszása vagy semmi teendő (szabványos sakk gui viselkedés)
            // view.showMessage("Invalid Move");
        }
    }

    /**
     * ellenőrzi a játék állapotát (sakk-matt, patt).
     * ha a játéknak vége, megjeleníti a győztest, automatikusan menti a játékot, majd újat indít.
     */
    private void checkGameState() {
        if (game.isCheckmate()) {
            String winner = game.isWhiteTurn() ? "Black" : "White";
            String message = "Checkmate! " + winner + " wins!";
            view.showMessage(message);
            autoSaveGame(winner + "_won");
            startNewGame();
        } else if (game.isStalemate()) {
            view.showMessage("Stalemate! It's a Draw!");
            autoSaveGame("Draw");
            startNewGame();
        }
    }

    /**
     * automatikusan elmenti a játékot a 'games' mappába.
     * a fájlnév tartalmazza az aktuális időbélyeget és a megadott utótagot (pl. a győztest).
     */
    private void autoSaveGame(String suffix) {
        File gamesDir = new File("games");
        if (!gamesDir.exists()) {
            gamesDir.mkdirs();
        }

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
        String timestamp = now.format(formatter);
        
        String filename = timestamp + "_" + suffix;
        File file = new File(gamesDir, filename);

        try {
            GameStorage.saveGame(game, file);
        } catch (IOException e) {
            e.printStackTrace(); // csendes naplózás vagy hiba megjelenítése, ha kritikus
        }
    }

    public void startNewGame() {
        game.resetBoard();
        updateBoardOrientation();
        view.refresh();
    }

    public void saveGame() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showSaveDialog(view) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                GameStorage.saveGame(game, file);
                view.showMessage("Game Saved Successfully!");
            } catch (IOException e) {
                view.showMessage("Error saving game: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * betölt egy mentett játékállást egy fájlból.
     * a sikeres betöltés után frissíti a nézetet és a kontrollert az új játékállapothoz.
     */
    public void loadGame() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                this.game = GameStorage.loadGame(file);
                
                // nézet újrakapcsolása az új játék példányhoz
                view.dispose(); // régi ablak bezárása
                view = new ChessFrame(); // új létrehozása
                view.setController(this);
                updateBoardOrientation();
                view.setVisible(true);
                view.refresh();
                
                view.showMessage("Game Loaded Successfully!");
                checkGameState();
            } catch (IOException | ClassNotFoundException e) {
                view.showMessage("Error loading game: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameController());
    }
}