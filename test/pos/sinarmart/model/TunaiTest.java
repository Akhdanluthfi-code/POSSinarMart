
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class TunaiTest {

    private Barang buatBarang() {
        return new Barang(
                "BRG201",
                "Indomie",
                "Makanan",
                "Bungkus",
                new BigDecimal("2000"),
                new BigDecimal("5000"),
                20,
                5
        );
    }

    private Transaksi buatTransaksi(Barang barang) {
        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);
        return transaksi;
    }

    @Test
    public void testMembuatPembayaranTunai() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("15000")
        );

        assertEquals(
                new BigDecimal("15000"),
                tunai.getUangDiterima()
        );
        assertEquals(
                BigDecimal.ZERO,
                tunai.getKembalian()
        );
        assertFalse(tunai.isStatusLunas());
    }

    @Test
    public void testValidasiPembayaranCukup() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("15000")
        );

        assertTrue(tunai.validasiPembayaran());
    }

    @Test
    public void testValidasiPembayaranTidakCukup() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("5000")
        );

        assertFalse(tunai.validasiPembayaran());
    }

    @Test
    public void testProsesPembayaranDanKembalian() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("15000")
        );

        tunai.prosesPembayaran();

        assertTrue(tunai.isStatusLunas());
        assertTrue(transaksi.isLunas());

        assertEquals(
                new BigDecimal("5000"),
                tunai.getKembalian()
        );

        assertEquals(
                new BigDecimal("15000"),
                tunai.getNominalBayar()
        );

        assertEquals(18, barang.getStok());
    }

    @Test
    public void testPembayaranDenganUangPas() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("10000")
        );

        tunai.prosesPembayaran();

        assertEquals(
                BigDecimal.ZERO,
                tunai.hitungKembalian()
        );

        assertTrue(tunai.isStatusLunas());
        assertEquals(18, barang.getStok());
    }

    @Test
    public void testPembayaranDitolakJikaUangKurang() {
        Barang barang = buatBarang();
        Transaksi transaksi = buatTransaksi(barang);

        Tunai tunai = new Tunai(
                transaksi,
                new BigDecimal("5000")
        );

        try {
            tunai.prosesPembayaran();
            fail("Pembayaran dengan uang kurang harus ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        assertFalse(transaksi.isLunas());
        assertFalse(tunai.isStatusLunas());
        assertEquals(20, barang.getStok());
    }
}
