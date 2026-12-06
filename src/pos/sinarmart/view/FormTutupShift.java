
package pos.sinarmart.view;

import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import pos.sinarmart.model.Shift;

public class FormTutupShift extends JDialog {

    private Shift shift;
    private JTextField txtUangFisik;
    private JButton btnTutup;
    private JButton btnBatal;

    public FormTutupShift(JFrame parent, Shift shift) {
        super(parent, "Tutup Shift", true);

        this.shift = shift;

        buatTampilan();
        aturAksi();
    }

    private void buatTampilan() {
        setSize(350, 180);
        setLocationRelativeTo(getParent());
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("Kasir:"));
        add(new JLabel(shift.getNamaKasir()));

        add(new JLabel("Uang Fisik di Laci:"));
        txtUangFisik = new JTextField();
        add(txtUangFisik);

        btnTutup = new JButton("Tutup Shift");
        btnBatal = new JButton("Batal");

        add(btnTutup);
        add(btnBatal);
    }

    private void aturAksi() {
        btnTutup.addActionListener(e -> tutupShift());

        btnBatal.addActionListener(e -> dispose());
    }

    private void tutupShift() {
        try {
            String uang = txtUangFisik.getText().trim();

            if (uang.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah uang fisik harus diisi.");
                return;
            }

            BigDecimal uangFisik = new BigDecimal(uang);

            if (uangFisik.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah uang fisik tidak boleh negatif.");
                return;
            }

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    "Apakah Anda yakin ingin menutup shift?",
                    "Konfirmasi Tutup Shift",
                    JOptionPane.YES_NO_OPTION
            );

            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }

            shift.tutupShift(uangFisik);

            JOptionPane.showMessageDialog(this,
                    "Shift berhasil ditutup.\n"
                    + "Selisih kas: Rp"
                    + shift.getSelisihKas());

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Masukkan jumlah uang dengan format angka yang benar.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
