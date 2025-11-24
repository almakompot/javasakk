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

        JMenu settingsMenu = new JMenu("Settings");
        JCheckBoxMenuItem autoFlipItem = new JCheckBoxMenuItem("Auto Flip Board");
        
        // We'll set the action listener when the controller is set,
        // but here we can just define the component.
        // Actually, we can use a lambda that delegates to the controller field
        // since 'controller' will be set by the time the user clicks this.
        autoFlipItem.addActionListener(e -> controller.toggleAutoFlip());
        
        settingsMenu.add(autoFlipItem);
        menuBar.add(settingsMenu);
        
        setJMenuBar(menuBar);
    }

    public void setController(GameController controller) {
        this.controller = controller;
        
        this.boardPanel = new BoardPanel(controller.getGame());
        this.boardPanel.addMoveListener(controller); // Controller implements MoveListener
        
        this.historyPanel = new HistoryPanel();
        
        add(boardPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);
        
        // Initialize UI state from settings
        JMenuBar mb = getJMenuBar();
        if (mb != null) {
            for (int i = 0; i < mb.getMenuCount(); i++) {
                JMenu m = mb.getMenu(i);
                if ("Settings".equals(m.getText())) {
                    for (int j = 0; j < m.getItemCount(); j++) {
                        JMenuItem item = m.getItem(j);
                        if ("Auto Flip Board".equals(item.getText())) {
                            item.setSelected(controller.getSettings().isAutoFlip());
                        }
                    }
                }
            }
        }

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