package chess.util;

import chess.model.Game;
import java.io.*;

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