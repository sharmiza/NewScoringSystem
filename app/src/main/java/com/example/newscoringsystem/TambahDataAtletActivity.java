package com.example.newscoringsystem;

public class TambahDataAtletActivity {
    public String nama;
    public String kontingen;
    public String gender;
    public String kategori;
    public String kelas;
    public double weight;

    // Constructor kosong wajib ada untuk Firebase
    public TambahDataAtletActivity() {}

    public TambahDataAtletActivity(String nama, String kontingen, String gender, String kategori, String kelas, double weight) {
        this.nama = nama;
        this.kontingen = kontingen;
        this.gender = gender;
        this.kategori = kategori;
        this.kelas = kelas;
        this.weight = weight;
    }
}