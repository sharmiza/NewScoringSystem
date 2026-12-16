// simpan performance atlet

package com.example.newscoringsystem.ai_analysis;

public class AthletePerformance {

    public int punchCount;
    public int punchPoints;

    public int kickCount;
    public int kickPoints;

    public int takedownCount;
    public int takedownPoints;

    public int invalidTakedownCount;

    public int binaanCount;
    public int teguranCount;
    public int peringatanCount;

    public int penaltyPoints;

    public boolean disqualified;

    // Constructor diperlukan oleh Firebase
    public AthletePerformance() {
    }

    // Jumlah mata serangan
    public int getTotalAttackPoints() {
        return punchPoints
                + kickPoints
                + takedownPoints;
    }

    // Jumlah teknik sah
    public int getTotalTechniques() {
        return punchCount
                + kickCount
                + takedownCount;
    }

    // Markah selepas penalti
    public int getNetScore() {
        return getTotalAttackPoints() - penaltyPoints;
    }

    // Peratus sumbangan pukulan
    public double getPunchPercentage() {
        if (getTotalAttackPoints() <= 0) {
            return 0;
        }

        return (punchPoints * 100.0)
                / getTotalAttackPoints();
    }

    // Peratus sumbangan tendangan
    public double getKickPercentage() {
        if (getTotalAttackPoints() <= 0) {
            return 0;
        }

        return (kickPoints * 100.0)
                / getTotalAttackPoints();
    }

    // Peratus sumbangan jatuhan
    public double getTakedownPercentage() {
        if (getTotalAttackPoints() <= 0) {
            return 0;
        }

        return (takedownPoints * 100.0)
                / getTotalAttackPoints();
    }

    // Jumlah rekod disiplin
    public int getTotalDisciplineEvents() {
        return binaanCount
                + teguranCount
                + peringatanCount;
    }
}
