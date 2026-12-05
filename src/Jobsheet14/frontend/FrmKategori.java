package Jobsheet14.frontend;

import Jobsheet14.backend.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmKategori extends JFrame {
    private JTextField txtIdKategori = new JTextField();
    private JTextField txtNama = new JTextField();
    private JTextField txtKeterangan = new JTextField();
    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnHapus = new JButton("Hapus");
    private JButton btnTambahBaru = new JButton("Tambah Baru");
    private JTextField txtCari = new JTextField();
    private JButton btnCari = new JButton("Cari");
    private JTable tblKategori = new JTable();

    public FrmKategori() {
        initComponents();
        tampilkanData();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("Form Kategori");
        setSize(560, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblId = new JLabel("ID Kategori");
        lblId.setBounds(20, 20, 100, 25);
        add(lblId);

        JLabel lblNama = new JLabel("Nama Kategori");
        lblNama.setBounds(20, 55, 100, 25);
        add(lblNama);

        JLabel lblKet = new JLabel("Keterangan");
        lblKet.setBounds(20, 90, 100, 25);
        add(lblKet);

        txtIdKategori.setEnabled(false);
        txtIdKategori.setBounds(130, 20, 80, 25);
        add(txtIdKategori);

        txtNama.setBounds(130, 55, 250, 25);
        add(txtNama);

        txtKeterangan.setBounds(130, 90, 250, 25);
        add(txtKeterangan);

        btnSimpan.setBounds(20, 130, 90, 28);
        add(btnSimpan);

        btnTambahBaru.setBounds(20, 170, 110, 28);
        add(btnTambahBaru);

        btnHapus.setBounds(140, 170, 80, 28);
        add(btnHapus);

        txtCari.setBounds(230, 170, 190, 28);
        add(txtCari);

        btnCari.setBounds(430, 170, 80, 28);
        add(btnCari);

        JScrollPane scroll = new JScrollPane(tblKategori);
        scroll.setBounds(20, 215, 490, 220);
        add(scroll);

        // Event handler
        btnSimpan.addActionListener((ActionEvent evt) -> btnSimpanActionPerformed(evt));
        btnHapus.addActionListener((ActionEvent evt) -> btnHapusActionPerformed(evt));
        btnTambahBaru.addActionListener((ActionEvent evt) -> btnTambahBaruActionPerformed(evt));
        btnCari.addActionListener((ActionEvent evt) -> btnCariActionPerformed(evt));
        tblKategori.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblKategoriMouseClicked(evt);
            }
        });
    }

    public void kosongkanForm() {
        txtIdKategori.setText("0");
        txtNama.setText("");
        txtKeterangan.setText("");
    }

    public void tampilkanData() {
        String[] kolom = {"ID", "Nama", "Keterangan"};
        ArrayList<Kategori> list = new Kategori().getAll();
        Object rowData[] = new Object[3];

        tblKategori.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Kategori kat : list) {
            rowData[0] = kat.getIdkategori();
            rowData[1] = kat.getNama();
            rowData[2] = kat.getKeterangan();

            ((DefaultTableModel) tblKategori.getModel()).addRow(rowData);
        }
    }

    public void cari(String keyword) {
        String[] kolom = {"ID", "Nama", "Keterangan"};
        ArrayList<Kategori> list = new Kategori().search(keyword);
        Object rowData[] = new Object[3];

        tblKategori.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Kategori kat : list) {
            rowData[0] = kat.getIdkategori();
            rowData[1] = kat.getNama();
            rowData[2] = kat.getKeterangan();

            ((DefaultTableModel) tblKategori.getModel()).addRow(rowData);
        }
    }

    private void btnSimpanActionPerformed(ActionEvent evt) {
        Kategori kat = new Kategori();
        kat.setIdkategori(Integer.parseInt(txtIdKategori.getText()));
        kat.setNama(txtNama.getText());
        kat.setKeterangan(txtKeterangan.getText());
        kat.save();
        txtIdKategori.setText(Integer.toString(kat.getIdkategori()));
        tampilkanData();
    }

    private void btnHapusActionPerformed(ActionEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblKategori.getModel();
        int row = tblKategori.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu.");
            return;
        }

        Kategori kat = new Kategori().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        kat.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void btnTambahBaruActionPerformed(ActionEvent evt) {
        kosongkanForm();
    }

    private void btnCariActionPerformed(ActionEvent evt) {
        cari(txtCari.getText());
    }

    private void tblKategoriMouseClicked(MouseEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblKategori.getModel();
        int row = tblKategori.getSelectedRow();
        if (row < 0) {
            return;
        }

        txtIdKategori.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        txtKeterangan.setText(model.getValueAt(row, 2).toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmKategori().setVisible(true));
    }
}