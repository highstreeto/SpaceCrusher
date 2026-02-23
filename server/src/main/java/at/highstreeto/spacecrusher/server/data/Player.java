package at.highstreeto.spacecrusher.server.data;

import java.net.Socket;

/**
 * Client des Spiels
 *
 * @author Alexander
 *
 */
public class Player implements Comparable<Player> {
    // Id des Clients
    private int id;

    // Name des Sielers
    private String name;

    // Lebenszustand des Spielers (0 = Tod)
    private int life = 100;

    private Socket socket;

    public Player(Socket socket) {
        this.socket = socket;
    }

    public Player(Socket socket, String name) {
        this.name = name;
        this.socket = socket;
    }

    public Player(Socket socket, int id, String name) {
        this.socket = socket;
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Socket getSocket() {
        return socket;
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
    }

    public int getLife() {
        return life;
    }

    public void setLife(int life) {
        this.life = life;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Player other = (Player) obj;
        if (id != other.id)
            return false;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        return true;
    }

    @Override
    public int compareTo(Player o) {
        return Integer.compare(id, o.id);
    }

}
