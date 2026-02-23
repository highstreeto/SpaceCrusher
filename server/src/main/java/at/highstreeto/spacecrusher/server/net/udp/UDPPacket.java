package at.highstreeto.spacecrusher.server.net.udp;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;

/**
 * UDP-Paket f�r die Kommunikation der Clients mit dem UDP-Server
 *
 * @author Alexander
 *
 */
public class UDPPacket {
    // Konstanten f�r die Gr��e des Packets
    public static final int PACK_SIZE = 266;
    // Konstanten f�r die Gr��e des Protokolls
    public static final int PROC_NAME_SIZE = 8;
    // Konstanten f�r die Gr��e des Type-Feldes
    public static final int TYPE_SIZE = 2;
    // Konstanten f�r die Gr��e des Bodys
    public static final int BODY_SIZE = 256;

    // Protokollname z.B: SC_UDPv1
    private String procName;

    // Typ des Pakets (0 bei Positions�nderung Schiff / 1 Positions�nderung
    // Bullet)
    private short typ;

    // Daten
    private byte[] body;

    public UDPPacket() {
        body = new byte[BODY_SIZE];
    }

    public UDPPacket(String procName, short typ) {
        this();
        if (procName.length() > 8) {
            throw new IllegalArgumentException("");
        }
        this.procName = procName;
        this.typ = typ;
    }

    public String getProcName() {
        return procName;
    }

    public void setProcName(String procName) {
        if (procName.length() > 8) {
            throw new IllegalArgumentException("");
        }
        this.procName = procName;
    }

    public short getTyp() {
        return typ;
    }

    public void setTyp(short typ) {
        this.typ = typ;
    }

    public byte[] getBody() {
        return body;
    }

    public void setBody(byte[] body) {
        if (body.length > BODY_SIZE) {
            throw new IllegalArgumentException("");
        }
        this.body = body;
    }

    /**
     * Senden des Pakets mittels eines ByteArrayOutputStream und
     * DataOutputStream
     *
     * @return Das gesendete DatagramPacket
     * @throws IOException
     */
    public DatagramPacket writePacket() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeBytes(procName);
            dos.writeShort(typ);
            dos.write(body);

            byte[] data = baos.toByteArray();
            assert data.length != BODY_SIZE;

            DatagramPacket packet = new DatagramPacket(data, data.length);
            return packet;
        }
    }

    public static int getPacketSize() {
        return PROC_NAME_SIZE + TYPE_SIZE + BODY_SIZE;
    }

    public static DatagramPacket getBasePacket() {
        byte[] data = new byte[getPacketSize()];
        DatagramPacket packet = new DatagramPacket(data, data.length);
        return packet;
    }

    /**
     * Liest ein UDPPaket von einem DatagramPacket
     *
     * @param p
     *          Das zu verarbeitende Paket sollte mit getBasePacket() erzeugt
     *          werden
     * @return Das gelesene UDPPacket
     * @throws IOException
     */
    public static UDPPacket readPacket(DatagramPacket p) throws IOException {
        byte[] data = p.getData();
        if (data.length != PACK_SIZE) {
            throw new IllegalArgumentException("");
        }
        try (DataInputStream dis = new DataInputStream(
                new ByteArrayInputStream(data))) {
            UDPPacket udpPacket = new UDPPacket();

            byte[] name_data = new byte[PROC_NAME_SIZE];
            dis.read(name_data);
            udpPacket.setProcName(new String(name_data));

            udpPacket.setTyp(dis.readShort());

            udpPacket.setBody(new byte[BODY_SIZE]);
            dis.read(udpPacket.body);
            return udpPacket;
        }
    }
}
