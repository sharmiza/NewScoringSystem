//connect dengan item_pesilat.xml
package com.example.newscoringsystem;

public class ModelPesilat {
    public String id;
    public String name;
    public String kontingen;
    public String gender;
    public String kategori;
    public String kelas;
    public double weight;
    public int noUndian;

    // Constructor kosong diperlukan oleh Firebase
    public ModelPesilat() {
    }

    public ModelPesilat(String id, String name, String kontingen, String gender, String kategori, String kelas, double weight) {
        this.id = id;
        this.name = name;
        this.kontingen = kontingen;
        this.gender = gender;
        this.kategori = kategori;
        this.kelas = kelas;
        this.weight = weight;
        this.noUndian = 0;
    }
}