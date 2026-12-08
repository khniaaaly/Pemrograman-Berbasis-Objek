package Jobsheet14.frontend;

import Jobsheet14.backend.*;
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

        txtIdBuku.setText("");
        txtIdBuku.setEnabled(false);
        txtIdBuku.setBounds(130, 20, 80, 25);
        add(txtIdBuku);
        cmbKategori.setBounds(130, 55, 200, 25);
        add(cmbKategori);
        txtIdBuku.setText("");
        txtJudul.setBounds(130, 90, 440, 25);
        add(txtJudul);
        txtIdBuku.setText("");
        txtPenerbit.setBounds(130, 125, 200, 25);
        add(txtPenerbit);
        txtIdBuku.setText("");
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

        tblBuku.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Title 1", "Title 2", "Title 3", "Title 4"}
        ));
        JScrollPane scroll = new JScrollPane(tblBuku);
        scroll.setBounds(20, 285, 550, 230);
        add(scroll);

        btnSimpan.addActionListener(evt -> btnSimpanActionPerformed(evt));
        btnHapus.addActionListener(evt -> btnHapusActionPerformed(evt));
        btnTambahBaru.addActionListener(evt -> btnTambahBaruActionPerformed(evt));
        btnCari.addActionListener(evt -> btnCariActionPerformed(evt));
        tblBuku.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblBukuMouseClicked(evt);
            }
        });
    }

    public void kosongkanForm() {
        txtIdBuku.setText("0");
        cmbKategori.setSelectedIndex(0);
        txtJudul.setText("");
        txtPenulis.setText("");
        txtPenerbit.setText("");
    }

    public void tampilkanData() {
        String[] kolom = {"ID", "Kategori", "Judul", "Penulis", "Penerbit"};
        ArrayList<Buku> list = new Buku().getAll();
        Object rowData[] = new Object[5];

        tblBuku.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (int i = 0; i < list.size(); i++) {
            rowData[0] = list.get(i).getIdbuku();
            rowData[1] = list.get(i).getKategori().getNama();
            rowData[2] = list.get(i).getJudul();
            rowData[3] = list.get(i).getPenulis();
            rowData[4] = list.get(i).getPenerbit();
            
            ((DefaultTableModel) tblBuku.getModel()).addRow(rowData);
        }
    }

    public void cari(String keyword) {
        String[] kolom = {"ID", "Kategori", "Judul", "Penulis", "Penerbit"};
        ArrayList<Buku> list = new Buku().search(keyword);
        Object rowData[] = new Object[5];

        tblBuku.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Buku buku : list) {
            rowData[0] = buku.getIdbuku();
            rowData[1] = buku.getKategori().getNama();
            rowData[2] = buku.getJudul();
            rowData[3] = buku.getPenulis();
            rowData[4] = buku.getPenerbit();

            ((DefaultTableModel) tblBuku.getModel()).addRow(rowData);
        }
    }

    public void tampilkanCmbKategori() {
        cmbKategori.setModel(new DefaultComboBoxModel (new Kategori().getAll().toArray()));
    }

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        Buku buku = new Buku();
        buku.setIdbuku(Integer.parseInt(txtIdBuku.getText()));
        buku.setKategori((Kategori) cmbKategori.getSelectedItem());
        buku.setJudul(txtJudul.getText());
        buku.setPenulis(txtPenulis.getText());
        buku.setPenerbit(txtPenerbit.getText());
        buku.save();

        txtIdBuku.setText(Integer.toString(buku.getIdbuku()));

        tampilkanData();
    }

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblBuku.getModel();
        int row = tblBuku.getSelectedRow();

        Buku buku = new Buku(). getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        buku.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void btnTambahBaruActionPerformed(java.awt.event.ActionEvent evt) {
        kosongkanForm();
    }

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {
        cari(txtCari.getText());
    }

    private void tblBukuMouseClicked(java.awt.event.MouseEvent evt) {
        DefaultTableModel model = (DefaultTableModel) tblBuku.getModel();
        int row = tblBuku.getSelectedRow();
        if (row < 0) {
            return;
        }
        Buku buku = new Buku();

        buku = buku.getById(Integer.parseInt(model.getValueAt(row, 0).toString()));

        txtIdBuku.setText(String.valueOf(buku.getIdbuku()));
        cmbKategori.getModel().setSelectedItem(buku.getKategori());
        txtJudul.setText(buku.getJudul());
        txtPenerbit.setText(buku.getPenerbit());
        txtPenulis.setText(buku.getPenulis());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmBuku().setVisible(true));
    }
}