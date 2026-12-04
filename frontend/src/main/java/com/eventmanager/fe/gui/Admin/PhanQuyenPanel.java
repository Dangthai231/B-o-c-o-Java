package com.eventmanager.fe.gui.Admin;

import com.eventmanager.fe.api.Api;

import com.eventmanager.fe.gui.Admin.common.*;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * MÀN HÌNH "PHÂN QUYỀN NGƯỜI DÙNG" (frmCapQuyen + frmThayDoiQuyen + frmTraCuuQuyen)
 *
 *  Tab 1 - Cấp / thay đổi quyền:
 *     ┌ Danh sách tài khoản ┐ ┌ Thông tin tài khoản + vai trò [Đổi vai trò]      ┐
 *     │ [Tìm...]            │ │ ☑ Quyền theo vai trò (khóa, không bỏ được)        │
 *     │ ● Nguyễn Hải Nam    │ │ ☐ Quyền cấp thêm (tích để cấp)       [Lưu quyền] │
 *     └─────────────────────┘ └──────────────────────────────────────────────────┘
 *  Tab 2 - Tra cứu quyền: chọn 1 quyền -> xem ai đang có quyền đó
 *  Tab 3 - Danh mục quyền
 */
public class PhanQuyenPanel extends TrangAdmin {

    private static final String[] VAI_TRO_MA = {"ADMIN", "CAN_BO", "HOC_SINH"};

    // Tab 1
    private final DefaultListModel<JsonObject> modelDanhSachTaiKhoan = new DefaultListModel<>();
    private final javax.swing.Timer henGio;
    private Long idChonSan = null;
    private List<JsonObject> danhMucQuyen = new ArrayList<>();
    private boolean dangNapQuyen = false; // chặn tra cứu thừa khi đang nạp combobox
    private int lanTaiTaiKhoan;
    private int lanTaiQuyen;
    private int lanTraCuu;
    private JsonObject taiKhoanDangChon;
    private final Map<String, JCheckBox> oTich = new LinkedHashMap<>(); // mã quyền -> ô tích

    public PhanQuyenPanel(DieuHuong dieuHuong) {
        super(dieuHuong);
        $$$setupUI$$$();
        vungNoiDung.add(mainPanel, BorderLayout.CENTER);
        danhSachTaiKhoan.setModel(modelDanhSachTaiKhoan);
        tabChucNang.addChangeListener(e -> { if (tabChucNang.getSelectedIndex() == 1) traCuu(); });
        btnTraCuu.addActionListener(e -> traCuu());
        cboQuyen.addActionListener(e -> traCuu());
        txtTimTraCuu.addActionListener(e -> traCuu());
        btnDoiVaiTro.addActionListener(e -> doiVaiTro());
        btnCapQuyen.addActionListener(e -> capQuyen());
        luoiQuyen.setLayout(new BoxLayout(luoiQuyen, BoxLayout.Y_AXIS));
        cuonQuyen.getVerticalScrollBar().setUnitIncrement(18);
        hienTrongPhai();
        danhSachTaiKhoan.setFixedCellHeight(58);
        danhSachTaiKhoan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        danhSachTaiKhoan.setCellRenderer((list, tk, idx, chon, focus) -> {
            JPanel o = new JPanel(new BorderLayout(10, 0));
            o.setBorder(new EmptyBorder(8, 10, 8, 10));
            o.setBackground(chon ? Theme.PRIMARY_SOFT : Color.WHITE);
            o.add(new JLabel(UI.avatar(UI.vietTat(Api.s(tk, "hoTen")), 36,
                    "BI_KHOA".equals(Api.s(tk, "trangThai")) ? Theme.MUTED : Theme.SIDEBAR_ACTIVE)), BorderLayout.WEST);
            JPanel chu = new JPanel(new GridLayout(2, 1));
            chu.setOpaque(false);
            chu.add(UI.nhan(Api.s(tk, "hoTen"), Theme.BODY_BOLD, Theme.TEXT));
            chu.add(UI.nhan(Api.s(tk, "tenVaiTro") + " - " + Api.s(tk, "tenDangNhap"), Theme.SMALL, Theme.MUTED));
            o.add(chu, BorderLayout.CENTER);
            return o;
        });
        danhSachTaiKhoan.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                hienTrongPhai();
                JsonObject tk = danhSachTaiKhoan.getSelectedValue();
                if (tk != null) taiQuyenCua(Api.n(tk, "id"));
            }
        });
        bangTraCuu.anCot(0);
        bangTraCuu.cotHaiDong(1);
        bangTraCuu.cotNhan(3);
        bangTraCuu.cotNhan(4);
        bangTraCuu.cotNhan(5);
        bangDanhMuc.cotNhan(2);
        bangDanhMuc.doRongCot(0, 150);
        bangDanhMuc.doRongCot(1, 190);
        bangDanhMuc.doRongCot(2, 110);
        bangDanhMuc.doRongCot(3, 350);
        bangDanhMuc.doRongCot(4, 210);
        henGio = new javax.swing.Timer(350, e -> taiDanhSachTk());
        henGio.setRepeats(false);
        UI.khiGo(txtTimTaiKhoan, henGio::restart);

    }

    // ======================= TAB 1 =======================
    /** Chưa chọn tài khoản: ẩn phần quyền, hiện dòng nhắc. */
    private void hienTrongPhai() {
        pnlQuyen.setVisible(false);
        lblChuaChon.setVisible(true);
    }

    private void taiQuyenCua(long id) {
        int lan = ++lanTaiQuyen;
        Api.chayNen(this, () -> Api.get("/api/admin/phan-quyen/tai-khoan/" + id), kq -> {
            JsonObject tk = danhSachTaiKhoan.getSelectedValue();
            // Chỉ hiện nếu đây là lần tải mới nhất và người dùng vẫn đang chọn tài khoản đó
            if (lan == lanTaiQuyen && tk != null && Api.n(tk, "id") == id) hienQuyen(Api.obj(kq));
        });
    }

    /** Hiện thông tin tài khoản + bảng tích quyền theo từng nhóm. */
    private void hienQuyen(JsonObject kq) {
        JsonObject tk = taiKhoanDangChon = Api.obj(kq, "taiKhoan");
        lblAvatar.setIcon(UI.avatar(UI.vietTat(Api.s(tk, "hoTen")), 44, Theme.PRIMARY));
        lblHoTen.setText(Api.s(tk, "hoTen"));
        lblThongTin.setText(Api.s(tk, "email") + "  |  " + Api.s(tk, "maSo"));
        cboVaiTro.setSelectedIndex(Math.max(0, Arrays.asList(VAI_TRO_MA).indexOf(Api.s(tk, "vaiTro"))));

        Map<String, JPanel> theoNhom = new LinkedHashMap<>(); // tên nhóm -> khung chứa các ô tích
        oTich.clear();
        luoiQuyen.removeAll();
        for (JsonObject q : danhMucQuyen) {
            String nhom = Api.s(q, "nhom");
            if (!theoNhom.containsKey(nhom)) theoNhom.put(nhom, taoNhom(nhom));
            JCheckBox cb = taoOTich(q, kq);
            oTich.put(Api.s(q, "maQuyen"), cb);
            theoNhom.get(nhom).add(cb);
        }
        lblChuaChon.setVisible(false);
        pnlQuyen.setVisible(true);
        luoiQuyen.revalidate();
        luoiQuyen.repaint();
    }

    /** Thêm tiêu đề nhóm quyền và khung 2 cột để đặt các ô tích của nhóm đó. */
    private JPanel taoNhom(String ten) {
        JLabel tenNhom = UI.nhan(ten, Theme.SMALL_BOLD, Theme.MUTED);
        tenNhom.setBorder(new EmptyBorder(10, 4, 4, 20));
        JPanel hang = new JPanel(new GridLayout(0, 2, 10, 6));
        hang.setOpaque(false);
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);
        luoiQuyen.add(tenNhom);
        luoiQuyen.add(hang);
        return hang;
    }

    /** Quyền theo vai trò: luôn tích, không bỏ được. Quyền khác: chỉ tích được nếu vai trò này cho cấp. */
    private JCheckBox taoOTich(JsonObject q, JsonObject kq) {
        JsonPrimitive ma = new JsonPrimitive(Api.s(q, "maQuyen"));
        boolean macDinh = Api.arr(kq, "quyenTheoVaiTro").contains(ma);
        boolean rieng = Api.arr(kq, "quyenRieng").contains(ma);
        boolean capDuoc = Api.arr(kq, "quyenCapDuoc").contains(ma);
        String ghiChu = "";
        Color nen = Theme.TABLE_HEAD;
        if (macDinh) {
            ghiChu = " · theo vai trò";
            nen = Theme.SUCCESS_SOFT;
        } else if (rieng) {
            ghiChu = " · cấp riêng";
            nen = Theme.PRIMARY_SOFT;
        } else if (!capDuoc) {
            ghiChu = " · không cấp cho vai trò này";
        }

        JCheckBox cb = new JCheckBox("<html><b>" + Api.s(q, "tenQuyen") + "</b>" + ghiChu
                + "<br><font color='#7A889E'>" + Api.s(q, "moTa") + "</font></html>");
        cb.setFont(Theme.SMALL);
        cb.setBackground(nen);
        cb.setBorder(new EmptyBorder(8, 8, 8, 8));
        cb.setBorderPainted(true);
        cb.setSelected(macDinh || rieng);
        cb.setEnabled(!macDinh && capDuoc);
        return cb;
    }

    private void doiVaiTro() {
        JsonObject tk = taiKhoanDangChon;
        long id = Api.n(tk, "id");
        String moi = VAI_TRO_MA[cboVaiTro.getSelectedIndex()];
        if (moi.equals(Api.s(tk, "vaiTro"))) {
            HopThoai.loi(this, "Hãy chọn một vai trò khác với vai trò hiện tại");
            return;
        }
        if (!HopThoai.xacNhan(this, "Thay đổi quyền", "Đổi vai trò của <b>" + Api.s(tk, "hoTen") + "</b> từ <b>"
                        + Api.s(tk, "tenVaiTro") + "</b> sang <b>" + cboVaiTro.getSelectedItem()
                        + "</b>?<br>Bộ quyền mặc định sẽ thay đổi theo vai trò mới.",
                "Thay đổi quyền", UI.Kieu.CHINH)) return;
        Api.chayThaoTac(this, () -> Api.put("/api/admin/phan-quyen/tai-khoan/" + id + "/vai-tro",
                Api.body("vaiTro", moi)), r -> {
            HopThoai.thanhCong(this, "Thay đổi quyền thành công");
            idChonSan = id;
            taiDanhSachTk();
        });
    }

    private void capQuyen() {
        long id = Api.n(taiKhoanDangChon, "id");
        JsonArray ds = new JsonArray();
        oTich.forEach((ma, cb) -> {
            if (cb.isSelected() && cb.isEnabled()) ds.add(ma);
        });
        if (!HopThoai.xacNhan(this, "Cấp quyền", "Lưu <b>" + ds.size() + "</b> quyền cấp riêng cho <b>"
                + Api.s(taiKhoanDangChon, "hoTen") + "</b>?", "Xác nhận", UI.Kieu.CHINH)) return;
        JsonObject body = new JsonObject();
        body.add("dsMaQuyen", ds);
        Api.chayThaoTac(this, () -> Api.put("/api/admin/phan-quyen/tai-khoan/" + id + "/quyen", body), r -> {
            HopThoai.thanhCong(this, "Cấp quyền thành công");
            hienQuyen(Api.obj(r));
        });
    }

    private void taiDanhSachTk() {
        int lan = ++lanTaiTaiKhoan;
        Long moSan = idChonSan;
        String url = "/api/admin/tai-khoan?kichThuoc=100&tuKhoa=" + Api.e(txtTimTaiKhoan.getText().trim());
        Api.chayNen(this, () -> {
            JsonArray ds = Api.arr(Api.obj(Api.get(url)), "noiDung");
            // Tài khoản cần mở sẵn không nằm trong danh sách vừa tải thì tải riêng rồi thêm vào
            if (moSan != null) {
                for (JsonElement el : ds) {
                    if (Api.n(el.getAsJsonObject(), "id") == moSan) return ds;
                }
                ds.add(Api.obj(Api.get("/api/admin/tai-khoan/" + moSan)));
            }
            return ds;
        }, ds -> {
            if (lan != lanTaiTaiKhoan) return; // đã có lần tải mới hơn -> bỏ kết quả cũ
            // Tải lại xong vẫn chọn đúng tài khoản cũ (hoặc tài khoản được mở sẵn)
            Long giuLai = moSan != null ? moSan
                    : danhSachTaiKhoan.getSelectedValue() != null ? Api.n(danhSachTaiKhoan.getSelectedValue(), "id") : null;
            idChonSan = null;
            danhSachTaiKhoan.clearSelection();
            modelDanhSachTaiKhoan.clear();
            int chon = -1;
            for (JsonElement el : ds) {
                JsonObject o = el.getAsJsonObject();
                if (giuLai != null && Api.n(o, "id") == giuLai) chon = modelDanhSachTaiKhoan.size();
                modelDanhSachTaiKhoan.addElement(o);
            }
            if (chon >= 0) {
                danhSachTaiKhoan.setSelectedIndex(chon);
                danhSachTaiKhoan.ensureIndexIsVisible(chon);
            } else {
                hienTrongPhai();
            }
        });
    }

    /** Gọi từ màn Quản lý tài khoản: mở sẵn tài khoản cần phân quyền. */
    public void chonSan(long taiKhoanId) {
        lanTaiTaiKhoan++;
        danhSachTaiKhoan.clearSelection();
        idChonSan = taiKhoanId;
        txtTimTaiKhoan.setText("");
        henGio.stop();
        tabChucNang.setSelectedIndex(0);
    }

    // ======================= TAB 2: TRA CỨU QUYỀN =======================
    private void traCuu() {
        if (dangNapQuyen) return;
        int lan = ++lanTraCuu;
        int i = cboQuyen.getSelectedIndex();
        if (i < 0 || i >= danhMucQuyen.size()) return;
        String ma = Api.s(danhMucQuyen.get(i), "maQuyen");
        String url = "/api/admin/phan-quyen/tra-cuu?maQuyen=" + Api.e(ma) + "&tuKhoa=" + Api.e(txtTimTraCuu.getText().trim());
        Api.chayNen(this, () -> Api.get(url), kq -> {
            if (lan != lanTraCuu) return; // đã có lần tải mới hơn -> bỏ kết quả cũ
            JsonObject o = Api.obj(kq);
            List<String> vt = new ArrayList<>();
            Api.arr(o, "vaiTroMacDinh").forEach(e -> vt.add(e.getAsString()));
            JsonArray ds = Api.arr(o, "taiKhoan");
            lblQuyenMacDinh.setText(ds.isEmpty() ? "Không có dữ liệu: chưa tài khoản nào có quyền này"
                    : ds.size() + " tài khoản có quyền này.  Mặc định cho: " + (vt.isEmpty() ? "(không vai trò nào)" : String.join(", ", vt)));
            bangTraCuu.xoaHet();
            for (JsonElement el : ds) {
                JsonObject t = el.getAsJsonObject();
                bangTraCuu.themDong(Api.n(t, "id"), Api.s(t, "hoTen") + "\n" + Api.s(t, "tenDangNhap"), Api.s(t, "email"),
                        Api.s(t, "tenVaiTro"), Api.s(t, "nguon"),
                        "BI_KHOA".equals(Api.s(t, "trangThai")) ? "Bị khóa" : "Hoạt động");
            }
        });
    }

    // ======================= TẢI DỮ LIỆU =======================
    @Override
    public void taiLai() {
        Api.chayNen(this, () -> Api.get("/api/admin/phan-quyen/quyen"), kq -> {
            dangNapQuyen = true;
            danhMucQuyen = new ArrayList<>();
            int chonCu = Math.max(0, cboQuyen.getSelectedIndex());
            cboQuyen.removeAllItems();
            bangDanhMuc.xoaHet();
            for (JsonElement el : Api.arr(kq)) {
                JsonObject q = el.getAsJsonObject();
                danhMucQuyen.add(q);
                cboQuyen.addItem(Api.s(q, "tenQuyen"));
                bangDanhMuc.themDong(Api.s(q, "maQuyen"), Api.s(q, "tenQuyen"), Api.s(q, "nhom"),
                        Api.s(q, "moTa"), Api.s(q, "vaiTroMacDinh"));
            }
            if (cboQuyen.getItemCount() > chonCu) cboQuyen.setSelectedIndex(chonCu);
            dangNapQuyen = false;
            taiDanhSachTk();
            if (tabChucNang.getSelectedIndex() == 1) traCuu();
        });
    }

    // GUI Designer: bố cục nằm trong file .form cùng tên.
    private javax.swing.JPanel mainPanel;
    private javax.swing.JTabbedPane tabChucNang;
    private javax.swing.JTextField txtTimTaiKhoan;
    private javax.swing.JList<JsonObject> danhSachTaiKhoan;
    private javax.swing.JPanel khungPhai;
    private javax.swing.JLabel lblChuaChon;
    private javax.swing.JPanel pnlQuyen;
    private javax.swing.JPanel pnlThongTin;
    private javax.swing.JLabel lblAvatar;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblThongTin;
    private javax.swing.JComboBox<String> cboVaiTro;
    private javax.swing.JButton btnDoiVaiTro;
    private javax.swing.JScrollPane cuonQuyen;
    private javax.swing.JPanel pnlBocQuyen;
    private javax.swing.JPanel luoiQuyen;
    private javax.swing.JPanel pnlCapQuyen;
    private javax.swing.JLabel lblChuThich;
    private javax.swing.JButton btnCapQuyen;
    private javax.swing.JComboBox<String> cboQuyen;
    private javax.swing.JTextField txtTimTraCuu;
    private javax.swing.JButton btnTraCuu;
    private javax.swing.JLabel lblQuyenMacDinh;
    private com.eventmanager.fe.gui.Admin.common.BangDep bangTraCuu;
    private com.eventmanager.fe.gui.Admin.common.BangDep bangDanhMuc;

    private javax.swing.JPanel pnlTieuDe;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JPanel pnlTimTaiKhoan;
    private javax.swing.JPanel pnlTraCuu;

    private javax.swing.JPanel pnlTruongTxtTimTaiKhoan;
    private javax.swing.JLabel lblNhanTxtTimTaiKhoan;
    private javax.swing.JPanel pnlTruongCboQuyen;
    private javax.swing.JLabel lblNhanCboQuyen;
    private javax.swing.JPanel pnlTruongTxtTimTraCuu;
    private javax.swing.JLabel lblNhanTxtTimTraCuu;

    private void $$$setupUI$$$() {
        createUIComponents();
        mainPanel = new javax.swing.JPanel();
        mainPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(0, 0, 0, 0), 12, 16, false, false));
        mainPanel.setBackground(new java.awt.Color(0xF5F7FA));
        pnlTieuDe = new javax.swing.JPanel();
        pnlTieuDe.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        pnlTieuDe.setBackground(new java.awt.Color(0xF5F7FA));
        mainPanel.add(pnlTieuDe, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 0, null, null, null));
        javax.swing.JLabel panela238 = new javax.swing.JLabel();
        panela238.setFont(new java.awt.Font("Segoe UI", 1, 24));
        panela238.setForeground(new java.awt.Color(0x0B2B50));
        panela238.setText("Phân quyền người dùng");
        pnlTieuDe.add(panela238, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JLabel panela239 = new javax.swing.JLabel();
        panela239.setFont(new java.awt.Font("Segoe UI", 0, 13));
        panela239.setForeground(new java.awt.Color(0x627D98));
        panela239.setText("Cấp quyền, thay đổi vai trò và tra cứu quyền của từng tài khoản");
        pnlTieuDe.add(panela239, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        pnlNoiDung = new javax.swing.JPanel();
        pnlNoiDung.setLayout(new java.awt.BorderLayout(12, 16));
        pnlNoiDung.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));
        pnlNoiDung.setBackground(new java.awt.Color(0xFFFFFF));
        mainPanel.add(pnlNoiDung, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 7, null, null, null));
        tabChucNang = new javax.swing.JTabbedPane();
        pnlNoiDung.add(tabChucNang, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel panela224 = new javax.swing.JPanel();
        panela224.setLayout(new java.awt.BorderLayout(12, 16));
        panela224.setBackground(new java.awt.Color(0xFFFFFF));
        tabChucNang.addTab("Cấp / thay đổi quyền", panela224);
        pnlTimTaiKhoan = new javax.swing.JPanel();
        pnlTimTaiKhoan.setLayout(new java.awt.BorderLayout(12, 16));
        pnlTimTaiKhoan.setBackground(new java.awt.Color(0xFFFFFF));
        pnlTimTaiKhoan.setPreferredSize(new java.awt.Dimension(260, 300));
        panela224.add(pnlTimTaiKhoan, java.awt.BorderLayout.WEST);
        txtTimTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTimTaiKhoan.setToolTipText("Tên hoặc email tài khoản");
        txtTimTaiKhoan.setPreferredSize(new java.awt.Dimension(180, 32));
        txtTimTaiKhoan.setMinimumSize(new java.awt.Dimension(50, 32));
        pnlTruongTxtTimTaiKhoan = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        pnlTruongTxtTimTaiKhoan.setOpaque(false);
        lblNhanTxtTimTaiKhoan = new javax.swing.JLabel("Tìm tài khoản");
        lblNhanTxtTimTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblNhanTxtTimTaiKhoan.setForeground(new java.awt.Color(0x627D98));
        lblNhanTxtTimTaiKhoan.setLabelFor(txtTimTaiKhoan);
        pnlTruongTxtTimTaiKhoan.add(lblNhanTxtTimTaiKhoan, java.awt.BorderLayout.NORTH);
        pnlTruongTxtTimTaiKhoan.add(txtTimTaiKhoan, java.awt.BorderLayout.CENTER);
        pnlTimTaiKhoan.add(pnlTruongTxtTimTaiKhoan, java.awt.BorderLayout.NORTH);
        javax.swing.JScrollPane panela221 = new javax.swing.JScrollPane();
        pnlTimTaiKhoan.add(panela221, java.awt.BorderLayout.CENTER);
        danhSachTaiKhoan = new javax.swing.JList();
        danhSachTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13));
        panela221.setViewportView(danhSachTaiKhoan);
        khungPhai = new javax.swing.JPanel();
        khungPhai.setLayout(new java.awt.BorderLayout(12, 16));
        khungPhai.setBackground(new java.awt.Color(0xFFFFFF));
        panela224.add(khungPhai, java.awt.BorderLayout.CENTER);
        lblChuaChon = new javax.swing.JLabel();
        lblChuaChon.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lblChuaChon.setForeground(new java.awt.Color(0x627D98));
        lblChuaChon.setText("Chọn một tài khoản bên trái để xem và cấp quyền");
        khungPhai.add(lblChuaChon, java.awt.BorderLayout.NORTH);
        pnlQuyen = new javax.swing.JPanel();
        pnlQuyen.setLayout(new java.awt.BorderLayout(0, 12));
        pnlQuyen.setBackground(new java.awt.Color(0xFFFFFF));
        khungPhai.add(pnlQuyen, java.awt.BorderLayout.CENTER);
        pnlThongTin = new javax.swing.JPanel();
        pnlThongTin.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 4, new java.awt.Insets(12, 14, 12, 14), 12, 2, false, false));
        pnlThongTin.setBackground(new java.awt.Color(0xF7F9FC));
        pnlQuyen.add(pnlThongTin, java.awt.BorderLayout.NORTH);
        lblAvatar = new javax.swing.JLabel();
        lblAvatar.setText("");
        pnlThongTin.add(lblAvatar, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 2, 1, 0, 0, 0, 0, null, null, null));
        lblHoTen = new javax.swing.JLabel();
        lblHoTen.setFont(new java.awt.Font("Segoe UI", 1, 16));
        lblHoTen.setForeground(new java.awt.Color(0x0B2B50));
        lblHoTen.setText(" ");
        pnlThongTin.add(lblHoTen, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 8, 1, 7, 0, null, null, null));
        lblThongTin = new javax.swing.JLabel();
        lblThongTin.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblThongTin.setForeground(new java.awt.Color(0x627D98));
        lblThongTin.setText(" ");
        pnlThongTin.add(lblThongTin, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, 8, 1, 7, 0, null, null, null));
        cboVaiTro = new javax.swing.JComboBox();
        cboVaiTro.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cboVaiTro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"Quản trị viên", "Cán bộ sự kiện", "Sinh viên"}));
        cboVaiTro.setPreferredSize(new java.awt.Dimension(160, 34));
        pnlThongTin.add(cboVaiTro, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 2, 1, 0, 0, 0, 0, null, null, null));
        btnDoiVaiTro = new javax.swing.JButton();
        btnDoiVaiTro.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnDoiVaiTro.setBackground(new java.awt.Color(0x1565C0));
        btnDoiVaiTro.setForeground(new java.awt.Color(0xFFFFFF));
        btnDoiVaiTro.setFocusPainted(false);
        btnDoiVaiTro.setContentAreaFilled(false);
        btnDoiVaiTro.setOpaque(true);
        btnDoiVaiTro.setBorderPainted(false);
        btnDoiVaiTro.setPreferredSize(new java.awt.Dimension(110, 34));
        btnDoiVaiTro.setText("Đổi vai trò");
        pnlThongTin.add(btnDoiVaiTro, new com.intellij.uiDesigner.core.GridConstraints(0, 3, 2, 1, 0, 0, 0, 0, null, null, null));
        cuonQuyen = new javax.swing.JScrollPane();
        pnlQuyen.add(cuonQuyen, java.awt.BorderLayout.CENTER);
        pnlBocQuyen = new javax.swing.JPanel();
        pnlBocQuyen.setLayout(new java.awt.BorderLayout(0, 0));
        pnlBocQuyen.setBackground(new java.awt.Color(0xFFFFFF));
        cuonQuyen.setViewportView(pnlBocQuyen);
        luoiQuyen = new javax.swing.JPanel();
        luoiQuyen.setLayout(new java.awt.BorderLayout(0, 0));
        luoiQuyen.setBackground(new java.awt.Color(0xFFFFFF));
        pnlBocQuyen.add(luoiQuyen, java.awt.BorderLayout.NORTH);
        pnlCapQuyen = new javax.swing.JPanel();
        pnlCapQuyen.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new java.awt.Insets(0, 0, 0, 0), 12, 0, false, false));
        pnlCapQuyen.setBackground(new java.awt.Color(0xFFFFFF));
        pnlQuyen.add(pnlCapQuyen, java.awt.BorderLayout.SOUTH);
        lblChuThich = new javax.swing.JLabel();
        lblChuThich.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblChuThich.setForeground(new java.awt.Color(0x627D98));
        lblChuThich.setText("Xanh lá = quyền có sẵn theo vai trò.  Tích thêm ô khác để cấp quyền riêng.");
        pnlCapQuyen.add(lblChuThich, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 8, 1, 7, 0, null, null, null));
        btnCapQuyen = new javax.swing.JButton();
        btnCapQuyen.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnCapQuyen.setBackground(new java.awt.Color(0x1565C0));
        btnCapQuyen.setForeground(new java.awt.Color(0xFFFFFF));
        btnCapQuyen.setFocusPainted(false);
        btnCapQuyen.setContentAreaFilled(false);
        btnCapQuyen.setOpaque(true);
        btnCapQuyen.setBorderPainted(false);
        btnCapQuyen.setPreferredSize(new java.awt.Dimension(110, 34));
        btnCapQuyen.setText("Cấp quyền");
        pnlCapQuyen.add(btnCapQuyen, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 0, 0, 0, 0, null, null, null));
        javax.swing.JPanel panela233 = new javax.swing.JPanel();
        panela233.setLayout(new java.awt.BorderLayout(12, 16));
        panela233.setBackground(new java.awt.Color(0xFFFFFF));
        tabChucNang.addTab("Tra cứu quyền", panela233);
        javax.swing.JPanel panela230 = new javax.swing.JPanel();
        panela230.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(2, 1, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        panela230.setBackground(new java.awt.Color(0xFFFFFF));
        panela233.add(panela230, java.awt.BorderLayout.NORTH);
        pnlTraCuu = new javax.swing.JPanel();
        pnlTraCuu.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 3, new java.awt.Insets(0, 0, 0, 0), 12, 10, false, false));
        pnlTraCuu.setBackground(new java.awt.Color(0xFFFFFF));
        panela230.add(pnlTraCuu, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        cboQuyen = new javax.swing.JComboBox();
        cboQuyen.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cboQuyen.setToolTipText("Chọn quyền cần tra cứu");
        cboQuyen.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{}));
        cboQuyen.setPreferredSize(new java.awt.Dimension(175, 32));
        cboQuyen.setMinimumSize(new java.awt.Dimension(110, 32));
        pnlTruongCboQuyen = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        pnlTruongCboQuyen.setOpaque(false);
        lblNhanCboQuyen = new javax.swing.JLabel("Quyền cần tra cứu");
        lblNhanCboQuyen.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblNhanCboQuyen.setForeground(new java.awt.Color(0x627D98));
        lblNhanCboQuyen.setLabelFor(cboQuyen);
        pnlTruongCboQuyen.add(lblNhanCboQuyen, java.awt.BorderLayout.NORTH);
        pnlTruongCboQuyen.add(cboQuyen, java.awt.BorderLayout.CENTER);
        pnlTraCuu.add(pnlTruongCboQuyen, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, 0, 1, 7, 0, null, null, null));
        txtTimTraCuu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txtTimTraCuu.setToolTipText("Tên hoặc email người dùng");
        txtTimTraCuu.setPreferredSize(new java.awt.Dimension(180, 32));
        txtTimTraCuu.setMinimumSize(new java.awt.Dimension(50, 32));
        pnlTruongTxtTimTraCuu = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        pnlTruongTxtTimTraCuu.setOpaque(false);
        lblNhanTxtTimTraCuu = new javax.swing.JLabel("Lọc người có quyền");
        lblNhanTxtTimTraCuu.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblNhanTxtTimTraCuu.setForeground(new java.awt.Color(0x627D98));
        lblNhanTxtTimTraCuu.setLabelFor(txtTimTraCuu);
        pnlTruongTxtTimTraCuu.add(lblNhanTxtTimTraCuu, java.awt.BorderLayout.NORTH);
        pnlTruongTxtTimTraCuu.add(txtTimTraCuu, java.awt.BorderLayout.CENTER);
        pnlTraCuu.add(pnlTruongTxtTimTraCuu, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, 0, 1, 7, 0, null, null, null));
        btnTraCuu = new javax.swing.JButton();
        btnTraCuu.setFont(new java.awt.Font("Segoe UI", 0, 13));
        btnTraCuu.setBackground(new java.awt.Color(0x1565C0));
        btnTraCuu.setForeground(new java.awt.Color(0xFFFFFF));
        btnTraCuu.setFocusPainted(false);
        btnTraCuu.setContentAreaFilled(false);
        btnTraCuu.setOpaque(true);
        btnTraCuu.setBorderPainted(false);
        btnTraCuu.setPreferredSize(new java.awt.Dimension(130, 30));
        btnTraCuu.setText("Tra cứu");
        pnlTraCuu.add(btnTraCuu, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 1, 1, 4, 0, 0, 0, null, null, null));
        lblQuyenMacDinh = new javax.swing.JLabel();
        lblQuyenMacDinh.setFont(new java.awt.Font("Segoe UI", 0, 12));
        lblQuyenMacDinh.setForeground(new java.awt.Color(0x243B53));
        lblQuyenMacDinh.setText(" ");
        panela230.add(lblQuyenMacDinh, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, 0, 3, 7, 3, null, null, null));
        javax.swing.JScrollPane panela232 = new javax.swing.JScrollPane();
        panela233.add(panela232, java.awt.BorderLayout.CENTER);
        panela232.setViewportView(bangTraCuu);
        javax.swing.JScrollPane panela235 = new javax.swing.JScrollPane();
        tabChucNang.addTab("Danh mục quyền", panela235);
        panela235.setViewportView(bangDanhMuc);
    }

    private void createUIComponents() {
        txtTimTraCuu = UI.oTimKiem("Tên hoặc email người dùng");
        txtTimTaiKhoan = UI.oTimKiem("Tên hoặc email tài khoản");
        bangTraCuu = new BangDep("id", "Họ và tên", "Email", "Vai trò", "Nguồn quyền", "Trạng thái");
        bangDanhMuc = new BangDep("Mã quyền", "Tên quyền", "Nhóm", "Mô tả", "Vai trò mặc định");
    }
}
