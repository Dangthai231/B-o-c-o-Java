package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Kế hoạch sự kiện: cán bộ tự lập, hoặc Admin tạo sự kiện rồi phân công ("Chưa có kế hoạch").
 * Cán bộ điền đủ 4 mục (mục đích, chương trình, phân công nhiệm vụ, kinh phí) rồi gửi -> "Chờ duyệt"
 * -> Admin đọc và Duyệt / Từ chối (kèm lý do). Bị từ chối thì sửa và gửi lại trên chính kế hoạch đó.
 */
public class QuanlyKeHoach {

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private JPanel mainPanel;
    private BangDep bang;
    private JLabel lblTom;
    private final List<JsonObject> ds = new ArrayList<>();

    public QuanlyKeHoach() {
        initUI();
        taiLai();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(Theme.BG);
        mainPanel.setBorder(new EmptyBorder(22, 28, 20, 28));

        JPanel dau = new JPanel(new BorderLayout());
        dau.setOpaque(false);
        JPanel chu = new JPanel(new GridLayout(2, 1, 0, 4));
        chu.setOpaque(false);
        chu.add(UI.nhan("Kế hoạch sự kiện", Theme.H1, Theme.TEXT));
        lblTom = UI.nhan("Lập kế hoạch và gửi Admin xét duyệt. Kế hoạch bị từ chối có thể sửa và gửi lại.", Theme.SMALL, Theme.MUTED);
        chu.add(lblTom);
        dau.add(chu, BorderLayout.WEST);

        JPanel nutDau = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nutDau.setOpaque(false);
        UI.FlatButton btnLamMoi = UI.nut("Làm mới", Icons.REFRESH, UI.Kieu.VIEN);
        btnLamMoi.addActionListener(e -> taiLai());
        UI.FlatButton btnTao = UI.nut("Lập kế hoạch mới", Icons.PLUS, UI.Kieu.CHINH);
        btnTao.addActionListener(e -> moForm(null));
        nutDau.add(btnLamMoi);
        nutDau.add(btnTao);
        dau.add(nutDau, BorderLayout.EAST);
        mainPanel.add(dau, BorderLayout.NORTH);

        JPanel the = UI.card(new BorderLayout(), 14);
        bang = new BangDep("ID", "Mã", "Tên sự kiện", "Thời gian", "Địa điểm", "Số lượng", "Trạng thái duyệt", "Lý do từ chối", "Thao tác");
        bang.anCot(0);
        bang.doRongCot(1, 60);
        bang.doRongCot(2, 220);
        bang.doRongCot(3, 120);
        bang.cotNhan(6);
        bang.doRongCot(7, 180);
        bang.coDinhCot(8, 100);
        bang.cotThaoTac(8, List.of(
                new BangDep.NutThaoTac("sua", null, Icons.EDIT, "Lập / sửa kế hoạch"),
                new BangDep.NutThaoTac("gui", null, Icons.SEND, "Gửi Admin xét duyệt"),
                new BangDep.NutThaoTac("xoa", null, Icons.TRASH, "Xóa bản nháp")
        ), (ma, dong) -> {
            String tt = String.valueOf(bang.getModelBang().getValueAt(dong, 6));
            return switch (ma) {
                case "sua" -> !"Đã duyệt".equals(tt);
                case "gui" -> "Bản nháp".equals(tt) || "Từ chối".equals(tt);
                default -> "Bản nháp".equals(tt);
            };
        }, (ma, dong) -> {
            if (dong < 0 || dong >= ds.size()) return;
            JsonObject kh = ds.get(dong);
            switch (ma) {
                case "sua" -> moForm(kh);
                case "gui" -> gui(kh, docBody(kh), true, "Đã gửi kế hoạch cho Admin xét duyệt", null);
                default -> xoa(kh);
            }
        });
        the.add(bang.trongKhungCuon(), BorderLayout.CENTER);
        mainPanel.add(the, BorderLayout.CENTER);
    }

    public void taiLai() {
        Api.chayNen(mainPanel, () -> Api.get("/api/can-bo/ke-hoach"), kq -> {
            ds.clear();
            bang.xoaHet();
            int cho = 0, tuChoi = 0, duyet = 0, chuaCo = 0;
            for (JsonElement el : Api.arr(kq)) {
                JsonObject o = el.getAsJsonObject();
                ds.add(o);
                String tt = Api.s(o, "trangThaiDuyet");
                if ("Chờ duyệt".equals(tt)) cho++;
                if ("Từ chối".equals(tt)) tuChoi++;
                if ("Đã duyệt".equals(tt)) duyet++;
                if ("Chưa có kế hoạch".equals(tt)) chuaCo++;
                String ten = Api.s(o, "tenSuKien") + ("true".equals(Api.s(o, "duocPhanCong")) ? "  (Admin giao)" : "");
                bang.themDong(Api.n(o, "id"), Api.s(o, "maSuKien"), ten, Api.s(o, "thoiGianBatDau"),
                        Api.s(o, "diaDiem"), Api.n(o, "soLuongToiDa"), tt, Api.s(o, "lyDoTuChoi"), "");
            }
            lblTom.setText(ds.size() + " kế hoạch: " + (chuaCo > 0 ? chuaCo + " cần lập kế hoạch, " : "")
                    + duyet + " đã duyệt, " + cho + " chờ duyệt, " + tuChoi + " bị từ chối");
        });
    }

    /** Body gửi lên từ dữ liệu kế hoạch đang có (dùng cho nút gửi nhanh trên dòng). */
    private static JsonObject docBody(JsonObject kh) {
        return Api.body("tenSuKien", Api.s(kh, "tenSuKien"), "diaDiem", Api.s(kh, "diaDiem"),
                "thoiGianBatDau", Api.s(kh, "thoiGianBatDau"), "thoiGianKetThuc", Api.s(kh, "thoiGianKetThuc"),
                "soLuongToiDa", String.valueOf(Api.n(kh, "soLuongToiDa")), "donViToChuc", Api.s(kh, "donViToChuc"),
                "moTa", Api.s(kh, "moTa"), "mucDich", Api.s(kh, "mucDich"), "chuongTrinh", Api.s(kh, "chuongTrinh"),
                "phanCongNhiemVu", Api.s(kh, "phanCongNhiemVu"), "kinhPhi", Api.s(kh, "kinhPhi"));
    }

    private void moForm(JsonObject kh) {
        boolean laSua = kh != null;
        String tt = laSua ? Api.s(kh, "trangThaiDuyet") : "";
        String moTaForm = !laSua ? "Gửi cho Admin xét duyệt"
                : "Từ chối".equals(tt) ? "Bị từ chối: " + Api.s(kh, "lyDoTuChoi") + " - sửa rồi gửi lại"
                : "Chưa có kế hoạch".equals(tt) ? "Admin đã phân công bạn: điền đủ 4 mục kế hoạch rồi gửi Admin duyệt"
                : "Trạng thái: " + tt;
        HopThoai.FormDialog d = new HopThoai.FormDialog(mainPanel, laSua ? "Sửa kế hoạch " + Api.s(kh, "maSuKien") : "Lập kế hoạch sự kiện",
                moTaForm, 680);
        LocalDateTime goiY = LocalDateTime.now().plusDays(7).withHour(8).withMinute(0);
        // Tên sự kiện: chọn trong danh sách sự kiện đang được phân công (nếu có), hoặc gõ tên mới
        JComboBox<String> cbTen = new JComboBox<>();
        cbTen.setEditable(true);
        cbTen.setFont(Theme.BODY);
        cbTen.setBackground(Color.WHITE);
        cbTen.setPreferredSize(new Dimension(400, 36));
        cbTen.setToolTipText("Chọn sự kiện được phân công hoặc gõ tên sự kiện mới");
        java.util.function.Supplier<String> tenNhap = () -> {
            Object o = cbTen.getEditor().getItem();
            return o == null ? "" : o.toString().trim();
        };
        UI.TextFieldDep txtDiaDiem = UI.oNhap("Địa điểm");
        UI.TextFieldDep txtBatDau = UI.oNhap("dd/MM/yyyy HH:mm");
        UI.TextFieldDep txtKetThuc = UI.oNhap("dd/MM/yyyy HH:mm");
        UI.TextFieldDep txtSoLuong = UI.oNhap("Số người tối đa");
        UI.TextFieldDep txtDonVi = UI.oNhap("Đơn vị tổ chức");
        JTextArea txtMoTa = new JTextArea(4, 30);
        txtMoTa.setLineWrap(true);
        txtMoTa.setWrapStyleWord(true);
        txtMoTa.setFont(Theme.BODY);
        if (laSua) {
            cbTen.setSelectedItem(Api.s(kh, "tenSuKien"));
            txtDiaDiem.setText(Api.s(kh, "diaDiem"));
            txtBatDau.setText(Api.s(kh, "thoiGianBatDau"));
            txtKetThuc.setText(Api.s(kh, "thoiGianKetThuc"));
            txtSoLuong.setText(String.valueOf(Api.n(kh, "soLuongToiDa")));
            txtDonVi.setText(Api.s(kh, "donViToChuc"));
            txtMoTa.setText(Api.s(kh, "moTa"));
        } else {
            txtBatDau.setText(goiY.format(F));
            txtKetThuc.setText(goiY.plusHours(3).format(F));
            txtDonVi.setText("BCH LCĐ CNS");
        }
        d.truong("Tên sự kiện *", cbTen, true);
        java.util.Map<String, JsonObject> suKienTheoTen = new java.util.LinkedHashMap<>();
        boolean[] dangTai = {false};
        Api.chayNen(mainPanel, () -> Api.arr(Api.get("/api/can-bo/su-kien")), ds -> {
            dangTai[0] = true; // đang nạp danh sách: không coi là người dùng chọn
            String dangGo = tenNhap.get();
            for (JsonElement el : ds) {
                JsonObject sk = el.getAsJsonObject();
                String ten = Api.s(sk, "tenSuKien");
                if (!ten.isEmpty() && suKienTheoTen.putIfAbsent(ten, sk) == null) cbTen.addItem(ten);
            }
            cbTen.setSelectedItem(dangGo); // thêm danh sách không làm đổi chữ đang có trong ô
            dangTai[0] = false;
        });
        // Người dùng chọn một sự kiện trong danh sách: điền sẵn địa điểm nếu ô địa điểm còn trống
        cbTen.addActionListener(e -> {
            if (dangTai[0]) return;
            JsonObject sk = suKienTheoTen.get(tenNhap.get());
            if (sk != null && txtDiaDiem.getText().trim().isEmpty()) txtDiaDiem.setText(Api.s(sk, "diaDiem"));
        });
        d.truong("Địa điểm *", txtDiaDiem, true);
        d.truong("Bắt đầu * (dd/MM/yyyy HH:mm)", txtBatDau, false);
        d.truong("Kết thúc * (dd/MM/yyyy HH:mm)", txtKetThuc, false);
        d.truong("Số lượng tối đa *", txtSoLuong, false);
        d.truong("Đơn vị tổ chức", txtDonVi, false);
        JScrollPane spMoTa = new JScrollPane(txtMoTa);
        spMoTa.setPreferredSize(new Dimension(400, 60));
        d.truong("Mô tả ngắn (sinh viên sẽ thấy)", spMoTa, true);

        // 4 mục của kế hoạch: bắt buộc khi gửi Admin duyệt
        JLabel tieuDeKh = UI.nhan("NỘI DUNG KẾ HOẠCH  (bắt buộc đủ 4 mục khi gửi duyệt)", Theme.BODY_BOLD, Theme.PRIMARY);
        tieuDeKh.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER), new EmptyBorder(12, 0, 0, 0)));
        d.khoi(tieuDeKh);
        String[][] mucKh = {{"mucDich", "Mục đích, yêu cầu *"}, {"chuongTrinh", "Nội dung chương trình *"},
                {"phanCongNhiemVu", "Phân công nhiệm vụ *"}, {"kinhPhi", "Kinh phí dự kiến *"}};
        java.util.Map<String, JTextArea> oKeHoach = new java.util.LinkedHashMap<>();
        for (String[] muc : mucKh) {
            JTextArea a = UI.vungChu(4);
            a.setText(laSua ? Api.s(kh, muc[0]) : "");
            a.setToolTipText("Mỗi ý một dòng, VD: - Ban hậu cần: âm thanh, bàn ghế");
            oKeHoach.put(muc[0], a);
            JScrollPane sp = UI.cuonVungChu(a);
            sp.setPreferredSize(new Dimension(290, 96));
            d.truong(muc[1], sp, false);
        }

        java.util.function.Supplier<JsonObject> body = () -> {
            JsonObject b = Api.body("tenSuKien", tenNhap.get(),
                    "diaDiem", txtDiaDiem.getText().trim(), "thoiGianBatDau", txtBatDau.getText().trim(),
                    "thoiGianKetThuc", txtKetThuc.getText().trim(), "soLuongToiDa", txtSoLuong.getText().trim(),
                    "donViToChuc", txtDonVi.getText().trim(), "moTa", txtMoTa.getText().trim());
            oKeHoach.forEach((k, a) -> b.addProperty(k, a.getText().trim()));
            return b;
        };

        // Nút theo trạng thái: Nháp/mới -> Gửi duyệt; Chờ duyệt -> Lưu thay đổi; Từ chối -> Sửa và gửi lại
        UI.FlatButton btnHuy = UI.nut("Hủy", UI.Kieu.VIEN);
        btnHuy.addActionListener(e -> d.dispose());
        d.nut(btnHuy);
        // Thu gọn phạm vi đề tài: ẩn nút "Lưu nháp" - kế hoạch mới gửi thẳng cho Admin duyệt
        if ("Chờ duyệt".equals(tt))
            d.nut(nut("Lưu thay đổi", Icons.CHECK, UI.Kieu.CHINH, () -> gui(kh, body.get(), false, "Đã cập nhật kế hoạch (vẫn chờ duyệt)", d)));
        else
            d.nut(nut("Từ chối".equals(tt) ? "Sửa và gửi lại" : "Gửi duyệt", Icons.SEND, UI.Kieu.CHINH,
                    () -> gui(kh, body.get(), true, "Đã gửi kế hoạch cho Admin xét duyệt", d)));
        d.hien();
    }

    private static UI.FlatButton nut(String ten, String icon, UI.Kieu kieu, Runnable viec) {
        UI.FlatButton b = UI.nut(ten, icon, kieu);
        b.addActionListener(e -> viec.run());
        return b;
    }

    /** Tạo mới (POST) hoặc cập nhật đúng bản ghi cũ (PUT). Chỉ báo thành công khi backend lưu xong. d = form cần đóng (có thể null). */
    private void gui(JsonObject kh, JsonObject body, boolean guiDuyet, String thongBao, JDialog d) {
        String q = "?gui=" + guiDuyet;
        Api.chayNen(mainPanel, () -> kh == null
                ? Api.post("/api/can-bo/ke-hoach" + q, body)
                : Api.put("/api/can-bo/ke-hoach/" + Api.n(kh, "id") + q, body), kq -> {
            if (d != null) d.dispose();
            HopThoai.thanhCong(mainPanel, thongBao);
            taiLai();
        });
    }

    private void xoa(JsonObject kh) {
        if (!HopThoai.xacNhan(mainPanel, "Xóa bản nháp", "Xóa kế hoạch <b>" + Api.s(kh, "tenSuKien") + "</b>?",
                "Xóa", UI.Kieu.NGUY_HIEM)) return;
        Api.chayNen(mainPanel, () -> Api.delete("/api/can-bo/ke-hoach/" + Api.n(kh, "id")), r -> {
            HopThoai.thanhCong(mainPanel, "Đã xóa bản nháp");
            taiLai();
        });
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
