package edu.fvtc.teams;

import android.content.Context;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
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
    public static void execGetOneRequest(String url,
                                       Context context,
                                       VolleyCallback volleyCallback)
    {
        Log.d(TAG, "execGetOneRequest: Start");
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        ArrayList<Team> teams = new ArrayList<Team>();
        Log.d(TAG, "execGetOneRequest: " + url);

        try
        {
            StringRequest stringRequest = new StringRequest(Request.Method.GET,
                    url,
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "onResponse: " + response);
                            try {
                                //JSONArray items = new JSONArray(response);
                                //for (int i = 0; i < items.length(); i++) {
                                    JSONObject object = new JSONObject(response);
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
                                //}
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
    public static void execDeleteRequest(Team team,
                                       String url,
                                       Context context,
                                       VolleyCallback volleyCallback)
    {
        try
        {
            executeRequest(team, url, context, volleyCallback, Request.Method.DELETE);
        }
        catch (Exception e)
        {
            throw e;
        }
    }
    public static void execPutRequest(Team team,
                                        String url,
                                        Context context,
                                        VolleyCallback volleyCallback)
    {
        try
        {
            executeRequest(team, url, context, volleyCallback, Request.Method.PUT);
        }
        catch (Exception e)
        {
            throw e;
        }
    }

    public static void execPostRequest(Team team,
                                       String url,
                                       Context context,
                                       VolleyCallback volleyCallback)
    {
        try
        {
            executeRequest(team, url, context, volleyCallback, Request.Method.POST);
        }
        catch (Exception e)
        {
            throw e;
        }
    }
    public static void executeRequest(Team team,
                                      String url,
                                      Context context,
                                      VolleyCallback volleyCallback,
                                      int method)
    {
        Log.d(TAG, "executeRequest: Start: " + method + ":" + url);
        try
        {
            RequestQueue requestQueue = Volley.newRequestQueue(context);
            JSONObject item = team.toJSON();
            Log.d(TAG, "executeRequest: " + item.toString());

            item.put("photo", null);

            final String requestBody = item.toString();
            Log.d(TAG, "executeRequest: requestBody: " + requestBody);

            JsonObjectRequest request = new JsonObjectRequest(method,
                    url,
                    item,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {

                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {

                }
            })
            {
              @Override
              public byte[] getBody()
              {
                  Log.d(TAG, "getBody: " + item.toString());
                  return item.toString().getBytes(StandardCharsets.UTF_8);
              }
            };

            requestQueue.add(request);
        }
        catch (Exception e)
        {
            Log.d(TAG, "executeRequest: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
