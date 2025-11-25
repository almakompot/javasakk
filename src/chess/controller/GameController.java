package chess.controller;

import chess.model.Game;
import chess.util.Settings;
import chess.view.BoardPanel;
import chess.view.ChessFrame;

import javax.swing.*;
import java.io.*;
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
        
        // Link everything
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
        System.out.println("DEBUG: Controller received move request " + startX + "," + startY + " -> " + endX + "," + endY);
        boolean success = game.makeMove(startX, startY, endX, endY);
        System.out.println("DEBUG: game.makeMove returned " + success);
        if (success) {
            updateBoardOrientation();
            view.refresh();
            checkGameState();
        } else {
            // Invalid move - maybe play a sound or just do nothing (standard chess GUI behavior)
            // view.showMessage("Invalid Move");
        }
    }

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

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(game);
        } catch (IOException e) {
            e.printStackTrace(); // Log silently or show error if critical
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
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(game);
                view.showMessage("Game Saved Successfully!");
            } catch (IOException e) {
                view.showMessage("Error saving game: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void loadGame() {
        JFileChooser fileChooser = new JFileChooser();
        if (fileChooser.showOpenDialog(view) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                this.game = (Game) ois.readObject();
                
                // Re-link view to new game instance
                view.dispose(); // Close old window
                view = new ChessFrame(); // Create new one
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