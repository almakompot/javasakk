package test;

import chess.model.Game;
import chess.model.Move;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class FileIOTest {

    @Test
    public void testGameSerialization() {
        Game originalGame = new Game();
        // Make some moves to change state
        originalGame.makeMove(0, 6, 0, 5); // White
        originalGame.makeMove(0, 1, 0, 2); // Black
        
        Game loadedGame = null;
        
        // Serialize
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos);
            out.writeObject(originalGame);
            out.close();
            
            // Deserialize
            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream in = new ObjectInputStream(bis);
            loadedGame = (Game) in.readObject();
            in.close();
            
        } catch (IOException | ClassNotFoundException e) {
            fail("Serialization failed: " + e.getMessage());
        }
        
        assertNotNull("Loaded game should not be null", loadedGame);
        
        // Check state
        assertEquals("Turn should match", originalGame.isWhiteTurn(), loadedGame.isWhiteTurn());
        assertEquals("History size match", originalGame.getMoveHistory().size(), loadedGame.getMoveHistory().size());
        
        Move lastMove = loadedGame.getMoveHistory().peek();
        assertEquals("Last move matches", 0, lastMove.getStartX());
        assertEquals("Last move matches", 1, lastMove.getStartY());
        assertEquals("Last move matches", 0, lastMove.getEndX());
        assertEquals("Last move matches", 2, lastMove.getEndY());
        
        // Check board state
        assertNotNull("Piece at new pos", loadedGame.getBoard().getPieceAt(0, 2));
        assertNull("Piece removed from old pos", loadedGame.getBoard().getPieceAt(0, 1));
    }
}