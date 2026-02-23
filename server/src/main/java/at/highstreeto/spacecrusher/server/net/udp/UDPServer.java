package at.highstreeto.spacecrusher.server.net.udp;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Empf�ngt UDP-Pakete der Positions�nderungen von den Clients und leitet diese
 * zum Server weiter
 *
 * @author Alexander
 *
 */
public class UDPServer extends Thread {
    private static final Logger LOG = Logger.getLogger(UDPServer.class
            .getName());
    private int port;
    private int packetSize;
    private int timeout;
    private boolean running;
    private Collection<UDPServerListener> listeners = new ArrayList<>();

    public UDPServer(int port, int packetSize, int timeout) {
        this.port = port;
        this.packetSize = packetSize;
        this.timeout = timeout;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    /**
     * Empf�ngt die Pakete der Clients und benachrichtigt bzw. liefert dem
     * Server �ber den UDPServerListener das empfangene Paket und den
     * DatagramSocket
     */
    @Override
    public void run() {
        try (DatagramSocket s = new DatagramSocket(port)) {
            s.setSoTimeout(timeout);
            UDPServer.LOG.log(Level.INFO, String.format(
                    "UDP server started on port '%d' Timeout: %d", port,
                    timeout));

            running = true;
            while (running) {
                DatagramPacket p = new DatagramPacket(new byte[packetSize],
                        packetSize);
                try {
                    // Paket empfangen
                    s.receive(p);
                    // Listeners werden benachrichtigt
                    for (UDPServerListener i : listeners) {
                        i.packetRecieved(p, s);
                    }
                } catch (SocketTimeoutException ex) {
                } catch (IOException ex) {
                    // Warnung
                    UDPServer.LOG.log(Level.WARNING, "Hallo!", ex);
                    ex.printStackTrace();
                }
            }
        } catch (SocketException ex) {
            // Schwerer Fehler
            ex.printStackTrace();
        }
    }

    public void addListener(UDPServerListener listener) {
        listeners.add(listener);
    }

    public void removeListener(UDPServerListener listener) {
        listeners.remove(listener);
    }
}
