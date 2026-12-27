/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.KoneksiDB;
import model.Peminjaman;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author REZANUR AZIZAH
 */
public class PeminjamanDAO {
    public List<Peminjaman> getAll(String keyword) throws SQLException {
        List<Peminjaman> list = new ArrayList<>();
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pinjam, p.nim_peminjam, p.kode_lab, p.tanggal, l.nama_lab, l.prodi_pemilik " +
                "FROM tb_peminjaman p JOIN tb_lab l ON p.kode_lab = l.kode_lab "
        );

        if (hasKeyword) {
            sql.append("WHERE p.nim_peminjam LIKE ? OR p.kode_lab LIKE ? OR l.nama_lab LIKE ? OR l.prodi_pemilik LIKE ? OR CAST(p.id_pinjam AS CHAR) LIKE ? ");
        }
        sql.append("ORDER BY p.tanggal DESC, p.id_pinjam DESC");

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKeyword) {
                String kw = "%" + keyword.trim() + "%";
                for (int i = 1; i <= 5; i++) {
                    ps.setString(i, kw);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Peminjaman(
                            rs.getInt("id_pinjam"),
                            rs.getString("nim_peminjam"),
                            rs.getString("kode_lab"),
                            rs.getDate("tanggal"),
                            rs.getString("nama_lab"),
                            rs.getString("prodi_pemilik")
                    ));
                }
            }
        }
        return list;
    }

    public boolean insert(Peminjaman p) throws SQLException {
        String sql = "INSERT INTO tb_peminjaman (nim_peminjam, kode_lab, tanggal) VALUES (?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNimPeminjam());
            ps.setString(2, p.getKodeLab());
            ps.setDate(3, p.getTanggal());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Peminjaman p) throws SQLException {
        String sql = "UPDATE tb_peminjaman SET nim_peminjam = ?, kode_lab = ?, tanggal = ? WHERE id_pinjam = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNimPeminjam());
            ps.setString(2, p.getKodeLab());
            ps.setDate(3, p.getTanggal());
            ps.setInt(4, p.getIdPinjam());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPinjam) throws SQLException {
        String sql = "DELETE FROM tb_peminjaman WHERE id_pinjam = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPinjam);
            return ps.executeUpdate() > 0;
        }
    }

    public void exportCsv(String keyword, File targetFile) throws SQLException, IOException {
        List<Peminjaman> items = getAll(keyword);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(targetFile))) {
            bw.write("ID Pinjam,NIM Peminjam,Kode Lab,Nama Lab,Prodi Pemilik,Tanggal");
            bw.newLine();
            for (Peminjaman p : items) {
                bw.write(escapeCsv(String.valueOf(p.getIdPinjam())) + "," +
                        escapeCsv(p.getNimPeminjam()) + "," +
                        escapeCsv(p.getKodeLab()) + "," +
                        escapeCsv(p.getNamaLab()) + "," +
                        escapeCsv(p.getProdiPemilik()) + "," +
                        escapeCsv(String.valueOf(p.getTanggal())));
                bw.newLine();
            }
        }
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        String escaped = val.replace("\"", "\"\"");
        return (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n"))
                ? "\"" + escaped + "\""
                : escaped;
    }
}
