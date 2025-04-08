package edu.fvtc.teams;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TeamSettingsActivity extends AppCompatActivity {
public static final String TAG = "TeamSettingsActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_team_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize the buttons
        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        initSortByClick();
        initSortOrderClick();
        initSettings();


        this.setTitle(getString(R.string.show_the_settings));
    }

    private void initSettings() {
        String sortOrder = getSharedPreferences("teamspreferences",
                Context.MODE_PRIVATE)
                .getString("sortorder", "ASC");

        String sortBy = getSharedPreferences("teamspreferences",
                Context.MODE_PRIVATE)
                .getString("sortby", "name");

        RadioButton rbAscending = findViewById(R.id.radioAscending);
        RadioButton rbDescending = findViewById(R.id.radioDescending);

        RadioButton rbName = findViewById(R.id.radioName);
        RadioButton rbCity = findViewById(R.id.radioCity);
        RadioButton rbIsFavorite = findViewById(R.id.radioIsFavorite);

        rbAscending.setChecked(true);
        rbDescending.setChecked(sortOrder.equalsIgnoreCase("DESC"));

        rbName.setChecked(true);
        rbCity.setChecked(sortBy.equalsIgnoreCase("city"));
        rbIsFavorite.setChecked(sortBy.equalsIgnoreCase("isfavorite"));

        Log.d(TAG, "initSettings: " + sortBy + " | " + sortOrder);
    }

    private void initSortOrderClick() {
        RadioGroup rgSortOrder = findViewById(R.id.rgSortOrder);

        rgSortOrder.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton rbAscending = findViewById(R.id.radioAscending);
                RadioButton rbDescending = findViewById(R.id.radioDescending);

                String sortOrder;
                if(rbAscending.isChecked())
                {
                    sortOrder = "ASC";
                }
                else {
                    sortOrder = "DESC";
                }

                getSharedPreferences("teamspreferences",
                        Context.MODE_PRIVATE)
                        .edit()
                        .putString("sortorder", sortOrder)
                        .apply();
                Log.d(TAG, "onCheckedChanged: end" + sortOrder);
            }
        });

    }

    private void initSortByClick() {
        RadioGroup rgSortBy = findViewById(R.id.rgSortBy);

        rgSortBy.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton rbName = findViewById(R.id.radioName);
                RadioButton rbCity = findViewById(R.id.radioCity);
                RadioButton rbIsFavorite = findViewById(R.id.radioIsFavorite);

                String sortBy;
                if(rbName.isChecked())
                {
                    sortBy = "name";
                }
                else if (rbCity.isChecked())
                {
                    sortBy = "City";
                }
                else
                {
                    sortBy = "isfavorite";
                }

                getSharedPreferences("teamspreferences",
                        Context.MODE_PRIVATE)
                        .edit()
                        .putString("sortby", sortBy)
                        .apply();
                Log.d(TAG, "onCheckedChanged: end" + sortBy);
            }
        });
    }
}