package at.highstreeto.spacecrusher.net;

import java.io.IOException;
import java.util.Map;

import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.server.Server;
import at.highstreeto.spacecrusher.server.data.Player;
import at.highstreeto.spacecrusher.server.data.Players;
import at.highstreeto.spacecrusher.model.ShipFactory;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;

/**
 * Sende-/Empfangsthread fuer TCP-Pakete
 *
 * @author Martin
 *
 */
public class ClientTCPWorker extends Thread {
    private Player player;
    private Players players;
    private Map<String, GameEntity> entities;
    private ShipFactory factory;
    private boolean running = true;

    public ClientTCPWorker(Player player, Players players,
            Map<String, GameEntity> entities, ShipFactory factory) {
        super("ClientTCPWorker");
        this.player = player;
        this.players = players;
        this.entities = entities;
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
                // Einlesen der Pakete
                final TCPPacket query = TCPPacket.readPacket(player.getSocket()
                        .getInputStream());

                TCPPacket answer = new TCPPacket();
                answer.setProcName(Server.TCP_PROC_NAME);
                answer.setFrom("C");
                answer.setType("A");

                switch (query.getMethod()) {
                    case NEW_PLAYER_JOINED:
                        System.out
                                .println("Neuer Spieler tritt dem Spiel bei...");
                        Gdx.app.postRunnable(new Runnable() {

                            @Override
                            public void run() {
                                GameEntity newPlayerShip = factory
                                        .newNetworkShip(Vector2.Zero);
                                newPlayerShip.setVisible(false);

                                String playerName = query.getProp("PlayerName");
                                ClientPlayer newPlayer = new ClientPlayer(
                                        playerName, newPlayerShip);
                                newPlayer.setId(Integer.parseInt(query
                                        .getProp("PlayerID")));
                                newPlayer.setShip(newPlayerShip);

                                players.addPlayer(newPlayer);

                                entities.put(playerName, newPlayerShip);
                            }
                        });

                        break;
                    case PLAYER_LEAVES:
                        Gdx.app.postRunnable(new Runnable() {

                            @Override
                            public void run() {
                                Player player = players.getPlayerByName(query
                                        .getProp("PlayerName"));

                                System.out.println("Spieler '"
                                        + player.getName()
                                        + "' verlaesst das Spiel");

                                Body body = entities.get(player.getName())
                                        .getProperty("body", Body.class);
                                body.getWorld().destroyBody(body);

                                players.removePlayer(player);
                                entities.remove(player.getName());
                            }
                        });

                        break;
                    default:
                        break;
                }

            } catch (IOException e) {
                // Verbindung zum Server verloren
                running = false;
            }
        }
    }
}
