
package pos.sinarmart.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Struk {

    private Transaksi transaksi;
    private String namaToko;
    private String alamatToko;
    private String namaKasir;

    public Struk(Transaksi transaksi, String namaToko,
                 String alamatToko, String namaKasir) {

        if (transaksi == null) {
            throw new IllegalArgumentException(
                    "Transaksi tidak boleh kosong."
            );
        }

        this.transaksi = transaksi;
        this.namaToko = namaToko;
        this.alamatToko = alamatToko;
        this.namaKasir = namaKasir;
    }

    public String buatStruk() {
        StringBuilder hasil = new StringBuilder();

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(
                new Locale("id", "ID")
        );

        DateTimeFormatter formatTanggal =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        hasil.append("================================\n");
        hasil.append("         ").append(namaToko).append("\n");
        hasil.append("       ").append(alamatToko).append("\n");
        hasil.append("================================\n");
        hasil.append("No. Transaksi : ")
                .append(transaksi.getNomorTransaksi()).append("\n");
        hasil.append("Tanggal       : ")
                .append(transaksi.getTanggal().format(formatTanggal))
                .append("\n");
        hasil.append("Kasir         : ").append(namaKasir).append("\n");
        hasil.append("--------------------------------\n");

        for (DetailTransaksi detail : transaksi.getDaftarDetail()) {
            BigDecimal subtotal = detail.hitungSubtotal();

            hasil.append(detail.getBarang().getNama()).append("\n");
            hasil.append(detail.getJumlah())
                    .append(" x ")
                    .append(rupiah.format(detail.getHargaSatuan()))
                    .append(" = ")
                    .append(rupiah.format(subtotal))
                    .append("\n");
        }

        hasil.append("--------------------------------\n");
        hasil.append("Subtotal : ")
                .append(rupiah.format(transaksi.getSubtotal())).append("\n");
        hasil.append("Diskon   : ")
                .append(rupiah.format(transaksi.getDiskon())).append("\n");
        hasil.append("Total    : ")
                .append(rupiah.format(transaksi.getTotal())).append("\n");
        hasil.append("================================\n");
        hasil.append("     Terima kasih telah berbelanja!\n");
        hasil.append("================================\n");

        return hasil.toString();
    }

    public String pratinjauStruk() {
        return buatStruk();
    }

    public void simpanStrukTXT(String lokasiFolder) throws IOException {
        File folder = new File(lokasiFolder);

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Folder struk tidak dapat dibuat.");
        }

        String namaFile = transaksi.getNomorTransaksi() + ".txt";
        File file = new File(folder, namaFile);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(buatStruk());
        }
    }
}
