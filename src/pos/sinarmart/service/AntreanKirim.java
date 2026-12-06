package pos.sinarmart.service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import pos.sinarmart.model.Transaksi;

public class AntreanKirim {

    private List<Transaksi> daftarAntrean;

    public AntreanKirim() {
        daftarAntrean = new ArrayList<>();
    }

    public void tambahAntrean(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException(
                    "Transaksi tidak boleh kosong."
            );
        }

        if (!transaksi.isLunas()) {
            throw new IllegalArgumentException(
                    "Hanya transaksi lunas yang dapat masuk antrean."
            );
        }

        for (Transaksi item : daftarAntrean) {
            if (item.getKunciUnik().equals(transaksi.getKunciUnik())) {
                return;
            }
        }

        daftarAntrean.add(transaksi);
    }

    public List<Transaksi> ambilAntrean() {
        return new ArrayList<>(daftarAntrean);
    }

    public void tandaiTerkirim(String kunciUnik) {
        Iterator<Transaksi> iterator = daftarAntrean.iterator();

        while (iterator.hasNext()) {
            Transaksi transaksi = iterator.next();

            if (transaksi.getKunciUnik().equals(kunciUnik)) {
                iterator.remove();
                return;
            }
        }
    }

    public void kirimSemua(LayananServer server) {
        if (server == null) {
            throw new IllegalArgumentException(
                    "Layanan server tidak boleh kosong."
            );
        }

        Iterator<Transaksi> iterator = daftarAntrean.iterator();

        while (iterator.hasNext()) {
            Transaksi transaksi = iterator.next();

            if (!server.isOnline()) {
                break;
            }

            if (server.terimaTransaksi(transaksi)) {
                iterator.remove();
            }
        }
    }

    public int jumlahAntrean() {
        return daftarAntrean.size();
    }

    public boolean isKosong() {
        return daftarAntrean.isEmpty();
    }
}
