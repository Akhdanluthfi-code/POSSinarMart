
package pos.sinarmart.persistence;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.junit.Test;
import static org.junit.Assert.*;

import pos.sinarmart.model.RiwayatTransaksi;
import pos.sinarmart.model.Transaksi;

public class PenyimpananRiwayatTest {

    @Test
    public void testMenambahkanRiwayat() {

        Transaksi transaksi = buatTransaksi();

        RiwayatTransaksi riwayat =
                new RiwayatTransaksi(
                        transaksi,
                        RiwayatTransaksi.MENUNGGU_KIRIM
                );

        assertEquals(
                "TRX-20261206-0001",
                riwayat.getNomorTransaksi()
        );

        assertEquals(
                RiwayatTransaksi.MENUNGGU_KIRIM,
                riwayat.getStatus()
        );
    }

    @Test
    public void testMenyimpanDanMemuatRiwayat()
            throws IOException {

        Path folder = Files.createTempDirectory(
                "test-riwayat"
        );

        Path file = folder.resolve("riwayat.txt");

        PenyimpananRiwayat penyimpanan =
                new PenyimpananRiwayat(file.toString());

        RiwayatTransaksi riwayat =
                new RiwayatTransaksi(
                        buatTransaksi(),
                        RiwayatTransaksi.MENUNGGU_KIRIM
                );

        penyimpanan.tambah(riwayat);
        penyimpanan.simpan();

        PenyimpananRiwayat hasil =
                new PenyimpananRiwayat(file.toString());

        hasil.muat();

        assertEquals(1, hasil.jumlahRiwayat());

        assertEquals(
                RiwayatTransaksi.MENUNGGU_KIRIM,
                hasil.ambilSemua().get(0).getStatus()
        );

        assertEquals(
                "Andi",
                hasil.ambilSemua().get(0).getKasir()
        );
    }

    @Test
    public void testMengubahStatusMenjadiTerkirim()
            throws IOException {

        Path folder = Files.createTempDirectory(
                "test-riwayat-status"
        );

        Path file = folder.resolve("riwayat.txt");

        PenyimpananRiwayat penyimpanan =
                new PenyimpananRiwayat(file.toString());

        RiwayatTransaksi riwayat =
                new RiwayatTransaksi(
                        buatTransaksi(),
                        RiwayatTransaksi.MENUNGGU_KIRIM
                );

        penyimpanan.tambah(riwayat);

        penyimpanan.tandaiTerkirim(
                riwayat.getKunciUnik()
        );

        penyimpanan.simpan();

        PenyimpananRiwayat hasil =
                new PenyimpananRiwayat(file.toString());

        hasil.muat();

        assertEquals(
                RiwayatTransaksi.TERKIRIM,
                hasil.ambilSemua().get(0).getStatus()
        );
    }

    private Transaksi buatTransaksi() {

        Transaksi transaksi = new Transaksi("Andi");

        transaksi = Transaksi.pulihkan(
                "TRX-20261206-0001",
                "KUNCI-TEST-001",
                java.time.LocalDateTime.now(),
                "Andi",
                new ArrayList<>(),
                new BigDecimal("10000"),
                BigDecimal.ZERO,
                new BigDecimal("10000"),
                true
        );

        return transaksi;
    }
}
