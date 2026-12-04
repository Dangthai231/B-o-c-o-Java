package com.eventmanager.fe.gui.HocSinh;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.gui.Admin.common.*;
import com.eventmanager.fe.gui.Login.Login;
import com.google.gson.JsonElement;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * KHUNG CHÍNH của Sinh viên (bố cục kéo thả trong DashboardHocSinh.form, giống DashboardAdmin):
 * menu bên trái, thanh trên (ô tìm nhanh, chuông, tài khoản), vùng nội dung CardLayout.
 * Mỗi màn hình là một file riêng trong gói HocSinh, cùng kế thừa TrangSinhVien.
 */
public class DashboardHocSinh implements TrangSinhVien.DieuHuong {

    public static final String TRANG_CHU = "trangchu";
    public static final String TRA_CUU = "tracuu";
    public static final String CUA_TOI = "cuatoi";
    public static final String CA_NHAN = "canhan";
    public static final String THONG_BAO = "thongbao";

    private final String currentUsername;
    private CardLayout cardLayout;
    private final Map<String, JButton> cacMuc = new LinkedHashMap<>();
    private final Map<String, TrangSinhVien> cacTrang = new LinkedHashMap<>();

    // Các trang con
    private TraCuuSuKien traCuuSuKien;

    public DashboardHocSinh() {
        this("hocsinh01");
    }

    public DashboardHocSinh(String username) {
        this.currentUsername = (username == null || username.isBlank()) ? "hocsinh01" : username.trim();
        initComponents();
    }

    private void initComponents() {
        $$$setupUI$$$();
        lblBieuTuongTruong.setIcon(Icons.of(Icons.CAP, 28, new Color(0xB8D4F5)));
        btnDangXuat.setIcon(Icons.of(Icons.LOGOUT, 18, new Color(0xE4EDF9)));
        cardLayout = (CardLayout) noiDung.getLayout();

        // 1. Các trang con (mỗi trang tự gọi API khi được mở)
        traCuuSuKien = new TraCuuSuKien(this);
        cacTrang.put(TRANG_CHU, new TrangChuSinhVien(this));
        cacTrang.put(TRA_CUU, traCuuSuKien);
        cacTrang.put(CUA_TOI, new SuKienCuaToi(this));
        cacTrang.put(THONG_BAO, new ThongBaoSinhVien(this));
        cacTrang.put(CA_NHAN, new ThongTinCaNhan(this));
        cacTrang.forEach((ma, trang) -> noiDung.add(trang, ma));

        // 2. Menu bên trái
        ganMuc(TRANG_CHU, btnTrangChu, Icons.HOME);
        ganMuc(TRA_CUU, btnTraCuu, Icons.SEARCH);
        ganMuc(CUA_TOI, btnCuaToi, Icons.CALENDAR);
        ganMuc(THONG_BAO, btnXemThongBao, Icons.BELL);
        ganMuc(CA_NHAN, btnCaNhan, Icons.USER);
        btnDangXuat.addActionListener(e -> dangXuat());

        // 3. Thanh trên: thu gọn menu, tìm nhanh, chuông, tài khoản
        btnThuGonMenu.setIcon(Icons.of(Icons.MENU, 20, Theme.TEXT));
        btnThuGonMenu.addActionListener(e -> { sidebar.setVisible(!sidebar.isVisible()); mainPanel.revalidate(); });
        txtTimNhanh.addActionListener(e -> {   // Enter -> mở Tra cứu với từ khóa đó
            timSuKien(txtTimNhanh.getText().trim());
            txtTimNhanh.setText("");
        });
        btnThongBao.setIcon(Icons.of(Icons.BELL, 22, Theme.TEXT));
        btnThongBao.setForeground(Theme.DANGER);
        btnThongBao.setFont(Theme.BODY_BOLD);
        btnThongBao.setPreferredSize(new Dimension(64, 38));
        btnThongBao.setToolTipText("Thông báo");
        btnThongBao.addActionListener(e -> moTrang(THONG_BAO));

        btnTaiKhoan.setText(currentUsername);
        btnTaiKhoan.setIcon(UI.avatar("SV", 30, Theme.SIDEBAR));
        JPopupMenu popup = new JPopupMenu();
        JMenuItem caNhan = new JMenuItem("Thông tin cá nhân");
        caNhan.addActionListener(e -> moTrang(CA_NHAN)); popup.add(caNhan);
        JMenuItem doiMatKhau = new JMenuItem("Đổi mật khẩu");
        doiMatKhau.addActionListener(e -> HopThoai.doiMatKhau(mainPanel)); popup.add(doiMatKhau);
        JMenuItem dangXuat = new JMenuItem("Đăng xuất");
        dangXuat.addActionListener(e -> dangXuat()); popup.add(dangXuat);
        btnTaiKhoan.addActionListener(e -> popup.show(btnTaiKhoan, 0, btnTaiKhoan.getHeight()));

        moTrang(TRANG_CHU);
        capNhatChuong();
    }

    /** Ô tìm nhanh có chữ gợi ý và icon kính lúp (custom-create trong file .form). */
    private void createUIComponents() {
        txtTimNhanh = UI.oTimKiem("Tìm sự kiện rồi nhấn Enter...");
    }

    /** Gắn icon cho nút menu và cho nó mở đúng trang. */
    private void ganMuc(String ma, JButton nut, String icon) {
        cacMuc.put(ma, nut);
        nut.setIcon(Icons.of(icon, 18, Color.WHITE));
        nut.addActionListener(e -> moTrang(ma));
    }

    /** Đếm thông báo dành cho sinh viên mà tài khoản này chưa mở, hiện số cạnh chuông. */
    @Override
    public void capNhatChuong() {
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() throws Exception {
                Set<Long> daXem = ThongBaoSinhVien.daXem(currentUsername);
                int chuaDoc = 0;
                for (JsonElement el : Api.arr(Api.get("/api/sinh-vien/thong-bao"))) {
                    if (!daXem.contains(Api.n(el.getAsJsonObject(), "id"))) chuaDoc++;
                }
                return chuaDoc;
            }

            @Override
            protected void done() {
                try {
                    int n = get();
                    btnThongBao.setText(n == 0 ? "" : n > 9 ? "9+" : String.valueOf(n));
                } catch (Exception ignored) {
                    // Backend chưa chạy: để chuông trống, các trang sẽ tự báo lỗi
                }
            }
        }.execute();
    }

    private void dangXuat() {
        if (HopThoai.xacNhan(mainPanel, "Đăng xuất", "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Đăng xuất", UI.Kieu.NGUY_HIEM)) {
            Window win = SwingUtilities.getWindowAncestor(mainPanel);
            if (win != null) win.dispose();
            Login.main(new String[]{});
        }
    }

    // ======================= ĐIỀU HƯỚNG =======================
    @Override
    public void moTrang(String ma) {
        if (!cacTrang.containsKey(ma)) return;
        cacMuc.forEach((k, m) -> {
            m.setBackground(new Color(k.equals(ma) ? 0x1565C0 : 0x0B2B50));
            m.setForeground(Color.WHITE);
        });
        cardLayout.show(noiDung, ma);
        cacTrang.get(ma).taiLai();
    }

    @Override
    public void timSuKien(String tuKhoa) {
        traCuuSuKien.datTuKhoa(tuKhoa);
        moTrang(TRA_CUU);
    }

    @Override
    public String tenDangNhap() {
        return currentUsername;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    // GUI Designer: bố cục nằm trong file .form cùng tên.
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JButton btnTrangChu;
    private javax.swing.JButton btnTraCuu;
    private javax.swing.JButton btnCuaToi;
    private javax.swing.JButton btnXemThongBao;
    private javax.swing.JButton btnCaNhan;
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JButton btnThuGonMenu;
    private javax.swing.JTextField txtTimNhanh;
    private javax.swing.JButton btnThongBao;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JPanel noiDung;

    private javax.swing.JPanel pnlBenPhai;
    private javax.swing.JPanel pnlThanhTren;
    private javax.swing.JPanel pnlLogo;
    private javax.swing.JPanel pnlChanMenu;
    private javax.swing.JLabel lblBieuTuongTruong;

    private void $$$setupUI$$$() {
        createUIComponents();
        mainPanel = new javax.swing.JPanel();
        mainPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new java.awt.Insets(0, 0, 0, 0), 0, 16, false, false));
        mainPanel.setBackground(new java.awt.Color(0xF5F7FA));
        mainPanel.setPreferredSize(new java.awt.Dimension(1366, 768));
        sidebar = new javax.swing.JPanel();
        sidebar.setLayout(new java.awt.BorderLayout(12, 16));
        sidebar.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.setPreferredSize(new java.awt.Dimension(250, 650));
        mainPanel.add(sidebar, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 0, 7, null, null, null));
        pnlLogo = new javax.swing.JPanel();
        pnlLogo.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(12, 12, 12, 12), 12, 10, false, false));
        pnlLogo.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.add(pnlLogo, java.awt.BorderLayout.NORTH);
        javax.swing.JLabel panela250 = new javax.swing.JLabel();
        panela250.setFont(new java.awt.Font("Segoe UI", 1, 12));
        panela250.setForeground(new java.awt.Color(0xFFFFFF));
        panela250.setText("HỆ THỐNG QUẢN LÝ SỰ KIỆN");
        pnlLogo.add(panela250, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JLabel panela251 = new javax.swing.JLabel();
        panela251.setFont(new java.awt.Font("Segoe UI", 0, 10));
        panela251.setForeground(new java.awt.Color(0xD7E5F4));
        panela251.setText("Cổng thông tin Sinh viên");
        pnlLogo.add(panela251, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JPanel panela258 = new javax.swing.JPanel();
        panela258.setLayout(new java.awt.BorderLayout(12, 16));
        panela258.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.add(panela258, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel panela253 = new javax.swing.JPanel();
        panela253.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(5, 1, new java.awt.Insets(10, 10, 10, 10), 12, 10, false, false));
        panela253.setBackground(new java.awt.Color(0x0B2B50));
        panela258.add(panela253, java.awt.BorderLayout.NORTH);
        btnTrangChu = new javax.swing.JButton();
        btnTrangChu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTrangChu.setBackground(new java.awt.Color(0x0B2B50));
        btnTrangChu.setForeground(new java.awt.Color(0xD7E5F4));
        btnTrangChu.setFocusPainted(false);
        btnTrangChu.setContentAreaFilled(false);
        btnTrangChu.setOpaque(true);
        btnTrangChu.setBorderPainted(false);
        btnTrangChu.setPreferredSize(new java.awt.Dimension(220, 40));
        btnTrangChu.setHorizontalAlignment(2);
        btnTrangChu.setText("Trang chủ");
        panela253.add(btnTrangChu, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnTraCuu = new javax.swing.JButton();
        btnTraCuu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTraCuu.setBackground(new java.awt.Color(0x0B2B50));
        btnTraCuu.setForeground(new java.awt.Color(0xD7E5F4));
        btnTraCuu.setFocusPainted(false);
        btnTraCuu.setContentAreaFilled(false);
        btnTraCuu.setOpaque(true);
        btnTraCuu.setBorderPainted(false);
        btnTraCuu.setPreferredSize(new java.awt.Dimension(220, 40));
        btnTraCuu.setHorizontalAlignment(2);
        btnTraCuu.setText("Tra cứu sự kiện");
        panela253.add(btnTraCuu, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnCuaToi = new javax.swing.JButton();
        btnCuaToi.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnCuaToi.setBackground(new java.awt.Color(0x0B2B50));
        btnCuaToi.setForeground(new java.awt.Color(0xD7E5F4));
        btnCuaToi.setFocusPainted(false);
        btnCuaToi.setContentAreaFilled(false);
        btnCuaToi.setOpaque(true);
        btnCuaToi.setBorderPainted(false);
        btnCuaToi.setPreferredSize(new java.awt.Dimension(220, 40));
        btnCuaToi.setHorizontalAlignment(2);
        btnCuaToi.setText("Sự kiện của tôi");
        panela253.add(btnCuaToi, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnXemThongBao = new javax.swing.JButton();
        btnXemThongBao.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnXemThongBao.setBackground(new java.awt.Color(0x0B2B50));
        btnXemThongBao.setForeground(new java.awt.Color(0xD7E5F4));
        btnXemThongBao.setFocusPainted(false);
        btnXemThongBao.setContentAreaFilled(false);
        btnXemThongBao.setOpaque(true);
        btnXemThongBao.setBorderPainted(false);
        btnXemThongBao.setPreferredSize(new java.awt.Dimension(220, 40));
        btnXemThongBao.setHorizontalAlignment(2);
        btnXemThongBao.setText("Thông báo");
        panela253.add(btnXemThongBao, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnCaNhan = new javax.swing.JButton();
        btnCaNhan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnCaNhan.setBackground(new java.awt.Color(0x0B2B50));
        btnCaNhan.setForeground(new java.awt.Color(0xD7E5F4));
        btnCaNhan.setFocusPainted(false);
        btnCaNhan.setContentAreaFilled(false);
        btnCaNhan.setOpaque(true);
        btnCaNhan.setBorderPainted(false);
        btnCaNhan.setPreferredSize(new java.awt.Dimension(220, 40));
        btnCaNhan.setHorizontalAlignment(2);
        btnCaNhan.setText("Thông tin cá nhân");
        panela253.add(btnCaNhan, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        pnlChanMenu = new javax.swing.JPanel();
        pnlChanMenu.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(4, 2, new java.awt.Insets(18, 16, 18, 16), 10, 4, false, false));
        pnlChanMenu.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.add(pnlChanMenu, java.awt.BorderLayout.SOUTH);
        lblBieuTuongTruong = new javax.swing.JLabel();
        lblBieuTuongTruong.setText("");
        pnlChanMenu.add(lblBieuTuongTruong, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 3, 1, 0, 0, 0, 0, null, null, null));
        javax.swing.JLabel panela254 = new javax.swing.JLabel();
        panela254.setFont(new java.awt.Font("Segoe UI", 1, 13));
        panela254.setForeground(new java.awt.Color(0xFFFFFF));
        panela254.setText("Đại học Điện lực");
        pnlChanMenu.add(panela254, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 8, 1, 7, 0, null, null, null));
        javax.swing.JLabel panela255 = new javax.swing.JLabel();
        panela255.setFont(new java.awt.Font("Segoe UI", 0, 11));
        panela255.setForeground(new java.awt.Color(0xAAC0DA));
        panela255.setText("Kết nối tri thức");
        pnlChanMenu.add(panela255, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, 8, 1, 7, 0, null, null, null));
        javax.swing.JLabel panela273 = new javax.swing.JLabel();
        panela273.setFont(new java.awt.Font("Segoe UI", 0, 11));
        panela273.setForeground(new java.awt.Color(0xAAC0DA));
        panela273.setText("Kiến tạo tương lai");
        pnlChanMenu.add(panela273, new com.intellij.uiDesigner.core.GridConstraints(2, 1, 1, 1, 8, 1, 7, 0, null, null, null));
        btnDangXuat = new javax.swing.JButton();
        btnDangXuat.setFont(new java.awt.Font("Segoe UI", 1, 13));
        btnDangXuat.setBackground(new java.awt.Color(0x16385D));
        btnDangXuat.setForeground(new java.awt.Color(0xE4EDF9));
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.setPreferredSize(new java.awt.Dimension(218, 42));
        btnDangXuat.setText("Đăng xuất");
        btnDangXuat.setContentAreaFilled(false);
        btnDangXuat.setOpaque(true);
        btnDangXuat.setBorderPainted(false);
        pnlChanMenu.add(btnDangXuat, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 2, 0, 1, 7, 0, null, null, null));
        pnlBenPhai = new javax.swing.JPanel();
        pnlBenPhai.setLayout(new java.awt.BorderLayout(12, 16));
        pnlBenPhai.setBackground(new java.awt.Color(0xF5F7FA));
        mainPanel.add(pnlBenPhai, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 0, 3, 7, 7, null, null, null));
        pnlThanhTren = new javax.swing.JPanel();
        pnlThanhTren.setLayout(new java.awt.BorderLayout(12, 16));
        pnlThanhTren.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlThanhTren.setBackground(new java.awt.Color(0xFFFFFF));
        pnlBenPhai.add(pnlThanhTren, java.awt.BorderLayout.NORTH);
        btnThuGonMenu = new javax.swing.JButton();
        btnThuGonMenu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnThuGonMenu.setToolTipText("Thu gọn hoặc mở rộng menu");
        btnThuGonMenu.setBackground(new java.awt.Color(0xFFFFFF));
        btnThuGonMenu.setForeground(new java.awt.Color(0x243B53));
        btnThuGonMenu.setFocusPainted(false);
        btnThuGonMenu.setPreferredSize(new java.awt.Dimension(36, 30));
        btnThuGonMenu.setText("");
        pnlThanhTren.add(btnThuGonMenu, java.awt.BorderLayout.WEST);
        javax.swing.JPanel panela266 = new javax.swing.JPanel();
        panela266.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 0));
        panela266.setBackground(new java.awt.Color(0xFFFFFF));
        pnlThanhTren.add(panela266, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel panela265 = new javax.swing.JPanel();
        panela265.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 3, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        panela265.setBackground(new java.awt.Color(0xFFFFFF));
        panela266.add(panela265);
        txtTimNhanh.setPreferredSize(new java.awt.Dimension(280, 36));
        txtTimNhanh.setToolTipText("Gõ tên sự kiện rồi nhấn Enter");
        panela265.add(txtTimNhanh, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 4, 0, 0, 0, null, null, null));
        btnThongBao = new javax.swing.JButton();
        btnThongBao.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnThongBao.setBackground(new java.awt.Color(0xFFFFFF));
        btnThongBao.setForeground(new java.awt.Color(0x243B53));
        btnThongBao.setFocusPainted(false);
        btnThongBao.setPreferredSize(new java.awt.Dimension(38, 38));
        btnThongBao.setText("");
        panela265.add(btnThongBao, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 4, 0, 0, 0, null, null, null));
        btnTaiKhoan = new javax.swing.JButton();
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTaiKhoan.setToolTipText("Đổi mật khẩu / Đăng xuất");
        btnTaiKhoan.setBackground(new java.awt.Color(0xFFFFFF));
        btnTaiKhoan.setForeground(new java.awt.Color(0x243B53));
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(130, 30));
        btnTaiKhoan.setText("");
        panela265.add(btnTaiKhoan, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 1, 1, 4, 0, 0, 0, null, null, null));
        noiDung = new javax.swing.JPanel();
        noiDung.setLayout(new java.awt.CardLayout());
        noiDung.setBackground(new java.awt.Color(0xF5F7FA));
        pnlBenPhai.add(noiDung, java.awt.BorderLayout.CENTER);
    }
}
