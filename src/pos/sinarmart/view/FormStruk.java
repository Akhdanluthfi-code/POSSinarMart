
package pos.sinarmart.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import pos.sinarmart.model.Struk;
import pos.sinarmart.model.Transaksi;

public class FormStruk extends JDialog {

    private Struk struk;
    private JTextArea areaStruk;

    public FormStruk(JFrame parent, Transaksi transaksi) {
        super(parent, "Struk Transaksi", true);

        struk = new Struk(
                transaksi,
                "SINAR MART",
                "Toko Sinar Mart",
                transaksi.getKasir()
        );

        setSize(400, 500);
        setLocationRelativeTo(parent);

        buatTampilan();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));

        areaStruk = new JTextArea(struk.pratinjauStruk());
        areaStruk.setEditable(false);
        areaStruk.setLineWrap(true);

        add(new JScrollPane(areaStruk), BorderLayout.CENTER);

        JPanel panelTombol = new JPanel(new FlowLayout());

        JButton btnSimpan = new JButton("Simpan Struk");
        JButton btnTutup = new JButton("Tutup");

        btnSimpan.addActionListener(e -> simpanStruk());
        btnTutup.addActionListener(e -> dispose());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnTutup);

        add(panelTombol, BorderLayout.SOUTH);
    }

    private void simpanStruk() {
        try {
            struk.simpanStrukTXT("struk");

            JOptionPane.showMessageDialog(
                    this,
                    "Struk berhasil disimpan di folder struk."
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Struk gagal disimpan: " + e.getMessage()
            );
        }
    }
}
