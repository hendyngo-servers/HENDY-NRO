package network;

import consts.Cmd;
import consts.ConstGame;
import models.Player;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Per-connection TCP session using a rotating XOR cipher.
 */
public class Session {
    private final int sessionId;
    private final Socket socket;
    private final MessageHandler handler;
    private final DataInputStream dis;
    private final DataOutputStream dos;
    private final BlockingQueue<Message> sendQueue = new LinkedBlockingQueue<>(512);
    private final AtomicBoolean connected = new AtomicBoolean(true);

    private final byte[] key;
    private byte curR;
    private byte curW;
    private boolean keySent;
    private volatile long lastActivityMs;

    private int accountId = -1;
    private String username = "";
    private byte role = ConstGame.ROLE_PLAYER;
    private Player player;

    public Session(int sessionId, Socket socket, MessageHandler handler) throws IOException {
        this.sessionId = sessionId;
        this.socket = socket;
        this.handler = handler;
        this.dis = new DataInputStream(socket.getInputStream());
        this.dos = new DataOutputStream(socket.getOutputStream());
        this.key = ConstGame.DEFAULT_SESSION_KEY.getBytes(StandardCharsets.UTF_8);
        this.lastActivityMs = System.currentTimeMillis();
    }

    public void start() {
        Thread reader = new Thread(this::readLoop, "session-rx-" + sessionId);
        Thread writer = new Thread(this::writeLoop, "session-tx-" + sessionId);
        reader.setDaemon(true);
        writer.setDaemon(true);
        reader.start();
        writer.start();
    }

    public void sendHandshakeKey() {
        try (Message msg = new Message(Cmd.GET_SESSION_ID)) {
            msg.writer().writeByte(key.length);
            msg.writer().writeByte(key[0]);
            for (int i = 1; i < key.length; i++) {
                msg.writer().writeByte(key[i] ^ key[i - 1]);
            }
            sendRaw(msg);
            keySent = true;
        } catch (IOException e) {
            disconnect("handshake-failed");
        }
    }

    public void sendMessage(Message msg) {
        if (!connected.get() || msg == null) return;
        if (!sendQueue.offer(msg)) {
            disconnect("send-queue-overflow");
        }
    }

    private void readLoop() {
        try {
            while (connected.get()) {
                byte cmd = dis.readByte();
                if (keySent) cmd = readKey(cmd);

                int length;
                if (keySent) {
                    int b1 = readKey(dis.readByte()) & 0xFF;
                    int b2 = readKey(dis.readByte()) & 0xFF;
                    length = (b1 << 8) | b2;
                } else {
                    length = dis.readUnsignedShort();
                }

                if (length > 65535) {
                    disconnect("frame-too-large");
                    return;
                }

                byte[] payload = new byte[length];
                dis.readFully(payload);
                if (keySent) {
                    for (int i = 0; i < payload.length; i++) {
                        payload[i] = readKey(payload[i]);
                    }
                }

                lastActivityMs = System.currentTimeMillis();
                try (Message incoming = new Message(cmd, payload)) {
                    handler.onMessage(this, incoming);
                }
            }
        } catch (IOException e) {
            disconnect("read-closed");
        }
    }

    private void writeLoop() {
        try {
            while (connected.get()) {
                Message msg = sendQueue.take();
                sendRaw(msg);
                msg.close();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            disconnect("write-closed");
        }
    }

    private synchronized void sendRaw(Message msg) throws IOException {
        byte[] data = msg.getData();
        byte cmd = keySent ? writeKey(msg.command) : msg.command;
        dos.writeByte(cmd);

        int len = data.length;
        if (keySent) {
            dos.writeByte(writeKey((byte) ((len >> 8) & 0xFF)));
            dos.writeByte(writeKey((byte) (len & 0xFF)));
            for (byte b : data) {
                dos.writeByte(writeKey(b));
            }
        } else {
            dos.writeShort(len);
            dos.write(data);
        }
        dos.flush();
    }

    public byte readKey(byte value) {
        byte result = (byte) ((key[curR++] & 0xFF) ^ (value & 0xFF));
        if (curR >= key.length) curR %= key.length;
        return result;
    }

    public byte writeKey(byte value) {
        byte result = (byte) ((key[curW++] & 0xFF) ^ (value & 0xFF));
        if (curW >= key.length) curW %= key.length;
        return result;
    }

    public void disconnect(String reason) {
        if (!connected.compareAndSet(true, false)) return;
        handler.onDisconnected(this, reason);
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public int getSessionId() { return sessionId; }
    public String getRemoteAddress() { return socket.getInetAddress().getHostAddress(); }
    public boolean isConnected() { return connected.get(); }
    public long getLastActivityMs() { return lastActivityMs; }
    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public byte getRole() { return role; }
    public void setRole(byte role) { this.role = role; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
}
