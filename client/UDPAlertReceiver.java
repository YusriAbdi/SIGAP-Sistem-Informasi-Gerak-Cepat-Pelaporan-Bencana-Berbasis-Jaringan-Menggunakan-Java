package client;

import java.net.DatagramPacket;
import java.net.InetSocketAddress;
import config.NetworkConfig;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Listener UDP berjalan di thread terpisah dan meneruskan pesan ke GUI. */
public class UDPAlertReceiver implements Runnable, AutoCloseable {
    private final DatagramSocket socket;
    private final Consumer<String> onMessage;
    private volatile boolean running = true;

    public UDPAlertReceiver() throws Exception {
        this(message -> System.out.println("\n\n========== PERINGATAN BENCANA ==========\n" + message + "\n========================================\n"));
    }

    public UDPAlertReceiver(Consumer<String> onMessage) throws Exception {
        this.socket = new DatagramSocket(null);
        try {
            socket.setReuseAddress(true);
            socket.setBroadcast(true);
            socket.bind(new InetSocketAddress(NetworkConfig.UDP_PORT));
        } catch (Exception e) { socket.close(); throw e; }
        this.onMessage = onMessage;
    }

    public int getPort() { return socket.getLocalPort(); }

    @Override public void run() {
        byte[] buffer = new byte[NetworkConfig.MAX_ALERT_BYTES];
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                String message = new String(packet.getData(), packet.getOffset(),
                        packet.getLength(), StandardCharsets.UTF_8);
                if (onMessage != null) onMessage.accept(message);
            } catch (Exception e) {
                if (running) System.err.println("Penerimaan UDP gagal: " + e.getMessage());
                close();
            }
        }
    }

    @Override public void close() {
        running = false;
        socket.close();
    }
}
