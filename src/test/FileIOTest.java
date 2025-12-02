package test;

import chess.model.Game;
import chess.model.Move;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;

public class FileIOTest {

    @Test
    // ellenőrzi a játékállás mentését és betöltését (szerializáció)
    public void testGameSerialization() {
        Game originalGame = new Game();
        // néhány lépés végrehajtása az állapot megváltoztatásához
        originalGame.makeMove(0, 6, 0, 5); // világos
        originalGame.makeMove(0, 1, 0, 2); // sötét
        
        Game loadedGame = null;
        
        // szerializálás
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos);
            out.writeObject(originalGame);
            out.close();
            
            // deszerializálás
            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream in = new ObjectInputStream(bis);
            loadedGame = (Game) in.readObject();
            in.close();
            
        } catch (IOException | ClassNotFoundException e) {
            fail("Serialization failed: " + e.getMessage());
        }
        
        assertNotNull("Loaded game should not be null", loadedGame);
        
        // állapot ellenőrzése
        assertEquals("Turn should match", originalGame.isWhiteTurn(), loadedGame.isWhiteTurn());
        assertEquals("History size match", originalGame.getMoveHistory().size(), loadedGame.getMoveHistory().size());
        
        Move lastMove = loadedGame.getMoveHistory().peek();
        assertEquals("Last move matches", 0, lastMove.getStartX());
        assertEquals("Last move matches", 1, lastMove.getStartY());
        assertEquals("Last move matches", 0, lastMove.getEndX());
        assertEquals("Last move matches", 2, lastMove.getEndY());
        
        // tábla állapotának ellenőrzése
        assertNotNull("Piece at new pos", loadedGame.getBoard().getPieceAt(0, 2));
        assertNull("Piece removed from old pos", loadedGame.getBoard().getPieceAt(0, 1));
    }
}