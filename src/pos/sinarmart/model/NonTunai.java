
package pos.sinarmart.model;

public class NonTunai extends Pembayaran {

    private String metode;
    private String buktiPembayaran;
    private boolean dikonfirmasi;

    public NonTunai(Transaksi transaksi, String metode,
                    String buktiPembayaran) {

        super(transaksi, transaksi.getTotal());

        if (metode == null || metode.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Metode pembayaran harus dipilih."
            );
        }

        this.metode = metode;
        this.buktiPembayaran = buktiPembayaran;
        this.dikonfirmasi = false;
    }

    @Override
    public boolean validasiPembayaran() {
        return !transaksi.isLunas()
                && dikonfirmasi
                && buktiPembayaran != null
                && !buktiPembayaran.trim().isEmpty();
    }

    public void konfirmasiPembayaran() {
        if (transaksi.isLunas()) {
            throw new IllegalStateException(
                    "Transaksi sudah lunas."
            );
        }

        dikonfirmasi = true;
    }

    @Override
    public void prosesPembayaran() {
        if (!validasiPembayaran()) {
            throw new IllegalArgumentException(
                    "Pembayaran belum dikonfirmasi atau bukti belum tersedia."
            );
        }

        transaksi.lunasi();
        statusLunas = true;
        nominalBayar = transaksi.getTotal();
    }

    public String getMetode() {
        return metode;
    }

    public String getBuktiPembayaran() {
        return buktiPembayaran;
    }

    public boolean isDikonfirmasi() {
        return dikonfirmasi;
    }
}
