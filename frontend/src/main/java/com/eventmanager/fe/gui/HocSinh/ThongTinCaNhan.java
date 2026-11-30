package com.eventmanager.fe.gui.HocSinh;

import com.eventmanager.fe.api.Api;
import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Use case "Quản lý thông tin cá nhân": xem thông tin cá nhân, cập nhật ngày sinh,
 * gửi yêu cầu thay đổi họ tên / email / SĐT / lớp để Admin duyệt.
 * Trái: thẻ hồ sơ (avatar, họ tên, mã SV, số sự kiện). Phải: form sửa thông tin.
 */
public class ThongTinCaNhan extends TrangSinhVien {

    private final Runnable sauKhiLuu; // báo khung chính đổi tên hiển thị trên thanh trên cùng

    private final JLabel lblAvatar = new JLabel();
    private final JLabel lblHoTen = UI.nhan(" ", Theme.H2, Theme.TEXT);
    private final JLabel lblMaSv = UI.nhan(" ", Theme.BODY, Theme.MUTED);
    private final JLabel lblThamGia = UI.nhan("–", Theme.NUMBER, Theme.SUCCESS);
    private final JLabel lblDangKy = UI.nhan("–", Theme.NUMBER, Theme.WARNING);

    private final UI.TextFieldDep txtTenDangNhap = UI.oNhap(null);
    private final UI.TextFieldDep txtMaSv = UI.oNhap("VD: 2281010001");
    private final UI.TextFieldDep txtHoTen = UI.oNhap("Họ và tên đầy đủ");
    private final JDateChooser dcNgaySinh = HocSinhUI.oChonNgay();
    private final UI.TextFieldDep txtLop = UI.oNhap("VD: D17CNPM1");
    private final UI.TextFieldDep txtEmail = UI.oNhap("VD: ten@epu.edu.vn");
    private final UI.TextFieldDep txtSdt = UI.oNhap("10 chữ số, bắt đầu bằng 0");
    private final JLabel lblLoi = UI.nhan(" ", Theme.SMALL, Theme.DANGER);
    private final JLabel lblYeuCau = UI.nhan(" ", Theme.SMALL, Theme.MUTED);

    // Giá trị đang lưu trên hệ thống, để biết trường nào người dùng đã sửa
    private String gocHoTen = "", gocEmail = "", gocSdt = "", gocLop = "", gocNgaySinh = "";

    public ThongTinCaNhan(DieuHuong dieuHuong, Runnable sauKhiLuu) {
        super(dieuHuong);
        this.sauKhiLuu = sauKhiLuu;
        add(UI.tieuDeTrang("Thông tin cá nhân",
                "Ngày sinh cập nhật ngay; họ tên, email, số điện thoại, lớp được gửi Admin duyệt"), BorderLayout.NORTH);

        JPanel giua = new JPanel(new BorderLayout(18, 0));
        giua.setOpaque(false);
        giua.add(taoTheHoSo(), BorderLayout.WEST);
        JPanel bocForm = new JPanel(new BorderLayout());
        bocForm.setOpaque(false);
        bocForm.add(taoForm(), BorderLayout.NORTH);
        giua.add(bocForm, BorderLayout.CENTER);
        add(giua, BorderLayout.CENTER);
    }

    private JComponent taoTheHoSo() {
        JPanel noiDung = new JPanel();
        noiDung.setOpaque(false);
        noiDung.setLayout(new BoxLayout(noiDung, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{lblAvatar, lblHoTen, lblMaSv}) c.setAlignmentX(CENTER_ALIGNMENT);
        noiDung.add(Box.createVerticalStrut(8));
        noiDung.add(lblAvatar);
        noiDung.add(Box.createVerticalStrut(12));
        noiDung.add(lblHoTen);
        noiDung.add(Box.createVerticalStrut(4));
        noiDung.add(lblMaSv);
        noiDung.add(Box.createVerticalStrut(10));
        JPanel nhan = UI.hang(0, new HocSinhUI.Nhan("Sinh viên"));
        ((FlowLayout) nhan.getLayout()).setAlignment(FlowLayout.CENTER);
        nhan.setAlignmentX(CENTER_ALIGNMENT);
        noiDung.add(nhan);
        noiDung.add(Box.createVerticalStrut(18));

        // 2 ô số liệu nhỏ
        JPanel soLieu = new JPanel(new GridLayout(1, 2, 10, 0));
        soLieu.setOpaque(false);
        soLieu.add(oSo(lblThamGia, "Sự kiện đã tham gia"));
        soLieu.add(oSo(lblDangKy, "Lượt đăng ký"));
        soLieu.setAlignmentX(CENTER_ALIGNMENT);
        noiDung.add(soLieu);

        UI.RoundPanel the = UI.card(new BorderLayout(), 20);
        the.add(noiDung, BorderLayout.NORTH);
        the.setPreferredSize(new Dimension(300, 0));
        return the;
    }

    private static JComponent oSo(JLabel so, String nhan) {
        UI.RoundPanel o = new UI.RoundPanel(new BorderLayout(0, 2), 12, Theme.TABLE_HEAD, Theme.BORDER);
        o.setBorder(new EmptyBorder(10, 8, 10, 8));
        so.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel l = UI.nhan(nhan, Theme.SMALL, Theme.MUTED);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        o.add(so, BorderLayout.CENTER);
        o.add(l, BorderLayout.SOUTH);
        return o;
    }

    private JComponent taoForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        txtTenDangNhap.setEditable(false); // không cho sửa tên đăng nhập
        txtMaSv.setEditable(false);        // mã sinh viên do Admin quản lý
        Object[][] truong = {
                {"Tên đăng nhập", txtTenDangNhap}, {"Mã sinh viên", txtMaSv},
                {"Họ và tên *", txtHoTen}, {"Ngày sinh", dcNgaySinh},
                {"Lớp", txtLop}, {"Số điện thoại", txtSdt},
                {"Email", txtEmail},
        };
        for (int i = 0; i < truong.length; i++) {
            boolean caHang = i == truong.length - 1;
            JPanel cum = new JPanel(new BorderLayout(0, 6));
            cum.setOpaque(false);
            cum.add(UI.nhan((String) truong[i][0], Theme.SMALL_BOLD, Theme.TEXT_2), BorderLayout.NORTH);
            JComponent o = (JComponent) truong[i][1];
            o.setPreferredSize(new Dimension(200, 38));
            cum.add(o, BorderLayout.CENTER);
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = caHang ? 0 : i % 2;
            g.gridy = i / 2;
            g.gridwidth = caHang ? 2 : 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(0, g.gridx == 1 ? 8 : 0, 16, g.gridx == 0 && !caHang ? 8 : 0);
            form.add(cum, g);
        }

        UI.FlatButton btnHoanTac = UI.nut("Hoàn tác", Icons.REFRESH, UI.Kieu.VIEN);
        UI.FlatButton btnLuu = UI.nut("Lưu / Gửi yêu cầu", Icons.CHECK, UI.Kieu.CHINH);
        btnHoanTac.addActionListener(e -> taiLai());
        btnLuu.addActionListener(e -> luu());
        JPanel chan = new JPanel(new BorderLayout());
        chan.setOpaque(false);
        chan.add(lblLoi, BorderLayout.CENTER);
        chan.add(UI.hangPhai(10, btnHoanTac, btnLuu), BorderLayout.EAST);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = 10;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 0, 0);
        form.add(chan, g);

        // Trạng thái yêu cầu thay đổi gần nhất
        GridBagConstraints gYc = new GridBagConstraints();
        gYc.gridx = 0;
        gYc.gridy = 11;
        gYc.gridwidth = 2;
        gYc.fill = GridBagConstraints.HORIZONTAL;
        gYc.insets = new Insets(10, 0, 0, 0);
        form.add(lblYeuCau, gYc);

        return HocSinhUI.the("Chỉnh sửa thông tin", null, form);
    }

    /** GET hồ sơ + yêu cầu thay đổi gần nhất + đếm số sự kiện đã tham gia / lượt đăng ký (trừ đã hủy). */
    @Override
    public void taiLai() {
        lblLoi.setText(" ");
        Api.chayNen(this, () -> {
            JsonObject kq = new JsonObject();
            kq.add("hoSo", Api.get("/api/sinh-vien/thong-tin"));
            kq.add("dangKy", Api.get("/api/dang-ky/cua-toi"));
            kq.add("yeuCau", Api.get("/api/yeu-cau-thay-doi/cua-toi"));
            return kq;
        }, kq -> {
            JsonObject sv = Api.obj(kq, "hoSo");
            gocHoTen = Api.s(sv, "hoTen");
            gocEmail = Api.s(sv, "email");
            gocSdt = Api.s(sv, "soDienThoai");
            gocLop = Api.s(sv, "lop");
            gocNgaySinh = Api.s(sv, "ngaySinh");
            txtTenDangNhap.setText(Api.s(sv, "tenDangNhap"));
            txtMaSv.setText(Api.s(sv, "maSinhVien"));
            txtHoTen.setText(gocHoTen);
            txtLop.setText(gocLop);
            txtEmail.setText(gocEmail);
            txtSdt.setText(gocSdt);
            dcNgaySinh.setDate(HocSinhUI.tuIsoNgay(gocNgaySinh));
            capNhatTheHoSo(gocHoTen, Api.s(sv, "maSinhVien"), gocLop);
            hienTrangThaiYeuCau(Api.obj(kq, "yeuCau"));

            long thamGia = 0, dangKy = 0;
            for (JsonElement el : Api.arr(kq, "dangKy")) {
                String tt = Api.s(el.getAsJsonObject(), "trangThai");
                if ("Đã tham gia".equals(tt)) thamGia++;
                if (!"Đã hủy".equals(tt)) dangKy++;
            }
            lblThamGia.setText(String.valueOf(thamGia));
            lblDangKy.setText(String.valueOf(dangKy));
        });
    }

    private void capNhatTheHoSo(String hoTen, String maSv, String lop) {
        String ten = hoTen.isBlank() ? dieuHuong.tenDangNhap() : hoTen;
        lblAvatar.setIcon(UI.avatar(UI.vietTat(ten), 88, Theme.PRIMARY));
        lblHoTen.setText(ten);
        lblMaSv.setText((maSv.isBlank() ? "Chưa có mã SV" : maSv) + (lop.isBlank() ? "" : "  •  " + lop));
    }

    /** Hiện trạng thái yêu cầu thay đổi gần nhất (rỗng = chưa gửi lần nào). */
    private void hienTrangThaiYeuCau(JsonObject yc) {
        String tt = Api.s(yc, "trangThai");
        if (tt.isEmpty()) {
            lblYeuCau.setText(" ");
            return;
        }
        String noiDung = "Yêu cầu gần nhất (" + Api.s(yc, "ngayGui") + ", " + Api.s(yc, "noiDungThayDoi") + "): " + tt;
        if ("Từ chối".equals(tt) && !Api.s(yc, "lyDoTuChoi").isEmpty()) noiDung += " – Lý do: " + Api.s(yc, "lyDoTuChoi");
        lblYeuCau.setText(noiDung);
        lblYeuCau.setForeground("Chờ duyệt".equals(tt) ? Theme.WARNING : "Từ chối".equals(tt) ? Theme.DANGER : Theme.SUCCESS);
    }

    /**
     * Ngày sinh: PUT /api/sinh-vien/cap-nhat (sửa ngay).
     * Họ tên / email / SĐT / lớp: POST /api/yeu-cau-thay-doi/gui, Admin duyệt rồi mới ghi vào hồ sơ.
     */
    private void luu() {
        String hoTen = txtHoTen.getText().trim();
        String email = txtEmail.getText().trim();
        String sdt = txtSdt.getText().trim();
        String lop = txtLop.getText().trim();
        if (hoTen.isEmpty()) {
            lblLoi.setText("Họ tên không được để trống");
            txtHoTen.requestFocus();
            return;
        }
        if (!email.isEmpty() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            lblLoi.setText("Email không đúng định dạng");
            txtEmail.requestFocus();
            return;
        }
        if (!sdt.isEmpty() && !sdt.matches("^0\\d{9}$")) {
            lblLoi.setText("Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0");
            txtSdt.requestFocus();
            return;
        }

        // Chỉ gửi các trường thực sự thay đổi
        JsonObject yeuCau = new JsonObject();
        if (!hoTen.equals(gocHoTen)) yeuCau.addProperty("hoTenMoi", hoTen);
        if (!email.equals(gocEmail)) yeuCau.addProperty("emailMoi", email);
        if (!sdt.equals(gocSdt)) yeuCau.addProperty("soDienThoaiMoi", sdt);
        if (!lop.equals(gocLop)) yeuCau.addProperty("lopMoi", lop);
        String ngaySinh = HocSinhUI.isoNgay(dcNgaySinh.getDate());
        boolean doiNgaySinh = !java.util.Objects.equals(ngaySinh == null ? "" : ngaySinh, gocNgaySinh);
        boolean guiYeuCau = yeuCau.size() > 0;
        if (!guiYeuCau && !doiNgaySinh) {
            lblLoi.setText("Bạn chưa thay đổi thông tin nào");
            return;
        }
        if (guiYeuCau) {
            String lyDo = JOptionPane.showInputDialog(this,
                    "Họ tên, email, số điện thoại, lớp cần Admin duyệt.\nLý do thay đổi (có thể để trống):",
                    "Gửi yêu cầu thay đổi thông tin", JOptionPane.QUESTION_MESSAGE);
            if (lyDo == null) return; // bấm Hủy
            yeuCau.addProperty("lyDo", lyDo.trim());
        }
        lblLoi.setText(" ");

        JsonObject body = new JsonObject();
        if (ngaySinh != null) body.addProperty("ngaySinh", ngaySinh);
        Api.chayNen(this, () -> {
            if (doiNgaySinh) Api.put("/api/sinh-vien/cap-nhat", body);
            if (guiYeuCau) Api.post("/api/yeu-cau-thay-doi/gui", yeuCau);
            return Boolean.TRUE;
        }, kq -> {
            HopThoai.thanhCong(this, guiYeuCau ? "Đã gửi yêu cầu thay đổi, vui lòng chờ Admin duyệt" : "Đã lưu ngày sinh");
            if (sauKhiLuu != null) sauKhiLuu.run();
            taiLai(); // hiện lại dữ liệu hiện hành + trạng thái yêu cầu
        });
    }
}