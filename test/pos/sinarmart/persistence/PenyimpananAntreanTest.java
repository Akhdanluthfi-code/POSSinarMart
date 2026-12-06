
package pos.sinarmart.persistence;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;
import static org.junit.Assert.*;

import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.service.AntreanKirim;

public class PenyimpananAntreanTest {

    private Transaksi buatTransaksiLunas() {
        Barang barang = new Barang(
                "BRG701",
                "Susu Kotak",
                "Minuman",
                "Kotak",
                new BigDecimal("4000"),
                new BigDecimal("6000"),
                20,
                5
        );

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);
        transaksi.lunasi();

        return transaksi;
    }

    @Test
    public void testMenyimpanAntreanKeFile() throws Exception {
        Path folder = Files.createTempDirectory("test-antrean");
        Path file = folder.resolve("antrean.txt");

        AntreanKirim antrean = new AntreanKirim();
        antrean.tambahAntrean(buatTransaksiLunas());

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        penyimpanan.simpan(antrean);

        assertTrue(Files.exists(file));
        assertEquals(1, Files.readAllLines(file).size());
    }

    @Test
    public void testMembuatFolderOtomatis() throws Exception {
        Path folder = Files.createTempDirectory("test-folder");
        Path folderBaru = folder.resolve("data/antrean");
        Path file = folderBaru.resolve("antrean.txt");

        AntreanKirim antrean = new AntreanKirim();
        antrean.tambahAntrean(buatTransaksiLunas());

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        penyimpanan.simpan(antrean);

        assertTrue(Files.exists(folderBaru));
        assertTrue(Files.exists(file));
    }

    @Test
    public void testMemuatAntreanDariFile() throws Exception {
        Path folder = Files.createTempDirectory("test-muat");
        Path file = folder.resolve("antrean.txt");

        AntreanKirim antreanAwal = new AntreanKirim();
        antreanAwal.tambahAntrean(buatTransaksiLunas());

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        penyimpanan.simpan(antreanAwal);

        AntreanKirim antreanBaru = new AntreanKirim();
        penyimpanan.muat(antreanBaru);

        assertEquals(1, antreanBaru.jumlahAntrean());
    }

    @Test
    public void testDataTransaksiTetapSamaSetelahDimuat()
            throws Exception {

        Path folder = Files.createTempDirectory("test-data");
        Path file = folder.resolve("antrean.txt");

        Transaksi transaksiAwal = buatTransaksiLunas();

        AntreanKirim antreanAwal = new AntreanKirim();
        antreanAwal.tambahAntrean(transaksiAwal);

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        penyimpanan.simpan(antreanAwal);

        AntreanKirim antreanBaru = new AntreanKirim();
        penyimpanan.muat(antreanBaru);

        Transaksi transaksiHasil =
                antreanBaru.ambilAntrean().get(0);

        assertEquals(
                transaksiAwal.getNomorTransaksi(),
                transaksiHasil.getNomorTransaksi()
        );

        assertEquals(
                transaksiAwal.getKunciUnik(),
                transaksiHasil.getKunciUnik()
        );

        assertEquals(
                transaksiAwal.getKasir(),
                transaksiHasil.getKasir()
        );

        assertEquals(
                transaksiAwal.getTotal(),
                transaksiHasil.getTotal()
        );

        assertEquals(
                1,
                transaksiHasil.getDaftarDetail().size()
        );
    }

    @Test
    public void testMemuatAntreanTidakMenggandakanTransaksi()
            throws Exception {

        Path folder = Files.createTempDirectory("test-duplikat");
        Path file = folder.resolve("antrean.txt");

        AntreanKirim antreanAwal = new AntreanKirim();
        antreanAwal.tambahAntrean(buatTransaksiLunas());

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        penyimpanan.simpan(antreanAwal);

        AntreanKirim antreanBaru = new AntreanKirim();

        penyimpanan.muat(antreanBaru);
        penyimpanan.muat(antreanBaru);

        assertEquals(1, antreanBaru.jumlahAntrean());
    }

    @Test
    public void testFileBelumAdaTidakMenyebabkanError()
            throws Exception {

        Path folder = Files.createTempDirectory("test-file-kosong");
        Path file = folder.resolve("belum-ada.txt");

        PenyimpananAntrean penyimpanan =
                new PenyimpananAntrean(file.toString());

        AntreanKirim antrean = new AntreanKirim();

        penyimpanan.muat(antrean);

        assertEquals(0, antrean.jumlahAntrean());
        assertTrue(antrean.isKosong());
    }
}
