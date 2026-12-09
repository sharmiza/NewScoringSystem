package com.example.newscoringsystem;

public class ModelJadual {
    public String id;
    public int noPerlawanan;
    public String kategori;
    public String jantina;
    public String kelas;
    public String pusingan;
    public String arena;

    public String namaMerah;
    public String kontingenMerah;

    public String namaBiru;
    public String kontingenBiru;

    public ModelJadual() {
        // Diperlukan oleh Firebase
    }

    public ModelJadual(String id, int noPerlawanan, String kategori, String jantina, String kelas,
                       String pusingan, String arena, String namaMerah, String kontingenMerah,
                       String namaBiru, String kontingenBiru) {
        this.id = id;
        this.noPerlawanan = noPerlawanan;
        this.kategori = kategori;
        this.jantina = jantina;
        this.kelas = kelas;
        this.pusingan = pusingan;
        this.arena = arena;
        this.namaMerah = namaMerah;
        this.kontingenMerah = kontingenMerah;
        this.namaBiru = namaBiru;
        this.kontingenBiru = kontingenBiru;
    }
}