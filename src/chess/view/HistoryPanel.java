package chess.view;

import chess.model.Move;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Stack;

/**
 * a lépéstörténetet megjelenítő panel
 * egy táblázatban ('JTable') listázza a megtett lépéseket (kör száma, white move, black move)
 * a 'Move' objektumok 'toString' reprezentációját használja a megjelenítéshez
 */
public class HistoryPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;

    public HistoryPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Move History"));

        String[] columnNames = {"Kör", "Világos", "Sötét"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(200, 0)); // rögzített szélesség
        add(scrollPane, BorderLayout.CENTER);
    }

    public void updateHistory(Stack<Move> moveHistory) {
        tableModel.setRowCount(0);
        
        for (int i = 0; i < moveHistory.size(); i += 2) {
            Move whiteMove = moveHistory.get(i);
            Move blackMove = (i + 1 < moveHistory.size()) ? moveHistory.get(i + 1) : null;
            
            Object[] rowData = {
                (i / 2) + 1,
                whiteMove.toString(),
                (blackMove != null) ? blackMove.toString() : ""
            };
            tableModel.addRow(rowData);
        }
    }
}