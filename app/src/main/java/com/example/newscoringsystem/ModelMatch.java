package com.example.newscoringsystem;

public class ModelMatch {
    private String matchId;
    private String matchNumber;
    private String category;
    private String arena;
    private String status; // "QUEUED", "ACTIVE", "COMPLETED"
    private String redName;
    private String redContingent;
    private String blueName;
    private String blueContingent;
    private String winner;

    public ModelMatch() {
        // Diperlukan oleh Firebase
    }

    public ModelMatch(String matchId, String matchNumber, String category, String arena, String status,
                      String redName, String redContingent, String blueName, String blueContingent) {
        this.matchId = matchId;
        this.matchNumber = matchNumber;
        this.category = category;
        this.arena = arena;
        this.status = status;
        this.redName = redName;
        this.redContingent = redContingent;
        this.blueName = blueName;
        this.blueContingent = blueContingent;
        this.winner = "";
    }

    // Getters & Setters
    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public String getMatchNumber() { return matchNumber; }
    public void setMatchNumber(String matchNumber) { this.matchNumber = matchNumber; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getArena() { return arena; }
    public void setArena(String arena) { this.arena = arena; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRedName() { return redName; }
    public void setRedName(String redName) { this.redName = redName; }

    public String getRedContingent() { return redContingent; }
    public void setRedContingent(String redContingent) { this.redContingent = redContingent; }

    public String getBlueName() { return blueName; }
    public void setBlueName(String blueName) { this.blueName = blueName; }

    public String getBlueContingent() { return blueContingent; }
    public void setBlueContingent(String blueContingent) { this.blueContingent = blueContingent; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }
}