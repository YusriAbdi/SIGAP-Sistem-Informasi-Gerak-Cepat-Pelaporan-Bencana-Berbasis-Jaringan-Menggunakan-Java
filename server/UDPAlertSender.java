package server;

import config.NetworkConfig;
import java.net.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class UDPAlertSender implements AutoCloseable {
    private final DatagramSocket socket;
    public UDPAlertSender() throws IOException {
        socket = new DatagramSocket();
        socket.setBroadcast(true);
    }
    public synchronized void kirim(String message) throws IOException {
        byte[] data = message.getBytes(StandardCharsets.UTF_8);
        if (data.length > NetworkConfig.MAX_ALERT_BYTES) throw new IOException("Peringatan terlalu panjang.");
        socket.send(new DatagramPacket(data, data.length,
                InetAddress.getByName(NetworkConfig.BROADCAST), NetworkConfig.UDP_PORT));
    }
    public void close() { socket.close(); }
}
