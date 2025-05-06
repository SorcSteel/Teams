package edu.fvtc.teams;
import static android.content.pm.PackageManager.PERMISSION_GRANTED;
import static com.google.android.gms.location.LocationRequest.Builder.IMPLICIT_MIN_UPDATE_INTERVAL;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class TeamEditActivity extends AppCompatActivity implements RaterDialog.SaveRatingListener, OnMapReadyCallback {
    public static final String TAG = "TeamEditActivity";
    final int PERMISSION_REQUEST_CAMERA = 103;
    final int PERMISSION_REQUEST_PHONE = 102;
    final int PERMISSION_REQUEST_LOCATION = 101;
    final int CAMERA_REQUEST = 1888;
    Team team;
    //ArrayList<Team> teams;
    int teamId;
    boolean loading = true;

    // Maps
    Boolean bUseGPS = false;
    GoogleMap gMap;
    FusedLocationProviderClient fusedLocationProviderClient;
    LocationRequest locationRequest;
    LocationCallback locationCallback;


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
        initCallFunction();
        initImageButton();
        initMapTypeButtons();

        initToggleButton();

        // Initial the buttons
        Navbar.initListButton(this);
        Navbar.initMapButton(this);
        Navbar.initSettingsButton(this);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        createLocationRequest();
        createLocationCallback();
        startLocationUpdates();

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

    private void initUseGPS() {
        ToggleButton buttonGetLocation = findViewById(R.id.buttonGetLocation);

        buttonGetLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "onClick: Setting UseGPS: True");
                bUseGPS = buttonGetLocation.isChecked();
            }
        });

    }
    private void startLocationUpdates() {
        Log.d(TAG, "startLocationUpdates: ");

        // Check the API version
        if(Build.VERSION.SDK_INT >= 23) {
            // Check for the manifest permission
            if (ContextCompat.checkSelfPermission(TeamEditActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(TeamEditActivity.this, android.Manifest.permission.ACCESS_FINE_LOCATION)) {
                    Snackbar.make(findViewById(R.id.main), "Teams requires this permission to find your location.",
                            Snackbar.LENGTH_INDEFINITE).setAction("OK", new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Log.d(TAG, "onClick: snackBar");
                            ActivityCompat.requestPermissions(TeamEditActivity.this,
                                    new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
                        }
                    }).show();
                } else {
                    Log.d(TAG, "check Location Request Permission: 1");
                    ActivityCompat.requestPermissions(TeamEditActivity.this,
                            new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
                }
            } else {
                Log.d(TAG, "check Location Request Permission: 2");
            }
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }
    private void stopLocationUpdates() {
        Log.d(TAG, "stopLocationUpdates: ");
        fusedLocationProviderClient.removeLocationUpdates(locationCallback);
    }

    @Override
    public void onResume()
    {
        super.onResume();

    }

    @Override
    public void onPause()
    {
        super.onPause();
        stopLocationUpdates();
    }
    private void createLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                super.onLocationResult(locationResult);

                if(locationResult == null)
                    return;
                for (Location location : locationResult.getLocations()) {
                    Log.d(TAG, "onLocationResult: Lat: " + location.getLatitude() +
                            " Lon: " + location.getLongitude() +
                            " Accuracy: " + location.getAccuracy());
                    if(bUseGPS)
                    {
                        team.setLongitude(location.getLongitude());
                        team.setLatitude(location.getLatitude());
                        RebindScreen();
                    }
                }
            }
        };
    }

    private void createLocationRequest() {
        Log.d(TAG, "createLocationRequest: ");
        //locationRequest = LocationRequest.create();
        //locationRequest.setInterval(3000);
        //locationRequest.setFastestInterval(3000);
        //locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(IMPLICIT_MIN_UPDATE_INTERVAL)
                .setMaxUpdateDelayMillis(3000)
                .build();

    }

    private void initMapTypeButtons() {
        RadioGroup rgMapType = findViewById(R.id.radioGroupMapType);

        rgMapType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton rbNormal = findViewById(R.id.radioButtonNormal);
                if(rbNormal.isChecked()){
                    Log.d(TAG, "onCheckedChanged: Normal" );
                    gMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
                }
                else {
                    Log.d(TAG, "onCheckedChanged: Satellite");
                    gMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
                }
            }
        });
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
            });

    private void initCallFunction() {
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

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

    }

    @Override
    public void didFinishTeamRaterDialog(float rating) {
        Log.d(TAG, "didFinishTeamRaterDialog: " + rating);

        TextView txtRating = findViewById(R.id.txtRating);
        txtRating.setText(String.valueOf(rating));
        team.setRating(rating);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        try {
            Log.d(TAG, "onMapReady: Begin");
            gMap = googleMap;
            gMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);

            Point point = new Point();
            WindowManager windowManager = getWindowManager();
            windowManager.getDefaultDisplay().getSize(point);

            if(team != null)
            {
                LatLngBounds.Builder builder = new LatLngBounds.Builder();
                String info = team.getName() + ", " + team.getCity() + ": " + team.getRating();
                Log.d(TAG, "onMapReady: " + info);

                LatLng marker = new LatLng(team.getLatitude(), team.getLongitude());
                builder.include(marker);

                gMap.addMarker(new MarkerOptions()
                        .position(marker)
                        .title(team.getName())
                        .snippet(team.getCity()));

                gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(marker, 13f));
            }
            else {
                Log.d(TAG, "onMapReady: No Team");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}