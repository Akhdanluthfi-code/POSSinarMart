
package pos.sinarmart.service;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import pos.sinarmart.model.Transaksi;

public class LayananServer {

    private boolean online;
    private Map<String, Transaksi> dataTransaksi;
    private boolean simulasiResponsHilang;

    public LayananServer() {
        online = true;
        dataTransaksi = new HashMap<>();
        simulasiResponsHilang = false;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public void setSimulasiResponsHilang(boolean aktif) {
        simulasiResponsHilang = aktif;
    }

    public boolean terimaTransaksi(Transaksi transaksi) {
        if (!online) {
            return false;
        }

        if (transaksi == null || !transaksi.isLunas()) {
            return false;
        }

        String kunci = transaksi.getKunciUnik();

        if (dataTransaksi.containsKey(kunci)) {
            return true;
        }

        dataTransaksi.put(kunci, transaksi);

        if (simulasiResponsHilang) {
            simulasiResponsHilang = false;
            return false;
        }

        return true;
    }

    public int jumlahTransaksi() {
        return dataTransaksi.size();
    }

    public boolean sudahDiterima(String kunciUnik) {
        return dataTransaksi.containsKey(kunciUnik);
    }

    public List<Transaksi> ambilSemuaTransaksi() {
        return new ArrayList<>(dataTransaksi.values());
    }
}
