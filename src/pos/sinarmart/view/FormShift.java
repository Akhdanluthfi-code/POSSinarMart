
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

public class FormShift extends JDialog {

    private JTextField txtNamaKasir;
    private JTextField txtModalAwal;
    private Shift shift;

    public FormShift(JFrame parent) {
        super(parent, "Buka Shift Kasir", true);

        setSize(350, 200);
        setLocationRelativeTo(parent);
        buatTampilan();
    }

    private void buatTampilan() {
        setLayout(new GridLayout(3, 2, 10, 10));

        txtNamaKasir = new JTextField();
        txtModalAwal = new JTextField();

        JButton btnBuka = new JButton("Buka Shift");
        JButton btnBatal = new JButton("Batal");

        add(new JLabel("Nama Kasir"));
        add(txtNamaKasir);

        add(new JLabel("Modal Awal"));
        add(txtModalAwal);

        add(btnBuka);
        add(btnBatal);

        btnBuka.addActionListener(e -> bukaShift());
        btnBatal.addActionListener(e -> dispose());
    }

    private void bukaShift() {
        try {
            String namaKasir = txtNamaKasir.getText().trim();
            String modal = txtModalAwal.getText().trim();

            if (namaKasir.isEmpty() || modal.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Nama kasir dan modal awal harus diisi.");
                return;
            }

            BigDecimal modalAwal = new BigDecimal(modal);

            if (modalAwal.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this,
                        "Modal awal tidak boleh negatif.");
                return;
            }

            shift = new Shift(namaKasir, modalAwal);
            shift.bukaShift();

            JOptionPane.showMessageDialog(this,
                    "Shift berhasil dibuka.");

            dispose();

                        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Modal awal harus berupa angka.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public Shift getShift() {
        return shift;
    }
}
