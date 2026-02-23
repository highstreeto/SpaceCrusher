package at.highstreeto.spacecrusher.server.net.udp;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * Listener zur Benachrichtigung des Servers mittels des UDP-Servers �ber die
 * Daten�nderungen der Clients
 *
 * @author Alexander
 *
 */
public interface UDPServerListener {
    void packetRecieved(DatagramPacket p, DatagramSocket s) throws IOException;
}
