
package pos.sinarmart.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

public class Shift {
    
    private static Set<String> kasirAktif = new HashSet<>();
    private String idShift;
    private String namaKasir;
    private LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private BigDecimal modalAwal;
    private BigDecimal uangFisik;
    private BigDecimal totalTunai;
    private BigDecimal totalNonTunai;
    private BigDecimal selisihKas;
    private boolean aktif;

    private List<Transaksi> daftarTransaksi;

    public Shift(String namaKasir, BigDecimal modalAwal) {
        if (namaKasir == null || namaKasir.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama kasir harus diisi."
            );
        }

        if (modalAwal == null
                || modalAwal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Modal awal tidak boleh negatif."
            );
        }

        this.idShift = UUID.randomUUID().toString();
        this.namaKasir = namaKasir;
        this.modalAwal = modalAwal;
        this.totalTunai = BigDecimal.ZERO;
        this.totalNonTunai = BigDecimal.ZERO;
        this.selisihKas = BigDecimal.ZERO;
        this.daftarTransaksi = new ArrayList<>();
        this.aktif = false;
    }

    public synchronized void bukaShift() {
    if (aktif) {
        throw new IllegalStateException(
                "Shift sudah dibuka."
        );
    }

    String nama = namaKasir.trim().toLowerCase();

    if (kasirAktif.contains(nama)) {
        throw new IllegalStateException(
                "Kasir ini masih memiliki shift yang aktif."
        );
    }

    kasirAktif.add(nama);
    waktuBuka = LocalDateTime.now();
    aktif = true;
}

    public void tambahTransaksi(Transaksi transaksi) {
        if (!aktif) {
            throw new IllegalStateException(
                    "Shift belum dibuka atau sudah ditutup."
            );
        }

        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException(
                    "Transaksi harus sudah lunas."
            );
        }

        daftarTransaksi.add(transaksi);
    }

    public BigDecimal hitungTotalPenjualan() {
        BigDecimal total = BigDecimal.ZERO;

        for (Transaksi transaksi : daftarTransaksi) {
            total = total.add(transaksi.getTotal());
        }

        return total;
    }

    public void catatPembayaranTunai(BigDecimal nominal) {
        if (!aktif) {
            throw new IllegalStateException("Shift tidak aktif.");
        }

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Nominal tidak valid.");
        }

        totalTunai = totalTunai.add(nominal);
    }

    public void catatPembayaranNonTunai(BigDecimal nominal) {
        if (!aktif) {
            throw new IllegalStateException("Shift tidak aktif.");
        }

        if (nominal == null || nominal.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Nominal tidak valid.");
        }

        totalNonTunai = totalNonTunai.add(nominal);
    }

    public BigDecimal hitungSelisihKas(BigDecimal uangFisik) {
        if (uangFisik == null || uangFisik.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Uang fisik tidak valid."
            );
        }

        BigDecimal kasSeharusnya = modalAwal.add(totalTunai);
        selisihKas = uangFisik.subtract(kasSeharusnya);

        return selisihKas;
    }

    public synchronized void tutupShift(BigDecimal uangFisik) {
    if (!aktif) {
        throw new IllegalStateException(
                "Shift belum dibuka atau sudah ditutup."
        );
    }

    hitungSelisihKas(uangFisik);

    this.uangFisik = uangFisik;
    waktuTutup = LocalDateTime.now();
    aktif = false;

    kasirAktif.remove(namaKasir.trim().toLowerCase());
}

    public String getIdShift() {
        return idShift;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public BigDecimal getModalAwal() {
        return modalAwal;
    }

    public BigDecimal getUangFisik() {
        return uangFisik;
    }

    public BigDecimal getTotalTunai() {
        return totalTunai;
    }

    public BigDecimal getTotalNonTunai() {
        return totalNonTunai;
    }

    public BigDecimal getSelisihKas() {
        return selisihKas;
    }

    public boolean isAktif() {
        return aktif;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }
}
