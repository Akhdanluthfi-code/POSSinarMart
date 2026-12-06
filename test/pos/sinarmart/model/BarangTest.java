
package pos.sinarmart.model;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class BarangTest {

    @Test
    public void testKurangiStok() {
        Barang barang = new Barang(
                "BRG001",
                "Mie Goreng",
                "Makanan",
                "Bungkus",
                new BigDecimal("2500"),
                new BigDecimal("3500"),
                50,
                5
        );

        barang.kurangiStok(5);

        assertEquals(45, barang.getStok());
    }
}
