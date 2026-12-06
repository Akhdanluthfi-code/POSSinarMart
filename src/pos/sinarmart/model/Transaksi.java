
package pos.sinarmart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Transaksi {

    private String nomorTransaksi;
    private String kunciUnik;
    private LocalDateTime tanggal;
    private String kasir;
    private List<DetailTransaksi> daftarDetail;
    private BigDecimal subtotal;
    private BigDecimal diskon;
    private BigDecimal total;
    private boolean lunas;

    private static Map<String, Integer> nomorHarian = new HashMap<>();

    public Transaksi(String kasir) {
        if (kasir == null || kasir.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kasir harus diisi.");
        }

        this.kasir = kasir;
        this.tanggal = LocalDateTime.now();
        this.nomorTransaksi = buatNomorTransaksi();
        this.kunciUnik = UUID.randomUUID().toString();
        this.daftarDetail = new ArrayList<>();
        this.subtotal = BigDecimal.ZERO;
        this.diskon = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.lunas = false;
    }
    
    private Transaksi() {
        this.daftarDetail = new ArrayList<>();
    }

    public static Transaksi pulihkan(
            String nomorTransaksi,
            String kunciUnik,
            LocalDateTime tanggal,
            String kasir,
            List<DetailTransaksi> daftarDetail,
            BigDecimal subtotal,
            BigDecimal diskon,
            BigDecimal total,
            boolean lunas) {

        Transaksi transaksi = new Transaksi();

        transaksi.nomorTransaksi = nomorTransaksi;
        transaksi.kunciUnik = kunciUnik;
        transaksi.tanggal = tanggal;
        transaksi.kasir = kasir;
        transaksi.daftarDetail = new ArrayList<>(daftarDetail);
        transaksi.subtotal = subtotal;
        transaksi.diskon = diskon;
        transaksi.total = total;
        transaksi.lunas = lunas;

        return transaksi;
    }

    private String buatNomorTransaksi() {
        String tanggalSekarang = tanggal.format(
                DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        int nomor = nomorHarian.getOrDefault(tanggalSekarang, 0) + 1;
        nomorHarian.put(tanggalSekarang, nomor);

        return String.format("TRX-%s-%04d", tanggalSekarang, nomor);
    }

    public void tambahBarang(Barang barang, int jumlah) {
        if (lunas) {
            throw new IllegalStateException(
                    "Transaksi sudah lunas dan tidak dapat diubah."
            );
        }

        if (barang == null) {
            throw new IllegalArgumentException("Barang tidak ditemukan.");
        }

        for (DetailTransaksi detail : daftarDetail) {
            if (detail.getBarang().getKode().equals(barang.getKode())) {
                int jumlahBaru = detail.getJumlah() + jumlah;

                if (!barang.cekStok(jumlahBaru)) {
                    throw new IllegalArgumentException(
                            "Stok " + barang.getNama() + " tidak mencukupi."
                    );
                }

                detail.ubahJumlah(jumlahBaru);
                hitungSubtotal();
                return;
            }
        }

        if (!barang.cekStok(jumlah)) {
            throw new IllegalArgumentException(
                    "Stok " + barang.getNama() + " tidak mencukupi."
            );
        }

        daftarDetail.add(new DetailTransaksi(barang, jumlah));
        hitungSubtotal();
    }

    public void hapusBarang(String kodeBarang) {
        if (lunas) {
            throw new IllegalStateException(
                    "Transaksi lunas tidak dapat diubah."
            );
        }

        boolean ditemukan = daftarDetail.removeIf(
                detail -> detail.getBarang().getKode().equals(kodeBarang)
        );

        if (!ditemukan) {
            throw new IllegalArgumentException("Barang tidak ditemukan.");
        }

        hitungSubtotal();
    }

    public void ubahJumlah(String kodeBarang, int jumlahBaru) {
        if (lunas) {
            throw new IllegalStateException(
                    "Transaksi lunas tidak dapat diubah."
            );
        }

        for (DetailTransaksi detail : daftarDetail) {
            Barang barang = detail.getBarang();

            if (barang.getKode().equals(kodeBarang)) {
                if (!barang.cekStok(jumlahBaru)) {
                    throw new IllegalArgumentException(
                            "Stok barang tidak mencukupi."
                    );
                }

                detail.ubahJumlah(jumlahBaru);
                hitungSubtotal();
                return;
            }
        }

        throw new IllegalArgumentException("Barang tidak ditemukan.");
    }

    public BigDecimal hitungSubtotal() {
        subtotal = BigDecimal.ZERO;

        for (DetailTransaksi detail : daftarDetail) {
            subtotal = subtotal.add(detail.hitungSubtotal());
        }

        hitungDiskon();
        return subtotal;
    }

    public BigDecimal hitungDiskon() {
        if (subtotal.compareTo(new BigDecimal("100000")) > 0) {
            diskon = subtotal.multiply(new BigDecimal("0.05"));
        } else {
            diskon = BigDecimal.ZERO;
        }

        hitungTotal();
        return diskon;
    }

    public BigDecimal hitungTotal() {
        total = subtotal.subtract(diskon);
        return total;
    }

    public void lunasi() {
        if (lunas) {
            throw new IllegalStateException(
                    "Transaksi sudah lunas."
            );
        }

        if (daftarDetail.isEmpty()) {
            throw new IllegalStateException(
                    "Keranjang belanja masih kosong."
            );
        }

        for (DetailTransaksi detail : daftarDetail) {
            Barang barang = detail.getBarang();

            if (!barang.cekStok(detail.getJumlah())) {
                throw new IllegalArgumentException(
                        "Stok " + barang.getNama() + " tidak mencukupi."
                );
            }
        }

        for (DetailTransaksi detail : daftarDetail) {
            detail.getBarang().kurangiStok(detail.getJumlah());
        }

        lunas = true;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public String getKunciUnik() {
        return kunciUnik;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public String getKasir() {
        return kasir;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return new ArrayList<>(daftarDetail);
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiskon() {
        return diskon;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public boolean isLunas() {
    return lunas;
}

public void setLunas(boolean lunas) {
    this.lunas = lunas;
}
}