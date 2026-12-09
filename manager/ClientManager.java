package manager;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientManager {
    private final Map<String, String> active = new ConcurrentHashMap<>();

    public void tambahAktif(String id, String role) { active.put(id, role); }
    public void hapusAktif(String id) { active.remove(id); }
    public int jumlahAktif() { return active.size(); }
    public long jumlahMasyarakatAktif() { return active.values().stream().filter("MASYARAKAT"::equals).count(); }
}
