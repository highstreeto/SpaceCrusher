package at.highstreeto.spacecrusher.screen;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

import at.highstreeto.XMLLayoutParser.LayoutParseException;
import at.highstreeto.XMLLayoutParser.LayoutParser;
import at.highstreeto.spacecrusher.server.Server;
import at.highstreeto.spacecrusher.net.ClientPlayer;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket.Methods;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScalingViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Screen zum Einloggen in das Spiel (der Server muss gestarte sein!)
 *
 * @author Martin
 */
public class LoginScreen extends BaseScreen {
    private Stage stage;
    private Skin skin;

    /**
     * Erstellt einen Loginscreen
     *
     * @param game
     *                    Refernz zum Hauptteil
     * @param spriteBatch
     *                    SpriteBatch, der zum Rendern verwendet werden soll (damit
     *                    sollte nur ein SpriteBatch insgesamt im Einsatz sein)
     * @param manager
     *                    Verwalter der beigefuegten Dateien
     * @throws LayoutParseException
     *                              Triit bei einem Fehler in der Layoutdatei auf
     */
    public LoginScreen(Game game, AssetManager manager, SpriteBatch spriteBatch)
            throws LayoutParseException {
        super(game, manager, spriteBatch);

        Viewport viewport = new ScalingViewport(Scaling.stretch, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(),
                new OrthographicCamera());
        // Aufsetzen der GUI Grundflaeche
        stage = new Stage(viewport, spriteBatch);
        Gdx.input.setInputProcessor(stage);

        skin = setupSkin();

        // Einlesen der Layout-Datei
        FileHandle layout = Gdx.files.internal("gui/login.xml");
        final LayoutParser parser = new LayoutParser();
        try {
            parser.load(layout, stage, skin);
            setupStage();
        } catch (LayoutParseException e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Legt das Erscheinungsbild des Screens fest
     *
     * @return skin Skin der fuer diesen Screen verwendet wird
     */
    private Skin setupSkin() {
        Skin skin = new Skin();

        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        skin.add("white", new Texture(pixmap));

        skin.add("default", new BitmapFont());

        TextButtonStyle textButtonStyle = new TextButtonStyle();
        textButtonStyle.up = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.down = skin.newDrawable("white", Color.DARK_GRAY);
        textButtonStyle.over = skin.newDrawable("white", Color.LIGHT_GRAY);
        textButtonStyle.font = skin.getFont("default");
        skin.add("default", textButtonStyle);

        LabelStyle labelStyle = new LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.BLACK;
        skin.add("default", labelStyle);

        LabelStyle redLabelStyle = new LabelStyle();
        redLabelStyle.font = skin.getFont("default");
        redLabelStyle.fontColor = Color.RED;
        skin.add("red", redLabelStyle);

        TextFieldStyle textFieldStyle = new TextFieldStyle();
        textFieldStyle.font = skin.getFont("default");
        textFieldStyle.fontColor = Color.BLACK;
        textFieldStyle.background = skin.newDrawable("white", Color.LIGHT_GRAY);
        skin.add("default", textFieldStyle);
        return skin;
    }

    /**
     * Setzt einen Listener auf den Start-Button und verbindet sich mit dem
     * angegeben Server und ueberprueft ob der Spielername nur einmal vorkommt
     * und wechselt zum GameScreenn weiter
     */
    private void setupStage() {
        stage.getRoot().findActor("btStart").addListener(new ChangeListener() {

            @Override
            public void changed(ChangeEvent event, Actor actor) {
                TextField tfServer = (TextField) stage.getRoot().findActor(
                        "tfServer");
                TextField tfPlayerName = (TextField) stage.getRoot().findActor(
                        "tfPlayerName");
                Label laStatus = (Label) stage.getRoot().findActor("laStatus");

                System.out.println("Server: " + tfServer.getText());
                System.out.println("Spieler: " + tfPlayerName.getText());

                if (tfServer.getText().isEmpty()) {
                    laStatus.setText("Es muss ein Server angeben werden!");
                    return;
                }
                if (tfPlayerName.getText().isEmpty()) {
                    laStatus.setText("Es muss ein Spieler Name angeben werden!");
                    return;
                }

                // Verbindung zum Server aufbauen
                try {
                    Socket s = new Socket(tfServer.getText(),
                            Server.CONTROL_PORT);
                    // Neuen Spieler erzeugen
                    ClientPlayer player = new ClientPlayer(s, tfPlayerName
                            .getText());

                    // Paket zum versenden zusammenstellen
                    TCPPacket packet = new TCPPacket(Server.TCP_PROC_NAME, "Q",
                            "C", Methods.PLAYER_JOINS);
                    packet.addProp("PlayerName", tfPlayerName.getText());

                    // Paket senden
                    packet.writePacket(s.getOutputStream());
                    // Antwort empfangen
                    TCPPacket answer = TCPPacket.readPacket(s.getInputStream());
                    // Wenn der Spieler bereits vorhanden ist wird eine
                    // Fehlermeldung ausgegeben
                    if (answer.getMethod() == Methods.PLAYER_ALREADY_EXISTS) {
                        laStatus.setText(String
                                .format("Spieler mit dem Namen '%s' existiert bereits!",
                                        tfPlayerName.getText()));
                        tfPlayerName.setText("");
                        // Wenn nicht wird zum GameScreen gewechselt
                    } else {
                        player.setId(Integer.parseInt(answer
                                .getProp("PlayerID")));

                        Map<String, Integer> otherPlayers = new HashMap<String, Integer>();
                        for (String i : answer.getBodyLines()) {
                            String[] parts = i.split("=");
                            otherPlayers.put(parts[0],
                                    Integer.parseInt(parts[1]));
                        }

                        getGame()
                                .setScreen(
                                        new GameScreen(getGame(), getManager(),
                                                getSpriteBatch(), player,
                                                otherPlayers));
                    }
                } catch (IOException e) {
                    System.err.println(e);
                    laStatus.setText("Es konnte keine Verbindung "
                            + "zum Server hergestellt werden!");
                }
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height);
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
