package Jobsheet14.frontend;

import Jobsheet14.backend.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmBuku extends JFrame {

    private JTextField txtIdBuku = new JTextField();
    private JComboBox<Kategori> cmbKategori = new JComboBox<>();
    private JTextField txtJudul = new JTextField();
    private JTextField txtPenerbit = new JTextField();
    private JTextField txtPenulis = new JTextField();
    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnHapus = new JButton("Hapus");
    private JButton btnTambahBaru = new JButton("Tambah Baru");
    private JTextField txtCari = new JTextField();
    private JButton btnCari = new JButton("Cari");
    private JTable tblBuku = new JTable();

    public FrmBuku() {
        initComponents();
        tampilkanData();
        tampilkanCmbKategori();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("Form Buku");
        setSize(620, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        String[] label = {"ID Buku", "Kategori", "Judul", "Penerbit", "Penulis"};
        for (int i = 0; i < label.length; i++) {
            JLabel l = new JLabel(label[i]);
            l.setBounds(20, 20 + i * 35, 100, 25);
            add(l);
        }

        txtIdBuku.setEnabled(false);
        txtIdBuku.setBounds(130, 20, 80, 25);
        add(txtIdBuku);
        cmbKategori.setBounds(130, 55, 200, 25);
        add(cmbKategori);
        txtJudul.setBounds(130, 90, 440, 25);
        add(txtJudul);
        txtPenerbit.setBounds(130, 125, 200, 25);
        add(txtPenerbit);
        txtPenulis.setBounds(130, 160, 200, 25);
        add(txtPenulis);

        btnSimpan.setBounds(20, 200, 90, 28);
        add(btnSimpan);
        btnTambahBaru.setBounds(20, 240, 110, 28);
        add(btnTambahBaru);
        btnHapus.setBounds(140, 240, 80, 28);
        add(btnHapus);
        txtCari.setBounds(230, 240, 250, 28);
        add(txtCari);
        btnCari.setBounds(490, 240, 80, 28);
        add(btnCari);

        JScrollPane scroll = new JScrollPane(tblBuku);
        scroll.setBounds(20, 285, 550, 230);
        add(scroll);

        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnHapus.addActionListener(e -> btnHapusActionPerformed());
        btnTambahBaru.addActionListener(e -> kosongkanForm());
        btnCari.addActionListener(e -> cari(txtCari.getText()));
        tblBuku.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblBukuMouseClicked();
            }
        });
    }

    public void kosongkanForm() {
        txtIdBuku.setText("0");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        txtJudul.setText("");
        txtPenulis.setText("");
        txtPenerbit.setText("");
    }

    public void tampilkanData() {
        isiTabel(new Buku().getAll());
    }

    public void cari(String keyword) {
        isiTabel(new Buku().search(keyword));
    }

    private void isiTabel(ArrayList<Buku> list) {
        String[] kolom = {"ID", "Kategori", "Judul", "Penulis", "Penerbit"};
        Object rowData[] = new Object[5];

        tblBuku.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Buku b : list) {
            rowData[0] = b.getIdbuku();
            rowData[1] = b.getKategori().getNama();
            rowData[2] = b.getJudul();
            rowData[3] = b.getPenulis();
            rowData[4] = b.getPenerbit();
            ((DefaultTableModel) tblBuku.getModel()).addRow(rowData);
        }
    }

    public void tampilkanCmbKategori() {
        cmbKategori.setModel(new DefaultComboBoxModel<>(
                new Kategori().getAll().toArray(new Kategori[0])));
    }

    private void btnSimpanActionPerformed() {
        Kategori kat = (Kategori) cmbKategori.getSelectedItem();
        if (kat == null) {
            JOptionPane.showMessageDialog(this, "Belum ada kategori. Isi data kategori dulu lewat FrmKategori.");
            return;
        }
        if (txtJudul.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul buku harus diisi.");
            return;
        }
        Buku buku = new Buku();
        buku.setIdbuku(Integer.parseInt(txtIdBuku.getText()));
        buku.setKategori(kat);
        buku.setJudul(txtJudul.getText());
        buku.setPenulis(txtPenulis.getText());
        buku.setPenerbit(txtPenerbit.getText());
        buku.save();

        txtIdBuku.setText(Integer.toString(buku.getIdbuku()));
        tampilkanData();
    }

    private void btnHapusActionPerformed() {
        DefaultTableModel model = (DefaultTableModel) tblBuku.getModel();
        int row = tblBuku.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu.");
            return;
        }
        Buku buku = new Buku().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        buku.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void tblBukuMouseClicked() {
        DefaultTableModel model = (DefaultTableModel) tblBuku.getModel();
        int row = tblBuku.getSelectedRow();
        if (row < 0) {
            return;
        }
        Buku buku = new Buku().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));

        txtIdBuku.setText(String.valueOf(buku.getIdbuku()));
        // pilih item combo berdasarkan id kategori (objek hasil getById berbeda instance dengan isi combo)
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getIdkategori() == buku.getKategori().getIdkategori()) {
                cmbKategori.setSelectedIndex(i);
                break;
            }
        }
        txtJudul.setText(buku.getJudul());
        txtPenerbit.setText(buku.getPenerbit());
        txtPenulis.setText(buku.getPenulis());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmBuku().setVisible(true));
    }
}