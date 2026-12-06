
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class TransaksiTest {

    private Barang buatBarang(
            String kode,
            String nama,
            String harga,
            int stok) {

        return new Barang(
                kode,
                nama,
                "Makanan",
                "Buah",
                new BigDecimal("1000"),
                new BigDecimal(harga),
                stok,
                5
        );
    }

    @Test
    public void testMembuatTransaksi() {
        Transaksi transaksi = new Transaksi("Andi");

        assertEquals("Andi", transaksi.getKasir());
        assertNotNull(transaksi.getNomorTransaksi());
        assertNotNull(transaksi.getKunciUnik());
        assertNotNull(transaksi.getTanggal());
        assertFalse(transaksi.isLunas());
        assertEquals(BigDecimal.ZERO, transaksi.getTotal());
    }

    @Test
    public void testTambahBarangDanSubtotal() {
        Barang barang = buatBarang(
                "BRG101", "Indomie", "3000", 50
        );

        Transaksi transaksi = new Transaksi("Andi");

        transaksi.tambahBarang(barang, 3);

        assertEquals(1, transaksi.getDaftarDetail().size());
        assertEquals(
                new BigDecimal("9000"),
                transaksi.getSubtotal()
        );
        assertEquals(
                new BigDecimal("9000"),
                transaksi.getTotal()
        );
    }

    @Test
    public void testPerhitunganDiskon() {
        Barang barang = buatBarang(
                "BRG102", "Beras", "60000", 20
        );

        Transaksi transaksi = new Transaksi("Andi");

        transaksi.tambahBarang(barang, 2);

        assertEquals(
                new BigDecimal("120000"),
                transaksi.getSubtotal()
        );
        assertEquals(
                new BigDecimal("6000.00"),
                transaksi.getDiskon()
        );
        assertEquals(
                new BigDecimal("114000.00"),
                transaksi.getTotal()
        );
    }

    @Test
    public void testUbahDanHapusBarang() {
        Barang barang = buatBarang(
                "BRG103", "Air Mineral", "5000", 50
        );

        Transaksi transaksi = new Transaksi("Andi");

        transaksi.tambahBarang(barang, 2);
        transaksi.ubahJumlah("BRG103", 4);

        assertEquals(
                new BigDecimal("20000"),
                transaksi.getSubtotal()
        );

        transaksi.hapusBarang("BRG103");

        assertEquals(0, transaksi.getDaftarDetail().size());
        assertEquals(
                BigDecimal.ZERO,
                transaksi.getSubtotal()
        );
    }

    @Test
    public void testMenolakStokTidakMencukupi() {
        Barang barang = buatBarang(
                "BRG104", "Susu", "5000", 5
        );

        Transaksi transaksi = new Transaksi("Andi");

        try {
            transaksi.tambahBarang(barang, 10);
            fail("Seharusnya menolak jumlah melebihi stok.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        assertEquals(0, transaksi.getDaftarDetail().size());
        assertEquals(5, barang.getStok());
    }

    @Test
    public void testMelunasiTransaksi() {
        Barang barang = buatBarang(
                "BRG105", "Roti", "5000", 20
        );

        Transaksi transaksi = new Transaksi("Andi");

        transaksi.tambahBarang(barang, 3);
        transaksi.lunasi();

        assertTrue(transaksi.isLunas());
        assertEquals(17, barang.getStok());

        try {
            transaksi.lunasi();
            fail("Transaksi yang sudah lunas tidak boleh dilunasi lagi.");
        } catch (IllegalStateException e) {
            assertNotNull(e);
        }

        assertEquals(17, barang.getStok());
    }
    @Test
public void testMenolakTambahBarangSetelahLunas() {
    Barang barang1 = buatBarang(
            "BRG106", "Mie", "3000", 20
    );

    Barang barang2 = buatBarang(
            "BRG107", "Susu", "5000", 20
    );

    Transaksi transaksi = new Transaksi("Andi");

    transaksi.tambahBarang(barang1, 2);
    transaksi.lunasi();

    try {
        transaksi.tambahBarang(barang2, 1);
        fail("Seharusnya tidak boleh menambah barang setelah lunas.");
    } catch (IllegalStateException e) {
        assertNotNull(e);
    }

    assertEquals(1, transaksi.getDaftarDetail().size());
}
@Test
public void testMenolakHapusBarangSetelahLunas() {
    Barang barang = buatBarang(
            "BRG108", "Roti", "5000", 20
    );

    Transaksi transaksi = new Transaksi("Andi");

    transaksi.tambahBarang(barang, 2);
    transaksi.lunasi();

    try {
        transaksi.hapusBarang("BRG108");
        fail("Seharusnya tidak boleh menghapus barang setelah lunas.");
    } catch (IllegalStateException e) {
        assertNotNull(e);
    }

    assertEquals(1, transaksi.getDaftarDetail().size());
}
@Test
public void testMenolakUbahJumlahSetelahLunas() {
    Barang barang = buatBarang(
            "BRG109", "Air Mineral", "4000", 20
    );

    Transaksi transaksi = new Transaksi("Andi");

    transaksi.tambahBarang(barang, 2);
    transaksi.lunasi();

    try {
        transaksi.ubahJumlah("BRG109", 5);
        fail("Seharusnya tidak boleh mengubah jumlah setelah lunas.");
    } catch (IllegalStateException e) {
        assertNotNull(e);
    }

    assertEquals(
            2,
            transaksi.getDaftarDetail().get(0).getJumlah()
    );
}
}
