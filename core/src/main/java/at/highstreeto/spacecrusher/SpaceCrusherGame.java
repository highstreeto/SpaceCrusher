package at.highstreeto.spacecrusher;

import java.io.IOException;

import at.highstreeto.XMLLayoutParser.LayoutParseException;
import at.highstreeto.spacecrusher.server.Server;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket.Methods;
import at.highstreeto.spacecrusher.screen.GameScreen;
import at.highstreeto.spacecrusher.screen.LoginScreen;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Hauptklasse des Spiels. Wird von libGDX aufgerufen Hinweis: Die Klassen im
 * Paket at.highstreeto.XMLLayoutParser werden Englisch dokumentiert da diese
 * oeffentlich zugaenglich sind (https://github.com/highstreeto/XMLLayoutParser)
 *
 * @author Martin
 */
public class SpaceCrusherGame extends Game {
    // Verwaltet alle beigefuegten Dateien
    private AssetManager manager;
    // Rendert 2D-Grafiken
    private SpriteBatch batch;

    /**
     * Haupteinstiegspunkt des Spiels
     */
    @Override
    public void create() {
        batch = new SpriteBatch();

        // Laden der Grafiken
        manager = new AssetManager();
        manager.load("ships/default/texture.png", Texture.class);
        manager.load("ships/bullet/bfire0.png", Texture.class);
        manager.finishLoading();

        try {
            Screen login = new LoginScreen(this, manager, batch);
            setScreen(login);
        } catch (LayoutParseException e) {
            e.printStackTrace();
            Gdx.app.exit();
        }
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyPressed(Keys.ESCAPE)) {
            if (getScreen() instanceof GameScreen) {
                GameScreen gameScreen = (GameScreen) getScreen();
                TCPPacket packet = new TCPPacket(Server.TCP_PROC_NAME, "Q",
                        "C", Methods.PLAYER_LEAVES);
                packet.addProp("PlayerID",
                        Integer.toString(gameScreen.getPlayer().getId()));

                try {
                    packet.writePacket(gameScreen.getPlayer().getSocket()
                            .getOutputStream());
                    gameScreen.getPlayer().getSocket().close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            Gdx.app.exit();
        }

        super.render();
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        manager.dispose();
    }
}
