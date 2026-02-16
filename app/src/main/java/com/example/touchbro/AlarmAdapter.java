package com.example.touchbro;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.ViewHolder> {

    private ArrayList<Alarm> alarms;
    private Context context;

    public AlarmAdapter(Context context, ArrayList<Alarm> alarms){
        this.context = context;
        this.alarms = alarms;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType){
        View view = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position){
        Alarm a = alarms.get(position);
        holder.tv1.setText(a.time);
        String status = a.enabled == 1 ? "Enabled" : "Disabled";
        holder.tv2.setText(a.label + " - " + status);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AlarmDetailActivity.class);
            intent.putExtra("alarmId", a.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount(){
        return alarms.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tv1, tv2;
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            tv1 = itemView.findViewById(android.R.id.text1);
            tv2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
