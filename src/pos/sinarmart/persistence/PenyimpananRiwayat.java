
package pos.sinarmart.persistence;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import pos.sinarmart.model.RiwayatTransaksi;

public class PenyimpananRiwayat {

    private final Path lokasiFile;

    private final Map<String, RiwayatTransaksi> daftarRiwayat;

    public PenyimpananRiwayat(String lokasiFile) {
        this.lokasiFile = Paths.get(lokasiFile);
        this.daftarRiwayat = new LinkedHashMap<>();
    }

    public void tambah(RiwayatTransaksi riwayat) {

        if (riwayat == null) {
            throw new IllegalArgumentException(
                    "Riwayat tidak boleh kosong."
            );
        }

        String kunci = riwayat.getKunciUnik();

        daftarRiwayat.putIfAbsent(kunci, riwayat);
    }

    public void tandaiTerkirim(String kunciUnik) {

        RiwayatTransaksi riwayat =
                daftarRiwayat.get(kunciUnik);

        if (riwayat != null) {
            riwayat.tandaiTerkirim();
        }
    }

    public List<RiwayatTransaksi> ambilSemua() {
        return new ArrayList<>(daftarRiwayat.values());
    }

    public int jumlahRiwayat() {
        return daftarRiwayat.size();
    }

    public void simpan() throws IOException {

        Path folder = lokasiFile.getParent();

        if (folder != null) {
            Files.createDirectories(folder);
        }

        List<String> data = new ArrayList<>();

        for (RiwayatTransaksi riwayat : daftarRiwayat.values()) {

            String baris =
                    encode(riwayat.getNomorTransaksi()) + "|"
                    + encode(riwayat.getKunciUnik()) + "|"
                    + encode(riwayat.getKasir()) + "|"
                    + riwayat.getTotal().toPlainString() + "|"
                    + encode(riwayat.getStatus());

            data.add(baris);
        }

        Files.write(
                lokasiFile,
                data,
                StandardCharsets.UTF_8
        );
    }

    public void muat() throws IOException {

        if (!Files.exists(lokasiFile)) {
            return;
        }

        List<String> data = Files.readAllLines(
                lokasiFile,
                StandardCharsets.UTF_8
        );

        for (String baris : data) {

            if (baris.trim().isEmpty()) {
                continue;
            }

            try {
                String[] bagian = baris.split("\\|", -1);

                if (bagian.length != 5) {
                    throw new IllegalArgumentException(
                            "Format riwayat tidak valid."
                    );
                }

                String nomor = decode(bagian[0]);
                String kunci = decode(bagian[1]);
                String kasir = decode(bagian[2]);

                BigDecimal total = new BigDecimal(bagian[3]);

                String status = decode(bagian[4]);

                RiwayatTransaksi riwayat =
                        new RiwayatTransaksi(
                                nomor,
                                kunci,
                                kasir,
                                total,
                                status
                        );

                tambah(riwayat);

            } catch (Exception e) {
                throw new IOException(
                        "Gagal membaca data riwayat: "
                        + e.getMessage(),
                        e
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
