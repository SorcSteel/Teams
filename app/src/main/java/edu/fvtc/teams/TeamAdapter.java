package edu.fvtc.teams;

import android.content.Context;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class  TeamAdapter extends RecyclerView.Adapter {
    private ArrayList<Team> teamData;
    private View.OnClickListener onItemClickListener;
    public static final String TAG = "TeamAdapter";

    private Context parentContext;

    public class TeamViewHolder extends RecyclerView.ViewHolder{

        public TextView tvName;
        public TextView tvCity;
        public TextView tvIsFavorite;
        public Button btnDelete;

        //private View.OnClickListener onClickListener;
        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.name);
            tvCity = itemView.findViewById(R.id.city);
            tvIsFavorite = itemView.findViewById(R.id.isfavorite);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            itemView.setTag(this);
            itemView.setOnClickListener(onItemClickListener);
        }

        public TextView getTvName()
        {
            return tvName;
        }
        public TextView getTvCity()
        {
            return tvCity;
        }
        public TextView getTvIsFavorite()
        {
            return tvIsFavorite;
        }
        public Button getBtnDelete()
        {
            return btnDelete;
        }

    }

    public TeamAdapter(ArrayList<Team> data, Context context)
    {
        teamData = data;
        Log.d(TAG, "TeamAdapter: " + data.size());
        parentContext = context;
    }

    public void setOnItemClickListener(View.OnClickListener itemClickListener)
    {
        Log.d(TAG, "setOnItemClickListener: ");
        onItemClickListener = itemClickListener;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.complex_item_view, parent, false);
        return new TeamViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Log.d(TAG, "onBindViewHolder: " + teamData.get(position));
        TeamViewHolder teamViewHolder = (TeamViewHolder) holder;

        teamViewHolder.getTvName().setText(teamData.get(position).getName());
        teamViewHolder.getTvCity().setText(teamData.get(position).getCity());
        teamViewHolder.getTvIsFavorite().setText(String.valueOf(teamData.get(position).getIsFavorite()));

        // Set up the click listener on the delete button.
        teamViewHolder.getBtnDelete().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "onClick: Delete");
                Log.d(TAG, "deleteItem: " + position);
                deleteItem(position);
                // Refresh the screen
                notifyDataSetChanged();
            }
        });

    }

    private void deleteItem(int position) {
        teamData.remove(position);
    }

    @Override
    public int getItemCount() {
        return teamData.size();
    }
}