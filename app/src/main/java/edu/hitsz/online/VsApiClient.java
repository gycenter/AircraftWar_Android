package edu.hitsz.online;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class VsApiClient {

    public interface ApiCallback<T> {
        void onSuccess(T response);

        void onError(String message);
    }

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient();
    private final String baseUrl;

    public VsApiClient(String host, int port) {
        this.baseUrl = "http://" + host + ":" + port;
    }

    public void createRoom(ApiCallback<RoomCreateResponse> callback) {
        Request request = new Request.Builder()
                .url(baseUrl + "/room/create")
                .post(RequestBody.create("{}", JSON))
                .build();
        client.newCall(request).enqueue(new JsonCallback(callback) {
            @Override
            void handleSuccess(JSONObject data) throws JSONException {
                callback.onSuccess(new RoomCreateResponse(
                        data.getString("roomId"),
                        data.getString("playerId")
                ));
            }
        });
    }

    public void joinRoom(String roomId, ApiCallback<RoomJoinResponse> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("roomId", roomId);
        } catch (JSONException e) {
            callback.onError("Failed to build request");
            return;
        }
        Request request = new Request.Builder()
                .url(baseUrl + "/room/join")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        client.newCall(request).enqueue(new JsonCallback(callback) {
            @Override
            void handleSuccess(JSONObject data) throws JSONException {
                callback.onSuccess(new RoomJoinResponse(
                        data.getString("roomId"),
                        data.getString("playerId")
                ));
            }
        });
    }

    public void updateRoom(String roomId, String playerId, int score, boolean dead, ApiCallback<RoomStateResponse> callback) {
        JSONObject body = new JSONObject();
        try {
            body.put("roomId", roomId);
            body.put("playerId", playerId);
            body.put("score", score);
            body.put("dead", dead);
        } catch (JSONException e) {
            callback.onError("Failed to build request");
            return;
        }
        Request request = new Request.Builder()
                .url(baseUrl + "/room/update")
                .post(RequestBody.create(body.toString(), JSON))
                .build();
        client.newCall(request).enqueue(new RoomStateJsonCallback(callback));
    }

    public void getRoomState(String roomId, String playerId, ApiCallback<RoomStateResponse> callback) {
        HttpUrl base = HttpUrl.parse(baseUrl + "/room/state");
        if (base == null) {
            callback.onError("Invalid server address");
            return;
        }
        HttpUrl url = base.newBuilder()
                .addQueryParameter("roomId", roomId)
                .addQueryParameter("playerId", playerId)
                .build();
        Request request = new Request.Builder().url(url).get().build();
        client.newCall(request).enqueue(new RoomStateJsonCallback(callback));
    }

    private abstract static class JsonCallback implements Callback {
        private final ApiCallback<?> callback;

        JsonCallback(ApiCallback<?> callback) {
            this.callback = callback;
        }

        @Override
        public void onFailure(Call call, IOException e) {
            callback.onError("Network request failed: " + e.getMessage());
        }

        @Override
        public void onResponse(Call call, Response response) throws IOException {
            ResponseBody body = response.body();
            String bodyText = body == null ? "" : body.string();
            try {
                JSONObject root = new JSONObject(bodyText);
                if (!root.optBoolean("success")) {
                    callback.onError(root.optString("message", "Request failed"));
                    return;
                }
                JSONObject data = root.optJSONObject("data");
                if (data == null) {
                    callback.onError("Response data is empty");
                    return;
                }
                handleSuccess(data);
            } catch (JSONException e) {
                callback.onError("Failed to parse response");
            } finally {
                response.close();
            }
        }

        abstract void handleSuccess(JSONObject data) throws JSONException;
    }

    private static class RoomStateJsonCallback extends JsonCallback {

        private final ApiCallback<RoomStateResponse> callback;

        RoomStateJsonCallback(ApiCallback<RoomStateResponse> callback) {
            super(callback);
            this.callback = callback;
        }

        @Override
        void handleSuccess(JSONObject data) throws JSONException {
            callback.onSuccess(new RoomStateResponse(
                    data.getString("roomId"),
                    data.getString("status"),
                    data.getString("playerId"),
                    data.getInt("selfScore"),
                    data.getBoolean("selfDead"),
                    data.isNull("rivalPlayerId") ? null : data.getString("rivalPlayerId"),
                    data.optInt("rivalScore", 0),
                    data.optBoolean("rivalDead", false),
                    data.getBoolean("finished")
            ));
        }
    }
}
