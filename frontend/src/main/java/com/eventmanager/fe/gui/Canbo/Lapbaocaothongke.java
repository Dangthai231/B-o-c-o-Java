package com.eventmanager.fe.gui.Canbo;

import com.eventmanager.fe.api.ApiClient;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Lập báo cáo & thống kê (đồng bộ 100% giao diện hiện đại Theme / UI / Card / StatCard).
 */
public class Lapbaocaothongke {
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private JPanel mainPanel;
    private JLabel lblCapNhat;
    private JCheckBox chkLocNgay;
    private UI.TextFieldDep txtTuNgay;
    private UI.TextFieldDep txtDenNgay;

    private UI.StatCard cardTongSuKien, cardDangDienRa, cardDaThamDu, cardTyLe;
    private JLabel lblHoanThanhVal, lblDaHuyVal, lblTongThamGiaVal;

    private BarChartPanel chartPanel;
    private final int[] monthlyData = new int[12];

    public Lapbaocaothongke() {
        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(Theme.BG);
        mainPanel.setBorder(new EmptyBorder(20, 24, 22, 24));

        // 1. Header tiêu đề + nút Làm mới
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(UI.tieuDeTrang("Lập báo cáo & Thống kê",
                "Tổng hợp tình hình tổ chức sự kiện được phân công và tỷ lệ sinh viên tham dự"), BorderLayout.WEST);

        UI.FlatButton btnLamMoi = UI.nut("Làm mới", Icons.REFRESH, UI.Kieu.VIEN);
        btnLamMoi.addActionListener(e -> loadBaoCaoData());
        JPanel nutPhai = new JPanel(new GridBagLayout());
        nutPhai.setOpaque(false);
        nutPhai.add(btnLamMoi);
        header.add(nutPhai, BorderLayout.EAST);
        mainPanel.add(header, BorderLayout.NORTH);

        // 2. Vùng chính
        JPanel than = new JPanel(new BorderLayout(0, 14));
        than.setOpaque(false);

        // Khối thẻ KPI: 4 thẻ chính + hàng phụ 3 chỉ số chi tiết
        JPanel khoiKpi = new JPanel(new BorderLayout(0, 12));
        khoiKpi.setOpaque(false);

        JPanel hangChinh = new JPanel(new GridLayout(1, 4, 16, 0));
        hangChinh.setOpaque(false);
        hangChinh.setPreferredSize(new Dimension(0, 88));
        cardTongSuKien = new UI.StatCard("Tổng sự kiện", Icons.CALENDAR, Theme.PRIMARY, Theme.PRIMARY_SOFT);
        cardDangDienRa = new UI.StatCard("Đang diễn ra", Icons.CLOCK, Theme.PURPLE, Theme.PURPLE_SOFT);
        cardDaThamDu = new UI.StatCard("Đã tham dự", Icons.CHECK_CIRCLE, Theme.SUCCESS, Theme.SUCCESS_SOFT);
        cardTyLe = new UI.StatCard("Tỷ lệ tham dự", Icons.CHART, Theme.WARNING, Theme.WARNING_SOFT);
        hangChinh.add(cardTongSuKien);
        hangChinh.add(cardDangDienRa);
        hangChinh.add(cardDaThamDu);
        hangChinh.add(cardTyLe);
        khoiKpi.add(hangChinh, BorderLayout.NORTH);

        // Hàng phụ + Bộ lọc ngày trong 1 card trắng gọn gàng
        UI.RoundPanel thanhLoc = UI.card(new BorderLayout(12, 0), 14);

        JPanel traiLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        traiLoc.setOpaque(false);
        chkLocNgay = new JCheckBox("Lọc theo ngày");
        chkLocNgay.setFont(Theme.BODY_BOLD);
        chkLocNgay.setForeground(Theme.TEXT);
        chkLocNgay.setOpaque(false);
        chkLocNgay.setFocusPainted(false);
        traiLoc.add(chkLocNgay);

        traiLoc.add(UI.nhan("Từ:", Theme.SMALL_BOLD, Theme.TEXT_2));
        txtTuNgay = UI.oNhap("dd/MM/yyyy");
        txtTuNgay.setText("01/01/" + LocalDate.now().getYear());
        txtTuNgay.setPreferredSize(new Dimension(112, 34));
        traiLoc.add(txtTuNgay);

        traiLoc.add(UI.nhan("Đến:", Theme.SMALL_BOLD, Theme.TEXT_2));
        txtDenNgay = UI.oNhap("dd/MM/yyyy");
        txtDenNgay.setText("31/12/" + LocalDate.now().getYear());
        txtDenNgay.setPreferredSize(new Dimension(112, 34));
        traiLoc.add(txtDenNgay);

        UI.FlatButton btnXemBaoCao = UI.nut("Xem báo cáo", Icons.CHART, UI.Kieu.CHINH);
        btnXemBaoCao.addActionListener(e -> loadBaoCaoData());
        chkLocNgay.addActionListener(e -> loadBaoCaoData());
        traiLoc.add(btnXemBaoCao);

        thanhLoc.add(traiLoc, BorderLayout.WEST);

        // 3 chỉ số bổ sung bên phải thanh lọc
        JPanel phaiChiSo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        phaiChiSo.setOpaque(false);
        lblHoanThanhVal = UI.nhan("0", Theme.BODY_BOLD, Theme.SUCCESS);
        lblDaHuyVal = UI.nhan("0", Theme.BODY_BOLD, Theme.DANGER);
        lblTongThamGiaVal = UI.nhan("0", Theme.BODY_BOLD, Theme.PRIMARY);
        phaiChiSo.add(UI.hang(6, UI.nhan("Hoàn thành:", Theme.SMALL, Theme.MUTED), lblHoanThanhVal));
        phaiChiSo.add(UI.hang(6, UI.nhan("Đã hủy:", Theme.SMALL, Theme.MUTED), lblDaHuyVal));
        phaiChiSo.add(UI.hang(6, UI.nhan("Tổng lượt tham gia:", Theme.SMALL, Theme.MUTED), lblTongThamGiaVal));
        thanhLoc.add(phaiChiSo, BorderLayout.EAST);

        khoiKpi.add(thanhLoc, BorderLayout.SOUTH);
        than.add(khoiKpi, BorderLayout.NORTH);

        // 3. Thẻ Biểu đồ cột hiện đại
        UI.RoundPanel cardChart = UI.card(new BorderLayout(0, 10), 18);
        JPanel dauChart = new JPanel(new BorderLayout());
        dauChart.setOpaque(false);
        dauChart.add(UI.nhan("Số sự kiện theo tháng", Theme.H2, Theme.TEXT), BorderLayout.WEST);
        lblCapNhat = UI.nhan("Đang tải dữ liệu...", Theme.SMALL, Theme.MUTED);
        dauChart.add(lblCapNhat, BorderLayout.EAST);
        cardChart.add(dauChart, BorderLayout.NORTH);

        chartPanel = new BarChartPanel(monthlyData);
        chartPanel.setOpaque(false);
        cardChart.add(chartPanel, BorderLayout.CENTER);
        than.add(cardChart, BorderLayout.CENTER);

        mainPanel.add(than, BorderLayout.CENTER);
    }

    /** Tick "Lọc theo ngày" thì gửi ?tuNgay=yyyy-MM-dd&denNgay=yyyy-MM-dd, không tick thì xem cả năm nay. */
    private void loadBaoCaoData() {
        String url = "/api/thongke/bao-cao";
        if (chkLocNgay != null && chkLocNgay.isSelected()) {
            try {
                LocalDate tu = LocalDate.parse(txtTuNgay.getText().trim(), NGAY);
                LocalDate den = LocalDate.parse(txtDenNgay.getText().trim(), NGAY);
                if (tu.isAfter(den)) {
                    HopThoai.loi(mainPanel, "\"Từ ngày\" phải trước \"Đến ngày\"");
                    return;
                }
                if (!den.isBefore(tu.plusMonths(12).withDayOfMonth(1))) {
                    HopThoai.loi(mainPanel, "Khoảng lọc tối đa 12 tháng");
                    return;
                }
                url += "?tuNgay=" + tu + "&denNgay=" + den;
            } catch (DateTimeParseException ex) {
                HopThoai.loi(mainPanel, "Ngày phải nhập dạng dd/MM/yyyy, ví dụ 01/10/2026");
                return;
            }
        }
        if (lblCapNhat != null) {
            lblCapNhat.setForeground(Theme.MUTED);
            lblCapNhat.setText("Cập nhật lúc " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    + (url.contains("?") ? "  (từ " + txtTuNgay.getText().trim() + " đến " + txtDenNgay.getText().trim() + ")" : "  (năm nay)"));
        }
        final String duongDan = url;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    com.google.gson.JsonElement kq = ApiClient.get(duongDan);
                    if (kq != null && kq.isJsonObject()) {
                        JsonObject json = kq.getAsJsonObject();
                        SwingUtilities.invokeLater(() -> {
                            if (json.has("tongSuKien")) cardTongSuKien.setSo(json.get("tongSuKien").getAsLong());
                            if (json.has("dangDienRa")) cardDangDienRa.setSo(json.get("dangDienRa").getAsLong());
                            if (json.has("daThamDu")) cardDaThamDu.setSo(json.get("daThamDu").getAsLong());
                            if (json.has("tyLeThamDu")) cardTyLe.setChu(json.get("tyLeThamDu").getAsString());

                            if (json.has("hoanThanh")) lblHoanThanhVal.setText(String.valueOf(json.get("hoanThanh").getAsInt()));
                            if (json.has("daHuy")) lblDaHuyVal.setText(String.valueOf(json.get("daHuy").getAsInt()));
                            if (json.has("tongThamGia")) lblTongThamGiaVal.setText(String.valueOf(json.get("tongThamGia").getAsInt()));

                            if (json.has("monthlyEvents") && chartPanel != null) {
                                JsonArray arr = json.getAsJsonArray("monthlyEvents");
                                int[] m = new int[arr.size()];
                                for (int i = 0; i < arr.size(); i++) m[i] = arr.get(i).getAsInt();
                                chartPanel.setData(m);
                            }
                        });
                    } else {
                        baoLoi("Không tải được báo cáo");
                    }
                } catch (ApiClient.ApiException ex) {
                    baoLoi(ex.getMessage());
                } catch (RuntimeException ex) {
                    baoLoi("Dữ liệu báo cáo không hợp lệ");
                }
                return null;
            }
        }.execute();
    }

    private void baoLoi(String thongBao) {
        SwingUtilities.invokeLater(() -> {
            if (lblCapNhat != null) {
                lblCapNhat.setText(thongBao);
                lblCapNhat.setForeground(Theme.DANGER);
            }
        });
    }

    public void taiLai() {
        loadBaoCaoData();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void $$$setupUI$$$() {
    }

    private static class BarChartPanel extends JPanel {
        private int[] data;

        public BarChartPanel(int[] data) {
            this.data = data;
        }

        public void setData(int[] newData) {
            this.data = newData;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Theme.muot(g);

            int width = getWidth();
            int height = getHeight();
            int leftMargin = 54, rightMargin = 24, topMargin = 24, bottomMargin = 38;
            int plotWidth = width - leftMargin - rightMargin;
            int plotHeight = height - topMargin - bottomMargin;
            if (plotWidth <= 0 || plotHeight <= 0) {
                g2.dispose();
                return;
            }

            int steps = 6;
            int maxData = 0;
            if (data != null) for (int v : data) maxData = Math.max(maxData, v);
            double buoc = maxData <= 3 ? 0.5 : Math.ceil(maxData / (double) steps);
            double maxY = Math.max(1, buoc * steps);

            g2.setFont(Theme.SMALL);
            for (int i = 0; i <= steps; i++) {
                double val = i * buoc;
                int y = topMargin + plotHeight - (int) ((val / maxY) * plotHeight);
                g2.setColor(Theme.BORDER);
                g2.drawLine(leftMargin, y, leftMargin + plotWidth, y);

                g2.setColor(Theme.MUTED);
                String labelStr = (val == (long) val) ? String.format("%d", (long) val) : String.format("%.1f", val).replace(".", ",");
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(labelStr, leftMargin - fm.stringWidth(labelStr) - 10, y + 4);
            }

            int numBars = data != null && data.length > 0 ? data.length : 12;
            int slotWidth = plotWidth / numBars;
            int barWidth = Math.min(34, Math.max(12, (int) (slotWidth * 0.52)));

            for (int i = 0; i < numBars; i++) {
                int val = (data != null && i < data.length) ? data[i] : 0;
                int x = leftMargin + i * slotWidth + (slotWidth - barWidth) / 2;
                int barH = (int) ((val / maxY) * plotHeight);
                int y = topMargin + plotHeight - barH;

                if (barH > 0) {
                    g2.setColor(Theme.PRIMARY);
                    g2.fill(new RoundRectangle2D.Double(x, y, barWidth, barH, 8, 8));
                    g2.fillRect(x, y + Math.min(8, barH), barWidth, Math.max(0, barH - Math.min(8, barH)));
                }

                g2.setColor(val > 0 ? Theme.TEXT : Theme.MUTED);
                g2.setFont(Theme.SMALL_BOLD);
                String valStr = String.valueOf(val);
                FontMetrics fmVal = g2.getFontMetrics();
                g2.drawString(valStr, x + (barWidth - fmVal.stringWidth(valStr)) / 2, y - 6);

                int tickX = leftMargin + i * slotWidth + slotWidth / 2;
                g2.setColor(Theme.TEXT_2);
                g2.setFont(Theme.SMALL);
                String monthStr = "T" + (i + 1);
                FontMetrics fmMonth = g2.getFontMetrics();
                g2.drawString(monthStr, tickX - fmMonth.stringWidth(monthStr) / 2, topMargin + plotHeight + 22);
            }

            g2.dispose();
        }
    }
}
