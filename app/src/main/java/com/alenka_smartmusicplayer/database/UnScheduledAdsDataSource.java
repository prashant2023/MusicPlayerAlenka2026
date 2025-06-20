package com.alenka_smartmusicplayer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.alenka_smartmusicplayer.models.UnScheduledAdvertisements;

import java.io.File;
import java.sql.SQLException;
import java.util.ArrayList;

public class UnScheduledAdsDataSource {
    private final MySQLiteHelper dbHelper;
    private final String[] allColumns = {MySQLiteHelper.COLUMN_SCH_ADS_ID, MySQLiteHelper.COLUMN_SCH_ID,
            MySQLiteHelper.COLUMN_SCH_ADS_NAME, MySQLiteHelper.COLUMN_SCH_ADS_PATH, MySQLiteHelper.COLUMN_SCH_ADS_FILE_URL,
            MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS
    };
    private SQLiteDatabase database;

    public UnScheduledAdsDataSource(Context context) {
        dbHelper = MySQLiteHelper.getInstance(context);
    }

    public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    private UnScheduledAdvertisements createUnScheduledAds(UnScheduledAdvertisements advertisements) {
        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.COLUMN_SCH_ID, advertisements.getAdvtId());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_NAME, advertisements.getAdvtName());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_PATH, advertisements.getAdvtFilePath());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_FILE_URL, advertisements.getFilePath());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS, advertisements.getStatus_Download());

        long insertId = database.insert(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, null,
                values);
        Cursor cursor = database.query(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT,
                allColumns, MySQLiteHelper.COLUMN_SCH_ADS_ID + " = " + insertId, null,
                null, null, null);
        cursor.moveToFirst();
        UnScheduledAdvertisements advertisement = cursorToUnScheduledAds(cursor);
        cursor.close();

        return advertisement;
    }

    private UnScheduledAdvertisements cursorToUnScheduledAds(Cursor cursor) {
        UnScheduledAdvertisements advertisements = new UnScheduledAdvertisements();
        advertisements.setAdvtId(cursor.getString(0));
        advertisements.setAdvtName(cursor.getString(1));
        advertisements.setAdvtFilePath(cursor.getString(2));
        advertisements.setFilePath(cursor.getString(3));
        advertisements.setStatus_Download(cursor.getInt(4));
        return advertisements;
    }

    // Here we Check the Advertisements is Already Exist or not

    public void checkIfExistUnScheduledAds(UnScheduledAdvertisements advertisements) {
        Cursor cursor = database.query(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, allColumns,
                MySQLiteHelper.COLUMN_SCH_ID + " = " + "'" + advertisements.getAdvtId() + "'", null, null, null, null);
        if (cursor.getCount() == 0) {
            createUnScheduledAds(advertisements);
        } else {
            UpdateUnScheduledAds(advertisements);
        }
        cursor.close();
    }

    public void UpdateUnScheduledAds(UnScheduledAdvertisements advertisements) {
        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.COLUMN_SCH_ID, advertisements.getAdvtId());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_NAME, advertisements.getAdvtName());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_PATH, advertisements.getAdvtFilePath());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_FILE_URL, advertisements.getFilePath());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS, advertisements.getStatus_Download());
        database.update(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, values, MySQLiteHelper.COLUMN_SCH_ID + " = " + "'" + advertisements.getAdvtId() + "'", null);
    }

    public ArrayList<UnScheduledAdvertisements> getUnScheduledAdsThoseAreNotDownloaded() {
        ArrayList<UnScheduledAdvertisements> arrayList = new ArrayList<>();
        Cursor cursor = database.query(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, allColumns, MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS + " = " + 0, null, null, null, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            UnScheduledAdvertisements advertisements = cursorToUnScheduledAds(cursor);
            arrayList.add(advertisements);
            cursor.moveToNext();
        }
        cursor.close();
        return arrayList;
    }

    public void UpdateUnScheduledAdsDownloadStatusAndPath(UnScheduledAdvertisements advertisements) {
        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS, advertisements.getStatus_Download());
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_PATH, advertisements.getAdvtFilePath());

        database.update(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, values, "_id=" + advertisements.get_id(), null);

    }

    public ArrayList<UnScheduledAdvertisements> getAllUnScheduledAds() { //status =1, COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS
        ArrayList<UnScheduledAdvertisements> advertisementsArrayList = new ArrayList<>();
        Cursor cursor = database.query(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT,
                allColumns, MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS + " = " + 1,
                null, null, null, null);

        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            UnScheduledAdvertisements advertisements = cursorToUnScheduledAds(cursor);
            String songPath = advertisements.getAdvtFilePath();//getAdvtFilePath
            if (songPath != null) {
                File file = new File(songPath);
                if (file.exists()) {
                    advertisementsArrayList.add(advertisements);
                } else {
                    file.mkdir();
                    advertisementsArrayList.add(advertisements);
                }
            }
//                }else{
//                    String id = String.valueOf(advertisements.get_id());
//                    updateAdvColumnDownloadStatus(id);
//                }
            cursor.moveToNext();
        }
        cursor.close();
        return advertisementsArrayList;
    }

    public ArrayList<UnScheduledAdvertisements> getUnScheduledAds(String name) {//status =1,COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS
        try {
            ArrayList<UnScheduledAdvertisements> advertisementsArrayList = new ArrayList<>();
            String query = "select * from " + MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT +
                    " where " + MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS + " = " + 1 + " " + "AND" + " "
                    + MySQLiteHelper.COLUMN_SCH_ADS_NAME + " = " + "'" + name + "'";

            Cursor cursor = database.rawQuery(query, null);
            while (!cursor.isAfterLast()) {
                cursor.moveToFirst();
                UnScheduledAdvertisements advertisements = cursorToUnScheduledAds(cursor);
                String songPath = advertisements.getAdvtId();
                if (songPath != null) {
                    advertisementsArrayList.add(advertisements);
                }

                cursor.moveToNext();
            }
            cursor.close();
            return advertisementsArrayList;
        } catch (Exception e) {
            e.getCause();
        }
        return null;
    }

    public void deleteUnScheduledAdsIfNotInServer() {
        database.delete(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, null, null);
    }

    public void deleteUnScheduledAds(UnScheduledAdvertisements ads, boolean deleteSourceFile) {
        try {
            if (!database.isOpen())
                open();
            String id = ads.getAdvtId();
            database.delete(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, MySQLiteHelper.COLUMN_SCH_ID
                    + " = " + id, null);

            if (deleteSourceFile) {
                String songpath = ads.getAdvtFilePath();
                File file = new File(songpath);
                if (file.exists()) {
                    file.delete();
                }
            }

        } catch (Exception e) {
            e.getCause();
        }

    }


    //TODO: update the status download or not
    public void updateUnScheduledAdsColumnDownloadStatus(String id) {
        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.COLUMN_SCH_ADS_SET_DOWNLOAD_STATUS, 0);
        // values.put(MySQLiteHelper.COLUMN_SONG_PATH, songs.getSongPath());
        database.update(MySQLiteHelper.TABLE_UNSCHEDULED_ADVERTISEMENT, values, "_id=" + id, null);
        // updating row
//        database.update(MySQLiteHelper.TABLE_SONGS, values, MySQLiteHelper.COLUMN_TITLE_ID + " = ?", new String[]{String.valueOf(songs.getTitle_Id())});

    }

    //TODO: Getting the IS_TIME Type Advertisement here


}
