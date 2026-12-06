
package pos.sinarmart.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import pos.sinarmart.model.Barang;
import pos.sinarmart.service.DataBarang;

public class PenyimpananData {

    private final String lokasiFile;

    public PenyimpananData(String lokasiFile) {
        this.lokasiFile = lokasiFile;
    }

    public void simpanBarang(DataBarang dataBarang) throws IOException {
        File file = new File(lokasiFile);
        File folder = file.getParentFile();

        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file))) {

            List<Barang> daftar = dataBarang.ambilSemuaBarang();

            for (Barang barang : daftar) {
                writer.write(
                        barang.getKode() + "|" +
                        barang.getNama() + "|" +
                        barang.getKategori() + "|" +
                        barang.getSatuan() + "|" +
                        barang.getHargaBeli() + "|" +
                        barang.getHargaJual() + "|" +
                        barang.getStok() + "|" +
                        barang.getStokMinimum() + "|" +
                        barang.isAktif()
                );

                writer.newLine();
            }
        }
    }

    public void muatBarang(DataBarang dataBarang) throws IOException {
        File file = new File(lokasiFile);

        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(
                new FileReader(file))) {

            String baris;

            while ((baris = reader.readLine()) != null) {
                String[] data = baris.split("\\|", -1);

                if (data.length != 9) {
                    continue;
                }

                Barang barang = new Barang(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        new BigDecimal(data[4]),
                        new BigDecimal(data[5]),
                        Integer.parseInt(data[6]),
                        Integer.parseInt(data[7])
                );

                barang.setAktif(Boolean.parseBoolean(data[8]));

                if (dataBarang.cariBarang(data[0]) == null) {
                    dataBarang.tambahBarang(barang);
                }
            }
        }
    }
}
