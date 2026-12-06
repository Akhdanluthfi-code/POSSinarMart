
package pos.sinarmart.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import pos.sinarmart.model.NonTunai;
import pos.sinarmart.model.Shift;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.model.Tunai;

public class FormPembayaran extends JDialog {

    private Transaksi transaksi;
    private Shift shift;

    private JComboBox<String> cmbMetode;
    private JTextField txtUang;
    private JTextField txtBukti;

    private JButton btnProses;
    private JButton btnBatal;

    private NumberFormat rupiah = NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
    );

    public FormPembayaran(JFrame parent, Transaksi transaksi, Shift shift) {
        super(parent, "Pembayaran", true);

        this.transaksi = transaksi;
        this.shift = shift;

        setSize(400, 280);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        buatTampilan();
        aturAksi();
    }

    private void buatTampilan() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));

        panel.add(new JLabel("Total Pembayaran:"));
        panel.add(new JLabel(rupiah.format(transaksi.getTotal())));

        panel.add(new JLabel("Metode Pembayaran:"));

        cmbMetode = new JComboBox<>(
                new String[]{"Tunai", "QRIS", "Transfer"}
        );

        panel.add(cmbMetode);

        panel.add(new JLabel("Uang Diterima:"));
        txtUang = new JTextField();
        panel.add(txtUang);

        panel.add(new JLabel("Nomor Bukti / Referensi:"));
        txtBukti = new JTextField();
        panel.add(txtBukti);

        btnProses = new JButton("Proses Pembayaran");
        btnBatal = new JButton("Batal");

        panel.add(btnProses);
        panel.add(btnBatal);

        add(panel, BorderLayout.CENTER);

        cmbMetode.addActionListener(e -> aturInput());
        aturInput();
    }

    private void aturInput() {
    String metode = cmbMetode.getSelectedItem().toString();

    if (metode.equals("Tunai")) {
        txtUang.setEnabled(true);
        txtBukti.setEnabled(false);
        txtBukti.setText("");
    } else {
        txtUang.setEnabled(false);
        txtBukti.setEnabled(true);
    }
}

    private void aturAksi() {
        btnProses.addActionListener(e -> prosesPembayaran());
        btnBatal.addActionListener(e -> dispose());
    }

    private void prosesPembayaran() {
        try {
            String metode = cmbMetode.getSelectedItem().toString();
            BigDecimal total = transaksi.getTotal();

            if (metode.equals("Tunai")) {
                BigDecimal uang = new BigDecimal(
                        txtUang.getText().trim()
                );

                Tunai pembayaran = new Tunai(transaksi, uang);
                pembayaran.prosesPembayaran();

                shift.tambahTransaksi(transaksi);
                shift.catatPembayaranTunai(total);

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran berhasil.\nKembalian: "
                        + rupiah.format(pembayaran.getKembalian())
                );

            } else {
                String bukti = txtBukti.getText().trim();

                if (bukti.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Nomor bukti pembayaran harus diisi."
                    );
                    return;
                }

                NonTunai pembayaran = new NonTunai(
                        transaksi,
                        metode,
                        bukti
                );

                pembayaran.konfirmasiPembayaran();
                pembayaran.prosesPembayaran();

                shift.tambahTransaksi(transaksi);
                shift.catatPembayaranNonTunai(total);

                JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran non-tunai berhasil diproses."
                );
            }

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nominal uang dengan angka yang benar."
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }
}
