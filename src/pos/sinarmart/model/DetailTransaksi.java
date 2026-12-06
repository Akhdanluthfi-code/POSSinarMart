package pos.sinarmart.model;

import java.math.BigDecimal;
import java.util.Objects;

public class DetailTransaksi {

    private Barang barang;
    private int jumlah;
    private BigDecimal hargaSatuan;

    public DetailTransaksi(Barang barang, int jumlah) {
        this.barang = Objects.requireNonNull(barang);

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah pembelian harus lebih dari 0."
            );
        }

        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual();
    }

    // Constructor untuk memulihkan detail transaksi
    public DetailTransaksi(Barang barang, int jumlah,
                           BigDecimal hargaSatuan) {

        this.barang = Objects.requireNonNull(barang);

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah barang harus lebih dari 0."
            );
        }

        this.hargaSatuan = Objects.requireNonNull(hargaSatuan);

        if (hargaSatuan.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Harga satuan tidak boleh negatif."
            );
        }

        this.jumlah = jumlah;
    }

    public BigDecimal hitungSubtotal() {
        return hargaSatuan.multiply(BigDecimal.valueOf(jumlah));
    }

    public void ubahJumlah(int jumlahBaru) {
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah barang harus lebih dari 0."
            );
        }

        this.jumlah = jumlahBaru;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return hitungSubtotal();
    }
}
