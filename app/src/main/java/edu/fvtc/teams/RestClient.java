package edu.fvtc.teams;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class RestClient {
    public static final String TAG = "RestClient";

    public static void execGetRequest(String url,
                                      Context context,
                                      VolleyCallback volleyCallback)
    {
        Log.d(TAG, "execGetRequest: Start");
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        ArrayList<Team> teams = new ArrayList<Team>();
        Log.d(TAG, "execGetRequest: " + url);

        try
        {
            StringRequest stringRequest = new StringRequest(Request.Method.GET,
                    url,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "onResponse: " + response);
                            try {
                                JSONArray items = new JSONArray(response);
                                for (int i = 0; i < items.length(); i++) {
                                    JSONObject object = items.getJSONObject(i);
                                    Team team = new Team();
                                    team.setId(object.getInt("id"));
                                    team.setName(object.getString("name"));
                                    team.setCity(object.getString("city"));
                                    team.setCellphone(object.getString("cellNumber"));
                                    team.setIsFavorite(object.getBoolean("isFavorite"));
                                    team.setRating((float) object.getDouble("rating"));
                                    team.setLatitude(object.getDouble("latitude"));
                                    team.setLongitude(object.getDouble("longitude"));
                                    teams.add(team);
                                }
                            } catch (Exception e) {
                                Log.d(TAG, "execGetRequest: " + e.getMessage());
                                throw new RuntimeException(e);
                            }
                            volleyCallback.onSuccess(teams);
                        }
                    },
                    new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            Log.d(TAG, "onErrorResponse: " + error.getMessage());
                        }
                    });
            // IMPORTANT
            requestQueue.add(stringRequest);
        }
        catch (Exception e)
        {
            Log.d(TAG, "execGetRequest: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
