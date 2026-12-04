package com.eventmanager.fe.gui.Admin;

import com.eventmanager.fe.api.Api;

import com.eventmanager.fe.gui.Admin.common.*;
import com.eventmanager.fe.gui.Login.Login;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * KHUNG CHÍNH của Quản trị viên (giống ảnh thiết kế):
 *
 *  ┌──────────────┬──────────────────────────────────────────────┐
 *  │  LOGO        │  ☰                                🔔  AD Admin│  <- thanh trên
 *  │  Tổng quan   ├──────────────────────────────────────────────┤
 *  │  Sự kiện     │                                              │
 *  │  Thông báo   │        VÙNG NỘI DUNG (CardLayout)            │
 *  │  Tài khoản   │        mỗi menu = 1 màn hình                 │
 *  │  Phân quyền  │                                              │
 *  │  Báo cáo     │                                              │
 *  └──────────────┴──────────────────────────────────────────────┘
 */
public class DashboardAdmin implements TrangAdmin.DieuHuong {

    // Mã các trang
    public static final String TONG_QUAN = "tongquan", SU_KIEN = "sukien", THONG_BAO = "thongbao",
            TAI_KHOAN = "taikhoan", PHAN_QUYEN = "phanquyen", BAO_CAO = "baocao";

    private final String tenDangNhap;
    private CardLayout cardLayout;
    private boolean dangTaiChuong;
    private boolean canTaiLaiChuong;
    private boolean choMoMenuChuong;
    private long soKeHoachCho, soThongBaoCho, soYeuCauCho;   // số việc chờ duyệt, hiện trong menu chuông
    private final Map<String, TrangAdmin> cacTrang = new LinkedHashMap<>();
    private final Map<String, JButton> cacMuc = new LinkedHashMap<>();

    private PhanQuyenPanel trangPhanQuyen;

    public DashboardAdmin() {
        this("");
    }

    public DashboardAdmin(String tenDangNhap) {
        this.tenDangNhap = (tenDangNhap == null || tenDangNhap.isBlank()) ? "" : tenDangNhap.trim();
        initComponents();
    }

    private void initComponents() {
        $$$setupUI$$$();
        trangTriChanMenu();
        cardLayout = (CardLayout) noiDung.getLayout();
        trangPhanQuyen = new PhanQuyenPanel(this);
        cacTrang.put(TONG_QUAN, new TongQuanPanel(this));
        cacTrang.put(SU_KIEN, new QuanLySuKienPanel(this));
        cacTrang.put(THONG_BAO, new QuanLyThongBaoPanel(this));
        cacTrang.put(TAI_KHOAN, new QuanLyTaiKhoanPanel(this));
        cacTrang.put(PHAN_QUYEN, trangPhanQuyen);
        cacTrang.put(BAO_CAO, new BaoCaoPanel(this));
        cacTrang.forEach((ma, trang) -> noiDung.add(trang, ma));
        cacMuc.put(TONG_QUAN, btnTongQuan);
        btnTongQuan.setIcon(Icons.of(Icons.HOME, 18, Color.WHITE));
        btnTongQuan.addActionListener(e -> moTrang(TONG_QUAN));
        cacMuc.put(SU_KIEN, btnQuanLySuKien);
        btnQuanLySuKien.setIcon(Icons.of(Icons.CALENDAR, 18, Color.WHITE));
        btnQuanLySuKien.addActionListener(e -> moTrang(SU_KIEN));
        cacMuc.put(THONG_BAO, btnQuanLyThongBao);
        btnQuanLyThongBao.setIcon(Icons.of(Icons.BELL, 18, Color.WHITE));
        btnQuanLyThongBao.addActionListener(e -> moTrang(THONG_BAO));
        cacMuc.put(TAI_KHOAN, btnQuanLyTaiKhoan);
        btnQuanLyTaiKhoan.setIcon(Icons.of(Icons.USER, 18, Color.WHITE));
        btnQuanLyTaiKhoan.addActionListener(e -> moTrang(TAI_KHOAN));
        cacMuc.put(PHAN_QUYEN, btnPhanQuyen);
        btnPhanQuyen.setIcon(Icons.of(Icons.SHIELD, 18, Color.WHITE));
        btnPhanQuyen.addActionListener(e -> moTrang(PHAN_QUYEN));
        cacMuc.put(BAO_CAO, btnBaoCao);
        btnBaoCao.setIcon(Icons.of(Icons.CHART, 18, Color.WHITE));
        btnBaoCao.addActionListener(e -> moTrang(BAO_CAO));
        btnThuGonMenu.addActionListener(e -> { sidebar.setVisible(!sidebar.isVisible()); mainPanel.revalidate(); });
        btnThuGonMenu.setIcon(Icons.of(Icons.MENU, 20, Theme.TEXT));
        trangTriChuong();
        btnTaiKhoan.setText(tenDangNhap);
        btnTaiKhoan.setIcon(UI.avatar(UI.vietTat(tenDangNhap), 30, Theme.SIDEBAR));
        JPopupMenu popup = new JPopupMenu();
        JMenuItem settings = new JMenuItem("Đổi mật khẩu");
        settings.addActionListener(e -> HopThoai.doiMatKhau(mainPanel)); popup.add(settings);
        JMenuItem logout = new JMenuItem("Đăng xuất");
        logout.addActionListener(e -> dangXuat()); popup.add(logout);
        btnTaiKhoan.addActionListener(e -> popup.show(btnTaiKhoan, 0, btnTaiKhoan.getHeight()));
        btnDangXuat.addActionListener(e -> dangXuat());
        moTrang(TONG_QUAN);
    }

    private void trangTriChanMenu() {
        Color nen = sidebar.getBackground();
        pnlChanMenu.setBackground(nen);
        pnlChanMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x224568)),
                new EmptyBorder(18, 16, 18, 16)));

        JPanel thongTin = new JPanel(new BorderLayout(10, 0));
        thongTin.setOpaque(false);
        thongTin.add(new JLabel(Icons.of(Icons.CAP, 28, new Color(0xB8D4F5))), BorderLayout.WEST);
        JPanel chu = new JPanel();
        chu.setOpaque(false);
        chu.setLayout(new BoxLayout(chu, BoxLayout.Y_AXIS));
        chu.add(UI.nhan("Đại học Điện lực", Theme.font(Font.BOLD, 13), Color.WHITE));
        chu.add(Box.createVerticalStrut(5));
        chu.add(UI.nhan("Kết nối tri thức", Theme.font(Font.PLAIN, 11), new Color(0xAAC0DA)));
        chu.add(Box.createVerticalStrut(2));
        chu.add(UI.nhan("Kiến tạo tương lai", Theme.font(Font.PLAIN, 11), new Color(0xAAC0DA)));
        thongTin.add(chu, BorderLayout.CENTER);
        pnlChanMenu.add(thongTin, BorderLayout.CENTER);

        btnDangXuat = new JButton("Đăng xuất", Icons.of(Icons.LOGOUT, 18, new Color(0xE4EDF9))) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.muot(g);
                g2.setColor(getModel().isPressed() ? new Color(0x244F7D)
                        : getModel().isRollover() ? new Color(0x20456E) : new Color(0x16385D));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(0x365777));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnDangXuat.setFont(Theme.BODY_BOLD);
        btnDangXuat.setForeground(new Color(0xE4EDF9));
        btnDangXuat.setIconTextGap(10);
        btnDangXuat.setContentAreaFilled(false);
        btnDangXuat.setOpaque(false);
        btnDangXuat.setBorder(new EmptyBorder(11, 16, 11, 16));
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.setRolloverEnabled(true);
        btnDangXuat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangXuat.setPreferredSize(new Dimension(218, 42));
        pnlChanMenu.add(btnDangXuat, BorderLayout.SOUTH);
    }

    /** Nút chuông giống bên Sinh viên: icon chuông. Bấm để xem danh sách việc chờ. */
    private void trangTriChuong() {
        btnThongBao.setText("");
        btnThongBao.setIcon(Icons.of(Icons.BELL, 22, Theme.TEXT));
        btnThongBao.setContentAreaFilled(false);
        btnThongBao.setBorderPainted(false);
        btnThongBao.setOpaque(false);
        btnThongBao.setBorder(new EmptyBorder(0, 0, 0, 0));
        btnThongBao.setPreferredSize(new Dimension(38, 38));
        btnThongBao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnThongBao.setToolTipText("Việc đang chờ xử lý");
        // Tải số lượng mới nhất rồi mới hiện danh sách
        btnThongBao.addActionListener(e -> {
            choMoMenuChuong = true;
            capNhatChuong();
        });
    }

    /** Bấm chuông: menu nhỏ liệt kê các loại việc đang chờ kèm số lượng, bấm dòng nào mở trang đó. */
    private void hienMenuChuong() {
        JPopupMenu menu = new JPopupMenu();
        JLabel tieuDe = UI.nhan("Việc đang chờ xử lý", Theme.BODY_BOLD, Theme.TEXT);
        tieuDe.setBorder(new EmptyBorder(8, 12, 6, 12));
        menu.add(tieuDe);
        menu.addSeparator();
        themMucChuong(menu, "Kế hoạch sự kiện chờ duyệt", soKeHoachCho, Icons.CALENDAR, SU_KIEN);
        themMucChuong(menu, "Thông báo chờ duyệt", soThongBaoCho, Icons.BELL, THONG_BAO);
        themMucChuong(menu, "Yêu cầu tài khoản chờ duyệt", soYeuCauCho, Icons.USER, TAI_KHOAN);
        menu.show(btnThongBao, btnThongBao.getWidth() - menu.getPreferredSize().width, btnThongBao.getHeight());
    }

    private void themMucChuong(JPopupMenu menu, String ten, long so, String icon, String trang) {
        JMenuItem muc = new JMenuItem(ten + "   (" + so + ")", Icons.of(icon, 16, so > 0 ? Theme.DANGER : Theme.MUTED));
        muc.setFont(so > 0 ? Theme.BODY_BOLD : Theme.BODY);
        muc.setBorder(new EmptyBorder(6, 8, 6, 16));
        muc.addActionListener(e -> moTrang(trang));
        menu.add(muc);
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
        capNhatChuong();
    }

    @Override
    public void phanQuyenCho(long taiKhoanId) {
        trangPhanQuyen.chonSan(taiKhoanId);
        moTrang(PHAN_QUYEN);
    }

    /** Lấy số việc đang chờ (kế hoạch + thông báo + yêu cầu) để hiện trong danh sách của chuông. */
    @Override
    public void capNhatChuong() {
        if (dangTaiChuong) {
            canTaiLaiChuong = true;
            return;
        }
        dangTaiChuong = true;
        new SwingWorker<JsonObject, Void>() {
            @Override
            protected JsonObject doInBackground() throws Exception {
                return Api.obj(Api.get("/api/admin/tong-quan"));
            }

            @Override
            protected void done() {
                String loi = null;
                try {
                    JsonObject o = get();
                    soKeHoachCho = Api.n(o, "keHoachChoDuyet");
                    soThongBaoCho = Api.n(o, "thongBaoChoDuyet");
                    soYeuCauCho = Api.n(o, "yeuCauChoDuyet");
                } catch (ExecutionException ex) {
                    loi = "Không tải được số việc đang chờ xử lý";
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    loi = "Yêu cầu tải số việc đang chờ xử lý bị gián đoạn";
                }
                dangTaiChuong = false;
                if (canTaiLaiChuong) {
                    canTaiLaiChuong = false;
                    capNhatChuong();
                } else if (choMoMenuChuong) {
                    choMoMenuChuong = false;
                    if (loi != null) HopThoai.loi(mainPanel, loi);
                    else if (btnThongBao.isShowing()) hienMenuChuong();
                }
            }
        }.execute();
    }

    @Override
    public String tenDangNhap() {
        return tenDangNhap;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    // GUI Designer: bố cục nằm trong file .form cùng tên.
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel sidebar;
    private javax.swing.JButton btnTongQuan;
    private javax.swing.JButton btnQuanLySuKien;
    private javax.swing.JButton btnQuanLyThongBao;
    private javax.swing.JButton btnQuanLyTaiKhoan;
    private javax.swing.JButton btnPhanQuyen;
    private javax.swing.JButton btnBaoCao;
    private javax.swing.JButton btnDangXuat;
    private javax.swing.JButton btnThuGonMenu;
    private javax.swing.JButton btnThongBao;
    private javax.swing.JButton btnTaiKhoan;
    private javax.swing.JPanel noiDung;

    private javax.swing.JPanel pnlBenPhai;
    private javax.swing.JPanel pnlThanhTren;
    private javax.swing.JPanel pnlLogo;
    private javax.swing.JPanel pnlChanMenu;

    private void $$$setupUI$$$() {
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
        panela251.setText("BCH LCĐ CNS – ĐH ĐIỆN LỰC");
        pnlLogo.add(panela251, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JPanel panela258 = new javax.swing.JPanel();
        panela258.setLayout(new java.awt.BorderLayout(12, 16));
        panela258.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.add(panela258, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel panela253 = new javax.swing.JPanel();
        panela253.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(6, 1, new java.awt.Insets(10, 10, 10, 10), 12, 10, false, false));
        panela253.setBackground(new java.awt.Color(0x0B2B50));
        panela258.add(panela253, java.awt.BorderLayout.NORTH);
        btnTongQuan = new javax.swing.JButton();
        btnTongQuan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTongQuan.setBackground(new java.awt.Color(0x0B2B50));
        btnTongQuan.setForeground(new java.awt.Color(0xD7E5F4));
        btnTongQuan.setFocusPainted(false);
        btnTongQuan.setContentAreaFilled(false);
        btnTongQuan.setOpaque(true);
        btnTongQuan.setBorderPainted(false);
        btnTongQuan.setPreferredSize(new java.awt.Dimension(220, 40));
        btnTongQuan.setHorizontalAlignment(2);
        btnTongQuan.setText("Tổng quan");
        panela253.add(btnTongQuan, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnQuanLySuKien = new javax.swing.JButton();
        btnQuanLySuKien.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnQuanLySuKien.setBackground(new java.awt.Color(0x0B2B50));
        btnQuanLySuKien.setForeground(new java.awt.Color(0xD7E5F4));
        btnQuanLySuKien.setFocusPainted(false);
        btnQuanLySuKien.setContentAreaFilled(false);
        btnQuanLySuKien.setOpaque(true);
        btnQuanLySuKien.setBorderPainted(false);
        btnQuanLySuKien.setPreferredSize(new java.awt.Dimension(220, 40));
        btnQuanLySuKien.setHorizontalAlignment(2);
        btnQuanLySuKien.setText("Quản lý sự kiện");
        panela253.add(btnQuanLySuKien, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnQuanLyThongBao = new javax.swing.JButton();
        btnQuanLyThongBao.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnQuanLyThongBao.setBackground(new java.awt.Color(0x0B2B50));
        btnQuanLyThongBao.setForeground(new java.awt.Color(0xD7E5F4));
        btnQuanLyThongBao.setFocusPainted(false);
        btnQuanLyThongBao.setContentAreaFilled(false);
        btnQuanLyThongBao.setOpaque(true);
        btnQuanLyThongBao.setBorderPainted(false);
        btnQuanLyThongBao.setPreferredSize(new java.awt.Dimension(220, 40));
        btnQuanLyThongBao.setHorizontalAlignment(2);
        btnQuanLyThongBao.setText("Quản lý thông báo");
        panela253.add(btnQuanLyThongBao, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnQuanLyTaiKhoan = new javax.swing.JButton();
        btnQuanLyTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnQuanLyTaiKhoan.setBackground(new java.awt.Color(0x0B2B50));
        btnQuanLyTaiKhoan.setForeground(new java.awt.Color(0xD7E5F4));
        btnQuanLyTaiKhoan.setFocusPainted(false);
        btnQuanLyTaiKhoan.setContentAreaFilled(false);
        btnQuanLyTaiKhoan.setOpaque(true);
        btnQuanLyTaiKhoan.setBorderPainted(false);
        btnQuanLyTaiKhoan.setPreferredSize(new java.awt.Dimension(220, 40));
        btnQuanLyTaiKhoan.setHorizontalAlignment(2);
        btnQuanLyTaiKhoan.setText("Quản lý tài khoản");
        panela253.add(btnQuanLyTaiKhoan, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnPhanQuyen = new javax.swing.JButton();
        btnPhanQuyen.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnPhanQuyen.setBackground(new java.awt.Color(0x0B2B50));
        btnPhanQuyen.setForeground(new java.awt.Color(0xD7E5F4));
        btnPhanQuyen.setFocusPainted(false);
        btnPhanQuyen.setContentAreaFilled(false);
        btnPhanQuyen.setOpaque(true);
        btnPhanQuyen.setBorderPainted(false);
        btnPhanQuyen.setPreferredSize(new java.awt.Dimension(220, 40));
        btnPhanQuyen.setHorizontalAlignment(2);
        btnPhanQuyen.setText("Phân quyền người dùng");
        panela253.add(btnPhanQuyen, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        btnBaoCao = new javax.swing.JButton();
        btnBaoCao.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnBaoCao.setBackground(new java.awt.Color(0x0B2B50));
        btnBaoCao.setForeground(new java.awt.Color(0xD7E5F4));
        btnBaoCao.setFocusPainted(false);
        btnBaoCao.setContentAreaFilled(false);
        btnBaoCao.setOpaque(true);
        btnBaoCao.setBorderPainted(false);
        btnBaoCao.setPreferredSize(new java.awt.Dimension(220, 40));
        btnBaoCao.setHorizontalAlignment(2);
        btnBaoCao.setText("Báo cáo");
        panela253.add(btnBaoCao, new com.intellij.uiDesigner.core.GridConstraints(5, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        pnlChanMenu = new javax.swing.JPanel();
        pnlChanMenu.setLayout(new java.awt.BorderLayout(0, 16));
        pnlChanMenu.setBackground(new java.awt.Color(0x0B2B50));
        sidebar.add(pnlChanMenu, java.awt.BorderLayout.SOUTH);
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
        panela265.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        panela265.setBackground(new java.awt.Color(0xFFFFFF));
        panela266.add(panela265);
        btnThongBao = new javax.swing.JButton();
        btnThongBao.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnThongBao.setBackground(new java.awt.Color(0xFFFFFF));
        btnThongBao.setForeground(new java.awt.Color(0x243B53));
        btnThongBao.setFocusPainted(false);
        btnThongBao.setPreferredSize(new java.awt.Dimension(38, 38));
        btnThongBao.setText("");
        panela265.add(btnThongBao, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 4, 0, 0, 0, null, null, null));
        btnTaiKhoan = new javax.swing.JButton();
        btnTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTaiKhoan.setToolTipText("Đổi mật khẩu / Đăng xuất");
        btnTaiKhoan.setBackground(new java.awt.Color(0xFFFFFF));
        btnTaiKhoan.setForeground(new java.awt.Color(0x243B53));
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setPreferredSize(new java.awt.Dimension(130, 30));
        btnTaiKhoan.setText("");
        panela265.add(btnTaiKhoan, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 4, 0, 0, 0, null, null, null));
        noiDung = new javax.swing.JPanel();
        noiDung.setLayout(new java.awt.CardLayout());
        noiDung.setBackground(new java.awt.Color(0xF5F7FA));
        pnlBenPhai.add(noiDung, java.awt.BorderLayout.CENTER);
    }
}
