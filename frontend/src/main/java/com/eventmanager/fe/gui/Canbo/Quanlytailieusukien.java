package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.api.ApiClient;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Quản lý tài liệu sự kiện (đồng bộ phong cách hiện đại với Sinh viên & Admin):
 * File được tải lên backend và lưu thật. Chỉ hiện / thao tác tài liệu của các sự kiện được phân công.
 */
public class Quanlytailieusukien {
    private JPanel mainPanel;
    private BangDep bang;
    private JComboBox<SuKienItem> cbSuKien;
    private JLabel lblTrangThai;
    private final List<JsonObject> dsTaiLieu = new ArrayList<>();

    private record SuKienItem(long id, String ten) {
        @Override
        public String toString() {
            return ten;
        }
    }

    public Quanlytailieusukien() {
        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(Theme.BG);
        mainPanel.setBorder(new EmptyBorder(20, 24, 22, 24));

        // 1. Header tiêu đề + hành động chính
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(UI.tieuDeTrang("Quản lý tài liệu sự kiện",
                "Tải lên, lưu trữ và chia sẻ tài liệu của các sự kiện được phân công"), BorderLayout.WEST);

        UI.FlatButton btnLamMoi = UI.nut("Làm mới", Icons.REFRESH, UI.Kieu.VIEN);
        btnLamMoi.addActionListener(e -> taiLai());
        UI.FlatButton btnXuat = UI.nut("Xuất Excel", Icons.FILE, UI.Kieu.VIEN);
        btnXuat.addActionListener(e -> xuatDanhSach());
        UI.FlatButton btnTaiLen = UI.nut("Tải lên tài liệu", Icons.PLUS, UI.Kieu.CHINH);
        btnTaiLen.addActionListener(e -> taiLen());

        JPanel nutPhai = new JPanel(new GridBagLayout());
        nutPhai.setOpaque(false);
        nutPhai.add(UI.hang(10, btnLamMoi, btnXuat, btnTaiLen));
        header.add(nutPhai, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // 2. Thẻ trắng chứa bộ lọc + bảng BangDep
        UI.RoundPanel card = UI.card(new BorderLayout(0, 12), 18);

        JPanel topRow = new JPanel(new BorderLayout(12, 0));
        topRow.setOpaque(false);

        cbSuKien = UI.hopChon(new SuKienItem[]{new SuKienItem(0, "-- Tất cả sự kiện được phân công --")}, Icons.CALENDAR);
        cbSuKien.setPreferredSize(new Dimension(380, 38));
        cbSuKien.addActionListener(e -> loadData());
        topRow.add(UI.hang(10, UI.nhan("Sự kiện:", Theme.BODY_BOLD, Theme.TEXT_2), cbSuKien), BorderLayout.WEST);

        lblTrangThai = UI.nhan("0 tài liệu", Theme.SMALL, Theme.MUTED);
        topRow.add(lblTrangThai, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        bang = new BangDep("ID", "Tên tài liệu", "Sự kiện", "Loại", "Kích thước", "Ngày tải lên", "Người tải", "Thao tác");
        bang.anCot(0);
        bang.doRongCot(1, 220);
        bang.doRongCot(2, 190);
        bang.doRongCot(3, 80);
        bang.doRongCot(4, 90);
        bang.doRongCot(5, 110);
        bang.doRongCot(6, 100);
        bang.coDinhCot(7, 110);

        bang.cotThaoTac(7, List.of(
                new BangDep.NutThaoTac("taiXuong", null, Icons.FILE, "Tải xuống tài liệu"),
                new BangDep.NutThaoTac("xoa", null, Icons.TRASH, "Xóa tài liệu")
        ), null, (ma, dong) -> {
            if (dong < 0 || dong >= dsTaiLieu.size()) return;
            JsonObject tl = dsTaiLieu.get(dong);
            if ("taiXuong".equals(ma)) taiXuong(tl);
            else if ("xoa".equals(ma)) xoa(tl);
        });

        card.add(bang.trongKhungCuon(), BorderLayout.CENTER);
        mainPanel.add(card, BorderLayout.CENTER);
    }

    // ==================== DỮ LIỆU ====================

    public void taiLai() {
        Api.chayNen(mainPanel, () -> Api.get("/api/can-bo/su-kien"), kq -> {
            long dangChon = suKienDangChon();
            cbSuKien.removeAllItems();
            cbSuKien.addItem(new SuKienItem(0, "-- Tất cả sự kiện được phân công --"));
            for (JsonElement el : Api.arr(kq)) {
                JsonObject sk = el.getAsJsonObject();
                SuKienItem it = new SuKienItem(Api.n(sk, "id"), Api.s(sk, "tenSuKien"));
                cbSuKien.addItem(it);
                if (it.id() == dangChon) cbSuKien.setSelectedItem(it);
            }
            loadData();
        });
    }

    private long suKienDangChon() {
        SuKienItem it = (SuKienItem) cbSuKien.getSelectedItem();
        return it == null ? 0 : it.id();
    }

    private void loadData() {
        long sk = suKienDangChon();
        String url = "/api/tai-lieu/danh-sach" + (sk > 0 ? "?suKienId=" + sk : "");
        Api.chayNen(mainPanel, () -> Api.get(url), kq -> {
            dsTaiLieu.clear();
            bang.xoaHet();
            for (JsonElement el : Api.arr(kq)) {
                JsonObject o = el.getAsJsonObject();
                dsTaiLieu.add(o);
                bang.themDong(Api.n(o, "id"), Api.s(o, "tenTaiLieu"), Api.s(o, "tenSuKien"),
                        Api.s(o, "loai"), Api.s(o, "kichThuoc"), Api.s(o, "ngayTaiLen"),
                        Api.s(o, "nguoiTai"), "");
            }
            lblTrangThai.setText(dsTaiLieu.isEmpty() ? "Chưa có tài liệu" : dsTaiLieu.size() + " tài liệu");
        });
    }

    // ==================== THAO TÁC ====================

    private void taiLen() {
        long sk = suKienDangChon();
        if (sk <= 0) {
            HopThoai.loi(mainPanel, "Vui lòng chọn sự kiện cần tải tài liệu lên.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Chọn tài liệu tải lên");
        if (fc.showOpenDialog(mainPanel) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        Api.chayNen(mainPanel, () -> ApiClient.upload("/api/tai-lieu/tai-len", f.toPath(), Map.of("suKienId", String.valueOf(sk))),
                kq -> {
                    HopThoai.thanhCong(mainPanel, "Đã tải lên: " + f.getName());
                    loadData();
                });
    }

    private void taiXuong(JsonObject tl) {
        if (!"true".equals(Api.s(tl, "coFile"))) {
            HopThoai.loi(mainPanel, "Tài liệu này là dữ liệu cũ, không có file đính kèm để tải xuống.");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(Api.s(tl, "tenTaiLieu")));
        if (fc.showSaveDialog(mainPanel) != JFileChooser.APPROVE_OPTION) return;
        File dich = fc.getSelectedFile();
        long id = Api.n(tl, "id");
        Api.chayNen(mainPanel, () -> {
            byte[] du = ApiClient.getBytes("/api/tai-lieu/" + id + "/tai-xuong");
            try {
                Files.write(dich.toPath(), du);
            } catch (java.io.IOException ex) {
                throw new ApiClient.ApiException("Không ghi được file: " + ex.getMessage());
            }
            return du.length;
        }, n -> HopThoai.thanhCong(mainPanel, "Đã lưu " + dich.getName() + " (" + n + " byte)"));
    }

    private void xuatDanhSach() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("DanhSachTaiLieu.csv"));
        if (fc.showSaveDialog(mainPanel) != JFileChooser.APPROVE_OPTION) return;
        File dich = fc.getSelectedFile();
        long sk = suKienDangChon();
        Api.chayNen(mainPanel, () -> {
            byte[] du = ApiClient.getBytes("/api/tai-lieu/xuat" + (sk > 0 ? "?suKienId=" + sk : ""));
            try {
                Files.write(dich.toPath(), du);
            } catch (java.io.IOException ex) {
                throw new ApiClient.ApiException("Không ghi được file: " + ex.getMessage());
            }
            return dich;
        }, f -> HopThoai.thanhCong(mainPanel, "Đã xuất danh sách tài liệu ra " + f.getName() + " (mở được bằng Excel)"));
    }

    private void xoa(JsonObject tl) {
        if (!HopThoai.xacNhan(mainPanel, "Xác nhận xóa", "Xóa tài liệu <b>" + Api.s(tl, "tenTaiLieu")
                + "</b>? File trên máy chủ cũng bị xóa.", "Xóa", UI.Kieu.NGUY_HIEM)) {
            return;
        }
        long id = Api.n(tl, "id");
        Api.chayNen(mainPanel, () -> Api.delete("/api/tai-lieu/" + id), r -> {
            HopThoai.thanhCong(mainPanel, "Đã xóa tài liệu");
            loadData();
        });
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void $$$setupUI$$$() {
    }
}
