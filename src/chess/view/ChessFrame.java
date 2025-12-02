package chess.view;

import chess.controller.GameController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * az alkalmazás főablaka
 * inicializálja és összerendezi a felület elemeit: menüsor, 'BoardPanel' (tábla), 'HistoryPanel' (lépések)
 * delegálja a felhasználói műveleteket (pl. új játék indítása menüből) a 'GameController'-nek
 */
public class ChessFrame extends JFrame {
    private BoardPanel boardPanel;
    private HistoryPanel historyPanel;
    private GameController controller;

    public ChessFrame() {
        setTitle("Java Swing Chess");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // menük
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Fájl");
        
        JMenuItem newItem = new JMenuItem("Új Játék");
        newItem.addActionListener(e -> controller.startNewGame());
        
        JMenuItem saveItem = new JMenuItem("Mentés");
        saveItem.addActionListener(e -> controller.saveGame());
        
        JMenuItem loadItem = new JMenuItem("Betöltés");
        loadItem.addActionListener(e -> controller.loadGame());
        
        JMenuItem exitItem = new JMenuItem("Kilépés");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(newItem);
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        JMenu settingsMenu = new JMenu("Beállítások");
        JCheckBoxMenuItem autoFlipItem = new JCheckBoxMenuItem("Tábla Automatikus Forgatása");
        
        // beállítjuk az action listenert, amikor a kontroller be van állítva,
        // de itt csak definiáljuk a komponenst.
        // valójában használhatunk lambdát, ami a controller mezőre delegál,
        // mivel a 'controller' be lesz állítva, mire a felhasználó rákattint.
        autoFlipItem.addActionListener(e -> controller.toggleAutoFlip());
        
        settingsMenu.add(autoFlipItem);
        menuBar.add(settingsMenu);
        
        setJMenuBar(menuBar);
    }

    public void setController(GameController controller) {
        this.controller = controller;
        
        this.boardPanel = new BoardPanel(controller.getGame());
        this.boardPanel.addMoveListener(controller); // a kontroller implementálja a MoveListenert
        
        this.historyPanel = new HistoryPanel();
        
        add(boardPanel, BorderLayout.CENTER);
        add(historyPanel, BorderLayout.EAST);
        
        // ui állapot inicializálása a beállításokból 
        // (csak egyetlen egy beallitas van XDD, sok huho a semmiert, de future proof)
        JMenuBar mb = getJMenuBar();
        if (mb != null) {
            for (int i = 0; i < mb.getMenuCount(); i++) {
                JMenu m = mb.getMenu(i);
                if ("Beállítások".equals(m.getText())) {
                    for (int j = 0; j < m.getItemCount(); j++) {
                        JMenuItem item = m.getItem(j);
                        if ("Tábla Automatikus Forgatása".equals(item.getText())) {
                            item.setSelected(controller.getSettings().isAutoFlip());
                        }
                    }
                }
            }
        }

        pack(); // minden komponens desired vagy annál nagyobb méretet öltsön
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