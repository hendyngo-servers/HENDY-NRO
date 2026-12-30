package network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Binary packet container backed by DataInputStream / DataOutputStream.
 */
public class Message implements AutoCloseable {
    public final byte command;
    private ByteArrayOutputStream os;
    private DataOutputStream dos;
    private ByteArrayInputStream is;
    private DataInputStream dis;
    private byte[] rawData;

    public Message(byte command) {
        this.command = command;
        this.os = new ByteArrayOutputStream();
        this.dos = new DataOutputStream(os);
    }

    public Message(byte command, byte[] data) {
        this.command = command;
        byte[] safe = data == null ? new byte[0] : data.clone();
        this.rawData = safe;
        this.is = new ByteArrayInputStream(safe);
        this.dis = new DataInputStream(is);
    }

    public byte[] getData() {
        if (os != null) return os.toByteArray();
        return rawData == null ? new byte[0] : rawData.clone();
    }

    public DataInputStream reader() {
        if (dis == null) {
            throw new IllegalStateException("Message is write-only (cmd=" + command + ")");
        }
        return dis;
    }

    public DataOutputStream writer() {
        if (dos == null) {
            throw new IllegalStateException("Message is read-only (cmd=" + command + ")");
        }
        return dos;
    }

    @Override
    public void close() {
        try {
            if (dis != null) dis.close();
            if (is != null) is.close();
            if (dos != null) dos.close();
            if (os != null) os.close();
        } catch (IOException ignored) {
            // Streams are memory-backed; ignore close error.
        }
    }
}
