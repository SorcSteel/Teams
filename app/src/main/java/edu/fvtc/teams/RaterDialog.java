package edu.fvtc.teams;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.DialogFragment;

public class RaterDialog extends DialogFragment {
    float rating;
    public interface SaveRatingListener
    {
        void didFinishTeamRaterDialog(float rating);
    }

    public RaterDialog(float rating) { this.rating = rating; }
    @Override
    public View onCreateView(LayoutInflater layoutInflater,
                            ViewGroup container,
                            Bundle savedInstanceState) {
        final View view = layoutInflater.inflate(R.layout.activity_rater_dialog, container);

        getDialog().setTitle("Rate Team");

        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        ratingBar.setRating(rating);

        Button btnSaveRating = view.findViewById(R.id.btnSaveRating);

        btnSaveRating.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float rating = ratingBar.getRating();
                saveRating(rating);
            }
        });
        return view;
    }

    private void saveRating(float rating) {
        // Get the container
        SaveRatingListener activity = (SaveRatingListener) getActivity();

        // Call the interface method
        activity.didFinishTeamRaterDialog(rating);

        // Close the dialog
        getDialog().dismiss();
    }
}