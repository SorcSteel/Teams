package edu.fvtc.teams;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TeamListActivity extends AppCompatActivity {
    public static final String TAG = "TeamListActivty";
    public static final String TEAMSAPI = "https://fvtcdp.azurewebsites.net/api/team/";
    public static final String FILENAME = "teams.txt";
    RecyclerView teamList;
    TeamAdapter teamAdapter;
    ArrayList<Team> teams;

    private View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            //Log.d(TAG, "onClick: ");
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
        initDatabase();
        readFromAPI();

        //teams = readFromTextFile(this);

        //Get battery level
        BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                double batteryLevel = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
                double levelScale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0);
                int batteryPercent = (int)Math.floor(batteryLevel / levelScale * 100);

                TextView txtBatteryLevel = findViewById(R.id.txtBatteryLevel);
                txtBatteryLevel.setText(batteryPercent + "%");
            }
        };
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        registerReceiver(broadcastReceiver, filter);
        Log.d(TAG, "onCreate: end");



        Log.d(TAG, "onCreate: ");

        /*if(teams.size() == 0)
        {
            teams.add(new Team(1, "Packers", "Green Bay", "9203551234", 4.5f, true,  0.0, 0.0, R.drawable.packers ));
            teams.add(new Team(2, "Vikings", "Minneapolis", "1112223333", 2.5f, false,  0.0, 0.0, R.drawable.vikings ));
            teams.add(new Team(3, "Lions", "Detroit", "2223334444", 1.3f, true,  0.0, 0.0, R.drawable.lions ));
            teams.add(new Team(4, "Bears", "Chicago", "3334445555", 2.0f, false,  0.0, 0.0, R.drawable.bears ));

            FileIO.writeFile(FILENAME, this, createTeamArray(teams));
        }*/

        // Initial the buttons
        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        initDeleteSwitch();
        initAddTeamButton();

        this.setTitle(getString(R.string.team_list));
    }

    private void readFromAPI() {
        try {
            Log.d(TAG, "readFromAPI: Start");

            RestClient.execGetRequest(TEAMSAPI, this,
                    new VolleyCallback() {
                        @Override
                        public <T> void onSuccess(ArrayList<T> result) {
                            Log.d(TAG, "onSuccess: Successful");
                            teams = (ArrayList<Team>) result;
                            RebindScreen();
                        }
                    },
                    Team.class);

            Log.d(TAG, "readFromAPI: End");
        }
        catch (Exception e)
        {
            Log.d(TAG, "readFromAPI: " + e.getMessage());
        }
    }

    private void initDatabase() {

        // Get the settings for ordering
        String sortOrder = getSharedPreferences("teamspreferences",
                Context.MODE_PRIVATE)
                .getString("sortorder", "ASC");

        String sortBy = getSharedPreferences("teamspreferences",
                Context.MODE_PRIVATE)
                .getString("sortby", "name");

        TeamDataSource ds = new TeamDataSource(this);
        teams = ds.get(sortBy, sortOrder);

        if(teams.size() == 0) {
            ds.refreshData();
            teams = ds.get(sortBy, sortOrder);
        }
    }

    private void initDeleteSwitch() {
        SwitchCompat switchDelete = findViewById(R.id.switchDelete);

        switchDelete.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.d(TAG, "onCheckedChanged: ");
                teamAdapter.setDelete(isChecked);
                teamAdapter.notifyDataSetChanged();
            }
        });

    }

    private void initAddTeamButton() {
        Button btnAddTeam = findViewById(R.id.buttonAddTeam);

        btnAddTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeamListActivity.this, TeamEditActivity.class);
                intent.putExtra("teamid", -1);
                startActivity(intent);
            }
        });
    }

    public static String[] createTeamArray(ArrayList<Team> teams) {
        String[] teamData = new String[teams.size()];
        for(Integer count = 0; count < teams.size(); count++)
        {
            Log.d(TAG, "createTeamArray: " + teams.get(count).toStringDelimited());
            teamData[count] = teams.get(count).toStringDelimited();
        }
        return teamData;
    }

    @Override
    public void onResume()
    {
        super.onResume();
        RebindScreen();
    }

    private void RebindScreen()
    {
        Log.d(TAG, "onResume: Start");

        teamList = findViewById(R.id.rvTeams);
        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this);
        teamList.setLayoutManager(layoutManager);
        teamAdapter  = new TeamAdapter(teams, this);
        teamAdapter.setOnItemClickListener(onClickListener);
        teamList.setAdapter(teamAdapter);


        Log.d(TAG, "onResume: End");
    }
    public static ArrayList<Team> readFromTextFile(AppCompatActivity activity) {
        Log.d(TAG, "readFromTextFile: Start");
        ArrayList<String> strData = FileIO.readFile(FILENAME, activity);
        Log.d(TAG, "readFromTextFile: After read");
        ArrayList<Team> teams = new ArrayList<Team>();

        for(String s : strData)
        {
            Log.d(TAG, "readFromTextFile: " + s);
            String[] data = s.split("\\|");
            teams.add(new Team(
                    Integer.parseInt(data[0]),
                    data[1],
                    data[2],
                    data[3],
                    Float.parseFloat(data[4]),
                    Boolean.parseBoolean(data[5]),
                    Double.parseDouble(data[6]),
                    Double.parseDouble(data[7]),
                    Integer.parseInt(data[8]))
            );
        }
        Log.d(TAG, "readFromTextFile: " + teams.size());
        return teams;
    }

}