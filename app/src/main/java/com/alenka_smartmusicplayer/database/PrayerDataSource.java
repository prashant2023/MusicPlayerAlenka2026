package com.alenka_smartmusicplayer.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.alenka_smartmusicplayer.models.Prayers;
import com.alenka_smartmusicplayer.utils.Utilities;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class PrayerDataSource {
    private Context context;
    private SQLiteDatabase database;
    private MySQLiteHelper dbHelper;
    private String[] allColumns = {MySQLiteHelper.COLUMN_ID, MySQLiteHelper.COLUMN_START_DATE_FOR_PRAYER,
            MySQLiteHelper.COLUMN_END_DATE_FOR_PRAYER, MySQLiteHelper.COLUMN_START_TIME_FOR_PRAYER,
            MySQLiteHelper.COLUMN_END_TIME_FOR_PRAYER, MySQLiteHelper.COLUMN_START_TIME_IN_MILI_PRAYER,
            MySQLiteHelper.COLUMN_END_TIME_IN_MILI_PRAYER, MySQLiteHelper.COLUMN_Before_START_TIME_FOR_PRAYER
    };

    public PrayerDataSource(Context context) {
        this.context = context;
        dbHelper = MySQLiteHelper.getInstance(context);
    }

    public void open() throws SQLException {
        database = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    /**
     * Insert inti Advertisement
     */
    public Prayers createPrayers(Prayers prayers) {

        ContentValues values = new ContentValues();
        values.put(MySQLiteHelper.COLUMN_START_DATE_FOR_PRAYER, prayers.getStart_Prayer_Date());
        values.put(MySQLiteHelper.COLUMN_END_DATE_FOR_PRAYER, prayers.getEnd_Prayer_Date());
        values.put(MySQLiteHelper.COLUMN_START_TIME_FOR_PRAYER, prayers.getStart_Prayer_Time());
        values.put(MySQLiteHelper.COLUMN_END_TIME_FOR_PRAYER, prayers.getEnd_Prayer_Time());
        values.put(MySQLiteHelper.COLUMN_START_TIME_IN_MILI_PRAYER, prayers.getStart_time_in_milli_prayer());
        values.put(MySQLiteHelper.COLUMN_END_TIME_IN_MILI_PRAYER, prayers.getEnd_time_in_milli_prayer());
        values.put(MySQLiteHelper.COLUMN_Before_START_TIME_FOR_PRAYER, prayers.getBeforeStart_Prayer_Time());

        long insertId = database.insert(MySQLiteHelper.TABLE_PRAYER, null,
                values);
        Cursor cursor = database.query(MySQLiteHelper.TABLE_PRAYER,
                allColumns, MySQLiteHelper.COLUMN_ID + " = " + insertId, null,
                null, null, null);
        cursor.moveToFirst();
        Prayers prayer = cursorToPrayer(cursor);
        cursor.close();

        return prayer;
    }

    private Prayers cursorToPrayer(Cursor cursor) {
        Prayers prayers = new Prayers();
        prayers.set_id(cursor.getLong(0));
        prayers.setStart_Prayer_Time(cursor.getString(1));
        prayers.setEnd_Prayer_Time(cursor.getString(2));
        prayers.setBeforeStart_Prayer_Time(cursor.getString(3));
        prayers.setStart_Prayer_Date(cursor.getString(4));
        prayers.setEnd_Prayer_Date(cursor.getString(5));
        prayers.setStart_time_in_milli_prayer(cursor.getLong(6));
        prayers.setEnd_time_in_milli_prayer(cursor.getLong(7));

        return prayers;
    }

    public void checkifExistPrayer(Prayers prayers) {
        Cursor cursor = database.query(MySQLiteHelper.TABLE_PRAYER, allColumns,
                MySQLiteHelper.COLUMN_START_DATE_FOR_PRAYER, null, null, null, null);
        if (cursor.getCount() == 0) {
            createPrayers(prayers);
        }
        cursor.close();
    }

    public void deletePryList() {
        try {
            database.execSQL("delete from " + MySQLiteHelper.TABLE_PRAYER);
            database.execSQL("delete from SQLITE_SEQUENCE WHERE NAME =" + "'" + MySQLiteHelper.TABLE_PRAYER + "'");
        } catch (Exception e) {
            e.getCause();
        }
    }


    public ArrayList<Prayers> getAllPrayerForCurrentDate(String date) {

        ArrayList<Prayers> prayerArrayList = new ArrayList<>();

        String query = "SELECT * FROM " + MySQLiteHelper.TABLE_PRAYER +
                " WHERE " + MySQLiteHelper.COLUMN_START_DATE_FOR_PRAYER +
                " = " + "'" + date + "'" +
                " ORDER BY " + MySQLiteHelper.COLUMN_START_DATE_FOR_PRAYER;

        Cursor cursor = database.rawQuery(query, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            Prayers prayers = cursorToPrayer(cursor);
            prayerArrayList.add(prayers);
            cursor.moveToNext();
        }
        cursor.close();
        return prayerArrayList;

    }

    public ArrayList<Prayers> getPrayerscomingStartingTime(String date) {

        try {
            open();
            ArrayList<Prayers> allPry = getAllPrayerForCurrentDate(date);

            if ((allPry.size() > 0) && (allPry != null)) {

                ArrayList<Prayers> pryForComingTime = new ArrayList<>();

                for (Prayers py : allPry) {

                    /*Add only those advertisements whose end time is greater than current time.*/
                    if (py.getEnd_time_in_milli_prayer() > currenttimeinmiilidate()) {
                        pryForComingTime.add(py);
                    }
                }

                return pryForComingTime;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            close();
        }
        return null;
    }

    public ArrayList<Prayers> getPrayersEndingTime(String date) {

        try {
            open();
            ArrayList<Prayers> allPryend = getAllPrayerEndingForCurrentDate(date);

            if ((allPryend.size() > 0) && (allPryend != null)) {

                ArrayList<Prayers> pryForEndingTime = new ArrayList<>();

                for (Prayers py : allPryend) {

                    /*Add only those advertisements whose end time is greater than current time.*/
                    if (py.getEnd_time_in_milli_prayer() >= currenttimeinmiilidate()) {
                        pryForEndingTime.add(py);
                    }
                }

                return pryForEndingTime;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            close();
        }
        return null;
    }

    public ArrayList<Prayers> getAllPrayerEndingForCurrentDate(String date) {

        ArrayList<Prayers> prayerArrayList = new ArrayList<>();

        String query = "SELECT * FROM " + MySQLiteHelper.TABLE_PRAYER +
                " WHERE " + MySQLiteHelper.COLUMN_END_DATE_FOR_PRAYER +
                " = " + "'" + date + "'" +
                " ORDER BY " + MySQLiteHelper.COLUMN_END_DATE_FOR_PRAYER;

        Cursor cursor = database.rawQuery(query, null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            Prayers prayers = cursorToPrayer(cursor);
            prayerArrayList.add(prayers);
            cursor.moveToNext();
        }
        cursor.close();
        return prayerArrayList;

    }

    public long currenttimeinmiilidate() {
        String timeStamppraystart = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());
        //  Calendar calendar = Calendar.getInstance();
        String strDate = "01-Jan-1900";
        String play_Pry_Time = strDate + " " + timeStamppraystart;
        String formated_time = Utilities.changeDateFormatForPrayer(play_Pry_Time);
        long timeStampprayerStart = Utilities.getTimeInMilliSecForPrayer(formated_time);
        return timeStampprayerStart;
    }

}
