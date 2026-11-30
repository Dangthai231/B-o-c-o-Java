package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.api.ApiClient;
import com.eventmanager.fe.gui.Admin.common.HopThoai;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Quản lý tài liệu sự kiện: file được tải lên backend và lưu thật (vẫn còn sau khi mở lại ứng dụng).
 * Chỉ hiện / thao tác tài liệu của các sự kiện cán bộ được phân công (backend kiểm tra quyền).
 */
public class Quanlytailieusukien {
    private JPanel mainPanel;
    private JTable tableTaiLieu;
    private DefaultTableModel tableModel;
    private JComboBox<SuKienItem> cbSuKien;
    private JButton btnTaiLen;
    private JButton btnTaiXuong;
    private JButton btnXuatTaiLieu;
    private JButton btnXoa;
    private JButton btnLamMoi;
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
        taiLai();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Tiêu đề + chọn sự kiện
        JPanel top = new JPanel(new BorderLayout(10, 8));
        top.setOpaque(false);
        JLabel lblTitle = new JLabel("Quản lý tài liệu sự kiện");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(30, 30, 30));
        top.add(lblTitle, BorderLayout.NORTH);

        JPanel locRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        locRow.setOpaque(false);
        JLabel lblSk = new JLabel("Sự kiện được phân công:");
        lblSk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        locRow.add(lblSk);
        cbSuKien = new JComboBox<>();
        cbSuKien.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbSuKien.setPreferredSize(new Dimension(360, 30));
        cbSuKien.addActionListener(e -> loadData());
        locRow.add(cbSuKien);
        lblTrangThai = new JLabel(" ");
        lblTrangThai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTrangThai.setForeground(new Color(100, 100, 100));
        locRow.add(lblTrangThai);
        top.add(locRow, BorderLayout.SOUTH);
        mainPanel.add(top, BorderLayout.NORTH);

        // Bảng
        String[] columnNames = {"Tên tài liệu", "Sự kiện", "Loại", "Kích thước", "Ngày tải lên", "Người tải"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableTaiLieu = new JTable(tableModel);
        tableTaiLieu.setRowHeight(28);
        tableTaiLieu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableTaiLieu.setGridColor(new Color(210, 210, 210));
        tableTaiLieu.setShowGrid(true);
        tableTaiLieu.setSelectionBackground(new Color(25, 118, 210));
        tableTaiLieu.setSelectionForeground(Color.WHITE);
        tableTaiLieu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tableTaiLieu.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        header.setBackground(new Color(245, 245, 245));
        header.setForeground(Color.BLACK);
        header.setPreferredSize(new Dimension(header.getWidth(), 30));
        tableTaiLieu.getColumnModel().getColumn(0).setPreferredWidth(240);
        tableTaiLieu.getColumnModel().getColumn(1).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(tableTaiLieu);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new LineBorder(new Color(180, 180, 180), 1));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Nút thao tác
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        bottomPanel.setBackground(Color.WHITE);
        btnTaiLen = createActionButton("Tải lên tài liệu");
        btnTaiXuong = createActionButton("Tải xuống");
        btnXuatTaiLieu = createActionButton("Xuất danh sách (Excel)");
        btnXoa = createActionButton("Xóa tài liệu");
        btnLamMoi = createActionButton("Làm mới");
        bottomPanel.add(btnTaiLen);
        bottomPanel.add(btnTaiXuong);
        bottomPanel.add(btnXuatTaiLieu);
        bottomPanel.add(btnXoa);
        bottomPanel.add(btnLamMoi);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        btnTaiLen.addActionListener(e -> taiLen());
        btnTaiXuong.addActionListener(e -> taiXuong());
        btnXuatTaiLieu.addActionListener(e -> xuatDanhSach());
        btnXoa.addActionListener(e -> xoa());
        btnLamMoi.addActionListener(e -> taiLai());
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(30, 30, 30));
        btn.setFocusPainted(false);
        btn.setBorder(new CompoundBorder(
                new LineBorder(new Color(190, 190, 190), 1),
                new EmptyBorder(7, 18, 7, 18)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ==================== DỮ LIỆU ====================

    /** Tải lại danh sách sự kiện được phân công rồi danh sách tài liệu. */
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
            tableModel.setRowCount(0);
            for (JsonElement el : Api.arr(kq)) {
                JsonObject o = el.getAsJsonObject();
                dsTaiLieu.add(o);
                tableModel.addRow(new Object[]{Api.s(o, "tenTaiLieu"), Api.s(o, "tenSuKien"), Api.s(o, "loai"),
                        Api.s(o, "kichThuoc"), Api.s(o, "ngayTaiLen"), Api.s(o, "nguoiTai")});
            }
            lblTrangThai.setText(dsTaiLieu.isEmpty() ? "Chưa có tài liệu" : dsTaiLieu.size() + " tài liệu");
        });
    }

    private JsonObject taiLieuDangChon() {
        int r = tableTaiLieu.getSelectedRow();
        if (r < 0 || r >= dsTaiLieu.size()) {
            HopThoai.loi(mainPanel, "Vui lòng chọn một tài liệu trong bảng!");
            return null;
        }
        return dsTaiLieu.get(tableTaiLieu.convertRowIndexToModel(r));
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

    private void taiXuong() {
        JsonObject tl = taiLieuDangChon();
        if (tl == null) return;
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

    private void xoa() {
        JsonObject tl = taiLieuDangChon();
        if (tl == null) return;
        if (!HopThoai.xacNhan(mainPanel, "Xác nhận xóa", "Xóa tài liệu <b>" + Api.s(tl, "tenTaiLieu")
                + "</b>? File trên máy chủ cũng bị xóa.", "Xóa", com.eventmanager.fe.gui.Admin.common.UI.Kieu.NGUY_HIEM)) {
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
