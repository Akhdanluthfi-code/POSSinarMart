
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class PembayaranTest {

    private Pembayaran buatPembayaran(
            Transaksi transaksi,
            BigDecimal nominal) {

        return new Pembayaran(transaksi, nominal) {

            @Override
            public boolean validasiPembayaran() {
                return true;
            }

            @Override
            public void prosesPembayaran() {
                statusLunas = true;
            }
        };
    }

    @Test
    public void testMembuatPembayaran() {
        Transaksi transaksi = new Transaksi("Andi");

        Pembayaran pembayaran = buatPembayaran(
                transaksi,
                new BigDecimal("50000")
        );

        assertNotNull(pembayaran);
    }

    @Test
    public void testNominalNolDiperbolehkan() {
        Transaksi transaksi = new Transaksi("Andi");

        Pembayaran pembayaran = buatPembayaran(
                transaksi,
                BigDecimal.ZERO
        );

        assertEquals(
                BigDecimal.ZERO,
                pembayaran.getNominalBayar()
        );
    }

    @Test
    public void testTransaksiTidakBolehNull() {
        try {
            buatPembayaran(null, new BigDecimal("50000"));
            fail("Transaksi null seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testNominalNullDitolak() {
        Transaksi transaksi = new Transaksi("Andi");

        try {
            buatPembayaran(transaksi, null);
            fail("Nominal null seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testNominalNegatifDitolak() {
        Transaksi transaksi = new Transaksi("Andi");

        try {
            buatPembayaran(
                    transaksi,
                    new BigDecimal("-1000")
            );
            fail("Nominal negatif seharusnya ditolak.");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testGetterDanStatusAwal() {
        Transaksi transaksi = new Transaksi("Andi");

        Pembayaran pembayaran = buatPembayaran(
                transaksi,
                new BigDecimal("75000")
        );

        assertEquals(transaksi, pembayaran.getTransaksi());
        assertEquals(
                new BigDecimal("75000"),
                pembayaran.getNominalBayar()
        );
        assertFalse(pembayaran.isStatusLunas());
    }
}
