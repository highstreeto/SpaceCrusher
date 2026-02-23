package at.highstreeto.spacecrusher.server.net.tcp;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Empf�ngt TCP-Pakete der Clients und leitet diese zum Server weiter
 *
 * @author Alexander
 *
 */
public class TCPServer extends Thread {
    private static final Logger LOG = Logger.getLogger(TCPServer.class
            .getName());
    private int port;
    private int timeout;
    private Collection<TCPServerListener> listeners = new ArrayList<>();
    private boolean running;

    public TCPServer(int port, int timeout) {
        this.port = port;
        this.timeout = timeout;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public int getPort() {
        return port;
    }

    public int getTimeout() {
        return timeout;
    }

    public Collection<TCPServerListener> getListeners() {
        return listeners;
    }

    /**
     * Empf�ngt Pakete von neuen Clients und sendet dem Server den Socket des
     * neu verbundenen Clients
     */
    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            serverSocket.setSoTimeout(timeout);
            TCPServer.LOG.log(Level.INFO, String.format(
                    "TCP server started on port '%d' Timeout: %d", port,
                    timeout));

            running = true;
            while (running) {
                try {
                    // Paket empfangen
                    Socket s = serverSocket.accept();
                    // Server benachrichtigen
                    for (TCPServerListener i : listeners) {
                        i.clientConnected(s);
                    }
                } catch (SocketTimeoutException ex) {
                } catch (IOException ex) {
                    TCPServer.LOG.log(Level.WARNING, "Hallo!", ex);

                    // TODO: Exeptionhandling
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addListener(TCPServerListener listener) {
        listeners.add(listener);
    }

    public void removeListener(TCPServerListener listener) {
        listeners.remove(listener);
    }
}
