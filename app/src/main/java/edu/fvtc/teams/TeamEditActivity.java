package edu.fvtc.teams;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import java.util.ArrayList;

public class TeamEditActivity extends AppCompatActivity implements RaterDialog.SaveRatingListener {
    public static final String TAG = "TeamEditActivity";
    Team team;
    ArrayList<Team> teams;
    int teamId;
    boolean loading = true;
    TeamDataSource ds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_team_edit);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        Bundle extras = getIntent().getExtras();
        this.setTitle("Team Id: " + extras.getInt("teamid"));
        teamId = extras.getInt("teamid");

        initRatingButton();
        initSaveButton();
        initTextChanged(R.id.etName);
        initTextChanged(R.id.etCity);
        initTextChanged(R.id.editCell);

        initToggleButton();

        // Initial the buttons
        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        // temp
        //teams = TeamListActivity.readFromTextFile(this);
        ds = new TeamDataSource(this);


        if(teamId == -1)
        {
            // New Team
            team = new Team();
            team.setData();
        }
        else {
            // Edit an existing team.
            // team = teams.get(teamId - 1);
            team = ds.get(teamId);
        }

        RebindScreen();
        setForEditing(false);
        loading = false;
    }

    private void initToggleButton() {
        ToggleButton toggleButton = findViewById(R.id.toggleButtonEdit);
        toggleButton.setChecked(false);
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setForEditing(toggleButton.isChecked());
            }
        });
    }

    private void setForEditing(boolean checked) {
        EditText editName = findViewById(R.id.etName);
        EditText editCity = findViewById(R.id.etCity);
        EditText editCellPhone = findViewById(R.id.editCell);
        Button btnRating = findViewById(R.id.btnRating);

        editName.setEnabled(checked);
        editCity.setEnabled(checked);
        editCellPhone.setEnabled(checked);
        btnRating.setEnabled(checked);

        if(checked)
            editName.requestFocus();
        else {
            ScrollView scrollView = findViewById(R.id.scrollView);
            scrollView.fullScroll(ScrollView.FOCUS_UP);
        }

    }

    private void initSaveButton() {
        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(teamId == -1)
                {
                    // New Team

                    //team.setId(teams.size() + 1);
                    team.setId(ds.getNewId());

                    //teams.add(team);
                    ds.insert(team);

                    RestClient.execPostRequest(team,
                            TeamListActivity.TEAMSAPI + teamId,
                            TeamEditActivity.this,
                            new VolleyCallback() {
                                @Override
                                public void onSuccess(ArrayList<Team> result) {
                                    team.setId(result.get(0).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            });
                    Log.d(TAG, "onClick: New Team: "  + team.toString());
                }
                else{
                    // Update Team

                    //teams.set(teamId-1, team);
                    ds.update(team);
                    initTeam(teamId);

                    RestClient.execPutRequest(team,
                            TeamListActivity.TEAMSAPI + teamId,
                            TeamEditActivity.this,
                            new VolleyCallback() {
                                @Override
                                public void onSuccess(ArrayList<Team> result) {
                                    team.setId(result.get(0).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            });
                    Log.d(TAG, "onClick: End with Update");
                }

                //FileIO.writeFile(TeamListActivity.FILENAME,
                //        TeamEditActivity.this,
                //        TeamListActivity.createTeamArray(teams));
            }
        });
    }

    private void initTeam(int teamId) {
        try
        {
            Log.d(TAG, "initTeam: Start " + teamId );

            RestClient.execGetOneRequest(TeamListActivity.TEAMSAPI + teamId,
                    this,
                    new VolleyCallback() {
                        @Override
                        public void onSuccess(ArrayList<Team> result) {
                            team = result.get(0);
                            Log.d(TAG, "onSuccess: " + team.getName());
                            TeamEditActivity.this.setTitle(team.getName());
                            RebindScreen();
                        }
                    });

            Log.d(TAG, "initTeam: End");
        }
        catch (Exception e)
        {
            Log.d(TAG, "initTeam: " + e.getMessage());
        }
    }

    private void initTextChanged(int controlId)
    {
        EditText editText = findViewById(controlId);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.d(TAG, "afterTextChanged: ");
                if(!loading)
                    team.setControlText(controlId, s.toString());
            }
        });
    }

    private void initRatingButton() {
        Button btnRating = findViewById(R.id.btnRating);

        btnRating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                RaterDialog raterDialog = new RaterDialog(team.getRating());
                raterDialog.show(fragmentManager, "Rate Team");
            }
        });
    }

    private void RebindScreen() {
        EditText editName = findViewById(R.id.etName);
        EditText editCity = findViewById(R.id.etCity);
        EditText editCellPhone = findViewById(R.id.editCell);
        TextView txtRating = findViewById(R.id.txtRating);

        editName.setText(team.getName());
        editCity.setText(team.getCity());
        editCellPhone.setText(team.getCellphone());
        txtRating.setText(String.valueOf(team.getRating()));

    }

    @Override
    public void didFinishTeamRaterDialog(float rating) {
        Log.d(TAG, "didFinishTeamRaterDialog: " + rating);

        TextView txtRating = findViewById(R.id.txtRating);
        txtRating.setText(String.valueOf(rating));
        team.setRating(rating);
    }
}