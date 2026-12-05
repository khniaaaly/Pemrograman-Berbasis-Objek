package Jobsheet14.frontend;

import Jobsheet14.backend.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmAnggota extends JFrame {

    private JTextField txtIdAnggota = new JTextField();
    private JTextField txtNama = new JTextField();
    private JTextField txtAlamat = new JTextField();
    private JTextField txtTelepon = new JTextField();
    private JButton btnSimpan = new JButton("Simpan");
    private JButton btnHapus = new JButton("Hapus");
    private JButton btnTambahBaru = new JButton("Tambah Baru");
    private JTextField txtCari = new JTextField();
    private JButton btnCari = new JButton("Cari");
    private JTable tblAnggota = new JTable();

    public FrmAnggota() {
        initComponents();
        tampilkanData();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("Form Anggota");
        setSize(560, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        String[] label = {"ID Anggota", "Nama", "Alamat", "Telepon"};
        for (int i = 0; i < label.length; i++) {
            JLabel l = new JLabel(label[i]);
            l.setBounds(20, 20 + i * 35, 100, 25);
            add(l);
        }

        txtIdAnggota.setEnabled(false);
        txtIdAnggota.setBounds(130, 20, 80, 25);
        add(txtIdAnggota);
        txtNama.setBounds(130, 55, 250, 25);
        add(txtNama);
        txtAlamat.setBounds(130, 90, 250, 25);
        add(txtAlamat);
        txtTelepon.setBounds(130, 125, 150, 25);
        add(txtTelepon);

        btnSimpan.setBounds(20, 165, 90, 28);
        add(btnSimpan);
        btnTambahBaru.setBounds(20, 205, 110, 28);
        add(btnTambahBaru);
        btnHapus.setBounds(140, 205, 80, 28);
        add(btnHapus);
        txtCari.setBounds(230, 205, 190, 28);
        add(txtCari);
        btnCari.setBounds(430, 205, 80, 28);
        add(btnCari);

        JScrollPane scroll = new JScrollPane(tblAnggota);
        scroll.setBounds(20, 250, 490, 230);
        add(scroll);

        btnSimpan.addActionListener(e -> btnSimpanActionPerformed());
        btnHapus.addActionListener(e -> btnHapusActionPerformed());
        btnTambahBaru.addActionListener(e -> kosongkanForm());
        btnCari.addActionListener(e -> cari(txtCari.getText()));
        tblAnggota.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblAnggotaMouseClicked();
            }
        });
    }

    public void kosongkanForm() {
        txtIdAnggota.setText("0");
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelepon.setText("");
    }

    public void tampilkanData() {
        isiTabel(new Anggota().getAll());
    }

    public void cari(String keyword) {
        isiTabel(new Anggota().search(keyword));
    }

    private void isiTabel(ArrayList<Anggota> list) {
        String[] kolom = {"ID", "Nama", "Alamat", "Telepon"};
        Object rowData[] = new Object[4];

        tblAnggota.setModel(new DefaultTableModel(new Object[][]{}, kolom));

        for (Anggota a : list) {
            rowData[0] = a.getIdanggota();
            rowData[1] = a.getNama();
            rowData[2] = a.getAlamat();
            rowData[3] = a.getTelepon();
            ((DefaultTableModel) tblAnggota.getModel()).addRow(rowData);
        }
    }

    private void btnSimpanActionPerformed() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama anggota harus diisi.");
            return;
        }
        Anggota a = new Anggota();
        a.setIdanggota(Integer.parseInt(txtIdAnggota.getText()));
        a.setNama(txtNama.getText());
        a.setAlamat(txtAlamat.getText());
        a.setTelepon(txtTelepon.getText());
        a.save();
        txtIdAnggota.setText(Integer.toString(a.getIdanggota()));
        tampilkanData();
    }

    private void btnHapusActionPerformed() {
        DefaultTableModel model = (DefaultTableModel) tblAnggota.getModel();
        int row = tblAnggota.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu.");
            return;
        }
        Anggota a = new Anggota().getById(Integer.parseInt(model.getValueAt(row, 0).toString()));
        a.delete();
        kosongkanForm();
        tampilkanData();
    }

    private void tblAnggotaMouseClicked() {
        DefaultTableModel model = (DefaultTableModel) tblAnggota.getModel();
        int row = tblAnggota.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtIdAnggota.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(String.valueOf(model.getValueAt(row, 1)));
        txtAlamat.setText(String.valueOf(model.getValueAt(row, 2)));
        txtTelepon.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmAnggota().setVisible(true));
    }
}