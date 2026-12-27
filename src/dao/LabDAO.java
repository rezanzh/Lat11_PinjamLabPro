/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import config.KoneksiDB;
import model.Lab;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author REZANUR AZIZAH
 */
public class LabDAO {
    public List<Lab> getAll(String keyword) throws SQLException {
        List<Lab> list = new ArrayList<>();
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        String sql = hasKeyword
                ? "SELECT kode_lab, nama_lab, prodi_pemilik FROM tb_lab WHERE kode_lab LIKE ? OR nama_lab LIKE ? OR prodi_pemilik LIKE ? ORDER BY kode_lab ASC"
                : "SELECT kode_lab, nama_lab, prodi_pemilik FROM tb_lab ORDER BY kode_lab ASC";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String kw = "%" + keyword.trim() + "%";
                ps.setString(1, kw);
                ps.setString(2, kw);
                ps.setString(3, kw);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Lab(
                            rs.getString("kode_lab"),
                            rs.getString("nama_lab"),
                            rs.getString("prodi_pemilik")
                    ));
                }
            }
        }
        return list;
    }

    public boolean insert(Lab lab) throws SQLException {
        String sql = "INSERT INTO tb_lab (kode_lab, nama_lab, prodi_pemilik) VALUES (?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lab.getKodeLab());
            ps.setString(2, lab.getNamaLab());
            ps.setString(3, lab.getProdiPemilik());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Lab lab) throws SQLException {
        String sql = "UPDATE tb_lab SET nama_lab = ?, prodi_pemilik = ? WHERE kode_lab = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lab.getNamaLab());
            ps.setString(2, lab.getProdiPemilik());
            ps.setString(3, lab.getKodeLab());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String kodeLab) throws SQLException {
        String sql = "DELETE FROM tb_lab WHERE kode_lab = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeLab);
            return ps.executeUpdate() > 0;
        }
    }
}
