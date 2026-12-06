
package pos.sinarmart.model;

import java.math.BigDecimal;

public class Tunai extends Pembayaran {

    private BigDecimal uangDiterima;
    private BigDecimal kembalian;

    public Tunai(Transaksi transaksi, BigDecimal uangDiterima) {
        super(transaksi, uangDiterima);

        this.uangDiterima = uangDiterima;
        this.kembalian = BigDecimal.ZERO;
    }

    @Override
    public boolean validasiPembayaran() {
        return uangDiterima.compareTo(transaksi.getTotal()) >= 0
                && !transaksi.isLunas();
    }

    @Override
    public void prosesPembayaran() {
        if (!validasiPembayaran()) {
            throw new IllegalArgumentException(
                    "Uang pembayaran tidak mencukupi atau transaksi sudah lunas."
            );
        }

        kembalian = uangDiterima.subtract(transaksi.getTotal());

        transaksi.lunasi();

        statusLunas = true;
        nominalBayar = uangDiterima;
    }

    public BigDecimal hitungKembalian() {
        return kembalian;
    }

    public BigDecimal getUangDiterima() {
        return uangDiterima;
    }

    public BigDecimal getKembalian() {
        return kembalian;
    }
}
