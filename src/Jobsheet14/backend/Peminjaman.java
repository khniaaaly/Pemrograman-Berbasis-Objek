package Jobsheet14.backend;

import java.sql.*;
import java.util.ArrayList;

public class Peminjaman {
    private int idpeminjaman;
    private Anggota anggota = new Anggota();
    private Buku buku = new Buku();
    private String tanggalPinjam;   // format YYYY-MM-DD
    private String tanggalKembali;  // null / kosong = belum dikembalikan

    public Peminjaman() {
    }

    public Peminjaman(Anggota anggota, Buku buku, String tglPinjam, String tglKembali) {
        this.anggota = anggota;
        this.buku = buku;
        this.tanggalPinjam = tglPinjam;
        this.tanggalKembali = tglKembali;
    }

    public int getIdpeminjaman() { return idpeminjaman; }
    public void setIdpeminjaman(int idpeminjaman) { this.idpeminjaman = idpeminjaman; }

    public Anggota getAnggota() { return anggota; }
    public void setAnggota(Anggota anggota) { this.anggota = anggota; }

    public Buku getBuku() { return buku; }
    public void setBuku(Buku buku) { this.buku = buku; }

    public String getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(String tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public String getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(String tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    private static final String SELECT_DASAR = "SELECT "
            + " p.idpeminjaman AS idpeminjaman, "
            + " p.tanggalpinjam AS tanggalpinjam, "
            + " p.tanggalkembali AS tanggalkembali, "
            + " a.idanggota AS idanggota, "
            + " a.nama AS namaanggota, "
            + " a.alamat AS alamat, "
            + " a.telepon AS telepon, "
            + " b.idbuku AS idbuku, "
            + " b.judul AS judul, "
            + " b.penerbit AS penerbit, "
            + " b.penulis AS penulis "
            + " FROM peminjaman p "
            + " LEFT JOIN anggota a ON p.idanggota = a.idanggota "
            + " LEFT JOIN buku b ON p.idbuku = b.idbuku ";

    private static Peminjaman dariResultSet(ResultSet rs) throws SQLException {
        Peminjaman p = new Peminjaman();
        p.setIdpeminjaman(rs.getInt("idpeminjaman"));
        p.setTanggalPinjam(rs.getString("tanggalpinjam"));
        p.setTanggalKembali(rs.getString("tanggalkembali"));

        p.getAnggota().setIdanggota(rs.getInt("idanggota"));
        p.getAnggota().setNama(rs.getString("namaanggota"));
        p.getAnggota().setAlamat(rs.getString("alamat"));
        p.getAnggota().setTelepon(rs.getString("telepon"));

        p.getBuku().setIdbuku(rs.getInt("idbuku"));
        p.getBuku().setJudul(rs.getString("judul"));
        p.getBuku().setPenerbit(rs.getString("penerbit"));
        p.getBuku().setPenulis(rs.getString("penulis"));
        return p;
    }

    public Peminjaman getById(int id) {
        Peminjaman p = new Peminjaman();
        ResultSet rs = DBHelper.selectQuery(SELECT_DASAR + " WHERE p.idpeminjaman = '" + id + "'");
        try {
            while (rs.next()) {
                p = dariResultSet(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return p;
    }

    public ArrayList<Peminjaman> getAll() {
        ArrayList<Peminjaman> list = new ArrayList<>();
        ResultSet rs = DBHelper.selectQuery(SELECT_DASAR);
        try {
            while (rs.next()) {
                list.add(dariResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public ArrayList<Peminjaman> search(String keyword) {
        ArrayList<Peminjaman> list = new ArrayList<>();
        ResultSet rs = DBHelper.selectQuery(SELECT_DASAR
                + " WHERE a.nama LIKE '%" + keyword + "%' "
                + " OR b.judul LIKE '%" + keyword + "%' "
                + " OR p.tanggalpinjam LIKE '%" + keyword + "%' "
                + " OR p.tanggalkembali LIKE '%" + keyword + "%' ");
        try {
            while (rs.next()) {
                list.add(dariResultSet(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Tanggal kosong disimpan sebagai NULL (belum dikembalikan)
    private String sqlTanggal(String tgl) {
        if (tgl == null || tgl.trim().isEmpty()) {
            return "NULL";
        }
        return "'" + tgl.trim() + "'";
    }

    public void save() {
        if (getById(idpeminjaman).getIdpeminjaman() == 0) {
            String SQL = "INSERT INTO peminjaman (idanggota, idbuku, tanggalpinjam, tanggalkembali) VALUES("
                    + " '" + this.anggota.getIdanggota() + "', "
                    + " '" + this.buku.getIdbuku() + "', "
                    + " " + sqlTanggal(this.tanggalPinjam) + ", "
                    + " " + sqlTanggal(this.tanggalKembali) + " "
                    + " )";
            this.idpeminjaman = DBHelper.insertQueryGetId(SQL);
        } else {
            String SQL = "UPDATE peminjaman SET "
                    + " idanggota = '" + this.anggota.getIdanggota() + "', "
                    + " idbuku = '" + this.buku.getIdbuku() + "', "
                    + " tanggalpinjam = " + sqlTanggal(this.tanggalPinjam) + ", "
                    + " tanggalkembali = " + sqlTanggal(this.tanggalKembali) + " "
                    + " WHERE idpeminjaman = '" + this.idpeminjaman + "'";
            DBHelper.executeQuery(SQL);
        }
    }

    public void delete() {
        String SQL = "DELETE FROM peminjaman WHERE idpeminjaman = '" + this.idpeminjaman + "'";
        DBHelper.executeQuery(SQL);
    }
}