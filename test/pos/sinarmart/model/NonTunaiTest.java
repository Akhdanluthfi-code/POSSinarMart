
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class NonTunaiTest {

    private Barang buatBarang() {
        return new Barang(
                "BRG301",
                "Air Mineral",
                "Minuman",
                "Botol",
                new BigDecimal("2000"),
                new BigDecimal("5000"),
                20,
                5
        );
    }

    private Transaksi buatTransaksi() {
        Barang barang = buatBarang();

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);

        return transaksi;
    }

    @Test
    public void testMembuatPembayaranNonTunai() {
        Transaksi transaksi = buatTransaksi();

        NonTunai pembayaran = new NonTunai(
                transaksi,
                "QRIS",
                "BUKTI001"
        );

        assertEquals("QRIS", pembayaran.getMetode());
        assertEquals("BUKTI001", pembayaran.getBuktiPembayaran());
        assertFalse(pembayaran.isDikonfirmasi());
        assertFalse(pembayaran.isStatusLunas());
    }

    @Test
    public void testMetodeKosongDitolak() {
        Transaksi transaksi = buatTransaksi();

        try {
            new NonTunai(transaksi, "", "BUKTI001");
            fail("Metode kosong seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testValidasiSebelumKonfirmasi() {
        Transaksi transaksi = buatTransaksi();

        NonTunai pembayaran = new NonTunai(
                transaksi,
                "QRIS",
                "BUKTI001"
        );

        assertFalse(pembayaran.validasiPembayaran());
    }

    @Test
    public void testKonfirmasiPembayaran() {
        Transaksi transaksi = buatTransaksi();

        NonTunai pembayaran = new NonTunai(
                transaksi,
                "Transfer",
                "BUKTI002"
        );

        pembayaran.konfirmasiPembayaran();

        assertTrue(pembayaran.isDikonfirmasi());
        assertTrue(pembayaran.validasiPembayaran());
    }

    @Test
    public void testProsesPembayaranBerhasil() {
        Barang barang = buatBarang();

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);

        NonTunai pembayaran = new NonTunai(
                transaksi,
                "QRIS",
                "BUKTI003"
        );

        pembayaran.konfirmasiPembayaran();
        pembayaran.prosesPembayaran();

        assertTrue(transaksi.isLunas());
        assertTrue(pembayaran.isStatusLunas());

        assertEquals(
                new BigDecimal("10000"),
                pembayaran.getNominalBayar()
        );

        assertEquals(18, barang.getStok());
    }

    @Test
    public void testPembayaranTanpaBuktiDitolak() {
        Barang barang = buatBarang();

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 2);

        NonTunai pembayaran = new NonTunai(
                transaksi,
                "QRIS",
                " "
        );

        pembayaran.konfirmasiPembayaran();

        try {
            pembayaran.prosesPembayaran();
            fail("Pembayaran tanpa bukti harus ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        assertFalse(transaksi.isLunas());
        assertFalse(pembayaran.isStatusLunas());
        assertEquals(20, barang.getStok());
    }
}
