/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.sql.Date;

/**
 *
 * @author REZANUR AZIZAH
 */
public class Peminjaman {
    private Integer idPinjam;
    private String nimPeminjam;
    private String kodeLab;
    private Date tanggal;
    private String namaLab;
    private String prodiPemilik;

    public Peminjaman() {}

    public Peminjaman(Integer idPinjam, String nimPeminjam, String kodeLab, Date tanggal, String namaLab, String prodiPemilik) {
        this.idPinjam = idPinjam;
        this.nimPeminjam = nimPeminjam;
        this.kodeLab = kodeLab;
        this.tanggal = tanggal;
        this.namaLab = namaLab;
        this.prodiPemilik = prodiPemilik;
    }

    public Integer getIdPinjam() { return idPinjam; }
    public void setIdPinjam(Integer idPinjam) { this.idPinjam = idPinjam; }

    public String getNimPeminjam() { return nimPeminjam; }
    public void setNimPeminjam(String nimPeminjam) { this.nimPeminjam = nimPeminjam; }

    public String getKodeLab() { return kodeLab; }
    public void setKodeLab(String kodeLab) { this.kodeLab = kodeLab; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    public String getNamaLab() { return namaLab; }
    public void setNamaLab(String namaLab) { this.namaLab = namaLab; }

    public String getProdiPemilik() { return prodiPemilik; }
    public void setProdiPemilik(String prodiPemilik) { this.prodiPemilik = prodiPemilik; }    
}
