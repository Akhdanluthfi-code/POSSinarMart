
package pos.sinarmart.service;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Transaksi;

public class LayananServerTest {

    private Transaksi buatTransaksiLunas() {
        Barang barang = new Barang(
                "B001",
                "Indomie",
                "Makanan",
                "pcs",
                new BigDecimal("2000"),
                new BigDecimal("3000"),
                20,
                5
        );

        Transaksi transaksi = new Transaksi("Andi");
        transaksi.tambahBarang(barang, 1);
        transaksi.lunasi();

        return transaksi;
    }

    @Test
    public void testServerAwalnyaOnline() {
        LayananServer server = new LayananServer();

        assertTrue(server.isOnline());
    }

    @Test
    public void testMengubahStatusServer() {
        LayananServer server = new LayananServer();

        server.setOnline(false);
        assertFalse(server.isOnline());

        server.setOnline(true);
        assertTrue(server.isOnline());
    }

    @Test
    public void testMenolakTransaksiSaatOffline() {
        LayananServer server = new LayananServer();
        server.setOnline(false);

        Transaksi transaksi = buatTransaksiLunas();

        assertFalse(server.terimaTransaksi(transaksi));
        assertEquals(0, server.jumlahTransaksi());
    }

    @Test
    public void testMenolakTransaksiNull() {
        LayananServer server = new LayananServer();

        assertFalse(server.terimaTransaksi(null));
        assertEquals(0, server.jumlahTransaksi());
    }

    @Test
    public void testMenerimaTransaksiLunas() {
        LayananServer server = new LayananServer();
        Transaksi transaksi = buatTransaksiLunas();

        assertTrue(transaksi.isLunas());
        assertTrue(server.terimaTransaksi(transaksi));

        assertEquals(1, server.jumlahTransaksi());
        assertTrue(server.sudahDiterima(
                transaksi.getKunciUnik()
        ));
    }

    @Test
    public void testTransaksiTidakDisimpanDuaKali() {
        LayananServer server = new LayananServer();
        Transaksi transaksi = buatTransaksiLunas();

        assertTrue(server.terimaTransaksi(transaksi));
        assertTrue(server.terimaTransaksi(transaksi));

        assertEquals(1, server.jumlahTransaksi());
        assertEquals(1, server.ambilSemuaTransaksi().size());
    }
    
    @Test
    public void testResponsServerHilangDanKirimUlang() {
        LayananServer server = new LayananServer();
        Transaksi transaksi = buatTransaksiLunas();

        server.setSimulasiResponsHilang(true);

        assertFalse(server.terimaTransaksi(transaksi));

        assertTrue(server.sudahDiterima(
                transaksi.getKunciUnik()
        ));

        assertEquals(1, server.jumlahTransaksi());

        assertTrue(server.terimaTransaksi(transaksi));

        assertEquals(1, server.jumlahTransaksi());
        assertEquals(1, server.ambilSemuaTransaksi().size());
    }
}
