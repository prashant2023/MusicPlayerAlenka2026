package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.RegisterActivity;

import java.util.ArrayList;

public class Paymentgridadapter extends BaseAdapter {
    private ArrayList<String> listCountry;
    private ArrayList<String> scheme;
    private Activity activity;
    private RadioButton mSelectedRB;
    private int mSelectedPosition = -1;

    public Paymentgridadapter(Activity activity, ArrayList<String> listCountry, ArrayList<String> scheme) {
        super();
        this.listCountry = listCountry;
        this.scheme = scheme;
        this.activity = activity;
    }

    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return listCountry.size();
    }

    @Override
    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return listCountry.get(position);
    }

    @Override
    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub
        ViewHolder view;
        LayoutInflater inflator = activity.getLayoutInflater();

        if (convertView == null) {
            view = new ViewHolder();
            convertView = inflator.inflate(R.layout.gridpaymentitems, null);
            view.txtViewTitle = (TextView) convertView.findViewById(R.id.txtgrid_amt);
            view.txtViewscheme = (TextView) convertView.findViewById(R.id.txtgrid_scheme);
            view.radioButton = (RadioButton) convertView.findViewById(R.id.radioid);
            view.bgcolor = (RelativeLayout) convertView.findViewById(R.id.backgroundcolor);

            //view.imgViewFlag=
            if (position == 1) {
                view.bgcolor.setBackground(ContextCompat.getDrawable(activity, R.drawable.paymentshape));
            }

            if (position == 2) {
                view.bgcolor.setBackground(ContextCompat.getDrawable(activity, R.drawable.paymentshape1));

            }
            convertView.setTag(view);


        } else {
            view = (ViewHolder) convertView.getTag();
        }

        view.txtViewTitle.setText(listCountry.get(position));
        view.txtViewscheme.setText(scheme.get(position));
        view.radioButton.setOnClickListener(v -> {

            if ((position != mSelectedPosition && mSelectedRB != null)) {
                mSelectedRB.setChecked(false);
            }

            mSelectedPosition = position;
            mSelectedRB = (RadioButton) v;
            ((RegisterActivity) activity).getschemeselected(mSelectedPosition);
        });


        return convertView;
    }

    public static class ViewHolder {
        public ImageView imgViewFlag;
        public RadioButton radioButton;
        public TextView txtViewTitle, txtViewscheme;
        public RelativeLayout bgcolor;
    }


}