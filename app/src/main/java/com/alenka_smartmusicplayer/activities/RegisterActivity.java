package com.alenka_smartmusicplayer.activities;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;

import androidx.annotation.IdRes;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.adapters.Paymentgridadapter;
import com.alenka_smartmusicplayer.api_manager.OkHttpUtil;
import com.alenka_smartmusicplayer.utils.Constants;
import com.alenka_smartmusicplayer.utils.Utilities;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.HashMap;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class RegisterActivity extends Activity implements OkHttpUtil.OkHttpResponse, View.OnClickListener {
    public ArrayList<String> arrcountry = new ArrayList<>();
    public ArrayList<String> arrcurrency = new ArrayList<>();
    public HashMap<String, String> arrcountrykey = new HashMap<>();
    public ArrayList<String> arrstate = new ArrayList<>();
    public HashMap<String, String> arrstatekey = new HashMap<>();
    public ArrayList<String> arrcity = new ArrayList<>();
    public ArrayList<String> arramt = new ArrayList<>();
    public ArrayList<String> arrscheme = new ArrayList<>();
    public Button makepayment, paynow, paycancel, Continuetodialog;
    public HashMap<String, String> arrcitykey = new HashMap<>();
    public Dialog pickerDialog;
    EditText edtextfullname, edtextcompname, edtextaddress, edtextpincode,
            edtexttaxno, edtextpassword, edtextconfirmpass, edtextemail, edtextcardno, edtxtcvv;
    GridView paymentGrid;
    ImageView btnaccountback, btngridpaydetailsbackicon;
    RelativeLayout createaccount, credentialdetails, gridpaymentdetailsscheme, paymentstatus;
    Button btntologin;
    private int numroyal = 0;
    private String selcurrency = "";
    private String countrysendid = "";
    private String statesendid = "";
    private String paymentscheme = "";
    private String paymentamt = "";
    private ChipGroup RegplaytypeSelChip;
    private String chipgrpsel = "";
    private String monthtosend = "";
    private String yeartosend = "";
    private String citysendid = "";
    private Spinner spinnerfrCountry, spinnerfrcurrency, spinnerfrState, spinnerfrCity, spinnerfrYear, spinnerfrMonth;
    private int numcopyright = 0;
    private ArrayList<String> playertype = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        gridpaymentdetailsscheme = (RelativeLayout) findViewById(R.id.gridpayment);
        createaccount = (RelativeLayout) findViewById(R.id.craccount);
        paymentstatus = (RelativeLayout) findViewById(R.id.paymentsts);
        credentialdetails = (RelativeLayout) findViewById(R.id.getcredential);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        makepayment = (Button) findViewById(R.id.makepayment);
        Continuetodialog = (Button) findViewById(R.id.continuetodialog);
        paymentGrid = (GridView) findViewById(R.id.gridPayment);
        paynow = (Button) findViewById(R.id.paynow);
        paycancel = (Button) findViewById(R.id.paycancel);
        btntologin = (Button) findViewById(R.id.btntologin);
        spinnerfrCountry = (Spinner) findViewById(R.id.dropdowncountry);
        spinnerfrcurrency = (Spinner) findViewById(R.id.dropdowncurrencymode);
        spinnerfrCity = (Spinner) findViewById(R.id.dropdowncity);
        spinnerfrState = (Spinner) findViewById(R.id.dropdownstate);
        spinnerfrYear = (Spinner) findViewById(R.id.dropdownyear);
        spinnerfrMonth = (Spinner) findViewById(R.id.dropdownmonth);
        edtextfullname = (EditText) findViewById(R.id.edtName);
        edtextcompname = (EditText) findViewById(R.id.edtCompName);
        btnaccountback = (ImageView) findViewById(R.id.craccountback);
        btngridpaydetailsbackicon = (ImageView) findViewById(R.id.gridpaydetailsbackicon);
        edtextaddress = (EditText) findViewById(R.id.edtAdress);
        edtexttaxno = (EditText) findViewById(R.id.taxno);
        edtextpassword = (EditText) findViewById(R.id.crpassword);
        edtextconfirmpass = (EditText) findViewById(R.id.crconfirmpass);
        edtextpincode = (EditText) findViewById(R.id.Pincode);
        edtextemail = (EditText) findViewById(R.id.cremail);
        edtextcardno = (EditText) findViewById(R.id.edtCardnumber);
        edtxtcvv = (EditText) findViewById(R.id.edtCVV);
        paynow.setOnClickListener(this);
        btnaccountback.setOnClickListener(this);
        makepayment.setOnClickListener(this);
        btntologin.setOnClickListener(this);
        paycancel.setOnClickListener(this);
        btngridpaydetailsbackicon.setOnClickListener(this);
        Continuetodialog.setOnClickListener(this);
        fillCountryRequest();
        fillcurrency();
        playertype();

    }

    @Override
    public void onError(Exception e, int tag) {

    }

    @Override
    public void onResponse(String response, int tag) {

        if (response == null) {
            Utilities.showToast(RegisterActivity.this, "Response returned null");
            return;
        }

        switch (tag) {


            case Constants.GetState_Tag: {
                fillstate(response);
            }
            break;
            case Constants.GetCity_Tag: {
                fillcity(response);
            }
            break;

            case Constants.ClientRegistration_Tag: {
                checkpayment(response);

            }
            break;
        }

    }

    @Override
    public void onClick(View view) {

        switch (view.getId()) {

            case R.id.makepayment: {
                gridpaymentdetailsscheme.setVisibility(View.INVISIBLE);
                credentialdetails.setVisibility(View.VISIBLE);
                fillmonth();
                fillyear();

            }
            break;

            case R.id.paynow: {
                detailspayment();
            }
            break;

            case R.id.craccountback: {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finishAffinity();
            }
            break;

            case R.id.gridpaydetailsbackicon: {
                gridpaymentdetailsscheme.setVisibility(View.INVISIBLE);
                createaccount.setVisibility(View.VISIBLE);

            }
            break;

            case R.id.paycancel: {
                gridpaymentdetailsscheme.setVisibility(View.VISIBLE);
                credentialdetails.setVisibility(View.VISIBLE);
                fillgridpayment();
            }
            break;

            case R.id.continuetodialog: {
                createaccount.setVisibility(View.INVISIBLE);
                gridpaymentdetailsscheme.setVisibility(View.VISIBLE);
                fillgridpayment();
            }
            break;

            case R.id.btntologin: {
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finishAffinity();
            }
            break;

        }


    }


    public void fillgridpayment() {
        arramt.clear();
        ;
        arrscheme.clear();
        arramt.add("99");
        arramt.add("499");
        arramt.add("799");
        arrscheme.add("Month");
        arrscheme.add("Annual");
        arrscheme.add("Year");
        Paymentgridadapter gridPlaylisyadapter = new Paymentgridadapter(RegisterActivity.this, arramt, arrscheme);
        paymentGrid.setAdapter(gridPlaylisyadapter);
        paymentGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {


            }
        });


    }

    public void checkpayment(String response) {
        try {

            JSONObject jsonObject = new JSONObject(response);
            String res = jsonObject.getString("Response");
            if (res.equals("1")) {
                credentialdetails.setVisibility(View.INVISIBLE);
                paymentstatus.setVisibility(View.VISIBLE);

            }
        } catch (Exception e) {
            e.getCause();
        }

    }


    public void getschemeselected(int position) {
        paymentscheme = arrscheme.get(position);
        paymentamt = arramt.get(position);
    }

    public void playertype() {
        RegplaytypeSelChip = findViewById(R.id.choice_registerplayertype);
        RegplaytypeSelChip.setOnCheckedChangeListener(new ChipGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(ChipGroup chipGroup, @IdRes int i) {
                chipgrpsel = "";
                Chip chip = RegplaytypeSelChip.findViewById(i);
                chipgrpsel = chip.getText().toString();
                if (chipgrpsel.equals("Royality Free")) {
                    numroyal = 1;
                    numcopyright = 0;
                }
                if (chipgrpsel.equals("Copyright")) {
                    numcopyright = 1;
                    numroyal = 0;
                }

            }
        });

    }
   /* public void getplayerscount() {
        pickerDialog = new Dialog(RegisterActivity.this);
        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialog.setContentView(R.layout.custom_alert_dialog_help);
        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        final ElegantNumberButton btnroyalcounter = (ElegantNumberButton) pickerDialog.findViewById(R.id.elegbtnroyal);
        final ElegantNumberButton btncopyrightcounter = (ElegantNumberButton) pickerDialog.findViewById(R.id.elegbtncopyright);
        final TextView tvtotalplayer = (TextView) pickerDialog.findViewById(R.id.edttotalplayers);
        final TextView royality = (TextView) pickerDialog.findViewById(R.id.textroyal);
        final TextView copyright = (TextView) pickerDialog.findViewById(R.id.textcopy);
        Button proceedtopayment = (Button) pickerDialog.findViewById(R.id.proceedpay);

        if(playertype.contains("Royality Free"))
        {
            btncopyrightcounter.setVisibility(View.INVISIBLE);
            copyright.setVisibility(View.INVISIBLE);
        }
        if(playertype.contains("CopyRight"))
        {
            btnroyalcounter.setVisibility(View.INVISIBLE);
            royality.setVisibility(View.INVISIBLE);
        }

        if((playertype.contains("CopyRight")) && (playertype.contains("Royality Free")))
        {
            btncopyrightcounter.setVisibility(View.VISIBLE);
            copyright.setVisibility(View.VISIBLE);
            btnroyalcounter.setVisibility(View.VISIBLE);
            royality.setVisibility(View.VISIBLE);
        }


        btnroyalcounter.setOnClickListener(new ElegantNumberButton.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(numroyal.equals("") )
                {
                    numroyal="0";
                }
                if(numcopyright.equals("") )
                {
                    numcopyright="0";
                }
                numroyal = btnroyalcounter.getNumber();
                int val=Integer.parseInt(numroyal)+Integer.parseInt(numcopyright);
                tvtotalplayer.setText(Integer.toString(val));
            }
        });

        btncopyrightcounter.setOnClickListener(new ElegantNumberButton.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(numroyal.equals("") )
                {
                    numroyal="0";
                }
                if(numcopyright.equals("") )
                {
                    numcopyright="0";
                }
                numcopyright = btncopyrightcounter.getNumber();
                int val=Integer.parseInt(numroyal)+Integer.parseInt(numcopyright);
                tvtotalplayer.setText(Integer.toString(val));

            }
        });

        proceedtopayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickerDialog.dismiss();
                createaccount.setVisibility(View.INVISIBLE);
                gridpaymentdetailsscheme.setVisibility(View.VISIBLE);
                fillgridpayment();


            }
        });


        pickerDialog.show();
    }*/

    public void fillcurrency() {
        arrcurrency.clear();
        try {
            arrcurrency.add("--Select currency--");
            arrcurrency.add("USD");
            arrcurrency.add("CAD");
            arrcurrency.add("EUR");

            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, arrcurrency);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrcurrency.setAdapter(arrayAdapter);
                    spinnerfrcurrency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view,
                                                   int position, long id) {
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select currency--"))) {
                                selcurrency = item.toString();
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub

                        }
                    });

                }
            });

        } catch (Exception e) {
            e.getCause();
        }
    }

    public void fillcountry(String response) {
        arrcountry.clear();
        arrcountrykey.clear();
        try {
            arrcountry.add("--Select country--");
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String country = jsonObject.getString("CountryName");
                String countryid = jsonObject.getString("CountryId");
                arrcountry.add(country);
                arrcountrykey.put(country, countryid);

            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, arrcountry);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrCountry.setAdapter(arrayAdapter);
                    spinnerfrCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view,
                                                   int position, long id) {
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select country--"))) {
                                countrysendid = arrcountrykey.get(item);
                                fillStateRequest();


                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub

                        }
                    });

                }
            });

        } catch (Exception e) {
            e.getCause();
        }
    }


    public void fillstate(String response) {
        arrstate.clear();
        arrstatekey.clear();
        try {
            arrstate.add("--Select State--");
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String state = jsonObject.getString("StateName");
                String stateid = jsonObject.getString("StateId");
                arrstate.add(state);
                arrstatekey.put(state, stateid);

            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, arrstate);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrState.setAdapter(arrayAdapter);
                    spinnerfrState.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view,
                                                   int position, long id) {
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select State--"))) {
                                statesendid = arrstatekey.get(item);
                                fillcityRequest();
                                ;


                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub

                        }
                    });

                }
            });

        } catch (Exception e) {
            e.getCause();
        }

    }

    public void fillcity(String response) {
        arrcity.clear();
        arrcitykey.clear();
        try {
            arrcity.add("--Select City--");
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String city = jsonObject.getString("CityName");
                String cityid = jsonObject.getString("CityId");
                arrcity.add(city);
                arrcitykey.put(city, cityid);

            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, arrcity);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrCity.setAdapter(arrayAdapter);
                    spinnerfrCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view,
                                                   int position, long id) {
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select City--"))) {
                                citysendid = arrcitykey.get(item);

                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub

                        }
                    });

                }
            });

        } catch (Exception e) {
            e.getCause();
        }
    }


    private void fillCountryRequest() {
        try {

            String url = Constants.SERVER + "GetCountry";

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .build();

//        Response response = client.newCall(request).execute();
//        Log.e(TAG, response.body().string());

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    String mMessage = e.getMessage().toString();
                    Log.w("failure Response", mMessage);
                    //call.cancel();
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {

                    String mMessage = response.body().string();
                    fillcountry(mMessage);
                }

            });
        } catch (Exception e) {
            e.getCause();
        }

    }


    private void fillStateRequest() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("CountryId", Integer.parseInt(countrysendid));
            new OkHttpUtil(RegisterActivity.this, Constants.GetState, jsonObject.toString(),
                    RegisterActivity.this, false,
                    Constants.GetState_Tag).
                    callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void fillcityRequest() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("StateId", Integer.parseInt(statesendid));
            new OkHttpUtil(RegisterActivity.this, Constants.GetCity, jsonObject.toString(),
                    RegisterActivity.this, false,
                    Constants.GetCity_Tag).
                    callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void detailspayment() {
        try {

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("Address", edtextaddress.getText().toString());
            jsonObject.put("CRPlayer", String.valueOf(numcopyright));
            jsonObject.put("CityId", citysendid);
            jsonObject.put("CompanyName", edtextcompname.getText().toString());
            jsonObject.put("CountryId", countrysendid);
            jsonObject.put("PhoneNo", "9838630193");
            jsonObject.put("PostalCode", edtextpincode.getText().toString());
            jsonObject.put("RFPlayer", String.valueOf(numroyal));
            jsonObject.put("StateId", statesendid);
            jsonObject.put("SubscriptionType", paymentscheme);
            jsonObject.put("TaxNo", edtexttaxno.getText().toString());
            jsonObject.put("PlayerType", "Android");
            jsonObject.put("Currency", selcurrency);
            jsonObject.put("TotalPlayer", Integer.toString(numcopyright + numroyal));
            jsonObject.put("cMail", edtextemail.getText().toString());
            jsonObject.put("cName", edtextcompname.getText().toString());
            jsonObject.put("cardNo", edtextcardno.getText().toString());
            jsonObject.put("cvc", edtxtcvv.getText().toString());
            jsonObject.put("lPwd", edtextconfirmpass.getText().toString());
            jsonObject.put("month", getmonthid(monthtosend));
            jsonObject.put("pAmount", paymentamt);
            if (yeartosend.equals("")) {
                yeartosend = "0";
            }
            jsonObject.put("year", Integer.parseInt(yeartosend));
            new OkHttpUtil(RegisterActivity.this, Constants.ClientRegistration, jsonObject.toString(),
                    RegisterActivity.this, false,
                    Constants.ClientRegistration_Tag).
                    callRequest();
        } catch (Exception e) {
            e.getCause();
        }

    }

    public void fillmonth() {
        final ArrayList<String> monthsList = new ArrayList<String>();
        monthsList.add("--Select Month--");
        String[] months = new DateFormatSymbols().getMonths();
        for (int i = 0; i < months.length; i++) {
            String month = months[i];
            System.out.println("month = " + month);
            monthsList.add(months[i]);
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, monthsList);
                arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerfrMonth.setAdapter(arrayAdapter);
                spinnerfrMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view,
                                               int position, long id) {
                        Object item = adapterView.getItemAtPosition(position);
                        if ((item != null) && !item.equals("--Select Month--")) {
                            monthtosend = monthsList.get(position);
                            getmonthid(monthtosend);
                        }

                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                        // TODO Auto-generated method stub

                    }
                });

            }
        });


    }

    public int getmonthid(String monthtosend) {
        int monthid = 0;
        if (monthtosend.equals("January")) {
            monthid = 1;
            return monthid;
        }
        if (monthtosend.equals("February")) {
            monthid = 2;
            return monthid;
        }
        if (monthtosend.equals("March")) {
            monthid = 3;
            return monthid;
        }
        if (monthtosend.equals("April")) {
            monthid = 4;
            return monthid;
        }
        if (monthtosend.equals("May")) {
            monthid = 5;
            return monthid;
        }
        if (monthtosend.equals("June")) {
            monthid = 6;
            return monthid;
        }
        if (monthtosend.equals("July")) {
            monthid = 7;
        }
        if (monthtosend.equals("August")) {
            monthid = 8;
            return monthid;
        }
        if (monthtosend.equals("September")) {
            monthid = 9;
        }
        if (monthtosend.equals("October")) {
            monthid = 10;
            return monthid;
        }
        if (monthtosend.equals("November")) {
            monthid = 11;
            return monthid;
        }
        if (monthtosend.equals("December")) {
            monthid = 12;
            return monthid;
        }
        return monthid;
    }

    public void fillyear() {
        final ArrayList<String> yearList = new ArrayList<String>();
        yearList.add("--Select Year--");
        for (int i = 2020; i < 2040; i++) {
            yearList.add(Integer.toString(i));
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(RegisterActivity.this, android.R.layout.simple_spinner_item, yearList);
                arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerfrYear.setAdapter(arrayAdapter);
                spinnerfrYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view,
                                               int position, long id) {
                        Object item = adapterView.getItemAtPosition(position);
                        if ((item != null) && !item.equals("--Select Year--")) {
                            yeartosend = yearList.get(position);
                        }

                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                        // TODO Auto-generated method stub

                    }
                });

            }
        });

    }


}


