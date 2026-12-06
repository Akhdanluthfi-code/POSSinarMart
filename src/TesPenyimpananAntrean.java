
package pos.sinarmart;

import java.math.BigDecimal;
import java.io.IOException;

import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.model.Tunai;
import pos.sinarmart.service.AntreanKirim;
import pos.sinarmart.persistence.PenyimpananAntrean;

public class TesPenyimpananAntrean {

    public static void main(String[] args) {

        try {
            Barang barang = new Barang(
                    "BRG001",
                    "Mie Goreng",
                    "Makanan",
                    "Bungkus",
                    new BigDecimal("2500"),
                    new BigDecimal("3500"),
                    50,
                    5
            );

            Transaksi transaksi = new Transaksi("Andi");

            transaksi.tambahBarang(barang, 2);
            transaksi.hitungTotal();

            Tunai pembayaran = new Tunai(
                    transaksi,
                    transaksi.getTotal()
            );

            pembayaran.prosesPembayaran();

            AntreanKirim antrean = new AntreanKirim();

            antrean.tambahAntrean(transaksi);

            PenyimpananAntrean penyimpanan =
                    new PenyimpananAntrean("data/antrean.txt");

            penyimpanan.simpan(antrean);

            System.out.println("Pengujian penyimpanan");
            System.out.println("Jumlah antrean: "
                    + antrean.jumlahAntrean());

            AntreanKirim antreanBaru = new AntreanKirim();

            penyimpanan.muat(antreanBaru);

            System.out.println("\nPengujian pemulihan");
            System.out.println("Jumlah antrean: "
                    + antreanBaru.jumlahAntrean());

            Transaksi hasil = antreanBaru.ambilAntrean().get(0);

            System.out.println("Nomor transaksi: "
                    + hasil.getNomorTransaksi());

            System.out.println("Nama kasir: "
                    + hasil.getKasir());

            System.out.println("Total transaksi: Rp"
                    + hasil.getTotal());

            System.out.println("Status lunas: "
                    + hasil.isLunas());

            System.out.println("Nama barang: "
                    + hasil.getDaftarDetail().get(0)
                            .getBarang().getNama());

            System.out.println("Jumlah barang: "
                    + hasil.getDaftarDetail().get(0).getJumlah());

            System.out.println("\nPengujian berhasil.");

        } catch (IOException e) {
            System.out.println("Terjadi kesalahan: "
                    + e.getMessage());
        }
    }
}
