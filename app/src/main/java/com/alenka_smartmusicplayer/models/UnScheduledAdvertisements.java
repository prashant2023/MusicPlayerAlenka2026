package com.alenka_smartmusicplayer.models;

import java.io.Serializable;

public class UnScheduledAdvertisements implements Serializable {
    String AdvtId;
    String AdvtName;
    String CmpName;
    String PlayerType;
    String AdvtTypeId;
    String StartDate;
    String EndDate;
    String StartTime;
    String FilePath;
    String IsCountry;
    String IsState;
    String IsCity;
    String IsDealer;
    String IsClient;
    String StateCountryId;
    String CityStateId;
    String CityCountryId;
    String DealerCountryId;
    String ClientCountryId;
    String IsToken;
    String TokenDealerId;
    String DealerId;
    String IsTime;
    String IsMinute;
    String IsSong;
    String TotalMinutes;
    String TotalSongs;
    String IsActive;
    String SrNo;
    String IsVideo;
    String IsVideoMute;
    String IsPicture;
    String IsBetween;
    String bStime;
    String bEtime;
    String playingType;
    String IsEndDateCheck;
    String AdvtDisplayName;
    String pMode;
    String advtStartDate;
    String AdvtFilePath;
    String AdvtTime;
    String AdvtTypeName;
    private long _id = 0;
    private int status_Download = 0;

    public UnScheduledAdvertisements() {
    }

    public UnScheduledAdvertisements(String advtId, String advtName, String filePath, String isToken, String advtDisplayName, String pMode, String advtFilePath) {
        AdvtId = advtId;
        AdvtName = advtName;
        FilePath = filePath;
        IsToken = isToken;
        AdvtDisplayName = advtDisplayName;
        this.pMode = pMode;
        AdvtFilePath = advtFilePath;
    }

    public String getAdvtId() {
        return AdvtId;
    }

    public long get_id() {
        return _id;
    }

    public void set_id(long _id) {
        this._id = _id;
    }

    public void setAdvtId(String advtId)
    {
        AdvtId = advtId;
    }

    public String getAdvtName() {
        return AdvtName;
    }

    public void setAdvtName(String advtName) {
        AdvtName = advtName;
    }

    public String getCmpName() {
        return CmpName;
    }

    public void setCmpName(String cmpName) {
        CmpName = cmpName;
    }

    public String getPlayerType() {
        return PlayerType;
    }

    public void setPlayerType(String playerType) {
        PlayerType = playerType;
    }

    public String getAdvtTypeId() {
        return AdvtTypeId;
    }

    public void setAdvtTypeId(String advtTypeId) {
        AdvtTypeId = advtTypeId;
    }

    public String getStartDate() {
        return StartDate;
    }

    public void setStartDate(String startDate) {
        StartDate = startDate;
    }

    public String getEndDate() {
        return EndDate;
    }

    public void setEndDate(String endDate) {
        EndDate = endDate;
    }

    public String getStartTime() {
        return StartTime;
    }

    public void setStartTime(String startTime) {
        StartTime = startTime;
    }

    public String getFilePath() {
        return FilePath;
    }

    public void setFilePath(String filePath) {
        FilePath = filePath;
    }

    public String getIsCountry() {
        return IsCountry;
    }

    public void setIsCountry(String isCountry) {
        IsCountry = isCountry;
    }

    public String getIsState() {
        return IsState;
    }

    public void setIsState(String isState) {
        IsState = isState;
    }

    public String getIsCity() {
        return IsCity;
    }

    public void setIsCity(String isCity) {
        IsCity = isCity;
    }

    public String getIsDealer() {
        return IsDealer;
    }

    public void setIsDealer(String isDealer) {
        IsDealer = isDealer;
    }

    public String getIsClient() {
        return IsClient;
    }

    public void setIsClient(String isClient) {
        IsClient = isClient;
    }

    public String getStateCountryId() {
        return StateCountryId;
    }

    public void setStateCountryId(String stateCountryId) {
        StateCountryId = stateCountryId;
    }

    public String getCityStateId() {
        return CityStateId;
    }

    public void setCityStateId(String cityStateId) {
        CityStateId = cityStateId;
    }

    public String getCityCountryId() {
        return CityCountryId;
    }

    public void setCityCountryId(String cityCountryId) {
        CityCountryId = cityCountryId;
    }

    public String getDealerCountryId() {
        return DealerCountryId;
    }

    public void setDealerCountryId(String dealerCountryId) {
        DealerCountryId = dealerCountryId;
    }

    public String getClientCountryId() {
        return ClientCountryId;
    }

    public void setClientCountryId(String clientCountryId) {
        ClientCountryId = clientCountryId;
    }

    public String getIsToken() {
        return IsToken;
    }

    public void setIsToken(String isToken) {
        IsToken = isToken;
    }

    public String getTokenDealerId() {
        return TokenDealerId;
    }

    public void setTokenDealerId(String tokenDealerId) {
        TokenDealerId = tokenDealerId;
    }

    public String getDealerId() {
        return DealerId;
    }

    public void setDealerId(String dealerId) {
        DealerId = dealerId;
    }

    public String getIsTime() {
        return IsTime;
    }

    public void setIsTime(String isTime) {
        IsTime = isTime;
    }

    public String getIsMinute() {
        return IsMinute;
    }

    public void setIsMinute(String isMinute) {
        IsMinute = isMinute;
    }

    public String getIsSong() {
        return IsSong;
    }

    public void setIsSong(String isSong) {
        IsSong = isSong;
    }

    public String getTotalMinutes() {
        return TotalMinutes;
    }

    public void setTotalMinutes(String totalMinutes) {
        TotalMinutes = totalMinutes;
    }

    public String getTotalSongs() {
        return TotalSongs;
    }

    public void setTotalSongs(String totalSongs) {
        TotalSongs = totalSongs;
    }

    public String getIsActive() {
        return IsActive;
    }

    public void setIsActive(String isActive) {
        IsActive = isActive;
    }

    public String getSrNo() {
        return SrNo;
    }

    public void setSrNo(String srNo) {
        SrNo = srNo;
    }

    public String getIsVideo() {
        return IsVideo;
    }

    public void setIsVideo(String isVideo) {
        IsVideo = isVideo;
    }

    public String getIsVideoMute() {
        return IsVideoMute;
    }

    public void setIsVideoMute(String isVideoMute) {
        IsVideoMute = isVideoMute;
    }

    public String getIsPicture() {
        return IsPicture;
    }

    public void setIsPicture(String isPicture) {
        IsPicture = isPicture;
    }

    public String getIsBetween() {
        return IsBetween;
    }

    public void setIsBetween(String isBetween) {
        IsBetween = isBetween;
    }

    public String getbStime() {
        return bStime;
    }

    public void setbStime(String bStime) {
        this.bStime = bStime;
    }

    public String getbEtime() {
        return bEtime;
    }

    public void setbEtime(String bEtime) {
        this.bEtime = bEtime;
    }

    public String getPlayingType() {
        return playingType;
    }

    public void setPlayingType(String playingType) {
        this.playingType = playingType;
    }

    public String getIsEndDateCheck() {
        return IsEndDateCheck;
    }

    public void setIsEndDateCheck(String isEndDateCheck) {
        IsEndDateCheck = isEndDateCheck;
    }

    public String getAdvtDisplayName() {
        return AdvtDisplayName;
    }

    public void setAdvtDisplayName(String advtDisplayName) {
        AdvtDisplayName = advtDisplayName;
    }

    public String getpMode() {
        return pMode;
    }

    public void setpMode(String pMode) {
        this.pMode = pMode;
    }

    public String getAdvtStartDate() {
        return advtStartDate;
    }

    public void setAdvtStartDate(String advtStartDate) {
        this.advtStartDate = advtStartDate;
    }

    public String getAdvtFilePath() {
        return AdvtFilePath;
    }

    public void setAdvtFilePath(String advtFilePath) {
        AdvtFilePath = advtFilePath;
    }

    public String getAdvtTime() {
        return AdvtTime;
    }

    public void setAdvtTime(String advtTime) {
        AdvtTime = advtTime;
    }

    public String getAdvtTypeName() {
        return AdvtTypeName;
    }

    public void setAdvtTypeName(String advtTypeName) {
        AdvtTypeName = advtTypeName;
    }

    public int getStatus_Download() {
        return status_Download;
    }

    public void setStatus_Download(int status_Download) {
        this.status_Download = status_Download;
    }
}
