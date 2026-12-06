package com.eventmanager.fe.gui.Admin;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Chọn người nhận thông báo: danh sách tài khoản Sinh viên + Cán bộ có ô tích, tìm kiếm,
 * nút chọn nhanh cả nhóm. Chọn đúng trọn một nhóm thì gửi theo nhóm (tài khoản tạo sau vẫn nhận),
 * còn lại gửi đích danh những người được tích.
 */
final class ChonNguoiNhan extends JPanel {

    static final String TAT_CA = "Tất cả người tham gia", SINH_VIEN = "Sinh viên", CAN_BO = "Cán bộ sự kiện";

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"", "Tên đăng nhập", "Họ tên", "Vai trò"}, 0) {
        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 ? Boolean.class : String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return c == 0;
        }
    };
    private final JTable bang = new JTable(model);
    private final TableRowSorter<DefaultTableModel> boLoc = new TableRowSorter<>(model);
    private final List<String> vaiTro = new ArrayList<>(); // HOC_SINH / CAN_BO theo từng dòng
    private final JLabel lblDem = UI.nhan(" ", Theme.SMALL, Theme.MUTED);

    ChonNguoiNhan() {
        super(new BorderLayout(0, 8));
        setOpaque(false);

        UI.TextFieldDep oTim = UI.oTimKiem("Tìm theo tên đăng nhập, họ tên...");
        oTim.setPreferredSize(new Dimension(200, 34));
        UI.FlatButton nutSv = UI.nut("Tất cả SV", UI.Kieu.VIEN);
        UI.FlatButton nutCb = UI.nut("Tất cả cán bộ", UI.Kieu.VIEN);
        UI.FlatButton nutBo = UI.nut("Bỏ chọn", UI.Kieu.VIEN);
        nutSv.addActionListener(e -> chonNhom("HOC_SINH"));
        nutCb.addActionListener(e -> chonNhom("CAN_BO"));
        nutBo.addActionListener(e -> datTatCa(false));
        JPanel tren = new JPanel(new BorderLayout(8, 0));
        tren.setOpaque(false);
        tren.add(oTim, BorderLayout.CENTER);
        tren.add(UI.hang(6, nutSv, nutCb, nutBo), BorderLayout.EAST);
        add(tren, BorderLayout.NORTH);

        bang.setRowSorter(boLoc);
        bang.setFont(Theme.BODY);
        bang.setRowHeight(28);
        bang.setShowVerticalLines(false);
        bang.setGridColor(Theme.BORDER);
        bang.getTableHeader().setFont(Theme.BODY_BOLD);
        bang.getTableHeader().setReorderingAllowed(false);
        bang.getColumnModel().getColumn(0).setMaxWidth(36);
        bang.getColumnModel().getColumn(1).setPreferredWidth(120);
        bang.getColumnModel().getColumn(2).setPreferredWidth(200);
        bang.getColumnModel().getColumn(3).setPreferredWidth(110);
        model.addTableModelListener(e -> capNhatDem());
        JScrollPane sp = new JScrollPane(bang);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(520, 160));
        add(sp, BorderLayout.CENTER);
        add(lblDem, BorderLayout.SOUTH);

        UI.khiGo(oTim, () -> {
            String kw = oTim.getText().trim();
            boLoc.setRowFilter(kw.isEmpty() ? null : RowFilter.regexFilter("(?iu)" + java.util.regex.Pattern.quote(kw), 1, 2));
        });
    }

    /** Tải mọi tài khoản Sinh viên / Cán bộ (API phân trang tối đa 100 dòng mỗi lần). Gọi ở luồng nền. */
    static List<JsonObject> taiTaiKhoan() throws com.eventmanager.fe.api.ApiClient.ApiException {
        List<JsonObject> ds = new ArrayList<>();
        for (int trang = 0; ; trang++) {
            JsonObject kq = Api.obj(Api.get("/api/admin/tai-khoan?kichThuoc=100&trang=" + trang));
            JsonArray noiDung = Api.arr(kq, "noiDung");
            for (JsonElement el : noiDung) {
                JsonObject tk = el.getAsJsonObject();
                String vt = Api.s(tk, "vaiTro");
                if ("HOC_SINH".equals(vt) || "CAN_BO".equals(vt)) ds.add(tk);
            }
            if (noiDung.isEmpty() || ds.size() >= Api.n(kq, "tongSo") || (trang + 1) * 100L >= Api.n(kq, "tongSo")) break;
        }
        return ds;
    }

    /** Đổ danh sách tài khoản rồi tích sẵn theo thông báo đang sửa (đích danh, hoặc theo nhóm cũ). */
    void nap(List<JsonObject> taiKhoan, List<String> daChon, String doiTuong) {
        model.setRowCount(0);
        vaiTro.clear();
        for (JsonObject tk : taiKhoan) {
            String vt = Api.s(tk, "vaiTro");
            boolean chon = daChon.isEmpty()
                    ? TAT_CA.equals(doiTuong) || ("HOC_SINH".equals(vt) ? SINH_VIEN.equals(doiTuong)
                    : CAN_BO.equals(doiTuong) || "Ban tổ chức".equals(doiTuong))
                    : daChon.contains(Api.s(tk, "tenDangNhap"));
            vaiTro.add(vt);
            model.addRow(new Object[]{chon, Api.s(tk, "tenDangNhap"), Api.s(tk, "hoTen"), Api.s(tk, "tenVaiTro")});
        }
        capNhatDem();
    }

    private void chonNhom(String vt) {
        for (int i = 0; i < model.getRowCount(); i++) if (vt.equals(vaiTro.get(i))) model.setValueAt(true, i, 0);
    }

    private void datTatCa(boolean chon) {
        for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(chon, i, 0);
    }

    private int dem(String vt, boolean chiDaChon) {
        int n = 0;
        for (int i = 0; i < model.getRowCount(); i++)
            if (vt.equals(vaiTro.get(i)) && (!chiDaChon || Boolean.TRUE.equals(model.getValueAt(i, 0)))) n++;
        return n;
    }

    private void capNhatDem() {
        int sv = dem("HOC_SINH", true), cb = dem("CAN_BO", true);
        lblDem.setText("Đã chọn " + (sv + cb) + " người (" + sv + " sinh viên, " + cb + " cán bộ)"
                + (theoNhom() ? "  •  gửi cả nhóm \"" + moTaDoiTuong() + "\"" : ""));
    }

    List<String> dsChon() {
        List<String> ds = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++)
            if (Boolean.TRUE.equals(model.getValueAt(i, 0))) ds.add((String) model.getValueAt(i, 1));
        return ds;
    }

    /** Trọn nhóm -> tên nhóm (gửi theo nhóm); còn lại -> "N người được chọn" (gửi đích danh). */
    String moTaDoiTuong() {
        int sv = dem("HOC_SINH", true), cb = dem("CAN_BO", true);
        boolean duSv = sv > 0 && sv == dem("HOC_SINH", false), duCb = cb > 0 && cb == dem("CAN_BO", false);
        if (duSv && duCb) return TAT_CA;
        if (duSv && cb == 0) return SINH_VIEN;
        if (duCb && sv == 0) return CAN_BO;
        return (sv + cb) + " người được chọn";
    }

    /** Gửi theo nhóm thì không cần danh sách đích danh. */
    boolean theoNhom() {
        String dt = moTaDoiTuong();
        return dt.equals(TAT_CA) || dt.equals(SINH_VIEN) || dt.equals(CAN_BO);
    }

    static Set<String> docDaChon(JsonObject tb) {
        Set<String> kq = new LinkedHashSet<>();
        if (tb != null) for (JsonElement el : Api.arr(tb, "nguoiNhan")) kq.add(el.getAsString());
        return kq;
    }
}
