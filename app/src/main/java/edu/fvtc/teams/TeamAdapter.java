package edu.fvtc.teams;

import android.content.Context;
import android.graphics.Bitmap;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.concurrent.BlockingDeque;

public class  TeamAdapter extends RecyclerView.Adapter {
    private ArrayList<Team> teamData;
    private View.OnClickListener onItemClickListener;
    public static final String TAG = "TeamAdapter";

    private boolean isDeleting;
    public void setDelete(boolean b) { isDeleting = b; }

    private Context parentContext;

    public class TeamViewHolder extends RecyclerView.ViewHolder{
        public TextView tvFirstName;
        public TextView tvLastName;
        public Button btnDelete;
        private CheckBox chkFavorite;
        private ImageButton imageButtonPhoto;

        //private View.OnClickListener onClickListener;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFirstName = itemView.findViewById(R.id.name);
            tvLastName = itemView.findViewById(R.id.city);
            chkFavorite = itemView.findViewById(R.id.chkFavorite);
            imageButtonPhoto = itemView.findViewById(R.id.imgPhoto);
            btnDelete = itemView.findViewById(R.id.btnDelete);

            itemView.setTag(this);
            itemView.setOnClickListener(onItemClickListener);
        }

        public TextView getTvName()
        {
            return tvFirstName;
        }
        public TextView getTvCity()
        {
            return tvLastName;
        }
        public Button getBtnDelete()
        {
            return btnDelete;
        }
        public CheckBox getChkFavorite()
        {
            return chkFavorite;
        }
        public ImageButton getImageButtonPhoto()
        {
            return imageButtonPhoto;
        }

    }

    public TeamAdapter(ArrayList<Team> data, Context context)
    {
        // This is where we pass the data in.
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
        Team team = teamData.get(position);

        Log.d(TAG, "onBindViewHolder: " + team);
        TeamViewHolder TeamViewHolder = (TeamViewHolder) holder;

        Log.d(TAG, "onBindViewHolder: " + team.getName());
        TeamViewHolder.getTvName().setText(team.getName());

        TeamViewHolder.getTvCity().setText(team.getCity());
        TeamViewHolder.getChkFavorite().setChecked(team.getIsFavorite());
        Log.d(TAG, "onBindViewHolder: " + team);

        Bitmap teamPhoto = team.getPhoto();
        if(teamPhoto != null)
        {
            TeamViewHolder.getImageButtonPhoto().setImageBitmap(teamPhoto);
        }
        else {
            TeamViewHolder.getImageButtonPhoto().setImageResource(R.drawable.photoicon);
        }

        // Set up the click listener on the delete button.
        TeamViewHolder.getBtnDelete().setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "onClick: Delete: " + position);
                deleteItem(position);
            }
        });

        TeamViewHolder.getChkFavorite().setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                TeamViewHolder.getChkFavorite().setChecked(isChecked);
                notifyDataSetChanged();
            }
        });

        if(isDeleting)
        {
            TeamViewHolder.getBtnDelete().setVisibility(View.VISIBLE);
        }
        else {
            TeamViewHolder.getBtnDelete().setVisibility(View.INVISIBLE);
            //TeamDataSource ds = new TeamDataSource(parentContext);
            //ds.update(teamData.get(position));


        }

    }

    private void deleteItem(int position) {
        Log.d(TAG, "deleteItem: " + position);
        Team team = teamData.get(position);

        //FileIO.writeFile(TeamListActivity.FILENAME,
        //        (AppCompatActivity) parentContext,
        //        TeamListActivity.createTeamArray(teamData));

        TeamDataSource ds = new TeamDataSource(parentContext);

        RestClient.execDeleteRequest(team,
                TeamListActivity.TEAMSAPI + team.getId(),
                this.parentContext,
                new VolleyCallback() {
                    @Override
                    public <T> void onSuccess(ArrayList<T> result) {
                        teamData.remove(team);
                        notifyDataSetChanged();
                    }
                }, Team.class);

    }

    @Override
    public int getItemCount() {
        return teamData.size();
    }
}
