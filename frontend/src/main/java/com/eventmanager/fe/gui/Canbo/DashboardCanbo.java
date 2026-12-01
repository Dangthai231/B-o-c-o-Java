package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.gui.Admin.common.*;
import com.eventmanager.fe.gui.Login.Login;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GIAO DIỆN CHÍNH CÁN BỘ PHỤ TRÁCH SỰ KIỆN:
 * Đồng bộ 100% phong cách hiện đại với Cổng thông tin Sinh viên & Admin (Theme, Icons, UI):
 *
 *  ┌──────────────┬──────────────────────────────────────────────┐
 *  │  LOGO        │  ☰                    [Tìm kiếm]  🔔  CB canbo01 │  <- thanh trên trắng
 *  │  Trang chủ   ├──────────────────────────────────────────────┤
 *  │  Kế hoạch    │                                              │
 *  │  Báo cáo     │        VÙNG NỘI DUNG (CardLayout)            │
 *  │  Tài liệu    │                                              │
 *  │  Công việc   │                                              │
 *  │  Người t.gia │                                              │
 *  │  Thông báo   │                                              │
 *  │  Đăng xuất   │                                              │
 *  └──────────────┴──────────────────────────────────────────────┘
 */
public class DashboardCanbo {

    public static final String TRANG_CHU = "trangchu";
    public static final String KE_HOACH = "kehoach";
    public static final String BAO_CAO = "baocao";
    public static final String TAI_LIEU = "tailieu";
    public static final String CONG_VIEC = "congviec";
    public static final String NGUOI_THAM_GIA = "nguoithamgia";
    public static final String THONG_BAO = "thongbao";

    private final String currentUsername;
    private JPanel mainPanel;
    private JPanel sidebar;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel noiDung = new JPanel(cardLayout);
    private final Map<String, MucMenu> cacMuc = new LinkedHashMap<>();
    private final JLabel lblSoChuong = new JLabel("", SwingConstants.CENTER);

    // Các trang con
    private Trangchu trangchu;
    private QuanlyKeHoach quanlyKeHoach;
    private Lapbaocaothongke lapbaocaothongke;
    private Quanlytailieusukien quanlytailieusukien;
    private Quanlycongviec quanlycongviec;
    private Quanlynguoithamgia quanlynguoithamgia;
    private Quanlythongbao quanlythongbao;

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
        quanlyKeHoach = new QuanlyKeHoach();
        lapbaocaothongke = new Lapbaocaothongke();
        quanlytailieusukien = new Quanlytailieusukien();
        quanlycongviec = new Quanlycongviec(currentUsername);
        quanlynguoithamgia = new Quanlynguoithamgia();
        quanlythongbao = new Quanlythongbao(currentUsername);

        noiDung.setBackground(Theme.BG);
        noiDung.add(trangchu.getMainPanel(), TRANG_CHU);
        noiDung.add(quanlyKeHoach.getMainPanel(), KE_HOACH);
        noiDung.add(lapbaocaothongke.getMainPanel(), BAO_CAO);
        noiDung.add(quanlytailieusukien.getMainPanel(), TAI_LIEU);
        noiDung.add(quanlycongviec.getMainPanel(), CONG_VIEC);
        noiDung.add(quanlynguoithamgia.getMainPanel(), NGUOI_THAM_GIA);
        noiDung.add(quanlythongbao.getMainPanel(), THONG_BAO);

        // 2. Ghép khung: Sidebar bên trái + (Thanh trên + Nội dung) bên phải
        mainPanel.add(taoSidebar(), BorderLayout.WEST);

        JPanel phai = new JPanel(new BorderLayout());
        phai.add(taoThanhTren(), BorderLayout.NORTH);
        phai.add(noiDung, BorderLayout.CENTER);
        mainPanel.add(phai, BorderLayout.CENTER);

        // Mặc định mở Trang chủ
        moTrang(TRANG_CHU);
        capNhatChuong();

        // Tự nới rộng cửa sổ nếu màn hình đủ lớn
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

    // ======================= THANH BÊN TRÁI =======================
    private JPanel taoSidebar() {
        sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(228, 0));

        // 1. Logo
        JPanel logo = new JPanel(new BorderLayout(10, 0));
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.SIDEBAR_LINE),
                new EmptyBorder(18, 14, 18, 8)));
        logo.add(new JLabel(Icons.of(Icons.CAP, 28, Color.WHITE)), BorderLayout.WEST);
        JPanel chuLogo = new JPanel();
        chuLogo.setOpaque(false);
        chuLogo.setLayout(new BoxLayout(chuLogo, BoxLayout.Y_AXIS));
        chuLogo.add(UI.nhan("HỆ THỐNG QUẢN LÝ SỰ KIỆN", Theme.font(Font.BOLD, 11), Color.WHITE));
        chuLogo.add(Box.createVerticalStrut(3));
        chuLogo.add(UI.nhan("Cổng thông tin Cán bộ", Theme.font(Font.PLAIN, 10), Theme.SIDEBAR_TEXT));
        logo.add(chuLogo, BorderLayout.CENTER);
        sidebar.add(logo, BorderLayout.NORTH);

        // 2. Menu
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(14, 12, 12, 12));

        themMuc(menu, TRANG_CHU, "Trang chủ", Icons.HOME);
        themMuc(menu, KE_HOACH, "Kế hoạch sự kiện", Icons.CALENDAR);
        themMuc(menu, BAO_CAO, "Lập báo cáo và thống kê", Icons.CHART);
        themMuc(menu, TAI_LIEU, "Quản lý tài liệu sự kiện", Icons.FILE);
        themMuc(menu, CONG_VIEC, "Quản lý công việc", Icons.LIST);
        themMuc(menu, NGUOI_THAM_GIA, "Quản lý người tham gia", Icons.USERS);
        themMuc(menu, THONG_BAO, "Quản lý thông báo", Icons.BELL);

        sidebar.add(menu, BorderLayout.CENTER);

        // 3. Chân Sidebar: Đăng xuất + Đại học Điện lực
        JPanel chan = new JPanel(new BorderLayout(0, 10));
        chan.setOpaque(false);
        chan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.SIDEBAR_LINE),
                new EmptyBorder(10, 12, 14, 12)));
        chan.add(new MucMenu("Đăng xuất", Icons.LOGOUT, this::dangXuat), BorderLayout.NORTH);

        JPanel chuChan = new JPanel(new BorderLayout(8, 0));
        chuChan.setOpaque(false);
        chuChan.add(new JLabel(Icons.of(Icons.CAP, 20, Theme.SIDEBAR_TEXT)), BorderLayout.WEST);
        JPanel dongChu = new JPanel();
        dongChu.setOpaque(false);
        dongChu.setLayout(new BoxLayout(dongChu, BoxLayout.Y_AXIS));
        dongChu.add(UI.nhan("Đại học Điện lực", Theme.font(Font.PLAIN, 11), Color.WHITE));
        dongChu.add(UI.nhan("Liên Chi đoàn Công nghệ thông tin", Theme.font(Font.PLAIN, 9), Theme.SIDEBAR_TEXT));
        chuChan.add(dongChu, BorderLayout.CENTER);
        chan.add(chuChan, BorderLayout.SOUTH);
        sidebar.add(chan, BorderLayout.SOUTH);

        return sidebar;
    }

    private void themMuc(JPanel menu, String ma, String ten, String icon) {
        MucMenu m = new MucMenu(ten, icon, () -> moTrang(ma));
        cacMuc.put(ma, m);
        menu.add(m);
        menu.add(Box.createVerticalStrut(4));
    }

    // ======================= THANH TRÊN CÙNG =======================
    private JPanel taoThanhTren() {
        JPanel tren = new JPanel(new BorderLayout());
        tren.setBackground(Color.WHITE);
        tren.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                new EmptyBorder(10, 18, 10, 22)));

        JLabel hamburger = new JLabel(Icons.of(Icons.MENU, 22, Theme.TEXT));
        hamburger.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        hamburger.setToolTipText("Ẩn / hiện menu bên trái");
        hamburger.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                sidebar.setVisible(!sidebar.isVisible());
                mainPanel.revalidate();
            }
        });
        tren.add(hamburger, BorderLayout.WEST);

        // Tìm sự kiện / người tham gia nhanh rồi nhấn Enter
        UI.TextFieldDep timNhanh = UI.oTimKiem("Tìm sự kiện rồi nhấn Enter...");
        timNhanh.setPreferredSize(new Dimension(280, 36));
        timNhanh.addActionListener(e -> {
            String tuKhoa = timNhanh.getText().trim();
            moTrang(TRANG_CHU);
            trangchu.locSuKien(tuKhoa);
        });

        String initials = UI.vietTat(currentUsername);
        if (initials.isEmpty()) initials = "CB";
        JLabel lblAvatar = new JLabel(currentUsername, UI.avatar(initials, 34, Theme.SIDEBAR), SwingConstants.LEFT);
        lblAvatar.setFont(Theme.BODY_BOLD);
        lblAvatar.setForeground(Theme.TEXT);
        lblAvatar.setIconTextGap(10);

        JPanel khoiTk = UI.hang(8, lblAvatar, new JLabel(Icons.of(Icons.CHEVRON_DOWN, 16, Theme.TEXT_2)));
        khoiTk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPopupMenu popup = new JPopupMenu();
        JMenuItem miDoiMatKhau = new JMenuItem("Đổi mật khẩu", Icons.of(Icons.LOCK, 16, Theme.TEXT_2));
        miDoiMatKhau.addActionListener(e -> HopThoai.doiMatKhau(mainPanel));
        JMenuItem miDangXuat = new JMenuItem("Đăng xuất", Icons.of(Icons.LOGOUT, 16, Theme.DANGER));
        miDangXuat.addActionListener(e -> dangXuat());
        for (JMenuItem mi : new JMenuItem[]{miDoiMatKhau, miDangXuat}) {
            mi.setFont(Theme.BODY);
            mi.setBorder(new EmptyBorder(8, 12, 8, 24));
            mi.setBackground(Color.WHITE);
            popup.add(mi);
        }
        khoiTk.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                popup.show(khoiTk, 0, khoiTk.getHeight() + 6);
            }
        });

        tren.add(UI.hangPhai(16, timNhanh, taoChuong(), khoiTk), BorderLayout.EAST);
        return tren;
    }

    /** Chuông thông báo + chấm đỏ đếm số việc cần xử lý (giống DashboardHocSinh). */
    private JComponent taoChuong() {
        JPanel chuong = new JPanel(null) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(36, 36);
            }
        };
        chuong.setOpaque(false);
        JLabel icon = new JLabel(Icons.of(Icons.BELL, 22, Theme.TEXT));
        icon.setBounds(6, 7, 24, 24);
        lblSoChuong.setFont(Theme.font(Font.BOLD, 9));
        lblSoChuong.setForeground(Color.WHITE);
        lblSoChuong.setOpaque(false);
        lblSoChuong.setBounds(19, 2, 16, 16);
        lblSoChuong.setUI(new javax.swing.plaf.basic.BasicLabelUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                if (!lblSoChuong.getText().isEmpty()) {
                    Graphics2D g2 = Theme.muot(g);
                    g2.setColor(Theme.DANGER);
                    g2.fillOval(0, 0, c.getWidth(), c.getHeight());
                    g2.dispose();
                }
                super.paint(g, c);
            }
        });
        chuong.add(lblSoChuong);
        chuong.add(icon);
        chuong.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chuong.setToolTipText("Thông báo");
        chuong.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                moTrang(THONG_BAO);
            }
        });
        return chuong;
    }

    /** Cập nhật số lượng việc/thông báo cần chú ý trên chuông. */
    public void capNhatChuong() {
        new SwingWorker<Long, Void>() {
            @Override
            protected Long doInBackground() throws Exception {
                JsonObject o = Api.obj(Api.get("/api/can-bo/tong-quan"));
                return Api.n(o, "tongViecCanXuLy");
            }

            @Override
            protected void done() {
                try {
                    long n = get();
                    lblSoChuong.setText(n <= 0 ? "" : n > 9 ? "9+" : String.valueOf(n));
                    lblSoChuong.repaint();
                } catch (Exception ignored) {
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

    // ======================= ĐIỀU HƯỚNG TỚI TRANG =======================
    public void moTrang(String ma) {
        cacMuc.forEach((k, m) -> m.setChon(k.equals(ma)));
        cardLayout.show(noiDung, ma);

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
        capNhatChuong();
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    /** Một mục trên menu bên trái: bo góc 10px, đổi màu khi hover/chọn (giống DashboardHocSinh). */
    private static class MucMenu extends UI.RoundPanel {
        private final JLabel lbl;
        private final String icon;
        private boolean chon;
        private boolean hover;

        MucMenu(String ten, String icon, Runnable onClick) {
            super(new BorderLayout(), 10, Theme.SIDEBAR, null);
            this.icon = icon;
            lbl = new JLabel(ten, Icons.of(icon, 18, Theme.SIDEBAR_TEXT), SwingConstants.LEFT);
            lbl.setFont(Theme.font(Font.PLAIN, 13));
            lbl.setForeground(Theme.SIDEBAR_TEXT);
            lbl.setIconTextGap(12);
            lbl.setBorder(new EmptyBorder(10, 12, 10, 10));
            add(lbl);

            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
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
            setNen(chon ? Theme.SIDEBAR_ACTIVE : hover ? Theme.SIDEBAR_HOVER : Theme.SIDEBAR);
            Color mau = chon ? Color.WHITE : Theme.SIDEBAR_TEXT;
            lbl.setForeground(mau);
            lbl.setFont(Theme.font(chon ? Font.BOLD : Font.PLAIN, 13));
            lbl.setIcon(Icons.of(icon, 18, mau));
        }
    }
}
