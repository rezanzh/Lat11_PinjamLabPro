/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author REZANUR AZIZAH
 */
public class Lab {
    private String kodeLab;
    private String namaLab;
    private String prodiPemilik;

    public Lab() {}

    public Lab(String kodeLab, String namaLab, String prodiPemilik) {
        this.kodeLab = kodeLab;
        this.namaLab = namaLab;
        this.prodiPemilik = prodiPemilik;
    }

    public String getKodeLab() { return kodeLab; }
    public void setKodeLab(String kodeLab) { this.kodeLab = kodeLab; }

    public String getNamaLab() { return namaLab; }
    public void setNamaLab(String namaLab) { this.namaLab = namaLab; }

    public String getProdiPemilik() { return prodiPemilik; }
    public void setProdiPemilik(String prodiPemilik) { this.prodiPemilik = prodiPemilik; }

    @Override
    public String toString() {
        return kodeLab + " - " + namaLab + " (" + prodiPemilik + ")";
    }    
}
