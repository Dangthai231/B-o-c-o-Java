package com.eventmanager.fe.api;

import com.eventmanager.fe.gui.Admin.common.HopThoai;
import com.eventmanager.fe.gui.Admin.common.TrangAdmin;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Gọi API dùng chung cho các màn hình. Dùng lại ApiClient (GET/POST/PUT/DELETE),
 * kèm chạy nền và các hàm đọc JSON an toàn (không lo null).
 *
 * QUAN TRỌNG: gọi mạng phải chạy ở luồng nền (SwingWorker), nếu không giao diện sẽ bị "đơ".
 */
public class Api {

    protected Api() {
    }

    public interface Viec<T> {
        T chay() throws ApiClient.ApiException;
    }

    /** Chạy việc ở luồng nền; xong thì gọi thanhCong trên luồng giao diện, lỗi thì hiện hộp thoại. */
    public static <T> void chayNen(Component cha, Viec<T> viec, Consumer<T> thanhCong) {
        chayNen(cha, viec, thanhCong, () -> { });
    }

    /** Chặn bấm lặp trong lúc một thao tác ghi dữ liệu của trang đang chạy. */
    public static <T> void chayThaoTac(Component cha, Viec<T> viec, Consumer<T> thanhCong) {
        if (!(cha instanceof TrangAdmin trang)) {
            chayNen(cha, viec, thanhCong);
            return;
        }
        if (Boolean.TRUE.equals(trang.getClientProperty("admin.dangLuu"))) return;
        trang.putClientProperty("admin.dangLuu", true);
        chayNen(cha, viec, thanhCong, () -> trang.putClientProperty("admin.dangLuu", false));
    }

    private static <T> void chayNen(Component cha, Viec<T> viec, Consumer<T> thanhCong, Runnable ketThuc) {
        // Chỉ các trang Admin dùng vùng trạng thái; các màn hình khác giữ cách báo lỗi cũ.
        TrangAdmin trang = cha instanceof TrangAdmin ? (TrangAdmin) cha
                : (TrangAdmin) SwingUtilities.getAncestorOfClass(TrangAdmin.class, cha);
        if (trang != null) trang.batDauTai();
        chayNgam(viec, kq -> {
            try {
                thanhCong.accept(kq);
            } finally {
                if (trang != null) trang.ketThucTai(null);
                ketThuc.run();
            }
        }, loi -> {
            if (trang == null) HopThoai.loi(cha, loi); // màn hình thường: bật hộp thoại lỗi
            else trang.ketThucTai(loi);                // trang Admin: báo lỗi ở vùng trạng thái
            ketThuc.run();
        });
    }

    /**
     * Chạy việc ở luồng nền nhưng KHÔNG bật hộp thoại lỗi (dùng cho số liệu phụ: chuông, thẻ thống kê...).
     * Xong thì gọi thanhCong, lỗi thì gọi khiLoi(câu báo lỗi); cả hai chạy trên luồng giao diện.
     */
    public static <T> void chayNgam(Viec<T> viec, Consumer<T> thanhCong, Consumer<String> khiLoi) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return viec.chay();
            }

            @Override
            protected void done() {
                try {
                    thanhCong.accept(get());
                } catch (ExecutionException e) {
                    khiLoi.accept(e.getCause() == null ? e.getMessage() : e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    khiLoi.accept("Yêu cầu bị gián đoạn");
                }
            }
        }.execute();
    }

    /** Gửi form; lỗi từ BE hiện ngay trong form (không đóng form, không mất dữ liệu đã nhập). */
    public static void guiForm(Window d, JButton nut, JLabel loi, Viec<?> viec, Runnable xong) {
        chayNgam(viec, kq -> {
            nut.setEnabled(true);
            d.dispose();
            xong.run();
        }, thongBao -> {
            nut.setEnabled(true);
            loi.setText(thongBao);
        });
    }

    public static JsonElement get(String path) throws ApiClient.ApiException {
        return ApiClient.get(path);
    }

    public static JsonElement post(String path, JsonObject body) throws ApiClient.ApiException {
        return ApiClient.post(path, body);
    }

    public static JsonElement put(String path, JsonObject body) throws ApiClient.ApiException {
        return ApiClient.put(path, body == null ? new JsonObject() : body);
    }

    public static JsonElement delete(String path) throws ApiClient.ApiException {
        return ApiClient.delete(path);
    }

    public static String e(String s) {
        return ApiClient.encode(s);
    }

    // ---------------- Đọc JSON an toàn ----------------

    public static String s(JsonObject o, String key) {
        return o != null && o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    public static long n(JsonObject o, String key) {
        try {
            return o != null && o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsLong() : 0;
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    public static double d(JsonObject o, String key) {
        try {
            return o != null && o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsDouble() : 0;
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    public static JsonArray arr(JsonObject o, String key) {
        return o != null && o.has(key) && o.get(key).isJsonArray() ? o.getAsJsonArray(key) : new JsonArray();
    }

    public static JsonObject obj(JsonObject o, String key) {
        return o != null && o.has(key) && o.get(key).isJsonObject() ? o.getAsJsonObject(key) : new JsonObject();
    }

    public static JsonArray arr(JsonElement e) {
        return e != null && e.isJsonArray() ? e.getAsJsonArray() : new JsonArray();
    }

    public static JsonObject obj(JsonElement e) {
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
    }

    /** Tạo nhanh body JSON: Api.body("hoTen", "An", "email", "a@x.vn") */
    public static JsonObject body(String... capKhoaGiaTri) {
        JsonObject o = new JsonObject();
        for (int i = 0; i + 1 < capKhoaGiaTri.length; i += 2) o.addProperty(capKhoaGiaTri[i], capKhoaGiaTri[i + 1]);
        return o;
    }
}
