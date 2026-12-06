
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShiftTest {

    private Transaksi buatTransaksiLunas(String namaKasir) {
        Barang barang = new Barang(
                "BRG401",
                "Indomie",
                "Makanan",
                "Bungkus",
                new BigDecimal("2000"),
                new BigDecimal("5000"),
                20,
                5
        );

        Transaksi transaksi = new Transaksi(namaKasir);
        transaksi.tambahBarang(barang, 2);
        transaksi.lunasi();

        return transaksi;
    }

    @Test
    public void testMembukaShift() {
        Shift shift = new Shift(
                "KasirShiftTest1",
                new BigDecimal("100000")
        );

        shift.bukaShift();

        assertTrue(shift.isAktif());
        assertNotNull(shift.getIdShift());
        assertNotNull(shift.getWaktuBuka());
        assertEquals(
                new BigDecimal("100000"),
                shift.getModalAwal()
        );

        shift.tutupShift(new BigDecimal("100000"));
    }

    @Test
    public void testKasirTidakBolehMembukaDuaShift() {
        Shift shift1 = new Shift(
                "KasirShiftTest2",
                new BigDecimal("100000")
        );

        Shift shift2 = new Shift(
                "KasirShiftTest2",
                new BigDecimal("50000")
        );

        shift1.bukaShift();

        try {
            shift2.bukaShift();
            fail("Kasir tidak boleh memiliki dua shift aktif.");
        } catch (IllegalStateException e) {
            assertNotNull(e);
        }

        assertTrue(shift1.isAktif());
        assertFalse(shift2.isAktif());

        shift1.tutupShift(new BigDecimal("100000"));
    }

    @Test
    public void testTambahTransaksiLunas() {
        Shift shift = new Shift(
                "KasirShiftTest3",
                new BigDecimal("100000")
        );

        shift.bukaShift();

        Transaksi transaksi = buatTransaksiLunas("Andi");

        shift.tambahTransaksi(transaksi);

        assertEquals(1, shift.getDaftarTransaksi().size());
        assertEquals(
                new BigDecimal("10000"),
                shift.hitungTotalPenjualan()
        );

        shift.tutupShift(new BigDecimal("100000"));
    }

    @Test
    public void testMencatatPembayaran() {
        Shift shift = new Shift(
                "KasirShiftTest4",
                new BigDecimal("100000")
        );

        shift.bukaShift();

        shift.catatPembayaranTunai(
                new BigDecimal("50000")
        );

        shift.catatPembayaranNonTunai(
                new BigDecimal("75000")
        );

        assertEquals(
                new BigDecimal("50000"),
                shift.getTotalTunai()
        );

        assertEquals(
                new BigDecimal("75000"),
                shift.getTotalNonTunai()
        );

        shift.tutupShift(new BigDecimal("150000"));
    }

    @Test
    public void testMenghitungSelisihKas() {
        Shift shift = new Shift(
                "KasirShiftTest5",
                new BigDecimal("100000")
        );

        shift.bukaShift();

        shift.catatPembayaranTunai(
                new BigDecimal("50000")
        );

        BigDecimal selisih = shift.hitungSelisihKas(
                new BigDecimal("160000")
        );

        assertEquals(
                new BigDecimal("10000"),
                selisih
        );

        shift.tutupShift(new BigDecimal("160000"));
    }

    @Test
    public void testMenutupShift() {
        Shift shift = new Shift(
                "KasirShiftTest6",
                new BigDecimal("100000")
        );

        shift.bukaShift();

        shift.catatPembayaranTunai(
                new BigDecimal("50000")
        );

        shift.tutupShift(new BigDecimal("145000"));

        assertFalse(shift.isAktif());
        assertNotNull(shift.getWaktuTutup());

        assertEquals(
                new BigDecimal("145000"),
                shift.getUangFisik()
        );

        assertEquals(
                new BigDecimal("-5000"),
                shift.getSelisihKas()
        );
    }
}
