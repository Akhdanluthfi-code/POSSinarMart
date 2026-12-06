
package pos.sinarmart;

import java.math.BigDecimal;
import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.model.Tunai;
import pos.sinarmart.service.AntreanKirim;
import pos.sinarmart.service.LayananServer;

public class TesAntrean {

    public static void main(String[] args) {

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
        LayananServer server = new LayananServer();

        antrean.tambahAntrean(transaksi);

        // Pengujian saat Offline
        server.setOnline(false);
        antrean.kirimSemua(server);

        System.out.println("Pengujian Offline");
        System.out.println("Jumlah antrean: " + antrean.jumlahAntrean());
        System.out.println("Data server: " + server.jumlahTransaksi());

        // Pengujian saat Online
        server.setOnline(true);

        // Simulasi server sudah menerima transaksi,
        // tetapi aplikasi belum menerima konfirmasi.
        server.terimaTransaksi(transaksi);

        System.out.println("\nSimulasi respons server terputus");
        System.out.println("Data server: " + server.jumlahTransaksi());
        System.out.println("Jumlah antrean: " + antrean.jumlahAntrean());

        // Kirim ulang transaksi yang sama
        antrean.kirimSemua(server);

        System.out.println("\nPengujian kirim ulang");
        System.out.println("Jumlah antrean: " + antrean.jumlahAntrean());
        System.out.println("Data server: " + server.jumlahTransaksi());
    }
}
