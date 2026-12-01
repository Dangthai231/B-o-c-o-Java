package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.ApiClient;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Giao diện Trang chủ Cán bộ (đồng bộ 100% thiết kế hiện đại với TrangChuSinhVien & TongQuanPanel).
 */
public class Trangchu {

    private JPanel mainPanel;
    // 4 thẻ thống kê dùng UI.StatCard giống Sinh viên & Admin
    private final UI.StatCard theTk = new UI.StatCard("Lượt đăng ký", Icons.USERS, Theme.PRIMARY, Theme.PRIMARY_SOFT);
    private final UI.StatCard theSk = new UI.StatCard("Sự kiện được giao", Icons.CALENDAR, Theme.PURPLE, Theme.PURPLE_SOFT);
    private final UI.StatCard theSap = new UI.StatCard("Sắp diễn ra", Icons.CLOCK, Theme.SUCCESS, Theme.SUCCESS_SOFT);
    private final UI.StatCard theTb = new UI.StatCard("Thông báo nhận được", Icons.BELL, Theme.WARNING, Theme.WARNING_SOFT);

    private final BangDep bangSapToi = new BangDep("id", "Sự kiện", "Bắt đầu", "Đăng ký");
    private final List<JsonObject> dsSuKienGoc = new ArrayList<>();
    private String tuKhoaLoc = "";
    private ViecCanLam viecKeHoach, viecThongBao, viecYeuCau;
    private JLabel lblTongViec;
    private Consumer<String> onNavigate;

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
        mainPanel = new JPanel(new BorderLayout(0, 18));
        mainPanel.setBackground(Theme.BG);
        mainPanel.setBorder(new EmptyBorder(20, 24, 24, 24));

        // 1. Tiêu đề trang
        String ngay = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        mainPanel.add(UI.tieuDeTrang("Tổng quan", "Hôm nay " + ngay + ". Tình hình hoạt động của Liên chi đoàn"), BorderLayout.NORTH);

        JPanel giua = new JPanel(new BorderLayout(0, 18));
        giua.setOpaque(false);

        // 2. Hàng 4 thẻ thống kê (StatCards)
        JPanel hangThe = new JPanel(new GridLayout(1, 4, 16, 0));
        hangThe.setOpaque(false);
        hangThe.setPreferredSize(new Dimension(0, 102));
        hangThe.add(theTk);
        hangThe.add(theSk);
        hangThe.add(theSap);
        hangThe.add(theTb);
        giua.add(hangThe, BorderLayout.NORTH);

        // 3. Vùng dưới: 2 cột (Trái: Sự kiện sắp diễn ra | Phải: Việc cần xử lý)
        JPanel duoi = new JPanel(new BorderLayout(18, 0));
        duoi.setOpaque(false);

        // --- Cột Trái: Sự kiện sắp diễn ra ---
        UI.RoundPanel trai = UI.card(new BorderLayout(0, 12), 18);
        JPanel dauTrai = new JPanel(new BorderLayout());
        dauTrai.setOpaque(false);
        dauTrai.add(UI.nhan("Sự kiện sắp diễn ra", Theme.H2, Theme.TEXT), BorderLayout.WEST);

        UI.FlatButton xemHet = UI.nut("Xem tất cả", Icons.CHEVRON_RIGHT, UI.Kieu.NHAT);
        xemHet.setHorizontalTextPosition(SwingConstants.LEFT);
        xemHet.addActionListener(e -> {
            if (onNavigate != null) onNavigate.accept(DashboardCanbo.NGUOI_THAM_GIA);
        });
        dauTrai.add(xemHet, BorderLayout.EAST);
        trai.add(dauTrai, BorderLayout.NORTH);

        bangSapToi.anCot(0);
        bangSapToi.cotHaiDong(1);
        bangSapToi.doRongCot(1, 280);
        bangSapToi.doRongCot(2, 130);
        bangSapToi.doRongCot(3, 140);
        bangSapToi.getColumnModel().getColumn(3).setCellRenderer((t, v, s, f, r, c) -> {
            String[] p = (v == null ? "0/1" : v.toString()).split("/");
            double daDk = 0, toiDa = 1;
            try {
                daDk = Double.parseDouble(p[0].trim());
                toiDa = Math.max(1, Double.parseDouble(p[1].trim()));
            } catch (Exception ignored) {}
            JPanel o = new JPanel(new BorderLayout(0, 4));
            o.setBorder(new EmptyBorder(8, 14, 8, 14));
            o.setBackground(bangSapToi.nenDong(r, s));
            o.add(UI.nhan((int) daDk + " / " + (int) toiDa, Theme.SMALL_BOLD, Theme.TEXT_2), BorderLayout.NORTH);
            o.add(UI.thanhTienDo(daDk / toiDa, Theme.PRIMARY), BorderLayout.CENTER);
            return o;
        });
        trai.add(bangSapToi.trongKhungCuon(), BorderLayout.CENTER);
        duoi.add(trai, BorderLayout.CENTER);

        // --- Cột Phải: Việc cần xử lý ---
        UI.RoundPanel phai = UI.card(new BorderLayout(0, 12), 18);
        phai.setPreferredSize(new Dimension(330, 0));

        JPanel dauPhai = new JPanel(new GridLayout(2, 1, 0, 2));
        dauPhai.setOpaque(false);
        dauPhai.add(UI.nhan("Việc cần xử lý", Theme.H2, Theme.TEXT));
        lblTongViec = UI.nhan("Đang tải dữ liệu...", Theme.SMALL, Theme.MUTED);
        dauPhai.add(lblTongViec);
        phai.add(dauPhai, BorderLayout.NORTH);

        JPanel ds = new JPanel(new GridLayout(3, 1, 0, 10));
        ds.setOpaque(false);

        viecKeHoach = new ViecCanLam("Kế hoạch của tôi chờ duyệt", Icons.FILE, Theme.WARNING, Theme.WARNING_SOFT,
                () -> { if (onNavigate != null) onNavigate.accept(DashboardCanbo.KE_HOACH); });
        viecThongBao = new ViecCanLam("Thông báo của tôi chờ duyệt", Icons.BELL, Theme.PRIMARY, Theme.PRIMARY_SOFT,
                () -> { if (onNavigate != null) onNavigate.accept(DashboardCanbo.THONG_BAO); });
        viecYeuCau = new ViecCanLam("Công việc quá hạn", Icons.CLOCK, Theme.PURPLE, Theme.PURPLE_SOFT,
                () -> { if (onNavigate != null) onNavigate.accept(DashboardCanbo.CONG_VIEC); });

        ds.add(viecKeHoach);
        ds.add(viecThongBao);
        ds.add(viecYeuCau);

        JPanel boc = new JPanel(new BorderLayout());
        boc.setOpaque(false);
        boc.add(ds, BorderLayout.NORTH);
        phai.add(boc, BorderLayout.CENTER);

        duoi.add(phai, BorderLayout.EAST);
        giua.add(duoi, BorderLayout.CENTER);
        mainPanel.add(giua, BorderLayout.CENTER);
    }

    private void napDuLieuMacDinh() {
        theTk.setSo(0);
        theSk.setSo(0);
        theSap.setSo(0);
        theTb.setSo(0);
        viecKeHoach.setSo(0);
        viecThongBao.setSo(0);
        viecYeuCau.setSo(0);
        lblTongViec.setText("Đang tải dữ liệu...");
        bangSapToi.xoaHet();
    }

    public void taiLai() {
        tuKhoaLoc = "";
        loadDuLieuTuBackend();
    }

    /** Lọc bảng sự kiện sắp diễn ra theo từ khóa từ thanh tìm kiếm trên cùng. */
    public void locSuKien(String tuKhoa) {
        this.tuKhoaLoc = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        capNhatBang();
    }

    private void capNhatBang() {
        bangSapToi.xoaHet();
        for (JsonObject s : dsSuKienGoc) {
            long id = s.has("id") ? s.get("id").getAsLong() : 0;
            String ten = s.has("tenSuKien") ? s.get("tenSuKien").getAsString() : "";
            String dd = s.has("diaDiem") ? s.get("diaDiem").getAsString() : "";
            String tg = s.has("thoiGianBatDau") ? s.get("thoiGianBatDau").getAsString() : "";
            long dk = s.has("soDangKy") ? s.get("soDangKy").getAsLong() : 0;
            long td = s.has("soLuongToiDa") ? s.get("soLuongToiDa").getAsLong() : 1;
            if (!tuKhoaLoc.isEmpty() && !(ten + " " + dd).toLowerCase().contains(tuKhoaLoc)) continue;
            bangSapToi.themDong(id, ten + "\n" + dd, tg, dk + " / " + td);
        }
    }

    private void loadDuLieuTuBackend() {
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
                            if (o.has("luotDangKy")) theTk.setSo(o.get("luotDangKy").getAsLong());
                            if (o.has("tongSuKien")) theSk.setSo(o.get("tongSuKien").getAsLong());
                            if (o.has("suKienSapDienRa")) theSap.setSo(o.get("suKienSapDienRa").getAsLong());
                            if (o.has("thongBaoDaDang")) theTb.setSo(o.get("thongBaoDaDang").getAsLong());

                            if (o.has("keHoachChoDuyet")) viecKeHoach.setSo(o.get("keHoachChoDuyet").getAsLong());
                            if (o.has("thongBaoChoDuyet")) viecThongBao.setSo(o.get("thongBaoChoDuyet").getAsLong());
                            if (o.has("congViecQuaHan")) viecYeuCau.setSo(o.get("congViecQuaHan").getAsLong());

                            long tong = o.has("tongViecCanXuLy") ? o.get("tongViecCanXuLy").getAsLong() : 0;
                            lblTongViec.setText(tong == 0 ? "Không có việc nào đang chờ" : tong + " việc đang chờ bạn xử lý");

                            dsSuKienGoc.clear();
                            if (o.has("suKienSapToi") && o.get("suKienSapToi").isJsonArray()) {
                                JsonArray arr = o.getAsJsonArray("suKienSapToi");
                                for (JsonElement el : arr) {
                                    dsSuKienGoc.add(el.getAsJsonObject());
                                }
                            }
                            capNhatBang();
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> lblTongViec.setText("Không tải được dữ liệu (HTTP " + res.statusCode() + ")"));
                    }
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> lblTongViec.setText("Không kết nối được máy chủ"));
                }
                return null;
            }
        };
        worker.execute();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void $$$setupUI$$$() {
    }

    /** 1 dòng "việc cần làm": icon vector + tên + số lượng */
    private static class ViecCanLam extends UI.RoundPanel {
        private final JLabel so = UI.nhan("0", Theme.font(Font.BOLD, 20), Theme.TEXT);

        ViecCanLam(String ten, String icon, Color mau, Color nen, Runnable khiBam) {
            super(new BorderLayout(12, 0), 12, Theme.TABLE_HEAD, Theme.BORDER);
            setBorder(new EmptyBorder(14, 14, 14, 14));

            JComponent tron = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.muot(g);
                    g2.setColor(nen);
                    g2.fillRoundRect(0, 0, 40, 40, 12, 12);
                    g2.dispose();
                    Icons.of(icon, 20, mau).paintIcon(this, g, 10, 10);
                }
            };
            tron.setPreferredSize(new Dimension(40, 40));
            add(tron, BorderLayout.WEST);

            JPanel chu = new JPanel(new GridLayout(2, 1));
            chu.setOpaque(false);
            chu.add(UI.nhan(ten, Theme.BODY_BOLD, Theme.TEXT));
            chu.add(UI.nhan("Bấm để xử lý", Theme.SMALL, Theme.MUTED));
            add(chu, BorderLayout.CENTER);

            add(so, BorderLayout.EAST);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (khiBam != null) khiBam.run();
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setNen(Theme.ROW_HOVER);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setNen(Theme.TABLE_HEAD);
                }
            });
        }

        void setSo(long n) {
            so.setText(String.valueOf(n));
            so.setForeground(n > 0 ? Theme.DANGER : Theme.MUTED);
        }
    }
}
