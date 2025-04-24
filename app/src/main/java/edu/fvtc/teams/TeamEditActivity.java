package edu.fvtc.teams;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class TeamEditActivity extends AppCompatActivity implements RaterDialog.SaveRatingListener {
    public static final String TAG = "TeamEditActivity";
    final int PERMISSION_REQUEST_CAMERA = 103;
    final int PERMISSION_REQUEST_PHONE = 102;
    final int CAMERA_REQUEST = 1888;
    Team team;
    //ArrayList<Team> teams;
    int teamId;
    boolean loading = true;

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

        initImageButton();
        initCallFunction();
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

        if(teamId == -1)
        {
            // New Team
            team = new Team();
        }
        else {
            // Edit an existing team.
            //team = teams.get(teamId - 1);
            initTeam(teamId);
        }

        //RebindScreen();
        setForEditing(false);
        loading = false;
    }
    private void initImageButton() {
        ImageButton ib = findViewById(R.id.imgTeamPhoto);
        ib.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 23) {
                    if (ContextCompat.checkSelfPermission(TeamEditActivity.this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(TeamEditActivity.this, android.Manifest.permission.CAMERA)) {
                            Snackbar.make(findViewById(R.id.main), "The app needs permission to take pictures.", Snackbar.LENGTH_INDEFINITE).setAction("Ok", new View.OnClickListener() {
                                        @Override
                                        public void onClick(View view) {

                                            ActivityCompat.requestPermissions(TeamEditActivity.this, new String[]{ android.Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
                                        }
                                    })
                                    .show();
                        } else {
                            ActivityCompat.requestPermissions(TeamEditActivity.this, new String[]{android.Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
                        }
                    }
                    else {
                        takePhoto();
                    }
                } else {
                    takePhoto();
                }
            }
        });
    }

    public void takePhoto() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        someActivityResultLauncher.launch(cameraIntent);
    }
    ActivityResultLauncher<Intent> someActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Log.d(TAG, "onActivityResult: ");
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        // There are no request codes
                        Log.d(TAG, "onActivityResult: set bitmap");
                        Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                        Bitmap scaledPhoto = Bitmap.createScaledBitmap(photo,144,144,true);
                        ImageButton imageContact = (ImageButton) findViewById(R.id.imgTeamPhoto);
                        imageContact.setImageBitmap(scaledPhoto);
                        team.setPhoto(scaledPhoto);
                        Log.d(TAG, "onActivityResult: Set Bitmap");

                    }
                }
            });private void initCallFunction() {
        EditText editPhone = (EditText) findViewById(R.id.editCell);
        editPhone.setOnLongClickListener(new View.OnLongClickListener() {

            @Override
            public boolean onLongClick(View arg0) {
                checkPhonePermission(team.getcellNumber());
                return false;
            }
        });

        EditText editCell = (EditText) findViewById(R.id.editCell);
        editCell.setOnLongClickListener(new View.OnLongClickListener() {

            @Override
            public boolean onLongClick(View arg0) {
                checkPhonePermission(team.getcellNumber());
                return false;
            }
        });
    }

    private void checkPhonePermission(String phoneNumber) {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(TeamEditActivity.this, android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {

                if (ActivityCompat.shouldShowRequestPermissionRationale(TeamEditActivity.this, android.Manifest.permission.CALL_PHONE)) {

                    Snackbar.make(findViewById(R.id.main), "MyContactList requires this permission to place a call from the app.", Snackbar.LENGTH_INDEFINITE).setAction("OK", new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    ActivityCompat.requestPermissions(TeamEditActivity.this, new String[]{android.Manifest.permission.CALL_PHONE },PERMISSION_REQUEST_PHONE);
                                }
                            })
                            .show();
                } else {
                    ActivityCompat.requestPermissions(TeamEditActivity.this, new String[]{android.Manifest.permission.CALL_PHONE},PERMISSION_REQUEST_PHONE);
                }
            } else {
                callContact(phoneNumber);
            }
        } else {
            callContact(phoneNumber);
        }
    }

    private void callContact(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        if ( Build.VERSION.SDK_INT >= 23 && ContextCompat.checkSelfPermission(getBaseContext(), android.Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            return  ;
        }
        else {
            startActivity(intent);
        }
    }

    private void initTeam(int teamId) {

        try{
            Log.d(TAG, "initTeam: Start" + teamId);

            RestClient.execGetOneRequest(TeamListActivity.TEAMSAPI + teamId,
                    this,
                    new VolleyCallback() {
                        @Override
                        public <T> void onSuccess(ArrayList<T> result) {
                            team = (Team)result.get(0);
                            Log.d(TAG, "onSuccess: " + team.getName());
                            TeamEditActivity.this.setTitle(team.getName());
                            RebindScreen();
                        }
                    }, Team.class);

            Log.d(TAG, "initTeam: End");
        }
        catch(Exception e)
        {
            Log.d(TAG, "initTeam: " + e.getMessage());
        }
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


        ImageButton picture = findViewById(R.id.imgTeamPhoto);
        picture.setEnabled(checked);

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
                    //teams.add(team);
                    Log.d(TAG, "onClick: Insert");
                    RestClient.execPostRequest(team,
                            TeamListActivity.TEAMSAPI,
                            TeamEditActivity.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    team.setId(((Team)result.get(0)).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Team.class);


                    Log.d(TAG, "onClick: New Team: "  + team.toString());
                }
                else{
                    // Update Team
                    //teams.set(teamId-1, team);
                    Log.d(TAG, "onClick: Update" + team.toString());
                    RestClient.execPutRequest(team,
                            TeamListActivity.TEAMSAPI + teamId,
                            TeamEditActivity.this,
                            new VolleyCallback() {
                                @Override
                                public <T> void onSuccess(ArrayList<T> result) {
                                    team.setId(((Team)result.get(0)).getId());
                                    Log.d(TAG, "onSuccess: ");
                                }
                            }, Team.class);
                    Log.d(TAG, "onClick: End with Update");
                }

                //FileIO.writeFile(TeamListActivity.FILENAME,
                //                 TeamEditActivity.this,
                //                TeamListActivity.createTeamArray(teams));
            }
        });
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
        editCellPhone.setText(team.getcellNumber());
        txtRating.setText(String.valueOf(team.getRating()));

        ImageButton teamPhoto = findViewById(R.id.imgTeamPhoto);

        if(team.getPhoto() != null)
        {
            teamPhoto.setImageBitmap(team.getPhoto());
        }


    }

    @Override
    public void didFinishTeamRaterDialog(float rating) {
        Log.d(TAG, "didFinishTeamRaterDialog: " + rating);

        TextView txtRating = findViewById(R.id.txtRating);
        txtRating.setText(String.valueOf(rating));
        team.setRating(rating);
    }
}