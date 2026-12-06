package pos.sinarmart.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import pos.sinarmart.model.Barang;
import pos.sinarmart.model.DetailTransaksi;
import pos.sinarmart.model.Transaksi;
import pos.sinarmart.service.DataBarang;
import pos.sinarmart.model.Struk;
import pos.sinarmart.model.Shift;
import java.io.IOException;
import pos.sinarmart.persistence.PenyimpananData;
import pos.sinarmart.service.AntreanKirim;
import pos.sinarmart.service.LayananServer;
import pos.sinarmart.persistence.PenyimpananAntrean;
import pos.sinarmart.model.RiwayatTransaksi;
import pos.sinarmart.persistence.PenyimpananRiwayat;

public class FormKasir extends JFrame {

    private JTextField txtCariBarang;
    private JTextField txtJumlah;
    private JTable tabelBarang;
    private JTable tabelKeranjang;

    private JLabel lblSubtotal;
    private JLabel lblDiskon;
    private JLabel lblTotal;

    private JButton btnCari;
    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnBayar;
    private JButton btnTutupShift;
    private JButton btnKoneksi;
    private JButton btnRiwayat;
private JLabel lblStatusKoneksi;
private JButton btnLihatServer;
private JButton btnBukaShift;

    private DefaultTableModel modelBarang;
    private DefaultTableModel modelKeranjang;

    private DataBarang dataBarang;
    private Transaksi transaksi;
    private Shift shift;
    private AntreanKirim antreanKirim;
private LayananServer layananServer;
private PenyimpananAntrean penyimpananAntrean;
private PenyimpananRiwayat penyimpananRiwayat;

    private NumberFormat rupiah = NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
    );

    public FormKasir(DataBarang dataBarang, Shift shift) {
    this.dataBarang = dataBarang;
    this.shift = shift;
    this.transaksi = new Transaksi(shift.getNamaKasir());

    this.antreanKirim = new AntreanKirim();
    this.layananServer = new LayananServer();
    this.penyimpananAntrean =
            new PenyimpananAntrean("data/antrean.txt");
    this.penyimpananRiwayat =
        new PenyimpananRiwayat("data/riwayat.txt");

    try {
    penyimpananRiwayat.muat();

    // Muat antrean transaksi offline
    penyimpananAntrean.muat(antreanKirim);

    antreanKirim.kirimSemua(layananServer);

    penyimpananAntrean.simpan(antreanKirim);

} catch (IOException e) {
    JOptionPane.showMessageDialog(
            this,
            "Gagal memuat data transaksi: " + e.getMessage()
    );
}

buatTampilan();
aturAksiTombol();
tampilkanSemuaBarang();
    }

    
private void buatTampilan() {
    setLayout(new BorderLayout(10, 10));

    JLabel judul = new JLabel(
            "SISTEM KASIR SINAR MART",
            SwingConstants.CENTER
    );

    judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
    );

    JPanel panelAtas = new JPanel(new BorderLayout());

    panelAtas.add(judul, BorderLayout.CENTER);

    lblStatusKoneksi = new JLabel(
            "Status Koneksi: ONLINE",
            SwingConstants.CENTER
    );

    panelAtas.add(lblStatusKoneksi, BorderLayout.SOUTH);

    // Tombol untuk membuka riwayat transaksi
    btnRiwayat = new JButton("Riwayat Transaksi");

    panelAtas.add(btnRiwayat, BorderLayout.EAST);

    add(panelAtas, BorderLayout.NORTH);

    JPanel panelUtama = new JPanel(
            new GridLayout(1, 2, 10, 10)
    );

    panelUtama.add(buatPanelBarang());
    panelUtama.add(buatPanelKeranjang());

    add(panelUtama, BorderLayout.CENTER);
}


    private JPanel buatPanelBarang() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Daftar Barang"));

        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtCariBarang = new JTextField(15);
        btnCari = new JButton("Cari");

        panelCari.add(new JLabel("Nama/Kode Barang:"));
        panelCari.add(txtCariBarang);
        panelCari.add(btnCari);

        String[] kolom = {
            "Kode", "Nama Barang", "Harga", "Stok"
        };

        modelBarang = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelBarang = new JTable(modelBarang);

        panel.add(panelCari, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelBarang), BorderLayout.CENTER);

        return panel;
    }

    private JPanel buatPanelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));

        String[] kolom = {
            "Kode", "Nama Barang", "Jumlah", "Subtotal"
        };

        modelKeranjang = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelKeranjang = new JTable(modelKeranjang);

        JPanel panelJumlah = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtJumlah = new JTextField("1", 5);
        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah Jumlah");
        btnHapus = new JButton("Hapus");
        btnBukaShift = new JButton("Buka Shift Baru");

        panelJumlah.add(new JLabel("Jumlah:"));
        panelJumlah.add(txtJumlah);
        panelJumlah.add(btnTambah);
        panelJumlah.add(btnUbah);
        panelJumlah.add(btnHapus);
        panelJumlah.add(btnBukaShift);

        JPanel panelBawah = new JPanel(new BorderLayout());

        JPanel panelTotal = new JPanel(new GridLayout(3, 2, 5, 5));

        lblSubtotal = new JLabel("Rp0");
        lblDiskon = new JLabel("Rp0");
        lblTotal = new JLabel("Rp0");

        panelTotal.add(new JLabel("Subtotal:"));
        panelTotal.add(lblSubtotal);

        panelTotal.add(new JLabel("Diskon:"));
        panelTotal.add(lblDiskon);

        panelTotal.add(new JLabel("Total:"));
        panelTotal.add(lblTotal);

        btnBayar = new JButton("Pembayaran");
btnTutupShift = new JButton("Tutup Shift");
btnKoneksi = new JButton("Putuskan Koneksi");
btnLihatServer = new JButton("Lihat Data Server");

JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));

panelTombol.add(btnBayar);
panelTombol.add(btnKoneksi);
panelTombol.add(btnLihatServer);
panelTombol.add(btnTutupShift);

panelBawah.add(panelTotal, BorderLayout.CENTER);
panelBawah.add(panelTombol, BorderLayout.SOUTH);

        JPanel panelKontrol = new JPanel(new BorderLayout());

        panelKontrol.add(panelJumlah, BorderLayout.NORTH);
        panelKontrol.add(panelBawah, BorderLayout.CENTER);

        panel.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        panel.add(panelKontrol, BorderLayout.SOUTH);

        return panel;
    }

    private void tampilkanSemuaBarang() {
        modelBarang.setRowCount(0);

        List<Barang> daftar = dataBarang.ambilSemuaBarang();

        for (Barang barang : daftar) {
            if (barang.isAktif()) {
                modelBarang.addRow(new Object[]{
                    barang.getKode(),
                    barang.getNama(),
                    rupiah.format(barang.getHargaJual()),
                    barang.getStok()
                });
            }
        }
    }

    private void cariBarang() {
        String kataKunci = txtCariBarang.getText().trim();

        modelBarang.setRowCount(0);

        if (kataKunci.isEmpty()) {
            tampilkanSemuaBarang();
            return;
        }

        Barang barang = dataBarang.cariBarang(kataKunci);

        if (barang != null && barang.isAktif()) {
            modelBarang.addRow(new Object[]{
                barang.getKode(),
                barang.getNama(),
                rupiah.format(barang.getHargaJual()),
                barang.getStok()
            });
            return;
        }

        List<Barang> hasil = dataBarang.cariNamaBarang(kataKunci);

        for (Barang item : hasil) {
            if (item.isAktif()) {
                modelBarang.addRow(new Object[]{
                    item.getKode(),
                    item.getNama(),
                    rupiah.format(item.getHargaJual()),
                    item.getStok()
                });
            }
        }

        if (modelBarang.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Barang tidak ditemukan."
            );
        }
    }

    private void tambahKeKeranjang() {
        int baris = tabelBarang.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih barang terlebih dahulu."
            );
            return;
        }

        try {
            String kode = modelBarang.getValueAt(baris, 0).toString();
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());

            Barang barang = dataBarang.cariBarang(kode);

            if (barang == null) {
                throw new IllegalArgumentException(
                        "Barang tidak ditemukan."
                );
            }

            transaksi.tambahBarang(barang, jumlah);

            tampilkanKeranjang();
            hitungTotal();

            txtJumlah.setText("1");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah harus berupa angka."
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage()
            );
        }
    }


private void hapusDariKeranjang() {
    int baris = tabelKeranjang.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Pilih barang yang ingin dihapus."
        );
        return;
    }

    try {
        String kode = modelKeranjang.getValueAt(baris, 0).toString();

        transaksi.hapusBarang(kode);

        tampilkanKeranjang();
        hitungTotal();

    } catch (IllegalArgumentException | IllegalStateException e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage()
        );
    }
}

    
private void ubahJumlahKeranjang() {
    int baris = tabelKeranjang.getSelectedRow();

    if (baris == -1) {
        JOptionPane.showMessageDialog(
                this,
                "Pilih barang yang ingin diubah."
        );
        return;
    }

    try {
        String kode = modelKeranjang.getValueAt(baris, 0).toString();
        int jumlahLama = Integer.parseInt(
                modelKeranjang.getValueAt(baris, 2).toString()
        );

        String input = JOptionPane.showInputDialog(
                this,
                "Masukkan jumlah baru:",
                jumlahLama
        );

        if (input == null) {
            return;
        }

        int jumlahBaru = Integer.parseInt(input.trim());

        if (jumlahBaru <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah harus lebih dari 0."
            );
            return;
        }

        transaksi.ubahJumlah(kode, jumlahBaru);

        tampilkanKeranjang();
        hitungTotal();

        JOptionPane.showMessageDialog(
                this,
                "Jumlah barang berhasil diubah."
        );

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
                this,
                "Jumlah harus berupa angka."
        );
    } catch (IllegalArgumentException | IllegalStateException e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage()
        );
    }
}


    private void tampilkanKeranjang() {
        modelKeranjang.setRowCount(0);

        for (DetailTransaksi detail : transaksi.getDaftarDetail()) {
            modelKeranjang.addRow(new Object[]{
                detail.getBarang().getKode(),
                detail.getBarang().getNama(),
                detail.getJumlah(),
                rupiah.format(detail.hitungSubtotal())
            });
        }
    }

    private void hitungTotal() {
        BigDecimal subtotal = transaksi.hitungSubtotal();

        lblSubtotal.setText(rupiah.format(subtotal));
        lblDiskon.setText(rupiah.format(transaksi.getDiskon()));
        lblTotal.setText(rupiah.format(transaksi.getTotal()));
    }

    
 
private void prosesAntrean() {
    try {
        penyimpananRiwayat.tambah(
                new RiwayatTransaksi(
                        transaksi,
                        RiwayatTransaksi.MENUNGGU_KIRIM
                )
        );

        antreanKirim.tambahAntrean(transaksi);

        if (layananServer.isOnline()) {
            antreanKirim.kirimSemua(layananServer);
        }

        boolean masihMenunggu = false;

        for (Transaksi item : antreanKirim.ambilAntrean()) {
            if (item.getKunciUnik().equals(
                    transaksi.getKunciUnik())) {

                masihMenunggu = true;
                break;
            }
        }

        if (!masihMenunggu) {
            penyimpananRiwayat.tandaiTerkirim(
                    transaksi.getKunciUnik()
            );
        }

        penyimpananAntrean.simpan(antreanKirim);
        penyimpananRiwayat.simpan();

    } catch (IOException e) {
        JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan data transaksi: " + e.getMessage()
        );
    }
}
   

 
private void ubahStatusKoneksi() {

    if (layananServer.isOnline()) {

        layananServer.setOnline(false);

        lblStatusKoneksi.setText("Status Koneksi: OFFLINE");
        btnKoneksi.setText("Sambungkan Koneksi");

        JOptionPane.showMessageDialog(
                this,
                "Koneksi terputus. Transaksi akan disimpan secara lokal."
        );

    } else {

        layananServer.setOnline(true);

        lblStatusKoneksi.setText("Status Koneksi: ONLINE");
        btnKoneksi.setText("Putuskan Koneksi");

        try {

            // Ambil daftar transaksi sebelum pengiriman
            List<Transaksi> antreanSebelumKirim =
                    antreanKirim.ambilAntrean();

            // Kirim seluruh transaksi yang masih mengantre
            antreanKirim.kirimSemua(layananServer);

            // Periksa transaksi yang berhasil dikirim
            for (Transaksi item : antreanSebelumKirim) {

                boolean masihMenunggu = false;

                for (Transaksi antrean : antreanKirim.ambilAntrean()) {

                    if (antrean.getKunciUnik().equals(
                            item.getKunciUnik())) {

                        masihMenunggu = true;
                        break;
                    }
                }

                // Jika sudah tidak ada di antrean,
                // ubah status riwayat menjadi Terkirim
                if (!masihMenunggu) {
                    penyimpananRiwayat.tandaiTerkirim(
                            item.getKunciUnik()
                    );
                }
            }

            // Simpan perubahan antrean dan riwayat
            penyimpananAntrean.simpan(antreanKirim);
            penyimpananRiwayat.simpan();

            JOptionPane.showMessageDialog(
                    this,
                    "Pengiriman antrean selesai.\n"
                    + "Jumlah transaksi yang diterima server: "
                    + layananServer.jumlahTransaksi()
            );

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan data transaksi: "
                    + e.getMessage()
            );
        }
    }
}

 
 private void tampilkanDataServer() {
    if (!layananServer.isOnline()) {
        JOptionPane.showMessageDialog(this,
            "Koneksi sedang OFFLINE. Data server tidak dapat diperiksa.");
        return;
    }

    java.util.List<Transaksi> daftar =
            layananServer.ambilSemuaTransaksi();

    if (daftar.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Belum ada transaksi yang diterima server.");
        return;
    }

    StringBuilder hasil = new StringBuilder();

    hasil.append("DATA TRANSAKSI SERVER SIMULASI\n");
    hasil.append("-----------------------------------\n");

    for (Transaksi data : daftar) {
        hasil.append("Nomor Transaksi: ")
             .append(data.getNomorTransaksi()).append("\n");

        hasil.append("Kasir: ")
             .append(data.getKasir()).append("\n");

        hasil.append("Total: Rp")
             .append(data.getTotal().toPlainString()).append("\n");

        hasil.append("Status: ")
             .append(data.isLunas() ? "LUNAS" : "BELUM LUNAS")
             .append("\n");

        hasil.append("-----------------------------------\n");
    }

    javax.swing.JTextArea area = new javax.swing.JTextArea(
            hasil.toString(), 15, 40);

    area.setEditable(false);

    javax.swing.JScrollPane scroll =
            new javax.swing.JScrollPane(area);

    JOptionPane.showMessageDialog(this, scroll,
            "Data Server Simulasi",
            JOptionPane.INFORMATION_MESSAGE);
}

private void aturAksiTombol() {
    btnBukaShift.addActionListener(e -> {
    FormShift form = new FormShift(this);
    form.setVisible(true);
});
    btnKoneksi.addActionListener(e -> ubahStatusKoneksi());
    btnLihatServer.addActionListener(e -> tampilkanDataServer());
    btnRiwayat.addActionListener(e -> tampilkanRiwayat());
    btnCari.addActionListener(e -> cariBarang());
    txtCariBarang.addActionListener(e -> cariBarang());

    btnTambah.addActionListener(e -> tambahKeKeranjang());
btnUbah.addActionListener(e -> ubahJumlahKeranjang());
btnHapus.addActionListener(e -> hapusDariKeranjang());

    btnBayar.addActionListener(e -> {
        if (transaksi.getDaftarDetail().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Keranjang belanja masih kosong."
            );
            return;
        }

        FormPembayaran form = new FormPembayaran(this, transaksi, shift);
        form.setVisible(true);

        if (transaksi.isLunas()) {
    prosesAntrean();

    tampilkanSemuaBarang();

            try {
                PenyimpananData penyimpanan =
                        new PenyimpananData("data/barang.txt");

                penyimpanan.simpanBarang(dataBarang);

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menyimpan perubahan stok: " + ex.getMessage()
                );
            }

            FormStruk formStruk = new FormStruk(this, transaksi);
            formStruk.setVisible(true);

            transaksi = new Transaksi(shift.getNamaKasir());

            tampilkanKeranjang();
            hitungTotal();
        }
    });

    btnTutupShift.addActionListener(e -> {
        if (!transaksi.getDaftarDetail().isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selesaikan transaksi terlebih dahulu sebelum menutup shift."
            );
            return;
        }

        FormTutupShift form = new FormTutupShift(this, shift);
        form.setVisible(true);

        if (!shift.isAktif()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Aplikasi kasir akan ditutup."
            );
            dispose();
        }
    });
}

private void tampilkanRiwayat() {

    String[] kolom = {
        "Nomor Transaksi",
        "Kasir",
        "Total Pembayaran",
        "Status Pengiriman"
    };

    DefaultTableModel model = new DefaultTableModel(
            kolom,
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Ambil seluruh riwayat transaksi lokal
    List<RiwayatTransaksi> daftar =
            penyimpananRiwayat.ambilSemua();

    // Masukkan data riwayat ke tabel
    for (RiwayatTransaksi riwayat : daftar) {

        Object[] baris = {
            riwayat.getNomorTransaksi(),
            riwayat.getKasir(),
            rupiah.format(riwayat.getTotal()),
            riwayat.getStatus()
        };

        model.addRow(baris);
    }

    JTable tabel = new JTable(model);

    JScrollPane scrollPane = new JScrollPane(tabel);

    JOptionPane.showMessageDialog(
            this,
            scrollPane,
            "RIWAYAT TRANSAKSI SINAR MART",
            JOptionPane.INFORMATION_MESSAGE
    );
}

}