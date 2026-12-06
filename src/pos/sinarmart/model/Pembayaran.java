
package pos.sinarmart.model;

import java.math.BigDecimal;

public abstract class Pembayaran {

    protected Transaksi transaksi;
    protected BigDecimal nominalBayar;
    protected boolean statusLunas;

    public Pembayaran(Transaksi transaksi, BigDecimal nominalBayar) {
        if (transaksi == null) {
            throw new IllegalArgumentException(
                    "Transaksi tidak boleh kosong."
            );
        }

        if (nominalBayar == null || nominalBayar.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Nominal pembayaran tidak valid."
            );
        }

        this.transaksi = transaksi;
        this.nominalBayar = nominalBayar;
        this.statusLunas = false;
    }

    public abstract boolean validasiPembayaran();

    public abstract void prosesPembayaran();

    public BigDecimal getNominalBayar() {
        return nominalBayar;
    }

    public boolean isStatusLunas() {
        return statusLunas;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }
}
