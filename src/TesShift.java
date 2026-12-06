
package pos.sinarmart;

import java.math.BigDecimal;
import pos.sinarmart.model.Shift;

public class TesShift {

    public static void main(String[] args) {

        // Pengujian pertama: uang sesuai
        Shift shift1 = new Shift("Andi", new BigDecimal("100000"));
        shift1.bukaShift();
        shift1.catatPembayaranTunai(new BigDecimal("50000"));
        shift1.catatPembayaranNonTunai(new BigDecimal("30000"));
        shift1.tutupShift(new BigDecimal("150000"));

        System.out.println("Pengujian 1 - Uang sesuai");
        System.out.println("Selisih: Rp" + shift1.getSelisihKas());

        // Pengujian kedua: uang lebih
        Shift shift2 = new Shift("Budi", new BigDecimal("100000"));
        shift2.bukaShift();
        shift2.catatPembayaranTunai(new BigDecimal("50000"));
        shift2.tutupShift(new BigDecimal("155000"));

        System.out.println("\nPengujian 2 - Uang lebih");
        System.out.println("Selisih: Rp" + shift2.getSelisihKas());

        // Pengujian ketiga: uang kurang
        Shift shift3 = new Shift("Citra", new BigDecimal("100000"));
        shift3.bukaShift();
        shift3.catatPembayaranTunai(new BigDecimal("50000"));
        shift3.tutupShift(new BigDecimal("145000"));

        System.out.println("\nPengujian 3 - Uang kurang");
        System.out.println("Selisih: Rp" + shift3.getSelisihKas());
    }
}
