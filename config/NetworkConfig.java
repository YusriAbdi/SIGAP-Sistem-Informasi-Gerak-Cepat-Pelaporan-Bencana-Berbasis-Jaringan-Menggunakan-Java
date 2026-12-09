package config;

public final class NetworkConfig {
    private NetworkConfig() {}
    public static final String HOST = System.getProperty("sigap.host", "127.0.0.1");
    public static final int TCP_PORT = Integer.getInteger("sigap.tcp.port", 5000);
    public static final int UDP_PORT = Integer.getInteger("sigap.udp.port", 5001);
    public static final String BROADCAST = System.getProperty("sigap.broadcast", "255.255.255.255");
    public static final int MAX_ALERT_BYTES = 8192;
}
