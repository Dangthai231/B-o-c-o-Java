package com.eventmanager.fe.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Gom toàn bộ việc gọi REST API của backend vào một chỗ:
 * màn hình chỉ cần gọi ApiClient.get("/api/...") và nhận về JSON.
 * Lỗi (không kết nối được, HTTP 4xx/5xx) được ném ra dưới dạng ApiException
 * với câu thông báo lấy từ trường "message" mà backend trả về.
 */
public class ApiClient {

    public static final String BASE_URL = "http://localhost:8080";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    // Token JWT nhận khi đăng nhập; tự gửi kèm mọi request qua header Authorization
    private static volatile String token;

    public static void setToken(String t) {
        token = t;
    }

    public static String getToken() {
        return token;
    }

    /** Gắn header Authorization (dùng cho cả các màn hình tự tạo HttpRequest). */
    public static HttpRequest.Builder kemToken(HttpRequest.Builder b) {
        String t = token;
        return t == null || t.isBlank() ? b : b.header("Authorization", "Bearer " + t);
    }

    public static JsonElement get(String path) throws ApiException {
        return send(builder(path).GET().build());
    }

    public static JsonElement post(String path, JsonObject body) throws ApiException {
        return send(builder(path).POST(bodyOf(body)).build());
    }

    public static JsonElement put(String path, JsonObject body) throws ApiException {
        return send(builder(path).PUT(bodyOf(body)).build());
    }

    public static JsonElement delete(String path) throws ApiException {
        return send(builder(path).DELETE().build());
    }

    // Mã hóa tham số trên URL (tiếng Việt, khoảng trắng...)
    public static String encode(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }

    /** Tải file lên (multipart/form-data): field "file" + các trường text. */
    public static JsonElement upload(String path, java.nio.file.Path file, java.util.Map<String, String> fields) throws ApiException {
        String bien = "----EventManager" + System.nanoTime();
        try {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            for (java.util.Map.Entry<String, String> f : fields.entrySet()) {
                out.write(("--" + bien + "\r\nContent-Disposition: form-data; name=\"" + f.getKey() + "\"\r\n\r\n"
                        + f.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
            }
            String ten = file.getFileName().toString().replace("\"", "");
            out.write(("--" + bien + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"" + ten
                    + "\"\r\nContent-Type: application/octet-stream\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(java.nio.file.Files.readAllBytes(file));
            out.write(("\r\n--" + bien + "--\r\n").getBytes(StandardCharsets.UTF_8));
            HttpRequest req = kemToken(HttpRequest.newBuilder()).uri(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "multipart/form-data; boundary=" + bien)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray())).build();
            return send(req);
        } catch (IOException e) {
            throw new ApiException("Không đọc được file: " + e.getMessage());
        }
    }

    /** Tải dữ liệu nhị phân (tải xuống tài liệu, xuất file). */
    public static byte[] getBytes(String path) throws ApiException {
        HttpRequest req = kemToken(HttpRequest.newBuilder()).uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(60)).GET().build();
        HttpResponse<byte[]> res;
        try {
            res = CLIENT.send(req, HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException e) {
            throw new ApiException("Không kết nối được máy chủ. Hãy chạy backend (cổng 8080) trước.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Yêu cầu bị gián đoạn");
        }
        if (res.statusCode() >= 200 && res.statusCode() < 300) return res.body();
        String message = "Lỗi máy chủ (HTTP " + res.statusCode() + ")";
        try {
            JsonElement json = JsonParser.parseString(new String(res.body(), StandardCharsets.UTF_8));
            if (json.isJsonObject() && json.getAsJsonObject().has("message")) message = json.getAsJsonObject().get("message").getAsString();
        } catch (RuntimeException ignored) {
            // nội dung lỗi không phải JSON -> giữ thông báo HTTP
        }
        throw new ApiException(message);
    }

    private static HttpRequest.Builder builder(String path) {
        return kemToken(HttpRequest.newBuilder())
                .uri(URI.create(BASE_URL + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json; charset=UTF-8");
    }

    private static HttpRequest.BodyPublisher bodyOf(JsonObject body) {
        return body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8);
    }

    private static JsonElement send(HttpRequest request) throws ApiException {
        HttpResponse<String> response;
        try {
            response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ApiException("Không kết nối được máy chủ. Hãy chạy backend (cổng 8080) trước.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Yêu cầu bị gián đoạn");
        }

        JsonElement json;
        try {
            String body = response.body();
            json = (body == null || body.isBlank()) ? JsonNull.INSTANCE : JsonParser.parseString(body);
        } catch (RuntimeException e) {
            json = JsonNull.INSTANCE;
        }

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return json;
        }

        String message = "Lỗi máy chủ (HTTP " + response.statusCode() + ")";
        if (json.isJsonObject() && json.getAsJsonObject().has("message")
                && !json.getAsJsonObject().get("message").isJsonNull()) {
            message = json.getAsJsonObject().get("message").getAsString();
        }
        throw new ApiException(message);
    }

    public static class ApiException extends Exception {
        public ApiException(String message) {
            super(message);
        }
    }
}
