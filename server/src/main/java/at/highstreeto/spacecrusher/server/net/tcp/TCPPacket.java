package at.highstreeto.spacecrusher.server.net.tcp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

/**
 * TCP-Paket f�r die Kommunikation der Clients mit dem TCP-Server
 *
 * @author Alexander
 *
 */
public class TCPPacket {
    // Header
    // Protokollname z.B: SC_TCPv1
    private String procName;

    // Typ des Pakets (Anfrage oder Antwort)
    private String type;

    // Herkunft des Pakets (Server oder Client)
    private String from;

    // Aufgerufene Methode
    private Methods method;

    // Header - Schluessel-Wert-Paare
    private Map<String, String> headerProps = new HashMap<String, String>();

    // Body (zeilenweise)
    private Collection<String> bodyLines;

    public TCPPacket() {
        bodyLines = new ArrayList<String>();
    }

    public TCPPacket(String procName, String type, String from, Methods method) {
        this.procName = procName;
        this.type = type;
        this.from = from;
        this.method = method;
        bodyLines = new ArrayList<String>();
    }

    public void addProp(String key, String value) {
        headerProps.put(key, value);
    }

    public void addProp(String key, Object value) {
        headerProps.put(key, value.toString());
    }

    public String getProp(String key) {
        return headerProps.get(key);
    }

    public String getProcName() {
        return procName;
    }

    public void setProcName(String procName) {
        this.procName = procName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public void setMethod(Methods method) {
        this.method = method;
    }

    public Collection<String> getBodyLines() {
        return bodyLines;
    }

    public void addBodyLine(String line) {
        bodyLines.add(line);
    }

    /**
     * Empfangen des Pakets mittels eines BufferedReaders
     *
     * @param in
     *           Inputstream
     * @return TCPPacket
     * @throws IOException
     */
    public static TCPPacket readPacket(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        TCPPacket packet = new TCPPacket();
        String header = reader.readLine();
        if (header == null) {
            return null;
            // throw new IOException("Packet-Header ist nicht vorhanden!");
        }
        String[] headerParts = header.split(" ");
        if (headerParts.length != 4) {
            return null;
            // throw new IOException("Packet-Header ist ungueltig!");
        }

        packet.setProcName(headerParts[0]);
        packet.setType(headerParts[1]);
        packet.setFrom(headerParts[2]);
        packet.setMethod(Methods.valueOf(headerParts[3]));

        String headerProps;
        while ((headerProps = reader.readLine()) != null
                && !headerProps.isEmpty()) {
            String[] bodyParts = headerProps.split("=");
            packet.addProp(bodyParts[0], bodyParts[1]);
        }

        String bodyLine;
        while ((bodyLine = reader.readLine()) != null && !bodyLine.isEmpty()) {
            packet.addBodyLine(bodyLine);
        }
        return packet;
    }

    /**
     * Senden des Pakets mittels eines PrintStreams
     *
     * @param out
     *            OutputStream
     * @throws IOException
     */
    public void writePacket(OutputStream out) throws IOException {
        PrintStream ps = new PrintStream(out);

        // Schreiben des Headers
        ps.format("%s %s %s %s\n", procName, type, from, method);
        for (Entry<String, String> i : headerProps.entrySet()) {
            ps.format("%s=%s\n", i.getKey(), i.getValue());
        }
        ps.println();

        // Schreiben des Bodys
        for (String i : bodyLines) {
            ps.println(i);
        }
        ps.println();
        if (ps.checkError()) {
            throw new IOException("Fehler beim Schreiben des Pakets!");
        }
    }

    public Methods getMethod() {
        return method;
    }

    @Override
    public String toString() {
        return "TCPPacket [procName=" + procName + ", type=" + type + ", from="
                + from + ", method=" + method + ", props=" + headerProps + "]";
    }

    public enum Methods {
        // Server Methoden
        NEW_PLAYER_JOINED, PLAYER_LEFT, PLAYER_HURT,
        // Client Methoden
        PLAYER_JOINS, PLAYER_LEAVES, PLAYER_HIT,
        // Server Statuse
        PLAYER_JOINED, PLAYER_ALREADY_EXISTS,
        /* PLAYER_LEFT, PLAYER_HIT, */
        // Client Statuse
        NEW_PLAYER_ACCEPTED, OLD_PLAYER_DELETED,
        /* PLAYER_HURT */
    }
}
