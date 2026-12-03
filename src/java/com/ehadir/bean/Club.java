package com.ehadir.bean;

import java.io.Serializable;

public class Club implements Serializable {

    private int clubId;
    private String clubName;

    public Club() {
    }

    public int getClubId() { return clubId; }
    public void setClubId(int clubId) { this.clubId = clubId; }

    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }
}