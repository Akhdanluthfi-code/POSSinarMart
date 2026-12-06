
package pos.sinarmart.service;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.List;

import pos.sinarmart.model.Barang;

public class DataBarangTest {

    private Barang buatBarang(
            String kode, String nama, int stok) {

        return new Barang(
                kode,
                nama,
                "Makanan",
                "pcs",
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                stok,
                5
        );
    }

    @Test
    public void testTambahBarang() {
        DataBarang data = new DataBarang();

        data.tambahBarang(
                buatBarang("B001", "Indomie", 20)
        );

        assertEquals(1, data.jumlahBarang());
    }

    @Test
    public void testTambahBarangDuplikat() {
        DataBarang data = new DataBarang();

        data.tambahBarang(
                buatBarang("B001", "Indomie", 20)
        );

        try {
            data.tambahBarang(
                    buatBarang("b001", "Indomie Goreng", 10)
            );
            fail("Seharusnya kode duplikat ditolak.");
        } catch (IllegalArgumentException e) {
            assertEquals(
                    "Kode barang sudah digunakan.",
                    e.getMessage()
            );
        }
    }

    @Test
    public void testTambahBarangNull() {
        DataBarang data = new DataBarang();

        try {
            data.tambahBarang(null);
            fail("Seharusnya data null ditolak.");
        } catch (IllegalArgumentException e) {
            assertEquals(
                    "Data barang tidak boleh kosong.",
                    e.getMessage()
            );
        }
    }

    @Test
    public void testCariBarang() {
        DataBarang data = new DataBarang();

        Barang barang = buatBarang("B001", "Indomie", 20);
        data.tambahBarang(barang);

        assertEquals(barang, data.cariBarang("b001"));
    }

    @Test
    public void testCariNamaBarang() {
        DataBarang data = new DataBarang();

        data.tambahBarang(
                buatBarang("B001", "Indomie Goreng", 20)
        );
        data.tambahBarang(
                buatBarang("B002", "Indomie Kuah", 15)
        );
        data.tambahBarang(
                buatBarang("B003", "Aqua", 30)
        );

        List<Barang> hasil = data.cariNamaBarang("indomie");

        assertEquals(2, hasil.size());
    }

    @Test
    public void testHapusBarang() {
        DataBarang data = new DataBarang();

        data.tambahBarang(
                buatBarang("B001", "Indomie", 20)
        );

        assertTrue(data.hapusBarang("b001"));
        assertEquals(0, data.jumlahBarang());
        assertFalse(data.hapusBarang("B001"));
    }
}
