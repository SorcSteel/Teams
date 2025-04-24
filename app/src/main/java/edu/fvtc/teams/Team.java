package edu.fvtc.teams;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.Serializable;

public class Team implements Serializable {
    public static final String TAG = "TeamEntity";
    private int id;
    private String name;
    private String city;
    private String cellNumber;
    private float rating;
    private boolean isfavorite;
    private Double latitude;
    private Double longitude;

    private String photoJson;

    public Double getLatitude() {
        return latitude;
    }

    @Override
    public String toString()
    {
        return "Id: " + id +
                ", name: " + name +
                ", city: " + city +
                ", cellphone: " + cellNumber +
                ", rating: " + rating +
                ", isfavorite: " + isfavorite +
                ", latitude: " + latitude +
                ", longitude: " + longitude;
    }
    public String toStringDelimited()
    {
        return  id + "|" +
                name + "|" +
                city + "|" +
                cellNumber + "|" +
                rating + "|" +
                isfavorite + "|" +
                latitude + "|" +
                longitude;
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

    public String getcellNumber() {
        return cellNumber;
    }

    public void setcellNumber(String cellNumber) {
        this.cellNumber = cellNumber;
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

    /*
    public int getImgId() {
        return imgId;
    }

    public void setImgId(int imgId) {
        this.imgId = imgId;
    }
    */

    public Bitmap getPhoto(){
        return photo;
    }

    public void setPhoto(Bitmap photo) {
        this.photo = photo;

        if (photo != null)
        {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Bitmap bitmap = Bitmap.createScaledBitmap(photo, photo.getWidth(), photo.getHeight(), false);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos);
            byte[] imageBytes = baos.toByteArray();
            photoJson = Base64.encodeToString(imageBytes, Base64.NO_WRAP);
        }
    }
    private Bitmap photo;

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Team(int id,
                String name,
                String city,
                String cellNumber,
                float rating,
                boolean isfavorite,
                Double latitude,
                Double longitude) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.cellNumber = cellNumber;
        this.rating = rating;
        this.isfavorite = isfavorite;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    public Team(int id,
                 String name,
                 String city,
                 String cellNumber,
                 float rating,
                 boolean isfavorite) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.cellNumber = cellNumber;
        this.rating = rating;
        this.isfavorite = isfavorite;
        this.latitude = 0.0;
        this.longitude = 0.0;
    }
    public Team(JSONObject item) {
        try {
            this.setId(item.getInt("id"));
            this.setName(item.getString("name"));
            this.setCity(item.getString("city"));
            this.setcellNumber(item.getString("cellNumber"));
            this.setRating((float)item.getDouble("rating"));
            this.setIsFavorite(item.getBoolean("isFavorite"));
            this.setLatitude(item.getDouble("latitude"));
            this.setLongitude(item.getDouble("longitude"));
            
            String jsonPhoto = item.getString("photo");
            if(jsonPhoto != null)
            {
                Log.d(TAG, "Team: Process Photo");
                byte[] bytePhoto = null;
                bytePhoto = Base64.decode(jsonPhoto, Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(bytePhoto, 0, bytePhoto.length);
                setPhoto(bmp);
            }


        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }
    public void setData()
    {
        this.name = "name";
        this.city = "city";
        this.cellNumber = "cellNumber";
        this.rating = 3.0f;
        this.isfavorite = false;
    }
    public Team()
    {
        this.id = -1;
        this.latitude = 0.0;
        this.longitude = 0.0;
        this.rating = 0.0f;
        //this.photo = R.drawable.photoicon;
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
                this.setcellNumber(value);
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
            item.put("cellNumber", cellNumber);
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
