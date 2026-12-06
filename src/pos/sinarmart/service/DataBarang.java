
package pos.sinarmart.service;

import java.util.ArrayList;
import java.util.List;
import pos.sinarmart.model.Barang;

public class DataBarang {

    private List<Barang> daftarBarang;

    public DataBarang() {
        daftarBarang = new ArrayList<>();
    }

    public void tambahBarang(Barang barang) {
        if (barang == null) {
            throw new IllegalArgumentException(
                    "Data barang tidak boleh kosong."
            );
        }

        for (Barang item : daftarBarang) {
            if (item.getKode().equalsIgnoreCase(barang.getKode())) {
                throw new IllegalArgumentException(
                        "Kode barang sudah digunakan."
                );
            }
        }

        daftarBarang.add(barang);
    }

    public Barang cariBarang(String kode) {
        for (Barang barang : daftarBarang) {
            if (barang.getKode().equalsIgnoreCase(kode)) {
                return barang;
            }
        }

        return null;
    }

    public List<Barang> cariNamaBarang(String nama) {
        List<Barang> hasil = new ArrayList<>();

        if (nama == null) {
            return hasil;
        }

        for (Barang barang : daftarBarang) {
            if (barang.getNama().toLowerCase().contains(
                    nama.toLowerCase())) {
                hasil.add(barang);
            }
        }

        return hasil;
    }

    public List<Barang> ambilSemuaBarang() {
        return new ArrayList<>(daftarBarang);
    }

    public boolean hapusBarang(String kode) {
        return daftarBarang.removeIf(
                barang -> barang.getKode().equalsIgnoreCase(kode)
        );
    }

    public int jumlahBarang() {
        return daftarBarang.size();
    }
}
