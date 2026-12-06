
package pos.sinarmart.model;

import java.math.BigDecimal;

public class RiwayatTransaksi {

    public static final String MENUNGGU_KIRIM = "Menunggu Kirim";
    public static final String TERKIRIM = "Terkirim";

    private String nomorTransaksi;
    private String kunciUnik;
    private String kasir;
    private BigDecimal total;
    private String status;

    public RiwayatTransaksi(
            Transaksi transaksi,
            String status) {

        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException(
                    "Hanya transaksi lunas yang dapat dicatat."
            );
        }

        this.nomorTransaksi = transaksi.getNomorTransaksi();
        this.kunciUnik = transaksi.getKunciUnik();
        this.kasir = transaksi.getKasir();
        this.total = transaksi.getTotal();

        setStatus(status);
    }

    public RiwayatTransaksi(
            String nomorTransaksi,
            String kunciUnik,
            String kasir,
            BigDecimal total,
            String status) {

        this.nomorTransaksi = nomorTransaksi;
        this.kunciUnik = kunciUnik;
        this.kasir = kasir;
        this.total = total;

        setStatus(status);
    }

    private void setStatus(String status) {
        if (!MENUNGGU_KIRIM.equals(status)
                && !TERKIRIM.equals(status)) {

            throw new IllegalArgumentException(
                    "Status riwayat tidak valid."
            );
        }

        this.status = status;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public String getKunciUnik() {
        return kunciUnik;
    }

    public String getKasir() {
        return kasir;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public void tandaiTerkirim() {
        status = TERKIRIM;
    }

    public boolean isTerkirim() {
        return TERKIRIM.equals(status);
    }
}
