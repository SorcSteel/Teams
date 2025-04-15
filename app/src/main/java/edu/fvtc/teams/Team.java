package edu.fvtc.teams;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;

public class Team implements Serializable {
    public static final String TAG = "TeamEntity";
    private int id;
    private String name;
    private String city;
    private String cellphone;
    private float rating;
    private boolean isfavorite;
    private int imgId;
    private Double latitude;
    private Double longitude;

    public Double getLatitude() {
        return latitude;
    }

    @Override
    public String toString()
    {
        return "Id: " + id +
                ", name: " + name +
                ", city: " + city +
                ", cellphone: " + cellphone +
                ", rating: " + rating +
                ", isfavorite: " + isfavorite +
                ", imgid: " + imgId +
                ", latitude: " + latitude +
                ", longitude: " + longitude;
    }
    public String toStringDelimited()
    {
        return  id + "|" +
                name + "|" +
                city + "|" +
                cellphone + "|" +
                rating + "|" +
                isfavorite + "|" +
                latitude + "|" +
                longitude + "|" +
                imgId;
    }
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCellphone() {
        return cellphone;
    }

    public void setCellphone(String cellphone) {
        this.cellphone = cellphone;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public boolean getIsFavorite() {
        return isfavorite;
    }

    public void setIsFavorite(boolean isfavorite) {
        this.isfavorite = isfavorite;
    }

    public int getImgId() {
        return imgId;
    }

    public void setImgId(int imgId) {
        this.imgId = imgId;
    }


    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Team(int id,
                String name,
                String city,
                String cellphone,
                float rating,
                boolean isfavorite,
                Double latitude,
                Double longitude,
                int imgId) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.cellphone = cellphone;
        this.rating = rating;
        this.isfavorite = isfavorite;
        this.imgId = imgId;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public Team(int id,
                 String name,
                 String city,
                 String cellphone,
                 float rating,
                 boolean isfavorite,
                 int imgId) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.cellphone = cellphone;
        this.rating = rating;
        this.isfavorite = isfavorite;
        this.imgId = imgId;
        this.latitude = 0.0;
        this.longitude = 0.0;
    }
    public void setData()
    {
        this.name = "name";
        this.city = "city";
        this.cellphone = "cellphone";
        this.rating = 3.0f;
        this.isfavorite = false;
    }
    public Team()
    {
        this.id = -1;
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.rating = 0.0f;
        this.imgId = R.drawable.photoicon;
    }

    public void setControlText(int controlId, String value)
    {
        switch (controlId)
        {
            case R.id.etName:
                this.setName(value);
                break;
            case R.id.etCity:
                this.setCity(value);
                break;
            case R.id.editCell:
                this.setCellphone(value);
                break;
        }
        Log.d(TAG, "setControlText: " + value);
    }

    public JSONObject toJSON() {
        JSONObject item = new JSONObject();

        try {
            item.put("id", id);
            item.put("name", name);
            item.put("city", city);
            item.put("cellNumber", cellphone);
            item.put("latitude", latitude);
            item.put("longitude", longitude);
            item.put("rating", rating);
            item.put("isfavorite", isfavorite);
            return item;
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }
}
