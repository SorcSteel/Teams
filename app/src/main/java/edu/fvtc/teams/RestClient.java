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
import com.google.gson.Gson;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RestClient {
    public static final String TAG = "RestClient";

    public static <T> void execGetRequest(String url,
                                      Context context,
                                      VolleyCallback volleyCallback,
                                      Class<T> entityType)
    {
        Log.d(TAG, "execGetRequest: Start");
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        ArrayList<T> entities = new ArrayList<T>();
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
                                    //Team team = new Team(object);
                                    T entity = entityType.getDeclaredConstructor(JSONObject.class).newInstance(object);
                                    Log.d(TAG, "onResponse: ");
                                    entities.add(entity);
                                }
                            } catch (Exception e) {
                                Log.d(TAG, "execGetRequest: " + e.getMessage());
                                throw new RuntimeException(e);
                            }
                            volleyCallback.onSuccess(entities);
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
    public static <T> void execGetOneRequest(String url,
                                       Context context,
                                       VolleyCallback volleyCallback,
                                       Class<T> entityType)
    {
        Log.d(TAG, "execGetOneRequest: Start");
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        ArrayList<T> entities = new ArrayList<T>();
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
                                    T entity = entityType.getDeclaredConstructor(JSONObject.class).newInstance(object);
                                    entities.add( entity);
                                //}
                            } catch (Exception e) {
                                Log.d(TAG, "execGetRequest: " + e.getMessage());
                                throw new RuntimeException(e);
                            }
                            volleyCallback.onSuccess(entities);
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
    public static <T> void execDeleteRequest(T entity,
                                       String url,
                                       Context context,
                                       VolleyCallback volleyCallback,
                                       Class<T> entityType)
    {
        try
        {
            executeRequest(entity, url, context, volleyCallback, Request.Method.DELETE, entityType);
        }
        catch (Exception e)
        {
            throw e;
        }
    }
    public static <T> void execPutRequest(T entity,
                                        String url,
                                        Context context,
                                        VolleyCallback volleyCallback,
                                        Class<T> entityType)
    {
        try
        {
            executeRequest(entity, url, context, volleyCallback, Request.Method.PUT, entityType);
        }
        catch (Exception e)
        {
            throw e;
        }
    }

    public static <T> void execPostRequest(T entity,
                                       String url,
                                       Context context,
                                       VolleyCallback volleyCallback,
                                       Class<T> entityType)
    {
        try
        {
            executeRequest(entity, url, context, volleyCallback, Request.Method.POST, entityType);
        }
        catch (Exception e)
        {
            throw e;
        }
    }
    public static <T> void executeRequest(T entity,
                                      String url,
                                      Context context,
                                      VolleyCallback volleyCallback,
                                      int method,
                                      Class<T> entityType)
    {
        Log.d(TAG, "executeRequest: Start : " + method + " : " + url);
        ArrayList<T> entities = new ArrayList<T>();

        Log.d(TAG, "executeRequest: Start: " + method + ":" + url);
        try
        {
            RequestQueue requestQueue = Volley.newRequestQueue(context);

            Gson gson = new Gson();
            JSONObject item = new JSONObject(gson.toJson(entities));
            Log.d(TAG, "executeRequest: " + item.toString());

            item.put("photo", null);
            item.put("photo", item.get("photoJson"));

            final String requestBody = item.toString();
            Log.d(TAG, "executeRequest: requestBody: " + requestBody);

            JsonObjectRequest request = new JsonObjectRequest(method,
                    url,
                    item,
                    new Response.Listener<JSONObject>() {
                        @Override
                        public void onResponse(JSONObject response) {
                            Log.d(TAG, "onResponse: " + response);
                            entities.add(entity);
                            volleyCallback.onSuccess(entities);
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
