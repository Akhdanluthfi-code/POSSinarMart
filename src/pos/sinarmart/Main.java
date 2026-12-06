
package pos.sinarmart;

import java.io.IOException;
import java.math.BigDecimal;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import pos.sinarmart.model.Barang;
import pos.sinarmart.model.Shift;
import pos.sinarmart.persistence.PenyimpananData;
import pos.sinarmart.service.DataBarang;
import pos.sinarmart.view.FormKasir;
import pos.sinarmart.view.FormShift;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            DataBarang dataBarang = new DataBarang();

            PenyimpananData penyimpanan = new PenyimpananData(
                    "data/barang.txt"
            );

            try {
                penyimpanan.muatBarang(dataBarang);

                if (dataBarang.jumlahBarang() == 0) {
                    tambahBarangContoh(dataBarang);
                    penyimpanan.simpanBarang(dataBarang);
                }

            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal memuat data barang: " + e.getMessage()
                );
                return;
            }

            FormShift formShift = new FormShift(null);
            formShift.setVisible(true);

            Shift shift = formShift.getShift();

            if (shift == null) {
                System.exit(0);
            }

            FormKasir formKasir = new FormKasir(dataBarang, shift);
            formKasir.setVisible(true);
        });
    }

    private static void tambahBarangContoh(DataBarang dataBarang) {

        dataBarang.tambahBarang(new Barang(
                "BRG001", "Mie Goreng", "Makanan", "Bungkus",
                new BigDecimal("2500"), new BigDecimal("3500"), 50, 5
        ));

        dataBarang.tambahBarang(new Barang(
                "BRG002", "Air Mineral", "Minuman", "Botol",
                new BigDecimal("2500"), new BigDecimal("4000"), 40, 5
        ));

        dataBarang.tambahBarang(new Barang(
                "BRG003", "Roti Cokelat", "Makanan", "Buah",
                new BigDecimal("3500"), new BigDecimal("5000"), 30, 5
        ));

        dataBarang.tambahBarang(new Barang(
                "BRG004", "Susu UHT", "Minuman", "Kotak",
                new BigDecimal("5000"), new BigDecimal("6500"), 25, 5
        ));

        dataBarang.tambahBarang(new Barang(
                "BRG005", "Sabun Mandi", "Perawatan", "Batang",
                new BigDecimal("3000"), new BigDecimal("4500"), 20, 5
        ));
    }
}
