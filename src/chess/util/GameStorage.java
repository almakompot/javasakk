package chess.util;

import chess.model.Game;
import java.io.*;

/**
 * segédosztály a játékállás mentéséhez és betöltéséhez
 * a Java beépített szerializációját használja ('ObjectOutputStream', 'ObjectInputStream')
 * statikus metódusokat biztosít a 'Game' objektum fájlba írására és onnan történő visszaolvasására
 */
public class GameStorage {

    public static void saveGame(Game game, File file) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(game);
        }
    }

    public static Game loadGame(File file) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Game) ois.readObject();
        }
    }
}