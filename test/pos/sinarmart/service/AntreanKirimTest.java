
package pos.sinarmart.service;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Transaksi;

public class AntreanKirimTest {

    private Transaksi buatTransaksiLunas(String namaKasir) {
        Barang barang = new Barang(
                "BRG601",
                "Air Mineral",
                "Minuman",
                "Botol",
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                20,
                5
        );

        Transaksi transaksi = new Transaksi(namaKasir);
        transaksi.tambahBarang(barang, 2);
        transaksi.lunasi();

        return transaksi;
    }

    @Test
    public void testMenambahkanAntrean() {
        AntreanKirim antrean = new AntreanKirim();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        antrean.tambahAntrean(transaksi);

        assertEquals(1, antrean.jumlahAntrean());
        assertFalse(antrean.isKosong());
    }

    @Test
    public void testTransaksiTidakMasukDuaKali() {
        AntreanKirim antrean = new AntreanKirim();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        antrean.tambahAntrean(transaksi);
        antrean.tambahAntrean(transaksi);

        assertEquals(1, antrean.jumlahAntrean());
    }

    @Test
    public void testTransaksiBelumLunasDitolak() {
        AntreanKirim antrean = new AntreanKirim();

        Transaksi transaksi = new Transaksi("Andi");

        try {
            antrean.tambahAntrean(transaksi);
            fail("Transaksi belum lunas tidak boleh masuk antrean.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }

        assertEquals(0, antrean.jumlahAntrean());
    }

    @Test
    public void testAntreanTetapAdaSaatServerOffline() {
        AntreanKirim antrean = new AntreanKirim();
        LayananServer server = new LayananServer();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        antrean.tambahAntrean(transaksi);
        server.setOnline(false);

        antrean.kirimSemua(server);

        assertEquals(1, antrean.jumlahAntrean());
        assertEquals(0, server.jumlahTransaksi());
    }

    @Test
    public void testAntreanTerkirimSaatServerOnline() {
        AntreanKirim antrean = new AntreanKirim();
        LayananServer server = new LayananServer();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        antrean.tambahAntrean(transaksi);
        antrean.kirimSemua(server);

        assertEquals(0, antrean.jumlahAntrean());
        assertEquals(1, server.jumlahTransaksi());

        assertTrue(
                server.sudahDiterima(transaksi.getKunciUnik())
        );
    }

    @Test
    public void testServerTidakMenyimpanTransaksiDuaKali() {
        AntreanKirim antrean = new AntreanKirim();
        LayananServer server = new LayananServer();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        antrean.tambahAntrean(transaksi);

        antrean.kirimSemua(server);
        antrean.tambahAntrean(transaksi);
        antrean.kirimSemua(server);

        assertEquals(0, antrean.jumlahAntrean());
        assertEquals(1, server.jumlahTransaksi());
    }
}
