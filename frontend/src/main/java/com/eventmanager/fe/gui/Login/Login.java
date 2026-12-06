package com.eventmanager.fe.gui.Login;

import com.eventmanager.fe.gui.Admin.DashboardAdmin;
import com.eventmanager.fe.gui.Canbo.DashboardCanbo;
import com.eventmanager.fe.gui.HocSinh.DashboardHocSinh;
import com.google.gson.JsonObject;
import com.eventmanager.fe.api.ApiClient;
import com.google.gson.JsonElement;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Login {
    private JPanel mainPanel;
    private JTextField txtTenDangNhap;
    private JPasswordField txtMatKhau;
    private JCheckBox chkHienThiMatKhau;
    private JButton btnDangNhap;
    private JLabel lblThongBaoLoi;

    public Login() {
        initUI();
    }

    private void initUI() {
        // Outer panel with light background and padding
        mainPanel = new JPanel(new BorderLayout());
        Color outerBg = new Color(240, 242, 245);
        mainPanel.setBackground(outerBg);
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Center card container
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(new CompoundBorder(
                new LineBorder(new Color(225, 230, 238), 1),
                new EmptyBorder(35, 40, 30, 40)
        ));

        // 0. Logo BCH Liên chi đoàn CNS
        JComponent logo = taoLogo(120);
        if (logo != null) {
            logo.setAlignmentX(Component.CENTER_ALIGNMENT);
            cardPanel.add(logo);
            cardPanel.add(Box.createVerticalStrut(14));
        }

        // 1. Title "ĐĂNG NHẬP"
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(16, 42, 67)); // Dark Navy
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblTitle);
        cardPanel.add(Box.createVerticalStrut(6));

        // 2. Subtitle "Hệ thống Quản lý Sự kiện"
        JLabel lblSubtitle = new JLabel("Hệ thống Quản lý Sự kiện");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(98, 125, 152));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblSubtitle);
        cardPanel.add(Box.createVerticalStrut(30));

        // 3. Label "Tài khoản:"
        JLabel lblUser = new JLabel("Tài khoản:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUser.setForeground(new Color(36, 59, 83));
        lblUser.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel pnlUserLbl = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlUserLbl.setBackground(Color.WHITE);
        pnlUserLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        pnlUserLbl.add(lblUser);
        cardPanel.add(pnlUserLbl);
        cardPanel.add(Box.createVerticalStrut(6));

        // 4. Input "txtTenDangNhap" with active blue border
        txtTenDangNhap = new JTextField();
        txtTenDangNhap.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtTenDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtTenDangNhap.setPreferredSize(new Dimension(320, 36));
        txtTenDangNhap.setBorder(new CompoundBorder(
                new LineBorder(new Color(25, 118, 210), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        cardPanel.add(txtTenDangNhap);
        cardPanel.add(Box.createVerticalStrut(16));

        // 5. Label "Mật khẩu:"
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPass.setForeground(new Color(36, 59, 83));
        JPanel pnlPassLbl = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlPassLbl.setBackground(Color.WHITE);
        pnlPassLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        pnlPassLbl.add(lblPass);
        cardPanel.add(pnlPassLbl);
        cardPanel.add(Box.createVerticalStrut(6));

        // 6. Input "txtMatKhau"
        txtMatKhau = new JPasswordField();
        txtMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMatKhau.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtMatKhau.setPreferredSize(new Dimension(320, 36));
        txtMatKhau.setBorder(new CompoundBorder(
                new LineBorder(new Color(205, 210, 220), 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        cardPanel.add(txtMatKhau);
        cardPanel.add(Box.createVerticalStrut(10));

        // 7. Checkbox "Hiển thị mật khẩu"
        chkHienThiMatKhau = new JCheckBox("Hiển thị mật khẩu");
        chkHienThiMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkHienThiMatKhau.setForeground(new Color(72, 101, 129));
        chkHienThiMatKhau.setBackground(Color.WHITE);
        chkHienThiMatKhau.setFocusPainted(false);
        JPanel pnlChk = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlChk.setBackground(Color.WHITE);
        pnlChk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        pnlChk.add(chkHienThiMatKhau);
        cardPanel.add(pnlChk);
        cardPanel.add(Box.createVerticalStrut(8));

        // Toggle Password Visibility
        chkHienThiMatKhau.addActionListener(e -> {
            if (chkHienThiMatKhau.isSelected()) {
                txtMatKhau.setEchoChar((char) 0);
            } else {
                txtMatKhau.setEchoChar('•');
            }
        });

        // 8. Error/Status Label
        lblThongBaoLoi = new JLabel(" ");
        lblThongBaoLoi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblThongBaoLoi.setForeground(new Color(211, 47, 47));
        lblThongBaoLoi.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblThongBaoLoi);
        cardPanel.add(Box.createVerticalStrut(10));

        // 9. Button "ĐĂNG NHẬP"
        btnDangNhap = new JButton("ĐĂNG NHẬP");
        btnDangNhap.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDangNhap.setForeground(Color.WHITE);
        Color btnBlue = new Color(37, 99, 235);
        Color btnBlueHover = new Color(29, 78, 216);
        btnDangNhap.setBackground(btnBlue);
        // Giao diện Windows bỏ qua setBackground của JButton -> tự tô nền, nếu không chữ trắng trên nền trắng
        btnDangNhap.setContentAreaFilled(false);
        btnDangNhap.setOpaque(true);
        btnDangNhap.setFocusPainted(false);
        btnDangNhap.setBorder(new EmptyBorder(10, 0, 10, 0));
        btnDangNhap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnDangNhap.setAlignmentX(Component.CENTER_ALIGNMENT); // cùng căn lề với ô nhập -> nút rộng hết chiều ngang
        btnDangNhap.setPreferredSize(new Dimension(320, 44));
        btnDangNhap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnDangNhap.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnDangNhap.setBackground(btnBlueHover);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnDangNhap.setBackground(btnBlue);
            }
        });

        cardPanel.add(btnDangNhap);

        // Spacer to push footer to bottom
        cardPanel.add(Box.createVerticalGlue());
        cardPanel.add(Box.createVerticalStrut(25));

        // 10. Footer "Hệ thống Quản lý Sự kiện • Phiên bản 1.0"
        JLabel lblFooter = new JLabel("Hệ thống Quản lý Sự kiện • Phiên bản 1.0");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(159, 179, 200));
        lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(lblFooter);

        mainPanel.add(cardPanel, BorderLayout.CENTER);

        // Actions
        btnDangNhap.addActionListener(e -> xuLyDangNhap());

        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    xuLyDangNhap();
                }
            }
        };
        txtTenDangNhap.addKeyListener(enterKey);
        txtMatKhau.addKeyListener(enterKey);
    }

    /** Logo BCH (resources/images/logo_bch.png), vẽ co giãn mượt theo độ phân giải màn hình. Thiếu file thì bỏ qua. */
    private static JComponent taoLogo(int kichThuoc) {
        java.net.URL url = Login.class.getResource("/images/logo_bch.png");
        if (url == null) return null;
        Image anh = new ImageIcon(url).getImage();
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int x = (getWidth() - kichThuoc) / 2;
                g2.drawImage(anh, x, 0, kichThuoc, kichThuoc, this);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(kichThuoc, kichThuoc);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, kichThuoc));
        c.setToolTipText("BCH Liên chi đoàn CNS - Trường Đại học Điện lực");
        return c;
    }

    private void xuLyDangNhap() {
        String username = txtTenDangNhap.getText().trim();
        String password = new String(txtMatKhau.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblThongBaoLoi.setText("Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        lblThongBaoLoi.setText("Đang đăng nhập...");
        lblThongBaoLoi.setForeground(new Color(37, 99, 235));

        thucHienDangNhap(username, password);
    }

    /** Gọi POST /api/auth/login qua ApiClient (BASE_URL, timeout dùng chung). Sai / bị khóa: hiện câu "message" của backend. */
    private void thucHienDangNhap(String username, String password) {
        com.eventmanager.fe.api.Api.chayNgam(() -> {
            ApiClient.setToken(null); // không gửi token của phiên trước
            JsonObject body = new JsonObject();
            body.addProperty("tenDangNhap", username);
            body.addProperty("matKhau", password);
            JsonElement kq = ApiClient.post("/api/auth/login", body);
            if (kq == null || !kq.isJsonObject()) throw new ApiClient.ApiException("Phản hồi máy chủ không hợp lệ");
            return kq.getAsJsonObject();
        }, result -> {
            lblThongBaoLoi.setForeground(new Color(211, 47, 47));
            try {
                // Lưu token: mọi request sau đó tự gửi kèm, backend dựa vào token để phân quyền
                ApiClient.setToken(result.has("token") ? result.get("token").getAsString() : null);
                moTrangChuTheoVaiTro(result.get("vaiTro").getAsString(), result.get("tenDangNhap").getAsString());
            } catch (RuntimeException ex) {
                lblThongBaoLoi.setText("Lỗi xử lý phản hồi máy chủ!");
            }
        }, thongBao -> {
            lblThongBaoLoi.setForeground(new Color(211, 47, 47));
            lblThongBaoLoi.setText(thongBao); // sai mật khẩu / bị khóa: câu "message" của backend
        });
    }

    private void moTrangChuTheoVaiTro(String vaiTro, String username) {
        JFrame loginFrame = (JFrame) SwingUtilities.getWindowAncestor(mainPanel);
        if (loginFrame != null) {
            loginFrame.dispose();
        }

        JFrame dashboardFrame = new JFrame();
        switch (vaiTro) {
            case "ADMIN":
                dashboardFrame.setTitle("Dashboard - Quản trị viên");
                dashboardFrame.setContentPane(new DashboardAdmin(username).getMainPanel());
                break;
            case "CAN_BO":
                dashboardFrame.setTitle("Cán Bộ - Quản lý sự kiện");
                dashboardFrame.setContentPane(new DashboardCanbo(username).getMainPanel());
                break;
            case "HOC_SINH":
                dashboardFrame.setTitle("Sinh viên - Sự kiện Liên Chi đoàn CNTT");
                dashboardFrame.setContentPane(new DashboardHocSinh(username).getMainPanel());
                break;
            default:
                JOptionPane.showMessageDialog(null, "Vai trò không hợp lệ!");
                return;
        }

        dashboardFrame.setSize(1220, 740);
        dashboardFrame.setLocationRelativeTo(null);
        dashboardFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        dashboardFrame.setVisible(true);
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    /** Dùng chung cho Dashboard Cán bộ và Sinh viên: hỏi xác nhận, đóng cửa sổ hiện tại, mở lại màn hình đăng nhập. */
    public static void dangXuat(Component tu) {
        if (com.eventmanager.fe.gui.Admin.common.HopThoai.xacNhan(tu, "Đăng xuất", "Bạn có chắc muốn đăng xuất khỏi hệ thống?",
                "Đăng xuất", com.eventmanager.fe.gui.Admin.common.UI.Kieu.NGUY_HIEM)) {
            Window win = SwingUtilities.getWindowAncestor(tu);
            if (win != null) win.dispose();
            main(new String[]{});
        }
    }

    public static void main(String[] args) {
        // Mở màn hình đăng nhập (kể cả sau khi Đăng xuất) thì bỏ token cũ
        com.eventmanager.fe.api.ApiClient.setToken(null);
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            JFrame frame = new JFrame("Đăng nhập hệ thống");
            Login login = new Login();
            frame.setContentPane(login.getMainPanel());
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(460, 700);
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
