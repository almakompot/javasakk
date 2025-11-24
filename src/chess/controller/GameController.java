package chess.controller;

import chess.model.Game;
import chess.view.BoardPanel;
import chess.view.ChessFrame;

import javax.swing.*;
import java.io.*;

public class GameController implements BoardPanel.MoveListener {
    private Game game;
    private ChessFrame view;

    public GameController() {
        this.game = new Game();
        this.view = new ChessFrame();
        
        // Link everything
        this.view.setController(this);
        this.view.setVisible(true);
        this.view.refresh();
    }

    public Game getGame() {
        return game;
    }

    @Override
    public void onMoveRequest(int startX, int startY, int endX, int endY) {
        boolean success = game.makeMove(startX, startY, endX, endY);
        if (success) {
            view.refresh();
            
            // Basic Check/Checkmate detection could go here, 
            // but for now we just update the view.
        } else {
            // Invalid move - maybe play a sound or just do nothing (standard chess GUI behavior)
            // view.showMessage("Invalid Move");
        }
    }

    public void startNewGame() {
        game.resetBoard();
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
                view.setVisible(true);
                view.refresh();
                
                view.showMessage("Game Loaded Successfully!");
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