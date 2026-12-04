package com.eventmanager.fe.gui.Admin;

import com.eventmanager.fe.api.Api;

import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MÀN HÌNH "QUẢN LÝ SỰ KIỆN" (frmTaoSuKien, frmCapNhatSuKien, frmDuyetKeHoach,
 * frmTheoDoiSuKien, frmPhanCongCanBo, frmTraCuuSuKien)
 */
public class QuanLySuKienPanel extends TrangAdmin {



    private final List<JsonObject> tatCa = new ArrayList<>();
    private final List<JsonObject> dangHien = new ArrayList<>();

    public QuanLySuKienPanel(DieuHuong dieuHuong) {
        super(dieuHuong);
        $$$setupUI$$$();
        vungNoiDung.add(mainPanel, BorderLayout.CENTER);
        btnTaoSuKien.addActionListener(e -> SuKienDialogs.formSuKien(this, null, dieuHuong.tenDangNhap(), this::taiLai));
        bangSuKien.anCot(0);
        bangSuKien.cotHaiDong(1);
        bangSuKien.doRongCot(1, 230);
        bangSuKien.doRongCot(2, 115);
        bangSuKien.doRongCot(3, 85);
        bangSuKien.coDinhCot(4, 62);
        bangSuKien.cotNhan(5);
        bangSuKien.cotNhan(6);
        bangSuKien.coDinhCot(7, 182);
        bangSuKien.cotThaoTac(7, List.of(
                        new BangDep.NutThaoTac("duyet", "Duyệt", Icons.FILE, "Xem và duyệt kế hoạch"),
                        new BangDep.NutThaoTac("theodoi", "Theo dõi", Icons.EYE, "Theo dõi tình hình sự kiện"),
                        new BangDep.NutThaoTac("sua", null, Icons.EDIT, "Cập nhật sự kiện"),
                        new BangDep.NutThaoTac("phancong", null, Icons.USERS, "Phân công cán bộ phụ trách")),
                (ma, dong) -> {
                    if (dong >= dangHien.size()) return false;
                    boolean cho = "Chờ duyệt".equals(Api.s(dangHien.get(dong), "trangThaiDuyet"));
                    return ma.equals("duyet") ? cho : !ma.equals("theodoi") || !cho;
                },
                (ma, dong) -> {
                    JsonObject sk = dangHien.get(dong);
                    long id = Api.n(sk, "id");
                    switch (ma) {
                        case "duyet" -> SuKienDialogs.duyetKeHoach(this, id, this::taiLai);
                        case "theodoi" -> SuKienDialogs.theoDoi(this, id);
                        case "sua" -> SuKienDialogs.formSuKien(this, id, dieuHuong.tenDangNhap(), this::taiLai);
                        case "phancong" -> SuKienDialogs.phanCong(this, sk, this::taiLai);
                        default -> {
                        }
                    }
                });
        UI.khiGo(txtTimKiem, this::locVaHien);
        cboTrangThai.addActionListener(e -> locVaHien());
    }

    @Override
    public void taiLai() {
        Api.chayNen(this, () -> Api.get("/api/admin/su-kien"), kq -> {
            tatCa.clear();
            long sap = 0, dangKy = 0, cho = 0;
            for (JsonElement el : Api.arr(kq)) {
                JsonObject o = el.getAsJsonObject();
                tatCa.add(o);
                boolean laCho = "Chờ duyệt".equals(Api.s(o, "trangThaiDuyet"));
                if (laCho) cho++;
                if (!laCho && "Sắp diễn ra".equals(Api.s(o, "trangThai"))) sap++;
                dangKy += Api.n(o, "soDangKy");
            }
            lblTongSuKien.setSo(tatCa.size());
            lblSuKienSapDienRa.setSo(sap);
            lblTongDangKy.setSo(dangKy);
            pnlLocTrangThai.doiTen(1, cho > 0 ? "Kế hoạch chờ duyệt (" + cho + ")" : "Kế hoạch chờ duyệt");
            locVaHien();
        });
        dieuHuong.capNhatChuong();
    }

    /** Lọc ngay trên dữ liệu đã tải (số sự kiện ít nên không cần gọi lại API). */
    private void locVaHien() {
        String kw = txtTimKiem.getText().trim().toLowerCase();
        String tt = cboTrangThai.getSelectedIndex() <= 0 ? "" : (String) cboTrangThai.getSelectedItem();
        boolean chiCho = pnlLocTrangThai.getChon() == 1;
        dangHien.clear();
        bangSuKien.xoaHet();
        for (JsonObject o : tatCa) {
            boolean laCho = "Chờ duyệt".equals(Api.s(o, "trangThaiDuyet"));
            if (chiCho && !laCho) continue;
            if (!tt.isEmpty() && !tt.equals(Api.s(o, "trangThai"))) continue;
            String tim = (Api.s(o, "tenSuKien") + " " + Api.s(o, "maSuKien") + " " + Api.s(o, "diaDiem")).toLowerCase();
            if (!kw.isEmpty() && !tim.contains(kw)) continue;
            dangHien.add(o);
            bangSuKien.themDong(Api.n(o, "id"), Api.s(o, "tenSuKien") + "\n" + Api.s(o, "maSuKien") + "  |  " + Api.s(o, "diaDiem"),
                    Api.s(o, "thoiGianBatDau"), Api.n(o, "soDangKy") + " / " + Api.n(o, "soLuongToiDa"),
                    String.valueOf(Api.n(o, "soCanBo")), Api.s(o, "trangThai"), Api.s(o, "trangThaiDuyet"), "");
        }
        hienSoKetQua(dangHien.size());
    }

    // GUI Designer: bố cục nằm trong file .form cùng tên.
    private javax.swing.JPanel mainPanel;
    private UI.StatCard lblTongSuKien;
    private UI.StatCard lblSuKienSapDienRa;
    private UI.StatCard lblTongDangKy;
    private UI.TabBar pnlLocTrangThai;
    private javax.swing.JButton btnTaoSuKien;
    private javax.swing.JTextField txtTimKiem;
    private javax.swing.JComboBox<String> cboTrangThai;
    private com.eventmanager.fe.gui.Admin.common.BangDep bangSuKien;

    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JPanel pnlThongKe;
    private javax.swing.JPanel pnlQuanLy;
    private javax.swing.JPanel pnlBoLoc;


    private javax.swing.JPanel pnlTruongTxtTimKiem;
    private javax.swing.JLabel lblNhanTxtTimKiem;
    private javax.swing.JPanel pnlTruongCboTrangThai;
    private javax.swing.JLabel lblNhanCboTrangThai;

    private void $$$setupUI$$$() {
        createUIComponents();
        mainPanel = new javax.swing.JPanel();
        mainPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(0, 0, 0, 0), 12, 16, false, false));
        mainPanel.setBackground(new java.awt.Color(0xF5F7FA));
        pnlTieuDe = new javax.swing.JPanel();
        pnlTieuDe.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        pnlTieuDe.setBackground(new java.awt.Color(0xF5F7FA));
        mainPanel.add(pnlTieuDe, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 0, null, null, null));
        javax.swing.JLabel panela86 = new javax.swing.JLabel();
        panela86.setFont(new java.awt.Font("Segoe UI", 1, 24));
        panela86.setForeground(new java.awt.Color(0x0B2B50));
        panela86.setText("Quản lý sự kiện");
        pnlTieuDe.add(panela86, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JLabel panela87 = new javax.swing.JLabel();
        panela87.setFont(new java.awt.Font("Segoe UI", 0, 13));
        panela87.setForeground(new java.awt.Color(0x627D98));
        panela87.setText("Tạo, cập nhật, duyệt kế hoạch, phân công và theo dõi sự kiện");
        pnlTieuDe.add(panela87, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        pnlNoiDung = new javax.swing.JPanel();
        pnlNoiDung.setLayout(new java.awt.BorderLayout(12, 16));
        pnlNoiDung.setBackground(new java.awt.Color(0xF5F7FA));
        mainPanel.add(pnlNoiDung, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 7, null, null, null));
        pnlThongKe = new javax.swing.JPanel();
        pnlThongKe.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 3, new java.awt.Insets(0, 0, 0, 0), 12, 10, true, false));
        pnlThongKe.setBackground(new java.awt.Color(0xF5F7FA));
        pnlNoiDung.add(pnlThongKe, java.awt.BorderLayout.NORTH);
        pnlThongKe.add(lblTongSuKien, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        pnlThongKe.add(lblSuKienSapDienRa, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 0, 3, 7, 3, null, null, null));
        pnlThongKe.add(lblTongDangKy, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 1, 1, 0, 3, 7, 3, null, null, null));
        pnlQuanLy = new javax.swing.JPanel();
        pnlQuanLy.setLayout(new java.awt.BorderLayout(12, 16));
        pnlQuanLy.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));
        pnlQuanLy.setBackground(new java.awt.Color(0xFFFFFF));
        pnlNoiDung.add(pnlQuanLy, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel panela60 = new javax.swing.JPanel();
        panela60.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), 12, 0, false, false));
        panela60.setBackground(new java.awt.Color(0xFFFFFF));
        pnlQuanLy.add(panela60, java.awt.BorderLayout.NORTH);
        panela60.add(pnlLocTrangThai, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 8, 1, 7, 0, null, null, null));
        btnTaoSuKien = new javax.swing.JButton();
        btnTaoSuKien.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTaoSuKien.setBackground(new java.awt.Color(0x1565C0));
        btnTaoSuKien.setForeground(new java.awt.Color(0xFFFFFF));
        btnTaoSuKien.setFocusPainted(false);
        btnTaoSuKien.setContentAreaFilled(false);
        btnTaoSuKien.setOpaque(true);
        btnTaoSuKien.setBorderPainted(false);
        btnTaoSuKien.setPreferredSize(new java.awt.Dimension(130, 30));
        btnTaoSuKien.setText("+ Tạo sự kiện");
        panela60.add(btnTaoSuKien, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 4, 0, 0, 0, null, null, null));
        javax.swing.JPanel panela63 = new javax.swing.JPanel();
        panela63.setLayout(new java.awt.BorderLayout(12, 16));
        panela63.setBackground(new java.awt.Color(0xFFFFFF));
        pnlQuanLy.add(panela63, java.awt.BorderLayout.CENTER);
        pnlBoLoc = new javax.swing.JPanel();
        pnlBoLoc.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        pnlBoLoc.setBackground(new java.awt.Color(0xFFFFFF));
        panela63.add(pnlBoLoc, java.awt.BorderLayout.NORTH);
        txtTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTimKiem.setToolTipText("Tên hoặc mã sự kiện");
        txtTimKiem.setPreferredSize(new java.awt.Dimension(180, 32));
        txtTimKiem.setMinimumSize(new java.awt.Dimension(50, 32));
        pnlTruongTxtTimKiem = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        pnlTruongTxtTimKiem.setOpaque(false);
        lblNhanTxtTimKiem = new javax.swing.JLabel("Tìm sự kiện");
        lblNhanTxtTimKiem.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblNhanTxtTimKiem.setForeground(new java.awt.Color(0x627D98));
        lblNhanTxtTimKiem.setLabelFor(txtTimKiem);
        pnlTruongTxtTimKiem.add(lblNhanTxtTimKiem, java.awt.BorderLayout.NORTH);
        pnlTruongTxtTimKiem.add(txtTimKiem, java.awt.BorderLayout.CENTER);
        pnlBoLoc.add(pnlTruongTxtTimKiem, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        cboTrangThai = new javax.swing.JComboBox();
        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cboTrangThai.setToolTipText("Chọn trạng thái sự kiện cần xem");
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Tất cả trạng thái", "Sắp diễn ra", "Đang diễn ra", "Đã kết thúc", "Đã hủy"}));
        cboTrangThai.setPreferredSize(new java.awt.Dimension(175, 32));
        cboTrangThai.setMinimumSize(new java.awt.Dimension(110, 32));
        pnlTruongCboTrangThai = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        pnlTruongCboTrangThai.setOpaque(false);
        lblNhanCboTrangThai = new javax.swing.JLabel("Trạng thái sự kiện");
        lblNhanCboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblNhanCboTrangThai.setForeground(new java.awt.Color(0x627D98));
        lblNhanCboTrangThai.setLabelFor(cboTrangThai);
        pnlTruongCboTrangThai.add(lblNhanCboTrangThai, java.awt.BorderLayout.NORTH);
        pnlTruongCboTrangThai.add(cboTrangThai, java.awt.BorderLayout.CENTER);
        pnlBoLoc.add(pnlTruongCboTrangThai, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 0, 1, 7, 0, null, null, null));
        javax.swing.JScrollPane panela61 = new javax.swing.JScrollPane();
        panela63.add(panela61, java.awt.BorderLayout.CENTER);
        panela61.setViewportView(bangSuKien);
    }

    private void createUIComponents() {
        pnlLocTrangThai = new UI.TabBar(i -> locVaHien(), "Tất cả sự kiện", "Kế hoạch chờ duyệt");
        lblTongSuKien = new UI.StatCard("Tổng sự kiện", Icons.CALENDAR, Theme.PRIMARY, Theme.PRIMARY_SOFT);
        lblSuKienSapDienRa = new UI.StatCard("Sắp diễn ra", Icons.CLOCK, Theme.SUCCESS, Theme.SUCCESS_SOFT);
        lblTongDangKy = new UI.StatCard("Lượt đăng ký", Icons.USERS, Theme.PURPLE, Theme.PURPLE_SOFT);
        txtTimKiem = UI.oTimKiem("Tên hoặc mã sự kiện");
        bangSuKien = new BangDep("id", "Sự kiện", "Bắt đầu", "Đăng ký", "CB", "Trạng thái", "Duyệt", "Thao tác");
    }
}
