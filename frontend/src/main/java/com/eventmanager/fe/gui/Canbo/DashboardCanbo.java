package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.gui.Admin.common.*;
import com.eventmanager.fe.gui.Login.Login;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GIAO DIỆN CHÍNH CÁN BỘ PHỤ TRÁCH SỰ KIỆN:
 * Bố cục Sidebar xanh navy đậm + Top header trắng (nút menu, tên trang hiện tại, ô tìm kiếm + nút Tìm, Cán bộ quản lý).
 */
public class DashboardCanbo {

    public static final String TRANG_CHU = "trangchu";
    public static final String BAO_CAO = "baocao";
    public static final String TAI_LIEU = "tailieu";
    public static final String NGUOI_THAM_GIA = "nguoithamgia";
    public static final String THONG_BAO = "thongbao";
    public static final String CONG_VIEC = "congviec";
    public static final String KE_HOACH = "kehoach";

    private static final Color SIDEBAR_NEN = new Color(0x0B1E38);
    private static final Color SIDEBAR_HOVER = new Color(0x142E54);
    private static final Color SIDEBAR_ACTIVE = new Color(0x165ECC);
    private static final Color SIDEBAR_LINE = new Color(0x1E3659);
    private static final Color VIEN_NHE = new Color(0xD8E0EB);

    private final String currentUsername;
    private JPanel mainPanel;
    private JPanel sidebar;
    private JLabel lblTieuDeTrang;
    private UI.TextFieldDep txtTimNhanh;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel noiDung = new JPanel(cardLayout);
    private final Map<String, MucMenu> cacMuc = new LinkedHashMap<>();
    private final Map<String, String> tenTrang = new LinkedHashMap<>();

    // Các trang con
    private Trangchu trangchu;
    private Lapbaocaothongke lapbaocaothongke;
    private Quanlytailieusukien quanlytailieusukien;
    private Quanlynguoithamgia quanlynguoithamgia;
    private Quanlythongbao quanlythongbao;
    private Quanlycongviec quanlycongviec;
    private QuanlyKeHoach quanlyKeHoach;

    public DashboardCanbo() {
        this("canbo01");
    }

    public DashboardCanbo(String username) {
        this.currentUsername = (username == null || username.isBlank()) ? "canbo01" : username.trim();
        initComponents();
    }

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setPreferredSize(new Dimension(1220, 740));

        // 1. Khởi tạo các trang con
        trangchu = new Trangchu(this::moTrang);
        lapbaocaothongke = new Lapbaocaothongke();
        quanlytailieusukien = new Quanlytailieusukien();
        quanlynguoithamgia = new Quanlynguoithamgia();
        quanlythongbao = new Quanlythongbao(currentUsername);
        quanlycongviec = new Quanlycongviec(currentUsername);
        quanlyKeHoach = new QuanlyKeHoach();

        noiDung.setBackground(Theme.BG);
        noiDung.add(trangchu.getMainPanel(), TRANG_CHU);
        noiDung.add(lapbaocaothongke.getMainPanel(), BAO_CAO);
        noiDung.add(quanlytailieusukien.getMainPanel(), TAI_LIEU);
        noiDung.add(quanlynguoithamgia.getMainPanel(), NGUOI_THAM_GIA);
        noiDung.add(quanlythongbao.getMainPanel(), THONG_BAO);
        noiDung.add(quanlycongviec.getMainPanel(), CONG_VIEC);
        noiDung.add(quanlyKeHoach.getMainPanel(), KE_HOACH);

        // 2. Ghép khung: Sidebar bên trái + Vùng phải (Thanh trên trắng + Nội dung)
        mainPanel.add(taoSidebar(), BorderLayout.WEST);

        JPanel phai = new JPanel(new BorderLayout());
        phai.add(taoThanhTren(), BorderLayout.NORTH);
        phai.add(noiDung, BorderLayout.CENTER);
        mainPanel.add(phai, BorderLayout.CENTER);

        // Mặc định mở Tổng quan
        moTrang(TRANG_CHU);

        // Tự động nới rộng cửa sổ nếu màn hình đủ lớn
        mainPanel.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && mainPanel.isShowing()) {
                Window w = SwingUtilities.getWindowAncestor(mainPanel);
                Rectangle manHinh = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                if (w != null && w.getWidth() < 1280 && manHinh.width >= 1300 && manHinh.height >= 800) {
                    w.setSize(1280, 780);
                    w.setLocationRelativeTo(null);
                }
            }
        });
    }

    // ======================= THANH BÊN TRÁI (SIDEBAR) =======================
    private JPanel taoSidebar() {
        sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_NEN);
        sidebar.setPreferredSize(new Dimension(218, 0));

        // 1. Tiêu đề hệ thống
        JPanel logo = new JPanel();
        logo.setOpaque(false);
        logo.setLayout(new BoxLayout(logo, BoxLayout.Y_AXIS));
        logo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, SIDEBAR_LINE),
                new EmptyBorder(18, 16, 16, 12)
        ));
        JLabel t1 = UI.nhan("HỆ THỐNG QUẢN LÝ SỰ KIỆN", Theme.font(Font.BOLD, 12), Color.WHITE);
        JLabel t2 = UI.nhan("BCH LCĐ CNS - ĐH ĐIỆN LỰC", Theme.font(Font.PLAIN, 10), new Color(0xA6B8D4));
        t1.setAlignmentX(Component.LEFT_ALIGNMENT);
        t2.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.add(t1);
        logo.add(Box.createVerticalStrut(4));
        logo.add(t2);
        sidebar.add(logo, BorderLayout.NORTH);

        // 2. Danh sách Menu
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(14, 10, 12, 10));

        themMuc(menu, TRANG_CHU, "Tổng quan", Icons.HOME);
        themMuc(menu, BAO_CAO, "Lập báo cáo và thống kê", Icons.CHART);
        themMuc(menu, TAI_LIEU, "Quản lý tài liệu sự kiện", Icons.FILE);
        themMuc(menu, CONG_VIEC, "Quản lý công việc", Icons.LIST);
        themMuc(menu, NGUOI_THAM_GIA, "Quản lý người tham gia", Icons.USERS);
        themMuc(menu, THONG_BAO, "Quản lý thông báo", Icons.BELL);
        themMuc(menu, KE_HOACH, "Kế hoạch sự kiện", Icons.CALENDAR);

        sidebar.add(menu, BorderLayout.CENTER);

        // 3. Chân Sidebar: Trường Đại học Điện Lực + Nút Đăng xuất viền mảnh
        JPanel chan = new JPanel(new BorderLayout(0, 10));
        chan.setOpaque(false);
        chan.setBorder(new EmptyBorder(10, 14, 14, 14));

        JLabel lblTruong = UI.nhan("Trường Đại học Điện Lực", Theme.font(Font.PLAIN, 11), new Color(0xC9D7EB));
        chan.add(lblTruong, BorderLayout.NORTH);

        JButton btnDangXuat = new JButton("Đăng xuất") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.muot(g);
                g2.setColor(getModel().isRollover() ? new Color(0x18345B) : new Color(0x0E2442));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.setColor(new Color(0x365777));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnDangXuat.setFont(Theme.BODY_BOLD);
        btnDangXuat.setForeground(Color.WHITE);
        btnDangXuat.setPreferredSize(new Dimension(0, 36));
        btnDangXuat.setContentAreaFilled(false);
        btnDangXuat.setBorderPainted(false);
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.setRolloverEnabled(true);
        btnDangXuat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangXuat.addActionListener(e -> dangXuat());
        chan.add(btnDangXuat, BorderLayout.SOUTH);

        sidebar.add(chan, BorderLayout.SOUTH);
        return sidebar;
    }

    private void themMuc(JPanel menu, String ma, String ten, String icon) {
        MucMenu m = new MucMenu(ten, icon, () -> moTrang(ma));
        cacMuc.put(ma, m);
        tenTrang.put(ma, ten);
        menu.add(m);
        menu.add(Box.createVerticalStrut(4));
    }

    // ======================= THANH TRÊN CÙNG (TOP HEADER) =======================
    private JPanel taoThanhTren() {
        JPanel tren = new JPanel(new BorderLayout());
        tren.setBackground(Color.WHITE);
        tren.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(10, 18, 10, 20)
        ));

        // Trái: nút vuông ≡ + tiêu đề trang hiện tại
        JButton btnMenu = new JButton(Icons.of(Icons.MENU, 18, Theme.TEXT)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.muot(g);
                g2.setColor(getModel().isRollover() ? Theme.ROW_HOVER : Color.WHITE);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.setColor(VIEN_NHE);
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnMenu.setPreferredSize(new Dimension(34, 34));
        btnMenu.setContentAreaFilled(false);
        btnMenu.setBorderPainted(false);
        btnMenu.setFocusPainted(false);
        btnMenu.setRolloverEnabled(true);
        btnMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnMenu.setToolTipText("Ẩn / hiện menu bên trái");
        btnMenu.addActionListener(e -> {
            sidebar.setVisible(!sidebar.isVisible());
            mainPanel.revalidate();
        });

        lblTieuDeTrang = UI.nhan("Tổng quan", Theme.font(Font.BOLD, 18), Theme.TEXT);
        JPanel trai = UI.hang(14, btnMenu, lblTieuDeTrang);
        tren.add(trai, BorderLayout.WEST);

        // Phải: [Tìm kiếm trong Cán bộ] [Tìm]   [Cán bộ quản lý]
        txtTimNhanh = UI.oNhap("Tìm kiếm trong Cán bộ");
        txtTimNhanh.setPreferredSize(new Dimension(210, 34));
        txtTimNhanh.addActionListener(e -> thucHienTimKiem());

        JButton btnTim = new JButton("Tìm") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.muot(g);
                g2.setColor(getModel().isRollover() ? Theme.PRIMARY_DARK : Theme.PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnTim.setFont(Theme.SMALL_BOLD);
        btnTim.setForeground(Color.WHITE);
        btnTim.setPreferredSize(new Dimension(56, 34));
        btnTim.setContentAreaFilled(false);
        btnTim.setBorderPainted(false);
        btnTim.setFocusPainted(false);
        btnTim.setRolloverEnabled(true);
        btnTim.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTim.addActionListener(e -> thucHienTimKiem());

        JPanel cumTim = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        cumTim.setOpaque(false);
        cumTim.add(txtTimNhanh);
        cumTim.add(btnTim);

        // Nút vai trò / tài khoản bên phải
        JButton btnTaiKhoan = new JButton("Cán bộ quản lý") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.muot(g);
                g2.setColor(getModel().isRollover() ? new Color(0xDFEBFA) : new Color(0xEDF3FC));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.setColor(new Color(0xD4E2F7));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnTaiKhoan.setFont(Theme.SMALL_BOLD);
        btnTaiKhoan.setForeground(Theme.PRIMARY_DARK);
        btnTaiKhoan.setPreferredSize(new Dimension(136, 34));
        btnTaiKhoan.setContentAreaFilled(false);
        btnTaiKhoan.setBorderPainted(false);
        btnTaiKhoan.setFocusPainted(false);
        btnTaiKhoan.setRolloverEnabled(true);
        btnTaiKhoan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTaiKhoan.setToolTipText("Tài khoản: " + currentUsername);

        JPopupMenu popup = new JPopupMenu();
        JMenuItem miTen = new JMenuItem("Tài khoản: " + currentUsername, Icons.of(Icons.USER, 16, Theme.PRIMARY));
        miTen.setEnabled(false);
        JMenuItem miDoiMatKhau = new JMenuItem("Đổi mật khẩu", Icons.of(Icons.LOCK, 16, Theme.TEXT_2));
        miDoiMatKhau.addActionListener(e -> HopThoai.doiMatKhau(mainPanel));
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất", Icons.of(Icons.LOGOUT, 16, Theme.DANGER));
        miDangXuat.addActionListener(e -> dangXuat());
        for (JMenuItem mi : new JMenuItem[]{miTen, miDoiMatKhau, miDangXuat}) {
            mi.setFont(Theme.BODY);
            mi.setBorder(new EmptyBorder(8, 12, 8, 24));
            mi.setBackground(Color.WHITE);
            popup.add(mi);
        }
        btnTaiKhoan.addActionListener(e -> popup.show(btnTaiKhoan, 0, btnTaiKhoan.getHeight() + 6));

        JPanel phai = UI.hangPhai(12, cumTim, btnTaiKhoan);
        tren.add(phai, BorderLayout.EAST);
        return tren;
    }

    private void thucHienTimKiem() {
        String tuKhoa = txtTimNhanh.getText().trim();
        moTrang(TRANG_CHU);
        trangchu.locSuKien(tuKhoa);
    }

    private void dangXuat() {
        if (HopThoai.xacNhan(mainPanel, "Đăng xuất", "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Đăng xuất", UI.Kieu.NGUY_HIEM)) {
            Window win = SwingUtilities.getWindowAncestor(mainPanel);
            if (win != null) win.dispose();
            Login.main(new String[]{});
        }
    }

    // ======================= ĐIỀU HƯỚNG TỚI TRANG =======================
    public void moTrang(String ma) {
        cacMuc.forEach((k, m) -> m.setChon(k.equals(ma)));
        cardLayout.show(noiDung, ma);
        if (lblTieuDeTrang != null && tenTrang.containsKey(ma)) {
            lblTieuDeTrang.setText(tenTrang.get(ma));
        }

        if (TRANG_CHU.equals(ma)) {
            trangchu.taiLai();
        } else if (CONG_VIEC.equals(ma)) {
            quanlycongviec.taiLai();
        } else if (NGUOI_THAM_GIA.equals(ma)) {
            quanlynguoithamgia.taiLai();
        } else if (THONG_BAO.equals(ma)) {
            quanlythongbao.taiLai();
        } else if (KE_HOACH.equals(ma)) {
            quanlyKeHoach.taiLai();
        } else if (TAI_LIEU.equals(ma)) {
            quanlytailieusukien.taiLai();
        } else if (BAO_CAO.equals(ma)) {
            lapbaocaothongke.taiLai();
        }
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    /** Một mục trên menu bên trái: bo góc 6px, đổi màu khi hover/chọn */
    private static class MucMenu extends UI.RoundPanel {
        private final JLabel lbl;
        private final String icon;
        private boolean chon;
        private boolean hover;

        MucMenu(String ten, String icon, Runnable onClick) {
            super(new BorderLayout(), 6, SIDEBAR_NEN, null);
            this.icon = icon;
            lbl = new JLabel(ten, Icons.of(icon, 16, Theme.SIDEBAR_TEXT), SwingConstants.LEFT);
            lbl.setFont(Theme.font(Font.PLAIN, 13));
            lbl.setForeground(Theme.SIDEBAR_TEXT);
            lbl.setIconTextGap(12);
            lbl.setBorder(new EmptyBorder(9, 12, 9, 10));
            add(lbl);

            setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onClick.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    veLai();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    veLai();
                }
            });
        }

        void setChon(boolean c) {
            chon = c;
            veLai();
        }

        private void veLai() {
            setNen(chon ? SIDEBAR_ACTIVE : hover ? SIDEBAR_HOVER : SIDEBAR_NEN);
            Color mau = chon ? Color.WHITE : Theme.SIDEBAR_TEXT;
            lbl.setForeground(mau);
            lbl.setFont(Theme.font(chon ? Font.BOLD : Font.PLAIN, 13));
            lbl.setIcon(Icons.of(icon, 16, mau));
        }
    }
}
