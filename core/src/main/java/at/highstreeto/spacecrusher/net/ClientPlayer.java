package at.highstreeto.spacecrusher.net;

import java.net.Socket;

import at.highstreeto.spacecrusher.GameEntity;
import at.highstreeto.spacecrusher.server.data.Player;

/**
 * Erweiterte Version von Player, die zusaetzlich eine Referenz auf das
 * Spielerschiff enthaelt
 *
 * @author Martin
 *
 */
public class ClientPlayer extends Player {
    private GameEntity ship;

    public ClientPlayer(Socket socket, String name) {
        super(socket, name);
    }

    public ClientPlayer(Socket socket, String name, GameEntity ship) {
        super(socket, name);
        this.ship = ship;
    }

    public ClientPlayer(String name) {
        super(null, name);
    }

    public ClientPlayer(String name, GameEntity ship) {
        super(null, name);
        this.ship = ship;
    }

    public GameEntity getShip() {
        return ship;
    }

    public void setShip(GameEntity ship) {
        this.ship = ship;
    }
}
