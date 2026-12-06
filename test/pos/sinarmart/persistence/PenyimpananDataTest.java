
package pos.sinarmart.persistence;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;
import static org.junit.Assert.*;

import pos.sinarmart.model.Barang;
import pos.sinarmart.service.DataBarang;

public class PenyimpananDataTest {

    private Barang buatBarang() {
        return new Barang(
                "BRG801",
                "Kopi Susu",
                "Minuman",
                "Botol",
                new BigDecimal("5000"),
                new BigDecimal("8000"),
                30,
                5
        );
    }

    @Test
    public void testMenyimpanBarangKeFile() throws Exception {
        Path folder = Files.createTempDirectory("test-barang");
        Path file = folder.resolve("barang.txt");

        DataBarang dataBarang = new DataBarang();
        dataBarang.tambahBarang(buatBarang());

        PenyimpananData penyimpanan =
                new PenyimpananData(file.toString());

        penyimpanan.simpanBarang(dataBarang);

        assertTrue(Files.exists(file));
        assertEquals(1, Files.readAllLines(file).size());
    }

    @Test
public void testMembuatFolderOtomatis() throws Exception {
    Path folder = Files.createTempDirectory("test-folder-barang");
    Path folderBaru = folder.resolve("data/produk");
    Path file = folderBaru.resolve("barang.txt");

    DataBarang dataBarang = new DataBarang();
    dataBarang.tambahBarang(buatBarang());

    PenyimpananData penyimpanan =
            new PenyimpananData(file.toString());

    penyimpanan.simpanBarang(dataBarang);

    assertTrue(folderBaru.toFile().exists());
    assertTrue(file.toFile().exists());
}

    @Test
    public void testMemuatBarangDariFile() throws Exception {
        Path folder = Files.createTempDirectory("test-muat-barang");
        Path file = folder.resolve("barang.txt");

        DataBarang dataAwal = new DataBarang();
        dataAwal.tambahBarang(buatBarang());

        PenyimpananData penyimpanan =
                new PenyimpananData(file.toString());

        penyimpanan.simpanBarang(dataAwal);

        DataBarang dataBaru = new DataBarang();
        penyimpanan.muatBarang(dataBaru);

        assertEquals(1, dataBaru.ambilSemuaBarang().size());
        assertNotNull(dataBaru.cariBarang("BRG801"));
    }

    @Test
    public void testAtributBarangTetapSama() throws Exception {
        Path folder = Files.createTempDirectory("test-atribut-barang");
        Path file = folder.resolve("barang.txt");

        Barang barangAwal = buatBarang();
        barangAwal.setAktif(false);

        DataBarang dataAwal = new DataBarang();
        dataAwal.tambahBarang(barangAwal);

        PenyimpananData penyimpanan =
                new PenyimpananData(file.toString());

        penyimpanan.simpanBarang(dataAwal);

        DataBarang dataBaru = new DataBarang();
        penyimpanan.muatBarang(dataBaru);

        Barang hasil = dataBaru.cariBarang("BRG801");

        assertNotNull(hasil);
        assertEquals("Kopi Susu", hasil.getNama());
        assertEquals("Minuman", hasil.getKategori());
        assertEquals("Botol", hasil.getSatuan());
        assertEquals(new BigDecimal("5000"), hasil.getHargaBeli());
        assertEquals(new BigDecimal("8000"), hasil.getHargaJual());
        assertEquals(30, hasil.getStok());
        assertEquals(5, hasil.getStokMinimum());
        assertFalse(hasil.isAktif());
    }

    @Test
    public void testBarangTidakDimuatDuaKali() throws Exception {
        Path folder = Files.createTempDirectory("test-duplikat-barang");
        Path file = folder.resolve("barang.txt");

        DataBarang dataAwal = new DataBarang();
        dataAwal.tambahBarang(buatBarang());

        PenyimpananData penyimpanan =
                new PenyimpananData(file.toString());

        penyimpanan.simpanBarang(dataAwal);

        DataBarang dataBaru = new DataBarang();

        penyimpanan.muatBarang(dataBaru);
        penyimpanan.muatBarang(dataBaru);

        assertEquals(1, dataBaru.ambilSemuaBarang().size());
    }

    @Test
    public void testFileBelumAdaTidakMenyebabkanError()
            throws Exception {

        Path folder = Files.createTempDirectory("test-file-barang-kosong");
        Path file = folder.resolve("belum-ada.txt");

        PenyimpananData penyimpanan =
                new PenyimpananData(file.toString());

        DataBarang dataBarang = new DataBarang();

        penyimpanan.muatBarang(dataBarang);

        assertEquals(0, dataBarang.ambilSemuaBarang().size());
    }
}
