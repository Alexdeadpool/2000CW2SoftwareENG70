package com.example.bookingapp.data;

package com.example.bookingapp.data;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.bookingapp.model.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;



//Repository that handles all communication with the REST API
public class UserRepository {
//Root of the API
    private static final String BASE_URL = "http://10.240.72.69/comp2000/coursework/";

    //path parameter on every endpoint
    private static final String STUDENT_ID = "10932666";
    private static final MediaType JSON = MediaType.parse("application/json");

    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    // send the HTTP requests.
    private final OkHttpClient client = new OkHttpClient();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Handler tied to the main thread, used to deliver results to the UI.
    private final Handler main = new Handler(Looper.getMainLooper());

    private <T> void run(Callable<T> task, Callback<T> cb) {
        executor.execute(() -> {
            try {
                T result = task.call();
                main.post(() -> cb.onSuccess(result));
            } catch (Exception e) {
                //Show in Logcat
                Log.e("API", "Request failed", e);
                main.post(() -> cb.onError(
                        e.getMessage() != null ? e.getMessage() : "Request failed"));
            }
        });
    }

    private String send(Request request) throws IOException {
        try (Response r = client.newCall(request).execute()) {   // blocking call, so background thread only
            String body = r.body() != null ? r.body().string() : "";
            if (!r.isSuccessful()) throw new IOException("Server returned " + r.code());
            return body;
        }
    }
    //Build the URLS
    private String url(String path) { return BASE_URL + path + "/" + STUDENT_ID; }



    public void getAllUsers(Callback<List<User>> cb) {
        run(() -> {
            String body = send(new Request.Builder().url(url("read_all_users")).build());
            JSONArray arr = new JSONObject(body).getJSONArray("users");
            List<User> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                list.add(User.fromJson(arr.getJSONObject(i)));
            }
            return list;
        }, cb);
    }

//Returns a single user
public void getUser(String username, Callback<User> cb) {
    run(() -> fetchUser(username), cb);
}
//Does the actual read_user request. Kept separate for reuse without starting a second bg task
    private User fetchUser(String username) throws Exception {
        String body = send(new Request.Builder()
                .url(BASE_URL + "read_user/" + STUDENT_ID + "/" + username).build());
        JSONObject json = new JSONObject(body);


        if (json.has("users")) json = json.getJSONArray("users").getJSONObject(0);
        else if (json.has("user")) json = json.getJSONObject("user");

        return User.fromJson(json);
    }

    //Login handling
    public void login(String username, String password, Callback<User> cb) {
        run(() -> {
            User u;
            try {
                u = fetchUser(username);
            } catch (Exception e) { //error is sent to logcat
                Log.e("API", "Can't find login", e);
                throw new IOException("Incorrect username or password");
            }
            if (!u.password.equals(password)) {
                throw new IOException("Incorrect username or password");
            }
            return u;   // caller checks the usertype (manager or employee)
        }, cb);
    }

    //Create user
    public void createUser(User user, Callback<Boolean> cb) {
        run(() -> {
            send(new Request.Builder().url(url("create_user"))
                    .post(RequestBody.create(user.toJson().toString(), JSON)).build());
            return true;   // send() throws on failure, so reaching here means success
        }, cb);
    }

    //Update user replaces the stored user
    public void updateUser(User user, Callback<Boolean> cb) {
        run(() -> {
            send(new Request.Builder()
                    .url(BASE_URL + "update_user/" + STUDENT_ID + "/" + user.username)
                    .put(RequestBody.create(user.toJson().toString(), JSON)).build());
            return true;
        }, cb);
    }

    public void deleteUser(String username, Callback<Boolean> cb) {
        run(() -> {
            send(new Request.Builder()
                    .url(BASE_URL + "delete_user/" + STUDENT_ID + "/" + username)
                    .delete().build());
            return true;
        }, cb);
    }
}
