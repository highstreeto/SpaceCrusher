package at.highstreeto.spacecrusher.server.data;

import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import at.highstreeto.spacecrusher.server.net.tcp.TCPPacket;

/**
 * Vereinigung der gesamten teilnehmenden Clients des Spiels
 *
 * @author Alexander
 *
 */
public class Players {
    private int idCount = 0;
    private Map<Integer, Player> playerIds = new HashMap<Integer, Player>();
    private Map<String, Player> playerNames = new HashMap<String, Player>();

    /**
     * F�gt einen Spieler hinzu
     *
     * @param player
     */
    public void addPlayer(Player player) {
        playerIds.put(player.getId(), player);
        playerNames.put(player.getName(), player);
    }

    /**
     * Erzeugen eines neuen Spielers
     *
     * @param s Socket
     * @return neuer Spieler
     */
    public Player newPlayer(Socket s) {
        Player p = new Player(s);
        p.setId(idCount);
        playerIds.put(p.getId(), p);

        idCount++;
        return p;
    }

    /**
     * Setzen eines Spielernamens
     *
     * @param p    Spieler
     * @param name Name
     * @return true wenn erfolgreich ge�ndert false wenn der Name schon
     *         existiert
     */
    public boolean setPlayerName(Player p, String name) {
        if (!playerNames.containsKey(name)) {
            p.setName(name);
            playerNames.put(name, p);
            return true;
        } else {
            return false;
        }
    }

    public Player getPlayerByID(int id) {
        return playerIds.get(id);
    }

    public Player getPlayerByName(String name) {
        return playerNames.get(name);
    }

    public int getPlayerCount() {
        return getPlayers().size();
    }

    /**
     * L�schen eines Spielers
     *
     * @param player Spieler
     */
    public void removePlayer(Player player) {
        playerIds.remove(player.getId());
        playerNames.remove(player.getName());
    }

    /**
     * Sucht alle Spieler die nicht die ID id besitzen
     *
     * @param id
     * @return alle Spieler mit einer anderen ID
     */
    public Collection<Player> getPlayersWithNotID(int id) {
        Collection<Player> players = new ArrayList<>();
        for (Player i : playerIds.values()) {
            if (i.getId() != id) {
                players.add(i);
            }
        }
        return players;
    }

    /**
     * Senden eines TCP-Packets an alle vorhandenen Spieler
     *
     * @param p  Spieler vondem das Paket kommt
     * @param pa TCP-PaketPaket
     * @throws IOException
     */
    public void sendPacketToAll(Player p, TCPPacket pa) throws IOException {
        for (Player i : playerIds.values()) {
            if (!p.equals(i)) {
                pa.writePacket(i.getSocket().getOutputStream());
            }
        }
    }

    public Collection<Player> getPlayers() {
        return playerIds.values();
    }
}
