package com.example.bookingapp.model;
import org.json.JSONException;
import org.json.JSONObject;
public class User {
    public String username, password, firstname, lastname, email, contact, usertype;



    //Builds a user from a JSON object returned by the api used when reading users
    //Throws JSONException if a field is missing so the caller handles it
    public static User fromJson(JSONObject o) throws JSONException {
        User u = new User();
        u.username  = o.getString("username");
        u.password  = o.getString("password");
        u.firstname = o.getString("firstname");
        u.lastname  = o.getString("lastname");
        u.email     = o.getString("email");
        u.contact   = o.getString("contact");
        u.usertype  = o.getString("usertype");
        return u;
    }

    //Converts this user into the JSON form for the API when creating (POST) or updating a user (PUT)
    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("username", username);
        o.put("password", password);
        o.put("firstname", firstname);
        o.put("lastname", lastname);
        o.put("email", email);
        o.put("contact", contact);
        o.put("usertype", usertype);
        return o;
    }
}
