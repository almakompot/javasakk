package chess.util;

import java.io.*;
import java.util.Properties;

/**
 * a játék beállításait kezelő osztály
 * perzisztensen tárolja a beállításokat (pl. tábla automatikus forgatása) egy properties fájlban
 * automatikusan ment s betölt
 */
public class Settings {
    private static final String CONFIG_FILE = "chess_config.properties";
    private Properties properties;
    private boolean autoFlip;

    public Settings() {
        properties = new Properties();
        loadSettings();
    }

    private void loadSettings() {
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
            autoFlip = Boolean.parseBoolean(properties.getProperty("autoFlip", "false"));
        } catch (IOException ex) {
            // a fájl lehet, hogy még nem létezik, alapértelmezések használata
            autoFlip = false;
        }
    }

    public void saveSettings() {
        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            properties.setProperty("autoFlip", String.valueOf(autoFlip));
            properties.store(output, null);
        } catch (IOException io) {
            io.printStackTrace();
        }
    }

    public boolean isAutoFlip() {
        return autoFlip;
    }

    public void setAutoFlip(boolean autoFlip) {
        this.autoFlip = autoFlip;
        saveSettings();
    }
}