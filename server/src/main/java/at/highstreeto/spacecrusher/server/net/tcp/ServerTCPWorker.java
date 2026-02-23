package at.highstreeto.spacecrusher.server.net.tcp;

import java.io.IOException;
import java.net.SocketException;
import java.util.logging.Level;
import java.util.logging.Logger;

import at.highstreeto.spacecrusher.server.Server;
import at.highstreeto.spacecrusher.server.data.Player;
import at.highstreeto.spacecrusher.server.data.Players;
import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket.Methods;

/**
 * Auswertung der �bermittelten Methode eines TCP-Pakets und Antwort mit einem
 * TCP-Paket mit dem jeweiligen Status
 *
 * @author Alexander
 *
 */
public class ServerTCPWorker implements Runnable {
    private static final Logger LOG = Logger.getLogger(ServerTCPWorker.class
            .getName());
    private Player player;
    private Players players;
    private boolean running = true;

    public ServerTCPWorker(Players players, Player player) {
        this.player = player;
        this.players = players;
    }

    @Override
    public void run() {
        while (running) {
            try {
                TCPPacket query = TCPPacket.readPacket(player.getSocket()
                        .getInputStream());
                if (query != null) {
                    TCPPacket answer = new TCPPacket();
                    answer.setProcName(Server.TCP_PROC_NAME);
                    answer.setFrom("S");
                    answer.setType("A");

                    // Auswertung der Methode des TCP-Pakets
                    switch (query.getMethod()) {
                        // Neuer Client tritt bei
                        case PLAYER_JOINS:
                            // �berpr�fung ob der Client-Name schon vorhanden
                            // ist
                            if (players.setPlayerName(player,
                                    query.getProp("PlayerName"))) {
                                LOG.log(Level.INFO,
                                        String.format(
                                                "Neuer Spieler '%s' tritt dem Spiel bei...",
                                                player.getName()));

                                // Paket vom Client empfangen und ein neus Paket
                                // als
                                // Antwort zur�ckschicken
                                answer.setMethod(Methods.PLAYER_JOINED);
                                answer.addProp("PlayerName", player.getName());
                                answer.addProp("PlayerID", player.getId());

                                for (Player i : players
                                        .getPlayersWithNotID(player.getId())) {
                                    answer.addBodyLine(String.format("%s=%d",
                                            i.getName(), i.getId()));
                                }

                                answer.writePacket(player.getSocket()
                                        .getOutputStream());

                                // Andere Clients benachrchtigen dass ein neuer
                                // Client verbunden ist
                                TCPPacket newPlayerPacket = new TCPPacket();
                                newPlayerPacket
                                        .setProcName(Server.TCP_PROC_NAME);
                                newPlayerPacket.setFrom("S");
                                newPlayerPacket.setType("Q");
                                newPlayerPacket
                                        .setMethod(Methods.NEW_PLAYER_JOINED);

                                newPlayerPacket.addProp("PlayerName",
                                        player.getName());
                                newPlayerPacket.addProp("PlayerID",
                                        player.getId());
                                players.sendPacketToAll(player, newPlayerPacket);

                            } else {
                                LOG.log(Level.INFO,
                                        String.format(
                                                "Neuer Spieler '%s': Spielername bereits vorhanden!",
                                                query.getProp("PlayerName")));

                                // Antwort an den Client
                                answer.setMethod(Methods.PLAYER_ALREADY_EXISTS);
                                answer.addProp("PlayerName", player.getName());

                                answer.writePacket(player.getSocket()
                                        .getOutputStream());
                            }
                            break;
                        // Vorhandener Client verl�sst das Spiel
                        case PLAYER_LEAVES:
                            LOG.log(Level.INFO,
                                    String.format(
                                            "Spieler mit der ID %d verlaesst das Spiel!",
                                            player.getId()));

                            // Paket vom Client empfangen und ein neus Paket als
                            // Antwort zur�ckschicken
                            answer.setMethod(Methods.PLAYER_LEFT);
                            answer.addProp("PlayerID", player.getId());

                            // Benachrichtigung aller Clients �ber das Verlassen
                            // des
                            // Clients
                            TCPPacket playerLeftPacket = new TCPPacket();
                            playerLeftPacket.setProcName(Server.TCP_PROC_NAME);
                            playerLeftPacket.setFrom("S");
                            playerLeftPacket.setType("Q");
                            playerLeftPacket.setMethod(Methods.PLAYER_LEFT);

                            playerLeftPacket
                                    .addProp("PlayerID", player.getId());
                            players.sendPacketToAll(player, playerLeftPacket);

                            // Entfernen des Spielers und stoppen des
                            // Empfangsthreads
                            players.removePlayer(player);
                            running = false;
                            break;
                        // Client wurde verletzt
                        case PLAYER_HIT:
                            // Korrektur des Lebens des Clients
                            int life = Integer.parseInt(query
                                    .getProp("CurrentLifeValue"));
                            player.setLife(life);

                            // Paket vom Client empfangen und ein neus Paket als
                            // Antwort zur�ckschicken
                            answer.setMethod(Methods.PLAYER_HURT);
                            answer.addProp("PlayerID", player.getId());
                            answer.addProp("CurrentLifeValue", player.getLife());

                            // Benachrichtigung aller Clients �ber den neuen
                            // zustand
                            // des Clients
                            TCPPacket playerHurtPacket = new TCPPacket();
                            playerHurtPacket.setProcName(Server.TCP_PROC_NAME);
                            playerHurtPacket.setFrom("S");
                            playerHurtPacket.setType("Q");
                            playerHurtPacket.setMethod(Methods.PLAYER_HURT);

                            playerHurtPacket
                                    .addProp("PlayerID", player.getId());
                            playerHurtPacket.addProp("CurrentLifeValue",
                                    player.getLife());
                            players.sendPacketToAll(player, playerHurtPacket);
                            break;
                        default:
                            break;
                    }
                }
            } catch (SocketException ex) {
                // Verbindung zum Spieler verloren

                LOG.log(Level.INFO, String.format(
                        "Verbindung zum Spieler mit der ID %d verloren!",
                        player.getId()));

                // Benachrichtigung aller Clients �ber das Verlassen
                // des Clients
                TCPPacket playerLeftPacket = new TCPPacket();
                playerLeftPacket.setProcName(Server.TCP_PROC_NAME);
                playerLeftPacket.setFrom("S");
                playerLeftPacket.setType("Q");
                playerLeftPacket.setMethod(Methods.PLAYER_LEFT);

                playerLeftPacket.addProp("PlayerID",
                        Integer.toString(player.getId()));
                try {
                    players.sendPacketToAll(player, playerLeftPacket);
                } catch (IOException e) {
                    LOG.log(Level.WARNING, "", ex);
                }

                // Entfernen des Spielers und stoppen des
                // Empfangsthreads
                players.removePlayer(player);
                running = false;
            } catch (IOException ex) {
                LOG.log(Level.SEVERE, "", ex);
            }
        }
    }
}
