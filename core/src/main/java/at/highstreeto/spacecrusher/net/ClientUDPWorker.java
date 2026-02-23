package at.highstreeto.spacecrusher.net;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.ArrayList;
import java.util.Collection;

import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.contract.Box2dBodyContract;
import at.highstreeto.spacecrusher.server.data.Player;
import at.highstreeto.spacecrusher.server.data.Players;
import at.highstreeto.spacecrusher.model.Bullet;
import at.highstreeto.spacecrusher.model.BulletFactory;
import at.highstreeto.spacecrusher.server.net.udp.UDPPacket;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * Sende-/Empfangsthread fuer UDP-Pakete
 *
 * @author Martin
 *
 */
public class ClientUDPWorker extends Thread {
    private Player player;
    private Players players;
    private DatagramSocket socket;
    private BulletFactory factory;
    private boolean running = true;

    public ClientUDPWorker(Player player, Players players,
            DatagramSocket socket, BulletFactory factory) {
        super("ClientUDPWorker");
        this.player = player;
        this.players = players;
        this.socket = socket;
        this.factory = factory;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public Players getPlayers() {
        return players;
    }

    public void setPlayers(Players players) {
        this.players = players;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    @Override
    public void run() {
        while (running) {
            try {
                DatagramPacket udpPacket = UDPPacket.getBasePacket();
                socket.receive(udpPacket);

                UDPPacket packet = UDPPacket.readPacket(udpPacket);
                switch (packet.getTyp()) {
                    // Positionaenderung eines Schiffes
                    case 1:
                        try (DataInputStream dis = new DataInputStream(
                                new ByteArrayInputStream(packet.getBody()))) {
                            int playerID = dis.readInt();
                            final float px = dis.readFloat();
                            final float py = dis.readFloat();

                            final float dx = dis.readFloat();
                            final float dy = dis.readFloat();

                            final float angle = dis.readFloat();
                            final float omega = dis.readFloat();

                            ClientPlayer player = (ClientPlayer) players
                                    .getPlayerByID(playerID);
                            Box2dBodyContract bodyContract = new Box2dBodyContract();
                            final Body body = bodyContract.getBody(player
                                    .getShip().getObject());

                            Gdx.app.postRunnable(new Runnable() {

                                @Override
                                public void run() {
                                    ClientUDPWorker.setBodyData(body, px, py,
                                            dx, dy, angle, omega);
                                }
                            });

                            if (!player.getShip().isVisible()) {
                                player.getShip().setVisible(true);
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    case 2:
                        try (DataInputStream dis = new DataInputStream(
                                new ByteArrayInputStream(packet.getBody()))) {
                            final int playerID = dis.readInt();
                            final int bulletID = dis.readInt();

                            final float px = dis.readFloat();
                            final float py = dis.readFloat();

                            final float dx = dis.readFloat();
                            final float dy = dis.readFloat();

                            final float angle = dis.readFloat();
                            final float omega = dis.readFloat();

                            final ClientPlayer player = (ClientPlayer) players
                                    .getPlayerByID(playerID);

                            Gdx.app.postRunnable(new Runnable() {

                                @Override
                                public void run() {
                                    Bullet bullet = null;

                                    Collection<GameEntity> cpyChilds = new ArrayList<GameEntity>(
                                            player.getShip().getChilds());
                                    for (GameEntity i : cpyChilds) {
                                        if (i.getObject() instanceof Bullet) {
                                            Bullet j = (Bullet) i.getObject();
                                            if (j.getId() == bulletID) {
                                                bullet = j;
                                            }
                                        }
                                    }
                                    if (bullet == null) {
                                        GameEntity eBullet = factory.newBullet(
                                                Vector2.Zero, 0);
                                        player.getShip().addChild(eBullet);
                                        bullet = (Bullet) eBullet.getObject();
                                    }

                                    Box2dBodyContract bodyContract = new Box2dBodyContract();
                                    final Body body = bodyContract
                                            .getBody(bullet);

                                    ClientUDPWorker.setBodyData(body, px, py,
                                            dx, dy, angle, omega);

                                    if (!player.getShip().isVisible()) {
                                        player.getShip().setVisible(true);
                                    }
                                }
                            });

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        break;
                    default:
                        break;
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void setBodyData(Body body, final float px, final float py,
            final float dx, final float dy, final float angle, final float omega) {
        body.setLinearVelocity(dx, dy);
        body.setAngularVelocity(omega);
        body.setTransform(px, py, angle);
    }
}
