package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.api.ApiClient;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Giao diện Tổng quan Cán bộ (thiết kế phẳng sạch sẽ với Chỉ số hoạt động, bảng Sự kiện sắp diễn ra và Việc cần xử lý).
 */
public class Trangchu {

    private static final Color VIEN_NHE = new Color(0xD8E0EB);
    private static final Color NEN_HEADER_BANG = new Color(0xEBF1F6);
    private static final Color NEN_DONG_XANH = new Color(0xEDF4FC);
    private static final Color NEN_NUT_PHU = new Color(0xF4F7FA);
    private static final Color NEN_MUC_VIEC = new Color(0xEEF3F8);
    private static final Color NEN_MUC_VIEC_HOVER = new Color(0xE2EBF4);

    private JPanel mainPanel;

    // 4 thẻ Chỉ số hoạt động
    private final ChiSoCard theTaiKhoan = new ChiSoCard("Tổng tài khoản", Icons.USERS, new Color(0x1565C0));
    private final ChiSoCard theSuKien = new ChiSoCard("Tổng sự kiện", Icons.CALENDAR, new Color(0x7952B3));
    private final ChiSoCard theSapDienRa = new ChiSoCard("Sắp diễn ra", Icons.CLOCK, new Color(0x159B64));
    private final ChiSoCard theThongBao = new ChiSoCard("Thông báo đã đăng", Icons.BELL, new Color(0xD79318));

    // Bảng Sự kiện sắp diễn ra
    private DefaultTableModel modelSapToi;
    private JTable bangSapToi;
    private final List<JsonObject> dsSuKienGoc = new ArrayList<>();

    // Việc cần xử lý
    private JLabel lblTongViec;
    private ViecCanLam viecCongViec, viecThongBao, viecDiemDanh;
    private JLabel lblTrangThaiTai;
    private Consumer<String> onNavigate;
    private String tuKhoaLoc = "";

    public Trangchu() {
        this(null);
        taiLai();
    }

    public Trangchu(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        initUI();
        napDuLieuMacDinh();
    }

    public void setOnNavigate(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(Theme.BG);
        mainPanel.setBorder(new EmptyBorder(18, 22, 10, 22));

        // 1. Phần trên: Tiêu đề "Chỉ số hoạt động" + 4 thẻ + nút "Tải lại"
        JPanel khoiTren = new JPanel();
        khoiTren.setOpaque(false);
        khoiTren.setLayout(new BoxLayout(khoiTren, BoxLayout.Y_AXIS));

        JLabel lblChiSo = UI.nhan("Chỉ số hoạt động", Theme.font(Font.BOLD, 17), Theme.TEXT);
        lblChiSo.setAlignmentX(Component.LEFT_ALIGNMENT);
        khoiTren.add(lblChiSo);
        khoiTren.add(Box.createVerticalStrut(12));

        JPanel hangThe = new JPanel(new GridLayout(1, 4, 14, 0));
        hangThe.setOpaque(false);
        hangThe.setAlignmentX(Component.LEFT_ALIGNMENT);
        hangThe.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        hangThe.setPreferredSize(new Dimension(0, 76));
        hangThe.add(theTaiKhoan);
        hangThe.add(theSuKien);
        hangThe.add(theSapDienRa);
        hangThe.add(theThongBao);
        khoiTren.add(hangThe);
        khoiTren.add(Box.createVerticalStrut(12));

        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        hangNut.setOpaque(false);
        hangNut.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnTaiLai = taoNutPhu("Tải lại");
        btnTaiLai.setPreferredSize(new Dimension(78, 32));
        btnTaiLai.addActionListener(e -> {
            tuKhoaLoc = "";
            taiLai();
        });
        hangNut.add(btnTaiLai);
        khoiTren.add(hangNut);

        mainPanel.add(khoiTren, BorderLayout.NORTH);

        // 2. Phần giữa: Trái (Sự kiện sắp diễn ra) | Phải (Việc cần xử lý)
        JPanel giua = new JPanel(new BorderLayout(16, 0));
        giua.setOpaque(false);

        // --- Cột Trái ---
        UI.RoundPanel panelTrai = new UI.RoundPanel(new BorderLayout(0, 12), 6, Theme.CARD, VIEN_NHE);
        panelTrai.setBorder(new EmptyBorder(16, 16, 14, 16));
        panelTrai.add(UI.nhan("Sự kiện sắp diễn ra", Theme.font(Font.BOLD, 15), Theme.TEXT), BorderLayout.NORTH);

        JPanel hopBang = new JPanel(new BorderLayout(0, 0));
        hopBang.setBackground(Color.WHITE);
        hopBang.setBorder(BorderFactory.createLineBorder(VIEN_NHE, 1));

        modelSapToi = new DefaultTableModel(new String[]{"Sự kiện", "Bắt đầu", "Địa điểm", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bangSapToi = new JTable(modelSapToi);
        bangSapToi.setRowHeight(34);
        bangSapToi.setFont(Theme.BODY);
        bangSapToi.setForeground(Theme.TEXT);
        bangSapToi.setBackground(Color.WHITE);
        bangSapToi.setSelectionBackground(NEN_DONG_XANH);
        bangSapToi.setSelectionForeground(Theme.TEXT);
        bangSapToi.setShowHorizontalLines(true);
        bangSapToi.setShowVerticalLines(false);
        bangSapToi.setGridColor(new Color(0xEAEFF5));
        bangSapToi.setIntercellSpacing(new Dimension(0, 1));
        bangSapToi.setFillsViewportHeight(true);
        bangSapToi.setFocusable(false);

        JTableHeader header = bangSapToi.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setFont(Theme.SMALL_BOLD);
                l.setForeground(Theme.TEXT);
                l.setBackground(NEN_HEADER_BANG);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, c < 3 ? 1 : 0, VIEN_NHE),
                        new EmptyBorder(0, 12, 0, 8)));
                return l;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, false, r, c);
                l.setFont(Theme.SMALL);
                l.setForeground(Theme.TEXT_2);
                l.setBackground(s || r == 0 ? NEN_DONG_XANH : Color.WHITE);
                l.setBorder(new EmptyBorder(0, 12, 0, 8));
                return l;
            }
        };
        for (int i = 0; i < 3; i++) {
            bangSapToi.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        bangSapToi.getColumnModel().getColumn(0).setPreferredWidth(250);
        bangSapToi.getColumnModel().getColumn(1).setPreferredWidth(130);
        bangSapToi.getColumnModel().getColumn(2).setPreferredWidth(160);
        bangSapToi.getColumnModel().getColumn(3).setPreferredWidth(120);

        // Cột Trạng thái dạng pill bo tròn
        bangSapToi.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, r, c) -> {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            p.setBackground(s || r == 0 ? NEN_DONG_XANH : Color.WHITE);
            String tt = v == null ? "" : v.toString();
            p.add(new StatusPill(tt));
            return p;
        });

        JScrollPane spBang = UI.cuon(bangSapToi);
        spBang.getViewport().setBackground(Color.WHITE);
        hopBang.add(spBang, BorderLayout.CENTER);

        JButton btnXemTatCa = taoNutChanBang("Xem tất cả sự kiện");
        btnXemTatCa.addActionListener(e -> moTatCaSuKien());
        hopBang.add(btnXemTatCa, BorderLayout.SOUTH);

        panelTrai.add(hopBang, BorderLayout.CENTER);
        giua.add(panelTrai, BorderLayout.CENTER);

        // --- Cột Phải: Việc cần xử lý ---
        UI.RoundPanel panelPhai = new UI.RoundPanel(new BorderLayout(0, 12), 6, Theme.CARD, VIEN_NHE);
        panelPhai.setPreferredSize(new Dimension(340, 0));
        panelPhai.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel dauPhai = new JPanel();
        dauPhai.setOpaque(false);
        dauPhai.setLayout(new BoxLayout(dauPhai, BoxLayout.Y_AXIS));
        JLabel lblViecTitle = UI.nhan("Việc cần xử lý", Theme.font(Font.BOLD, 15), Theme.TEXT);
        lblViecTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        dauPhai.add(lblViecTitle);
        dauPhai.add(Box.createVerticalStrut(3));
        lblTongViec = UI.nhan("0 việc đang chờ", Theme.font(Font.ITALIC, 12), Theme.MUTED);
        lblTongViec.setAlignmentX(Component.LEFT_ALIGNMENT);
        dauPhai.add(lblTongViec);
        panelPhai.add(dauPhai, BorderLayout.NORTH);

        JPanel dsViec = new JPanel(new GridLayout(3, 1, 0, 10));
        dsViec.setOpaque(false);
        viecCongViec = new ViecCanLam("Công việc cần xử lý",
                () -> dieuHuong("congviec"));
        viecThongBao = new ViecCanLam("Thông báo nháp / chờ",
                () -> dieuHuong("thongbao"));
        viecDiemDanh = new ViecCanLam("Sinh viên chưa điểm danh",
                () -> dieuHuong("nguoithamgia"));
        dsViec.add(viecCongViec);
        dsViec.add(viecThongBao);
        dsViec.add(viecDiemDanh);

        JPanel bocPhai = new JPanel(new BorderLayout());
        bocPhai.setOpaque(false);
        bocPhai.add(dsViec, BorderLayout.NORTH);
        panelPhai.add(bocPhai, BorderLayout.CENTER);

        giua.add(panelPhai, BorderLayout.EAST);
        mainPanel.add(giua, BorderLayout.CENTER);

        // 3. Chân trang: dòng trạng thái tải dữ liệu
        lblTrangThaiTai = UI.nhan("Đã tải dữ liệu", Theme.SMALL, Theme.MUTED);
        mainPanel.add(lblTrangThaiTai, BorderLayout.SOUTH);
    }

    private void dieuHuong(String ma) {
        if (onNavigate != null) onNavigate.accept(ma);
    }

    private void napDuLieuMacDinh() {
        theTaiKhoan.setSo(0);
        theSuKien.setSo(0);
        theSapDienRa.setSo(0);
        theThongBao.setSo(0);
        viecCongViec.setSo(0);
        viecThongBao.setSo(0);
        viecDiemDanh.setSo(0);
        lblTongViec.setText("Đang tải dữ liệu...");
        lblTrangThaiTai.setText("Đang tải dữ liệu...");
        modelSapToi.setRowCount(0);
    }

    public void taiLai() {
        loadDuLieuTuBackend();
    }

    /** Lọc danh sách sự kiện trên bảng theo từ khóa từ thanh tìm kiếm trên cùng. */
    public void locSuKien(String tuKhoa) {
        this.tuKhoaLoc = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        capNhatBangSuKien();
    }

    private void capNhatBangSuKien() {
        modelSapToi.setRowCount(0);
        int dem = 0;
        for (JsonObject s : dsSuKienGoc) {
            String ten = str(s, "tenSuKien");
            String tg = str(s, "thoiGianBatDau");
            String dd = str(s, "diaDiem");
            String tt = str(s, "trangThai");
            if (tt.isEmpty()) tt = "Sắp diễn ra";
            if (!tuKhoaLoc.isEmpty()) {
                String gop = (ten + " " + dd + " " + tt).toLowerCase();
                if (!gop.contains(tuKhoaLoc)) continue;
            }
            modelSapToi.addRow(new Object[]{ten, tg, dd, tt});
            dem++;
        }
        if (!tuKhoaLoc.isEmpty()) {
            lblTrangThaiTai.setText("Tìm thấy " + dem + " sự kiện khớp \"" + tuKhoaLoc + "\"");
        }
    }

    private void loadDuLieuTuBackend() {
        lblTrangThaiTai.setText("Đang tải dữ liệu...");
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    HttpClient client = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(3))
                            .build();

                    HttpRequest req = ApiClient.kemToken(HttpRequest.newBuilder())
                            .uri(URI.create(ApiClient.BASE_URL + "/api/can-bo/tong-quan"))
                            .GET()
                            .timeout(Duration.ofSeconds(4))
                            .build();

                    HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
                    if (res.statusCode() == 200) {
                        JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
                        SwingUtilities.invokeLater(() -> {
                            long tk = o.has("tongTaiKhoan") ? o.get("tongTaiKhoan").getAsLong()
                                    : (o.has("luotDangKy") ? o.get("luotDangKy").getAsLong() : 0);
                            theTaiKhoan.setSo(tk);
                            if (o.has("tongSuKien")) theSuKien.setSo(o.get("tongSuKien").getAsLong());
                            if (o.has("suKienSapDienRa")) theSapDienRa.setSo(o.get("suKienSapDienRa").getAsLong());
                            if (o.has("thongBaoDaDang")) theThongBao.setSo(o.get("thongBaoDaDang").getAsLong());

                            long cv = o.has("congViecCanXuLy") ? o.get("congViecCanXuLy").getAsLong()
                                    : (o.has("congViecQuaHan") ? o.get("congViecQuaHan").getAsLong() : 0);
                            long tb = o.has("thongBaoNhapCho") ? o.get("thongBaoNhapCho").getAsLong()
                                    : (o.has("thongBaoChoDuyet") ? o.get("thongBaoChoDuyet").getAsLong() : 0);
                            long dd = o.has("sinhVienChuaDiemDanh") ? o.get("sinhVienChuaDiemDanh").getAsLong() : 0;

                            viecCongViec.setSo(cv);
                            viecThongBao.setSo(tb);
                            viecDiemDanh.setSo(dd);

                            long tong = cv + tb + dd;
                            lblTongViec.setText(tong == 0 ? "Không có việc nào đang chờ" : tong + " việc đang chờ");

                            dsSuKienGoc.clear();
                            if (o.has("suKienSapToi") && o.get("suKienSapToi").isJsonArray()) {
                                JsonArray arr = o.getAsJsonArray("suKienSapToi");
                                for (JsonElement el : arr) {
                                    dsSuKienGoc.add(el.getAsJsonObject());
                                }
                            }
                            capNhatBangSuKien();
                            if (tuKhoaLoc.isEmpty()) lblTrangThaiTai.setText("Đã tải dữ liệu");
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            lblTongViec.setText("Không tải được dữ liệu");
                            lblTrangThaiTai.setText("Không tải được dữ liệu (HTTP " + res.statusCode() + ")");
                        });
                    }
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        lblTongViec.setText("Không kết nối được máy chủ");
                        lblTrangThaiTai.setText("Không kết nối được máy chủ");
                    });
                }
                return null;
            }
        };
        worker.execute();
    }

    /** Mở hộp thoại hiển thị toàn bộ sự kiện được phân công cho cán bộ. */
    private void moTatCaSuKien() {
        Api.chayNen(mainPanel, () -> Api.get("/api/can-bo/su-kien"), kq -> {
            HopThoai.FormDialog d = new HopThoai.FormDialog(mainPanel, "Tất cả sự kiện được phân công",
                    "Danh sách các sự kiện bạn phụ trách", 780);
            BangDep bang = new BangDep("ID", "Mã", "Tên sự kiện", "Bắt đầu", "Địa điểm", "Đăng ký", "Vai trò", "Trạng thái");
            bang.anCot(0);
            bang.doRongCot(1, 65);
            bang.doRongCot(2, 200);
            bang.doRongCot(3, 125);
            bang.doRongCot(4, 130);
            bang.doRongCot(5, 75);
            bang.doRongCot(6, 110);
            bang.cotNhan(7);

            for (JsonElement el : Api.arr(kq)) {
                JsonObject s = el.getAsJsonObject();
                String tg = Api.s(s, "thoiGianBatDau").replace('T', ' ');
                if (tg.length() > 16) tg = tg.substring(0, 16);
                String dk = Api.n(s, "soDaDangKy") + "/" + Api.n(s, "soLuongToiDa");
                bang.themDong(Api.n(s, "id"), Api.s(s, "maSuKien"), Api.s(s, "tenSuKien"),
                        tg, Api.s(s, "diaDiem"), dk, Api.s(s, "vaiTroPhuTrach"), Api.s(s, "trangThai"));
            }
            JScrollPane sp = bang.trongKhungCuon();
            sp.setPreferredSize(new Dimension(720, 340));
            d.khoi(sp);

            UI.FlatButton btnQL = UI.nut("Điểm danh người tham gia", Icons.USERS, UI.Kieu.NHAT);
            btnQL.addActionListener(e -> {
                d.dispose();
                dieuHuong("nguoithamgia");
            });
            UI.FlatButton btnDong = UI.nut("Đóng", UI.Kieu.CHINH);
            btnDong.addActionListener(e -> d.dispose());
            d.nut(btnQL);
            d.nut(btnDong);
            d.hien();
        });
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    private JButton taoNutPhu(String text) {
        JButton b = new JButton(text) {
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
        b.setFont(Theme.SMALL_BOLD);
        b.setForeground(Theme.TEXT);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton taoNutChanBang(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getModel().isRollover() ? new Color(0xE8EEF5) : NEN_NUT_PHU);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(VIEN_NHE);
                g.fillRect(0, 0, getWidth(), 1);
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.SMALL_BOLD);
        b.setForeground(Theme.TEXT);
        b.setPreferredSize(new Dimension(0, 34));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void $$$setupUI$$$() {
    }

    /** Thẻ chỉ số hoạt động: icon mảnh bên trái (không vòng tròn nền), nhãn mờ ở trên và số to cùng màu icon ở dưới. */
    private static class ChiSoCard extends UI.RoundPanel {
        private final JLabel lblSo;

        ChiSoCard(String tieuDe, String icon, Color mau) {
            super(new BorderLayout(14, 0), 6, Theme.CARD, VIEN_NHE);
            setBorder(new EmptyBorder(14, 18, 14, 16));

            JLabel ic = new JLabel(Icons.of(icon, 24, mau));
            ic.setVerticalAlignment(SwingConstants.CENTER);
            add(ic, BorderLayout.WEST);

            JPanel chu = new JPanel();
            chu.setOpaque(false);
            chu.setLayout(new BoxLayout(chu, BoxLayout.Y_AXIS));
            JLabel lblTen = UI.nhan(tieuDe, Theme.SMALL, Theme.MUTED);
            lblSo = UI.nhan("0", Theme.font(Font.BOLD, 22), mau);
            chu.add(Box.createVerticalGlue());
            chu.add(lblTen);
            chu.add(Box.createVerticalStrut(2));
            chu.add(lblSo);
            chu.add(Box.createVerticalGlue());
            add(chu, BorderLayout.CENTER);
        }

        void setSo(long n) {
            lblSo.setText(String.valueOf(n));
        }
    }

    /** Viên thuốc trạng thái trong bảng Sự kiện sắp diễn ra. */
    private static class StatusPill extends JComponent {
        private final String text;

        StatusPill(String text) {
            this.text = text;
            setFont(Theme.font(Font.BOLD, 11));
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(text) + 20, 22);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (text.isEmpty()) return;
            Graphics2D g2 = Theme.muot(g);
            Color fg = Theme.SUCCESS;
            Color bg = Theme.SUCCESS_SOFT;
            if ("Đã hủy".equals(text)) {
                fg = Theme.DANGER;
                bg = Theme.DANGER_SOFT;
            } else if ("Đã kết thúc".equals(text)) {
                fg = Theme.TEXT_2;
                bg = Theme.GRAY_SOFT;
            }
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.setColor(fg);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 10, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** 1 mục việc cần xử lý dạng thanh xám xanh nhạt bo góc, kèm số lượng trong ngoặc. */
    private static class ViecCanLam extends UI.RoundPanel {
        private final String tenGoc;
        private final JLabel lbl;

        ViecCanLam(String tenGoc, Runnable khiBam) {
            super(new BorderLayout(), 6, NEN_MUC_VIEC, VIEN_NHE);
            this.tenGoc = tenGoc;
            setBorder(new EmptyBorder(12, 14, 12, 14));
            lbl = UI.nhan(tenGoc + " (0)", Theme.BODY_BOLD, Theme.TEXT);
            add(lbl, BorderLayout.CENTER);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (khiBam != null) khiBam.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setNen(NEN_MUC_VIEC_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setNen(NEN_MUC_VIEC);
                }
            });
        }

        void setSo(long n) {
            lbl.setText(tenGoc + " (" + n + ")");
        }
    }
}
