package at.highstreeto.spacecrusher.server;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

import at.highstreeto.spacecrusher.server.data.Player;
import at.highstreeto.spacecrusher.server.data.Players;
import at.highstreeto.spacecrusher.server.net.tcp.ServerTCPWorker;
import at.highstreeto.spacecrusher.server.net.tcp.TCPServer;
import at.highstreeto.spacecrusher.server.net.tcp.TCPServerListener;
import at.highstreeto.spacecrusher.server.net.udp.UDPPacket;
import at.highstreeto.spacecrusher.server.net.udp.UDPServer;
import at.highstreeto.spacecrusher.server.net.udp.UDPServerListener;

/**
 * Kontrolliert bzw. Startet die Threads f�r die TCP- / UDP-Verbindung(en)
 *
 * @author Martin
 *
 */
public class Server {
    private static final Logger LOG = Logger.getLogger(Server.class.getName());

    public static final int CONTROL_PORT = 22500; // TCP-Port am Server
    public static final int DATA_SERVER_PORT = 22502; // UDP-Port Server
    public static final int DATA_CLIENT_PORT = 22503; // UDP-Port Client
    public static final String TCP_PROC_NAME = "SC_TCPv1";
    public static final String UDP_PROC_NAME = "SC_UDPv1";

    private static final String prompt = ">> ";

    private TCPServer tcpServer;
    private UDPServer udpServer;
    private Players players;

    public Server() {
        players = new Players();

        tcpServer = new TCPServer(CONTROL_PORT, 1000);
        tcpServer.addListener(new TCPServerListener() {

            @Override
            public void clientConnected(Socket s) throws IOException {
                Player player = players.newPlayer(s);

                Thread t = new Thread(new ServerTCPWorker(players, player));
                t.start();
            }
        });

        udpServer = new UDPServer(DATA_SERVER_PORT, UDPPacket.PACK_SIZE, 1000);
        udpServer.addListener(new UDPServerListener() {

            @Override
            public void packetRecieved(DatagramPacket p, DatagramSocket s)
                    throws IOException {
                UDPPacket packet = UDPPacket.readPacket(p);
                try (DataInputStream dis = new DataInputStream(
                        new ByteArrayInputStream(packet.getBody()))) {

                    int player_id = dis.readInt();
                    for (Player i : players.getPlayersWithNotID(player_id)) {
                        DatagramPacket p2 = new DatagramPacket(p.getData(), p
                                .getLength(), i.getSocket().getInetAddress(),
                                DATA_CLIENT_PORT);
                        s.send(p2);
                    }
                }
            }
        });
    }

    public void start() {
        tcpServer.start();
        udpServer.start();

        LOG.log(Level.INFO, "Server started!");
    }

    /**
     * Beendet den Server aber wartet die aktuelle Verarbeitung der Clients ab
     */
    public void stop() {
        tcpServer.setRunning(false);
        udpServer.setRunning(false);
    }

    public static void main(String[] args) {
        Server server = new Server();
        server.start();

        boolean running = true;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                System.in))) {
            System.out.print(prompt);
            String line;
            while (running && (line = reader.readLine()) != null) {
                switch (line) {
                    case "q":
                        server.stop();
                        running = false;
                        break;
                    case "h":
                        System.out.println("Hilfe:");
                        System.out.println("l Liste aller Spieler");
                        System.out.println("q Herunterfahren des Servers");
                        break;
                    case "l":
                        if (server.players.getPlayerCount() > 0) {
                            for (Player i : server.players.getPlayers()) {
                                System.out.format("Name: %s ID: %d\n",
                                        i.getName(), i.getId());
                            }
                        } else {
                            System.out.println("Keine Spieler im Spiel!");
                        }
                        break;
                    case "":
                        break;
                    default:
                        System.out.format("Unknown command '%s'\n", line);
                        break;
                }
                if (running) {
                    System.out.print(prompt);
                }
            }
        } catch (IOException e) {

        }
    }
}
