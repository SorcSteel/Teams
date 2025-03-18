package edu.fvtc.teams;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TeamListActivity extends AppCompatActivity {
public static final String TAG = "TeamListActivity";
RecyclerView teamList;
TeamAdapter teamAdapter;
ArrayList<Team> teams;

private View.OnClickListener onClickListener = new View.OnClickListener() {
    @Override
    public void onClick(View v)
    {
        RecyclerView.ViewHolder viewHolder = (RecyclerView.ViewHolder) v.getTag();
        int position = viewHolder.getAdapterPosition();

        Team team = teams.get(position);
        Log.d(TAG, "onClick: " + team.getName());

        Intent intent = new Intent(TeamListActivity.this, TeamEditActivity.class);
        intent.putExtra("teamid", team.getId());
        startActivity(intent);


    }
};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_team_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        teams = new ArrayList<Team>();

        if (teams.size() == 0)
        {
            teams.add(new Team(1, "Packers", "Green Bay", "9203551234", 4.5f, true, 0.0, 0.0, R.drawable.packers ));
            teams.add(new Team(2, "Vikings", "Minneapolis", "1112223333", 2.5f, false, 0.0, 0.0, R.drawable.vikings ));
            teams.add(new Team(3, "Lions", "Detroit", "2223334444", 1.3f, true, 0.0, 0.0, R.drawable.lions ));
            teams.add(new Team(4, "Bears", "Chicago", "3334445555", 2.0f, false, 0.0, 0.0, R.drawable.bears ));
        }

        // Initialize the buttons
        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        this.setTitle(getString(R.string.team_list));

    }
    @Override
    public void onResume()
    {
        super.onResume();
        Log.d(TAG, "onResume: Start");

        teamList = findViewById(R.id.rvTeams);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        teamList.setLayoutManager(layoutManager);
        teamAdapter = new TeamAdapter(teams, this);
        teamAdapter.setOnItemClickListener(onClickListener);
        teamList.setAdapter(teamAdapter);

        Log.d(TAG, "onResume: End");
    }
}