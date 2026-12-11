package Jobsheet14.frontend;

import Jobsheet14.backend.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmPeminjaman extends JFrame {

    private JTextField txtIdPeminjaman = new JTextField();
    private JTextField txtIdAnggota = new JTextField();
    private JButton btnCariAnggota = new JButton("Cari");
    private JLabel lblNamaAnggota = new JLabel("Nama Anggota");
    private JTextField txtIdBuku = new JTextField();
    private JButton btnCariBuku = new JButton("Cari");
    private JLabel lblJudulBuku = new JLabel("Judul Buku");
    private JTextField txtTanggalPinjam = new JTextField();
    private JTextField txtTanggalKembali = new JTextField();
    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnTambahBaru = new JButton("Tambah Baru");
    private JButton btnHapus = new JButton("Hapus");
    private JTable tblPeminjaman = new JTable();

    public FrmPeminjaman() {
        initComponents();
        tampilkanData();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("Form Peminjaman");
        setSize(700, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        String[] label = {"ID", "ID Anggota", "ID Buku", "Tanggal Pinjam", "Tanggal Kembali"};
        for (int i = 0; i < label.length; i++) {
            JLabel l = new JLabel(label[i]);
            l.setBounds(20, 20 + i * 35, 110, 25);
            add(l);
        }

        txtIdPeminjaman.setEnabled(false);
        txtIdPeminjaman.setBounds(140, 20, 90, 25);
        add(txtIdPeminjaman);

        txtIdAnggota.setBounds(140, 55, 90, 25);
        add(txtIdAnggota);
        btnCariAnggota.setBounds(240, 55, 70, 25);
        add(btnCariAnggota);
        lblNamaAnggota.setBounds(320, 55, 340, 25);
        add(lblNamaAnggota);

        txtIdBuku.setBounds(140, 90, 90, 25);
        add(txtIdBuku);
        btnCariBuku.setBounds(240, 90, 70, 25);
        add(btnCariBuku);
        lblJudulBuku.setBounds(320, 90, 340, 25);
        add(lblJudulBuku);

        txtTanggalPinjam.setBounds(140, 125, 170, 25);
        add(txtTanggalPinjam);
        JLabel fmt1 = new JLabel("Format: YYYY/MM/DD");
        fmt1.setBounds(320, 125, 200, 25);
        add(fmt1);

        txtTanggalKembali.setBounds(140, 160, 170, 25);
        add(txtTanggalKembali);
        JLabel fmt2 = new JLabel("Format: YYYY/MM/DD (kosongkan jika belum kembali)");
        fmt2.setBounds(320, 160, 340, 25);
        add(fmt2);

        btnSimpan.setBounds(20, 200, 90, 28);
        add(btnSimpan);
        btnTambahBaru.setBounds(20, 240, 110, 28);
        add(btnTambahBaru);
        btnHapus.setBounds(140, 240, 80, 28);
        add(btnHapus);

        JScrollPane scroll = new JScrollPane(tblPeminjaman);
        scroll.setBounds(20, 285, 640, 260);
        add(scroll);

        btnCariAnggota.addActionListener(e -> cariAnggota());
        btnCariBuku.addActionListener(e -> cariBuku());
        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnTambahBaru.addActionListener(e -> kosongkanForm());
        btnHapus.addActionListener(e -> btnHapusActionPerformed());
        tblPeminjaman.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblPeminjamanMouseClicked();
            }
        });
    }

    public void kosongkanForm() {
        txtIdPeminjaman.setText("0");
        txtIdAnggota.setText("");
        lblNamaAnggota.setText("Nama Anggota");
        txtIdBuku.setText("");
        lblJudulBuku.setText("Judul Buku");
        txtTanggalPinjam.setText("");
        txtTanggalKembali.setText("");
    }

    public void tampilkanData() {
        String[] kolom = {"ID", "Anggota", "Buku", "Tgl Pinjam", "Tgl Kembali", "Status"};
        ArrayList<Peminjaman> list = new Peminjaman().getAll();
        Object rowData[] = new Object[6];

        tblPeminjaman.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Peminjaman p : list) {
            boolean kembali = p.getTanggalKembali() != null && !p.getTanggalKembali().isEmpty();
            rowData[0] = p.getIdpeminjaman();
            rowData[1] = p.getAnggota().getNama();
            rowData[2] = p.getBuku().getJudul();
            rowData[3] = tampilTanggal(p.getTanggalPinjam());
            rowData[4] = tampilTanggal(p.getTanggalKembali());
            rowData[5] = kembali ? "Dikembalikan" : "Dipinjam";
            ((DefaultTableModel) tblPeminjaman.getModel()).addRow(rowData);
        }
    }

    // Tanggal dari database (YYYY-MM-DD) ditampilkan dengan format YYYY/MM/DD
    private String tampilTanggal(String tgl) {
        return (tgl == null) ? "" : tgl.replace('-', '/');
    }

    // Mengubah input YYYY/MM/DD jadi YYYY-MM-DD dan memvalidasinya. Kosong -> null.
    private String normalisasiTanggal(String teks) {
        String s = teks.trim();
        if (s.isEmpty()) {
            return null;
        }
        return LocalDate.parse(s.replace('/', '-')).toString();
    }

    private Integer bacaId(String teks) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void cariAnggota() {
        Integer id = bacaId(txtIdAnggota.getText());
        if (id == null) {
            lblNamaAnggota.setText("ID harus berupa angka");
            return;
        }
        Anggota a = new Anggota().getById(id);
        lblNamaAnggota.setText(a.getIdanggota() == 0 ? "Anggota tidak ditemukan" : a.getNama());
    }

    private void cariBuku() {
        Integer id = bacaId(txtIdBuku.getText());
        if (id == null) {
            lblJudulBuku.setText("ID harus berupa angka");
            return;
        }
        Buku b = new Buku().getById(id);
        lblJudulBuku.setText(b.getIdbuku() == 0 ? "Buku tidak ditemukan" : b.getJudul());
    }

    private void btnSimpanActionPerformed() {
        Integer idAnggota = bacaId(txtIdAnggota.getText());
        Integer idBuku = bacaId(txtIdBuku.getText());
        Anggota anggota = (idAnggota == null) ? new Anggota() : new Anggota().getById(idAnggota);
        Buku buku = (idBuku == null) ? new Buku() : new Buku().getById(idBuku);

        if (anggota.getIdanggota() == 0) {
            JOptionPane.showMessageDialog(this, "Anggota tidak ditemukan. Periksa ID Anggota.");
            return;
        }
        if (buku.getIdbuku() == 0) {
            JOptionPane.showMessageDialog(this, "Buku tidak ditemukan. Periksa ID Buku.");
            return;
        }

        String tglPinjam;
        String tglKembali;
        try {
            tglPinjam = normalisasiTanggal(txtTanggalPinjam.getText());
            tglKembali = normalisasiTanggal(txtTanggalKembali.getText());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal salah. Gunakan YYYY/MM/DD, contoh 2026/12/04.");
            return;
        }
        if (tglPinjam == null) {
            JOptionPane.showMessageDialog(this, "Tanggal pinjam harus diisi.");
            return;
        }
        if (tglKembali != null && LocalDate.parse(tglKembali).isBefore(LocalDate.parse(tglPinjam))) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali tidak boleh sebelum tanggal pinjam.");
            return;
        }

        Peminjaman p = new Peminjaman();
        p.setIdpeminjaman(Integer.parseInt(txtIdPeminjaman.getText()));
        p.setAnggota(anggota);
        p.setBuku(buku);
        p.setTanggalPinjam(tglPinjam);
        p.setTanggalKembali(tglKembali);
        p.save();

        txtIdPeminjaman.setText(Integer.toString(p.getIdpeminjaman()));
        lblNamaAnggota.setText(anggota.getNama());
        lblJudulBuku.setText(buku.getJudul());
        tampilkanData();
    }

    private void btnHapusActionPerformed() {
        DefaultTableModel model = (DefaultTableModel) tblPeminjaman.getModel();
        int row = tblPeminjaman.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus data peminjaman ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        Peminjaman p = new Peminjaman().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        p.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void tblPeminjamanMouseClicked() {
        DefaultTableModel model = (DefaultTableModel) tblPeminjaman.getModel();
        int row = tblPeminjaman.getSelectedRow();
        if (row < 0) {
            return;
        }
        Peminjaman p = new Peminjaman().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));

        txtIdPeminjaman.setText(String.valueOf(p.getIdpeminjaman()));
        txtIdAnggota.setText(String.valueOf(p.getAnggota().getIdanggota()));
        lblNamaAnggota.setText(p.getAnggota().getNama());
        txtIdBuku.setText(String.valueOf(p.getBuku().getIdbuku()));
        lblJudulBuku.setText(p.getBuku().getJudul());
        txtTanggalPinjam.setText(tampilTanggal(p.getTanggalPinjam()));
        txtTanggalKembali.setText(tampilTanggal(p.getTanggalKembali()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPeminjaman().setVisible(true));
    }
}