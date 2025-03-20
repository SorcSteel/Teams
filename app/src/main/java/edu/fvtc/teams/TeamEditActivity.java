package edu.fvtc.teams;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class TeamEditActivity extends AppCompatActivity {
    public static final String TAG = "TeamEditActivity";
    Team team;
    ArrayList<Team> teams;
    int teamId;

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
        this.setTitle("Team Id:" + extras.getInt("teamid"));
        teamId = extras.getInt("teamid");

        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        // temp
        teams = TeamListActivity.readFromTextFile(this);

        if(teamId == -1)
        {
            // New Team

        }
        else {
            //  Edit an existing team.
            team = teams.get(teamId - 1);

        }

        RebindScreen();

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
}