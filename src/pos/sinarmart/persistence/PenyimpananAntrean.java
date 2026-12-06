
package pos.sinarmart.persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import pos.sinarmart.model.Barang;
import pos.sinarmart.model.DetailTransaksi;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.service.AntreanKirim;

public class PenyimpananAntrean {

    private Path lokasiFile;

    public PenyimpananAntrean(String lokasiFile) {
        this.lokasiFile = Paths.get(lokasiFile);
    }

    public void simpan(AntreanKirim antrean) throws IOException {
        Path folder = lokasiFile.getParent();

        if (folder != null) {
            Files.createDirectories(folder);
        }

        List<String> data = new ArrayList<>();

        for (Transaksi transaksi : antrean.ambilAntrean()) {

            StringBuilder baris = new StringBuilder();

            baris.append("T|");
            baris.append(encode(transaksi.getNomorTransaksi())).append("|");
            baris.append(encode(transaksi.getKunciUnik())).append("|");
            baris.append(transaksi.getTanggal()).append("|");
            baris.append(encode(transaksi.getKasir())).append("|");
            baris.append(transaksi.getSubtotal()).append("|");
            baris.append(transaksi.getDiskon()).append("|");
            baris.append(transaksi.getTotal()).append("|");
            baris.append(transaksi.isLunas()).append("|");
            baris.append(transaksi.getDaftarDetail().size());

            for (DetailTransaksi detail : transaksi.getDaftarDetail()) {

                Barang barang = detail.getBarang();

                String isiDetail =
                        encode(barang.getKode()) + ","
                        + encode(barang.getNama()) + ","
                        + encode(barang.getKategori()) + ","
                        + encode(barang.getSatuan()) + ","
                        + barang.getHargaBeli() + ","
                        + barang.getHargaJual() + ","
                        + barang.getStok() + ","
                        + barang.getStokMinimum() + ","
                        + barang.isAktif() + ","
                        + detail.getJumlah() + ","
                        + detail.getHargaSatuan();

                String detailEncode = Base64.getEncoder().encodeToString(
                        isiDetail.getBytes(StandardCharsets.UTF_8)
                );

                baris.append("|").append(detailEncode);
            }

            data.add(baris.toString());
        }

        Files.write(lokasiFile, data, StandardCharsets.UTF_8);
    }

    public void muat(AntreanKirim antrean) throws IOException {

        if (!Files.exists(lokasiFile)) {
            return;
        }

        List<String> data = Files.readAllLines(
                lokasiFile, StandardCharsets.UTF_8
        );

        for (String baris : data) {

            if (baris.trim().isEmpty()) {
                continue;
            }

            try {
                String[] bagian = baris.split("\\|", -1);

                String nomor = decode(bagian[1]);
                String kunci = decode(bagian[2]);
                LocalDateTime tanggal = LocalDateTime.parse(bagian[3]);
                String kasir = decode(bagian[4]);

                BigDecimal subtotal = new BigDecimal(bagian[5]);
                BigDecimal diskon = new BigDecimal(bagian[6]);
                BigDecimal total = new BigDecimal(bagian[7]);

                boolean lunas = Boolean.parseBoolean(bagian[8]);
                int jumlahDetail = Integer.parseInt(bagian[9]);

                List<DetailTransaksi> daftarDetail = new ArrayList<>();

                for (int i = 0; i < jumlahDetail; i++) {

                    String isiDetail = new String(
                            Base64.getDecoder().decode(bagian[10 + i]),
                            StandardCharsets.UTF_8
                    );

                    String[] d = isiDetail.split(",", -1);

                    Barang barang = new Barang(
                            decode(d[0]),
                            decode(d[1]),
                            decode(d[2]),
                            decode(d[3]),
                            new BigDecimal(d[4]),
                            new BigDecimal(d[5]),
                            Integer.parseInt(d[6]),
                            Integer.parseInt(d[7])
                    );

                    barang.setAktif(Boolean.parseBoolean(d[8]));

                    DetailTransaksi detail = new DetailTransaksi(
                            barang,
                            Integer.parseInt(d[9]),
                            new BigDecimal(d[10])
                    );

                    daftarDetail.add(detail);
                }

                Transaksi transaksi = Transaksi.pulihkan(
                        nomor,
                        kunci,
                        tanggal,
                        kasir,
                        daftarDetail,
                        subtotal,
                        diskon,
                        total,
                        lunas
                );

                antrean.tambahAntrean(transaksi);

            } catch (Exception e) {
                throw new IOException(
                        "Gagal membaca data antrean: " + e.getMessage(), e
                );
            }
        }
    }

    private String encode(String teks) {
        if (teks == null) {
            teks = "";
        }

        return Base64.getEncoder().encodeToString(
                teks.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String decode(String teks) {
        return new String(
                Base64.getDecoder().decode(teks),
                StandardCharsets.UTF_8
        );
    }
}
