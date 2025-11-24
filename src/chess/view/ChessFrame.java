package chess.view;

import chess.controller.GameController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ChessFrame extends JFrame {
    private BoardPanel boardPanel;
    private HistoryPanel historyPanel;
    private GameController controller;

    public ChessFrame() {
        setTitle("Java Swing Chess");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Menus
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        
        JMenuItem newItem = new JMenuItem("New Game");
        newItem.addActionListener(e -> controller.startNewGame());
        
        JMenuItem saveItem = new JMenuItem("Save Game");
        saveItem.addActionListener(e -> controller.saveGame());
        
        JMenuItem loadItem = new JMenuItem("Load Game");
        loadItem.addActionListener(e -> controller.loadGame());
        
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newItem);
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        
        setJMenuBar(menuBar);
    }

    public void setController(GameController controller) {
        this.controller = controller;
        
        this.boardPanel = new BoardPanel(controller.getGame());
        this.boardPanel.addMoveListener(controller); // Controller implements MoveListener
        
        this.historyPanel = new HistoryPanel();
        
        add(boardPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);
        
        pack();
        setLocationRelativeTo(null);
    }

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public HistoryPanel getHistoryPanel() {
        return historyPanel;
    }
    
    public void refresh() {
        boardPanel.refresh();
        historyPanel.updateHistory(controller.getGame().getMoveHistory());
    }
    
    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}