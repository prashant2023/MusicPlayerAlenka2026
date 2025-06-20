package com.alenka_smartmusicplayer.adapters;

import android.graphics.Color;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.models.modeltagselection;

import java.util.List;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.MyViewHolder> {

    private List<modeltagselection> mModelList;

    public RecyclerViewAdapter(List<modeltagselection> modelList) {
        mModelList = modelList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.listviewitemtags, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, final int position) {
        final modeltagselection model = mModelList.get(position);
        holder.textView.setText(model.getText());
        holder.edpersong.setText(model.geteditText());
        if (model.isSelected()) {
            holder.edpersong.setVisibility(View.VISIBLE);
            holder.buttonadd.setVisibility(View.INVISIBLE);
            holder.buttonadd.setEnabled(false);
            holder.view.setBackgroundColor(Color.BLUE);
            holder.textView.setTextColor(Color.WHITE);
        } else {
            holder.view.setBackgroundColor(Color.TRANSPARENT);
            holder.edpersong.setVisibility(View.INVISIBLE);
            holder.buttonadd.setVisibility(View.VISIBLE);
            holder.textView.setTextColor(Color.BLUE);
            holder.buttonadd.setEnabled(true);
        }
        holder.buttonadd.setOnClickListener(view -> {
            model.setSelected(true);
            holder.view.setBackgroundColor(Color.BLUE);
            holder.textView.setTextColor(Color.WHITE);
            if (model.isSelected()) {
                holder.edpersong.setVisibility(View.VISIBLE);
                holder.buttonadd.setEnabled(false);
                holder.buttonadd.setVisibility(View.INVISIBLE);
            }

        });

    }


    @Override
    public int getItemCount() {
        return mModelList == null ? 0 : mModelList.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        private View view;
        private TextView textView;
        private EditText edpersong;
        private ImageButton buttonadd;

        private MyViewHolder(View itemView) {
            super(itemView);
            view = itemView;
            textView = (TextView) itemView.findViewById(R.id.tagname);
            buttonadd = (ImageButton) itemView.findViewById(R.id.addbtntag);
            edpersong = (EditText) itemView.findViewById(R.id.addpersong);
            edpersong.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    mModelList.get(getAdapterPosition()).setedittext(edpersong.getText().toString());

                }

                @Override
                public void afterTextChanged(Editable s) {

                }


            });

            edpersong.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    String k = mModelList.get(getAdapterPosition()).getTagid().toString();
                    String h = mModelList.get(getAdapterPosition()).geteditText().toString();
                    HomeActivity.SelTags.put(h, k);
                    h = "";
                }
                return false;
            });

        }
    }
}
