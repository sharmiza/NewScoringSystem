package com.example.newscoringsystem;

public class JudgeInputActivity {
    public String key;
    public String judge_id;
    public String corner;
    public int points;
    public long timestamp;
    public boolean processed;

    public JudgeInputActivity() {} // Constructor kosong wajib untuk Firebase

    public JudgeInputActivity(String key, String judge_id, String corner, int points){
        this.key = key;
        this.judge_id = judge_id;
        this.corner = corner;
        this.points = points;
    }
}