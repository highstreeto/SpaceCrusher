package at.highstreeto.spacecrusher.server.net.tcp;

import java.io.IOException;
import java.net.Socket;

/**
 * Listener zur Benachrichtigung des Servers mittels des TCP-Servers �ber die
 * Verbindung eines neuen Clients
 *
 * @author Alexander
 *
 */
public interface TCPServerListener {
    void clientConnected(Socket s) throws IOException;
}
