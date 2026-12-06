
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class DetailTransaksiTest {

    @Test
    public void testMembuatDetailTransaksi() {
        Barang barang = new Barang(
                "BRG001",
                "Indomie",
                "Makanan",
                "Bungkus",
                new BigDecimal("2500"),
                new BigDecimal("3000"),
                50,
                5
        );

        DetailTransaksi detail = new DetailTransaksi(barang, 2);

        assertEquals(barang, detail.getBarang());
        assertEquals(2, detail.getJumlah());
        assertEquals(
                new BigDecimal("3000"),
                detail.getHargaSatuan()
        );
    }

    @Test
    public void testHitungSubtotal() {
        Barang barang = new Barang(
                "BRG002",
                "Air Mineral",
                "Minuman",
                "Botol",
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                20,
                5
        );

        DetailTransaksi detail = new DetailTransaksi(barang, 3);

        assertEquals(
                new BigDecimal("9000"),
                detail.hitungSubtotal()
        );
    }

    @Test
    public void testUbahJumlah() {
        Barang barang = new Barang(
                "BRG003",
                "Roti",
                "Makanan",
                "Buah",
                new BigDecimal("3000"),
                new BigDecimal("5000"),
                20,
                5
        );

        DetailTransaksi detail = new DetailTransaksi(barang, 2);

        detail.ubahJumlah(4);

        assertEquals(4, detail.getJumlah());
        assertEquals(
                new BigDecimal("20000"),
                detail.getSubtotal()
        );
    }

    @Test
    public void testJumlahTidakValid() {
        Barang barang = new Barang(
                "BRG004",
                "Susu",
                "Minuman",
                "Kotak",
                new BigDecimal("4000"),
                new BigDecimal("6000"),
                10,
                3
        );

        try {
            new DetailTransaksi(barang, 0);
            fail("Seharusnya menolak jumlah nol.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        DetailTransaksi detail = new DetailTransaksi(barang, 2);

        try {
            detail.ubahJumlah(-1);
            fail("Seharusnya menolak jumlah negatif.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        assertEquals(2, detail.getJumlah());
    }

    @Test
    public void testMemulihkanDetailTransaksi() {
        Barang barang = new Barang(
                "BRG005",
                "Kopi",
                "Minuman",
                "Sachet",
                new BigDecimal("1000"),
                new BigDecimal("1500"),
                30,
                5
        );

        DetailTransaksi detail = new DetailTransaksi(
                barang,
                4,
                new BigDecimal("1200")
        );

        assertEquals(4, detail.getJumlah());
        assertEquals(
                new BigDecimal("1200"),
                detail.getHargaSatuan()
        );
        assertEquals(
                new BigDecimal("4800"),
                detail.getSubtotal()
        );
    }

    @Test
    public void testHargaSatuanNegatif() {
        Barang barang = new Barang(
                "BRG006",
                "Teh Botol",
                "Minuman",
                "Botol",
                new BigDecimal("3000"),
                new BigDecimal("5000"),
                20,
                5
        );

        try {
            new DetailTransaksi(
                    barang,
                    2,
                    new BigDecimal("-1000")
            );
            fail("Seharusnya menolak harga negatif.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }
}
