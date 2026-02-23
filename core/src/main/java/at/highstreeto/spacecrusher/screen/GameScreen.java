package at.highstreeto.spacecrusher.screen;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;

import at.highstreeto.XMLLayoutParser.LayoutParseException;
import at.highstreeto.spacecrusher.Box2DUtil;
import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.server.Server;
import at.highstreeto.spacecrusher.contract.Box2dBodyContract;
import at.highstreeto.spacecrusher.server.data.Player;
import at.highstreeto.spacecrusher.server.data.Players;
import at.highstreeto.spacecrusher.model.Bullet;
import at.highstreeto.spacecrusher.model.BulletFactory;
import at.highstreeto.spacecrusher.model.PlayerShip;
import at.highstreeto.spacecrusher.model.ShipFactory;
import at.highstreeto.spacecrusher.model.base.GameObject;
import at.highstreeto.spacecrusher.net.ClientPlayer;
import at.highstreeto.spacecrusher.net.ClientTCPWorker;
import at.highstreeto.spacecrusher.net.ClientUDPWorker;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket.Methods;
import at.highstreeto.spacecrusher.server.net.udp.UDPPacket;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;

/**
 * Fenster in dem das Spiel stattfindet
 *
 * @author Martin
 *
 */
public class GameScreen extends BaseScreen {
    private ClientPlayer localPlayer;
    private OrthographicCamera camera;
    private World world;
    private Box2DUtil util;
    private boolean followPlayer = true;
    private Map<String, GameEntity> entities = new HashMap<String, GameEntity>();
    private Queue<Body> toDeleteBodies = new ArrayDeque<Body>();
    private DatagramSocket socket;
    private BitmapFont font = new BitmapFont(true);
    private ClientTCPWorker clientTCPWorker;
    private ClientUDPWorker clientUDPWorker;

    /**
     * Erstellt eines Gamescreen
     *
     * @param manager
     * @param player
     * @throws SocketException
     */
    public GameScreen(Game game, AssetManager manager, SpriteBatch batch,
            final ClientPlayer player, Map<String, Integer> otherPlayers)
            throws SocketException {
        super(game, manager, batch);
        localPlayer = player;

        // Objekt das alle Spieler enthaelt initialsieren und den lokalen
        // Spieler hinzufuegen
        Players players = new Players();
        players.addPlayer(player);

        // Grafische Komponenten setzen
        util = new Box2DUtil(0.05f);

        camera = new OrthographicCamera();
        camera.position.set(Vector3.Zero);

        // Initialsierung von Box2D
        world = new World(Vector2.Zero, true);

        // Laden der Texturen fuer Schiffe und Geschosse
        Texture shipTexture = manager.get("ships/default/texture.png");
        Texture bulletTexture = manager.get("ships/bullet/bfire0.png");

        BulletFactory bulletFactory = new BulletFactory(util, bulletTexture,
                world);
        ShipFactory shipFactory = new ShipFactory(util, shipTexture,
                bulletFactory);

        // Neue Entit�t/Raumschiff f�r den Spieler setzen
        GameEntity localPlayerShip = shipFactory
                .newControllableShip(Vector2.Zero);
        entities.put(player.getName(), localPlayerShip);

        // Durchlaufen aller vom Server geliefernten Spieler die natuerlich ein
        // Schiff benoetigten
        for (Entry<String, Integer> i : otherPlayers.entrySet()) {
            GameEntity otherPlayerShip = shipFactory
                    .newNetworkShip(Vector2.Zero);

            ClientPlayer otherPlayer = new ClientPlayer(i.getKey(),
                    otherPlayerShip);
            otherPlayer.setId(i.getValue());
            otherPlayer.setShip(otherPlayerShip);
            players.addPlayer(otherPlayer);

            entities.put(i.getKey(), otherPlayerShip);
        }

        player.setShip(localPlayerShip);

        // Horchen auf Kollisioenn
        world.setContactListener(new ContactListener() {

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }

            @Override
            public void endContact(Contact contact) {
            }

            @Override
            /**
             * Wird aufgerufen wenn sich zwei Objekte ber�hren
             */
            public void beginContact(Contact contact) {
                Body body1 = contact.getFixtureA().getBody();
                Body body2 = contact.getFixtureB().getBody();

                GameEntity entity1 = getEntity((GameObject) body1.getUserData());
                GameEntity entity2 = getEntity((GameObject) body2.getUserData());
                if (entity1 != null && entity2 != null) {
                    // Wenn die Objekte Bullets waren werden sie nach dem
                    // Kontakt gel�scht
                    if (entity2.getObject() instanceof Bullet) {
                        if (entity1 == player.getShip()
                                && entity2.getParent() != player.getShip()) {
                            playerHit();
                        }

                        toDeleteBodies.add(body2);
                        entity2.remove();
                    }
                    if (entity1.getObject() instanceof Bullet) {
                        if (entity2 == player.getShip()
                                && entity1.getParent() != player.getShip()) {
                            playerHit();
                        }

                        toDeleteBodies.add(body1);
                        entity1.remove();
                    }
                }
            }
        });

        // Thread zum Empfangen von TCP-Paketen starten
        clientTCPWorker = new ClientTCPWorker(player, players, entities,
                shipFactory);
        clientTCPWorker.setDaemon(true);
        clientTCPWorker.start();

        // UDP-Socket starten
        try {
            socket = new DatagramSocket(Server.DATA_CLIENT_PORT);

            // Thread zum Empfangen von TCP-Paketen starten
            clientUDPWorker = new ClientUDPWorker(player, players, socket,
                    bulletFactory);
            clientUDPWorker.setDaemon(true);
            clientUDPWorker.start();
        } catch (SocketException e) {
            throw e;
        }
    }

    private void playerHit() {
        System.out.println("Hit!!");

        localPlayer.setLife(localPlayer.getLife() - 10);
        if (localPlayer.getLife() <= 0) {
            clientTCPWorker.setRunning(false);
            clientUDPWorker.setRunning(false);
            socket.close();

            TCPPacket packet = new TCPPacket(Server.TCP_PROC_NAME, "Q", "C",
                    Methods.PLAYER_LEAVES);
            packet.addProp("PlayerID", Integer.toString(localPlayer.getId()));

            try {
                packet.writePacket(localPlayer.getSocket().getOutputStream());
                Thread.sleep(1000);
                localPlayer.getSocket().close();
            } catch (IOException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
            }

            try {
                getGame().setScreen(
                        new GameOverScreen(getGame(), getManager(),
                                getSpriteBatch()));
            } catch (LayoutParseException e) {
                e.printStackTrace();
                Gdx.app.exit();
            }
            return;
        }

        TCPPacket packet = new TCPPacket(Server.TCP_PROC_NAME, "Q", "C",
                Methods.PLAYER_HIT);
        packet.addProp("PlayerID", localPlayer.getId());
        packet.addProp("CurrentLifeValue", localPlayer.getLife());

        try {
            packet.writePacket(localPlayer.getSocket().getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Player getPlayer() {
        return localPlayer;
    }

    public DatagramSocket getSocket() {
        return socket;
    }

    private GameEntity getEntity(GameObject obj) {
        for (GameEntity i : entities.values()) {
            GameEntity objEntity = i.getEntity(obj);
            if (objEntity != null) {
                return objEntity;
            }
        }
        return null;
    }

    @Override
    public void render(float delta) {
        for (GameEntity i : entities.values()) {
            i.update();
        }

        world.step(1 / 45f, 6, 2);
        while (!toDeleteBodies.isEmpty()) {
            world.destroyBody(toDeleteBodies.poll());
        }

        // Bewegung der Kamera
        if (Gdx.input.isKeyPressed(Keys.NUMPAD_8)) {
            camera.position.add(0, -5, 0);
        }
        if (Gdx.input.isKeyPressed(Keys.NUMPAD_2)) {
            camera.position.add(0, 5, 0);
        }
        if (Gdx.input.isKeyPressed(Keys.NUMPAD_4)) {
            camera.position.add(-5, 0, 0);
        }
        if (Gdx.input.isKeyPressed(Keys.NUMPAD_6)) {
            camera.position.add(5, 0, 0);
        }

        if (Gdx.input.isKeyPressed(Keys.T)) {
            camera.zoom += 0.02;
        }
        if (Gdx.input.isKeyPressed(Keys.H)) {
            camera.zoom -= 0.02;
            if (camera.zoom <= 0.5) {
                camera.zoom = 0.5f;
            }
        }

        if (Gdx.input.isKeyPressed(Keys.U)) {
            camera.zoom = 1;
        }

        Vector2 playerPos = util.getPixelFromMeter(entities
                .get(localPlayer.getName()).getObject()
                .getProperty("body", Body.class).getPosition());

        if (followPlayer) {
            camera.position.set(new Vector3(playerPos.x, playerPos.y, 0));
        }

        camera.update();

        Gdx.gl.glClearColor(1, 1, 1, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        ShapeRenderer renderer = new ShapeRenderer();
        renderer.setProjectionMatrix(camera.combined);

        renderer.begin(ShapeType.Line);

        renderer.line(0, 0, Gdx.graphics.getWidth(), 0, Color.RED, Color.BLUE);

        renderer.end();

        SpriteBatch batch = getSpriteBatch();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (GameEntity i : entities.values()) {
            i.render(batch);
        }

        Vector3 lifePos = new Vector3(0, 0, 0);
        camera.unproject(lifePos);

        font.setColor(Color.BLACK);
        font.getData().setScale(1.7f);

        font.draw(batch, "Life: " + localPlayer.getLife(), lifePos.x, lifePos.y);

        batch.end();

        sendCurrentShipData();
        sendCurrentBulletData();
    }

    /**
     * Sendet die akutellen Infomrationen des Schiffs an den Server per UDP
     */
    private void sendCurrentShipData() {
        // �nderungen werden per UDP-Paket an den Server und danach an die
        // anderen Spieler weitergeleitet

        // Erstellen des UDP-Pakets
        UDPPacket packet = new UDPPacket(Server.UDP_PROC_NAME, (short) 1);
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                DataOutputStream dos = new DataOutputStream(baos)) {
            GameEntity entity = entities.get(localPlayer.getName());
            PlayerShip playerShip = (PlayerShip) entity.getObject();

            Box2dBodyContract bodyContract = new Box2dBodyContract();
            Body body = bodyContract.getBody(playerShip);
            Vector2 pos = body.getPosition();

            dos.writeInt(localPlayer.getId());
            dos.writeFloat(pos.x);
            dos.writeFloat(pos.y);
            dos.writeFloat(body.getLinearVelocity().x);
            dos.writeFloat(body.getLinearVelocity().y);
            dos.writeFloat(body.getAngle());
            dos.writeFloat(body.getAngularVelocity());

            packet.setBody(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Senden des UDP-Pakets
        try {
            DatagramPacket udpPacket = packet.writePacket();

            udpPacket.setAddress(localPlayer.getSocket().getInetAddress());
            udpPacket.setPort(Server.DATA_SERVER_PORT);
            socket.send(udpPacket);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void sendCurrentBulletData() {
        // Erstellen des UDP-Pakets

        GameEntity entity = entities.get(localPlayer.getName());
        for (GameEntity i : entity.getChilds()) {
            if (i.getObject() instanceof Bullet) {
                UDPPacket packet = new UDPPacket(Server.UDP_PROC_NAME,
                        (short) 2);
                try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        DataOutputStream dos = new DataOutputStream(baos)) {
                    Bullet bullet = (Bullet) i.getObject();
                    Box2dBodyContract bodyContract = new Box2dBodyContract();
                    Body body = bodyContract.getBody(bullet);
                    Vector2 pos = body.getPosition();

                    dos.writeInt(localPlayer.getId());
                    dos.writeInt(bullet.getId());
                    dos.writeFloat(pos.x);
                    dos.writeFloat(pos.y);
                    dos.writeFloat(body.getLinearVelocity().x);
                    dos.writeFloat(body.getLinearVelocity().y);
                    dos.writeFloat(body.getAngle());
                    dos.writeFloat(body.getAngularVelocity());

                    packet.setBody(baos.toByteArray());
                } catch (IOException e) {
                    e.printStackTrace();
                }

                // Senden des UDP-Pakets
                try {
                    DatagramPacket udpPacket = packet.writePacket();

                    udpPacket.setAddress(localPlayer.getSocket()
                            .getInetAddress());
                    udpPacket.setPort(Server.DATA_SERVER_PORT);
                    socket.send(udpPacket);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

    }

    @Override
    public void resize(int width, int height) {
        if (camera == null) {
            camera = new OrthographicCamera();
            camera.position.set(Vector3.Zero);
        } else {
            camera.setToOrtho(true);
        }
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

    }
}
