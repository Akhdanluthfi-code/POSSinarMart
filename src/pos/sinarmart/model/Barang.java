
package pos.sinarmart.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Barang {

    private String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private BigDecimal hargaBeli;
    private BigDecimal hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori,
                  String satuan, BigDecimal hargaBeli,
                  BigDecimal hargaJual, int stok, int stokMinimum) {

        if (kode == null || kode.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode barang harus diisi.");
        }

        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang harus diisi.");
        }

        if (stok < 0 || stokMinimum < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }

        this.hargaBeli = Objects.requireNonNull(hargaBeli);
        this.hargaJual = Objects.requireNonNull(hargaJual);

        if (hargaBeli.compareTo(BigDecimal.ZERO) < 0
                || hargaJual.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Harga tidak boleh negatif.");
        }

        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = true;
    }

    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (!cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok barang tidak mencukupi.");
        }

        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }

        stok += jumlah;
    }

    public boolean stokMenipis() {
        return stok <= stokMinimum;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public BigDecimal getHargaBeli() {
        return hargaBeli;
    }

    public BigDecimal getHargaJual() {
        return hargaJual;
    }

    public int getStok() {
        return stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }
}
