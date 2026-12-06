
package pos.sinarmart.model;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import org.junit.Test;
import static org.junit.Assert.*;

public class StrukTest {

    private Transaksi buatTransaksi() {
        Barang barang = new Barang(
                "BRG501",
                "Indomie Goreng",
                "Makanan",
                "Bungkus",
                new BigDecimal("2000"),
                new BigDecimal("5000"),
                20,
                5
        );

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);
        transaksi.lunasi();

        return transaksi;
    }

    private Struk buatObjekStruk() {
        return new Struk(
                buatTransaksi(),
                "SinarMart",
                "Jl. Merdeka No. 10",
                "Andi"
        );
    }

    @Test
    public void testMembuatStruk() {
        Struk struk = buatObjekStruk();

        String hasil = struk.buatStruk();

        assertTrue(hasil.contains("SinarMart"));
        assertTrue(hasil.contains("Jl. Merdeka No. 10"));
        assertTrue(hasil.contains("Andi"));
        assertTrue(hasil.contains("No. Transaksi"));
        assertTrue(hasil.contains("Tanggal"));
    }

    @Test
    public void testMenampilkanDetailBarang() {
        Struk struk = buatObjekStruk();

        String hasil = struk.buatStruk();

        assertTrue(hasil.contains("Indomie Goreng"));
        assertTrue(hasil.contains("2 x"));
    }

    @Test
    public void testMenampilkanTotalTransaksi() {
        Struk struk = buatObjekStruk();

        String hasil = struk.buatStruk();

        assertTrue(hasil.contains("Subtotal"));
        assertTrue(hasil.contains("Diskon"));
        assertTrue(hasil.contains("Total"));
        assertTrue(hasil.contains("Terima kasih"));
    }

    @Test
    public void testPratinjauStruk() {
        Struk struk = buatObjekStruk();

        assertEquals(
                struk.buatStruk(),
                struk.pratinjauStruk()
        );
    }

    @Test
    public void testMenyimpanStrukTXT() throws Exception {
        Struk struk = buatObjekStruk();

        File folder = Files.createTempDirectory(
                "pengujian-struk"
        ).toFile();

        File folderStruk = new File(folder, "struk");

        struk.simpanStrukTXT(folderStruk.getAbsolutePath());

        File file = new File(
                folderStruk,
                buatTransaksiNomor(struk) + ".txt"
        );

        assertTrue(folderStruk.exists());
        assertTrue(file.exists());

        String isi = new String(
                Files.readAllBytes(file.toPath())
        );

        assertTrue(isi.contains("SinarMart"));
        assertTrue(isi.contains("Indomie Goreng"));
    }

    private String buatTransaksiNomor(Struk struk) {
        return struk.buatStruk()
                .split("No. Transaksi : ")[1]
                .split("\\n")[0];
    }

    @Test(expected = IllegalArgumentException.class)
    public void testTransaksiTidakBolehKosong() {
        new Struk(
                null,
                "SinarMart",
                "Jl. Merdeka No. 10",
                "Andi"
        );
    }
}
