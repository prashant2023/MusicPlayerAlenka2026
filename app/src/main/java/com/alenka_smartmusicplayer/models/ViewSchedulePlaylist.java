package com.alenka_smartmusicplayer.models;

import java.io.Serializable;

public class ViewSchedulePlaylist implements Serializable {


    private String starttime = "";
    private String endtime = "";
    private String weekid = "";
    private String splPlaylist_Name = "";
    private String schid = "";


    public String getsplPlaylist_Name() {

        return splPlaylist_Name;
    }


    public void setsplPlaylist_Name(String splPlaylist_Name1) {
        splPlaylist_Name = splPlaylist_Name1;
    }

    public String getStartTime() {

        return starttime;
    }

    public String getSchid() {

        return schid;
    }

    public String getEndTime() {
        return endtime;
    }

    public void setEndTime(String entime) {
        endtime = entime;
    }

    public void setStarttime(String strtime) {
        starttime = strtime;
    }

    public String getweekid() {

        return weekid;
    }

    public void setweekid(String week) {
        weekid = week;
    }


    public void setschid(String schd) {
        schid = schd;
    }

}
