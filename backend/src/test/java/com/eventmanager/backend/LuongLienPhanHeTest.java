package com.eventmanager.backend;

import com.eventmanager.backend.entity.TaiKhoan;
import com.eventmanager.backend.repository.DangKySuKienRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.repository.TaiKhoanRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.json.JsonParser;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

/**
 * Kiểm thử các luồng liên phân hệ Admin – Cán bộ – Sinh viên qua API thật (CSDL H2 trong bộ nhớ, dữ liệu mẫu từ seeder).
 * Mỗi test tương ứng 1 mục trong danh sách kiểm thử bắt buộc.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LuongLienPhanHeTest {

    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final JsonParser JSON = JsonParserFactory.getJsonParser();

    @Autowired MockMvc mvc;
    @Autowired TaiKhoanRepository taiKhoanRepo;
    @Autowired SuKienRepository suKienRepo;
    @Autowired DangKySuKienRepository dangKyRepo;
    @Autowired com.eventmanager.backend.security.DongBoDuLieuCu dongBoDuLieuCu;

    static String admin, cb1, cb2, cb3, cb4, sv1, sv5;
    static long keHoachId;

    // ---------------- tiện ích ----------------

    record Kq(int status, String body) {
        Map<String, Object> map() { return JSON.parseMap(body); }
        List<Object> list() { return JSON.parseList(body); }
    }

    Kq goi(HttpMethod m, String url, String token, String json) throws Exception {
        MockHttpServletRequestBuilder rb = request(m, url).characterEncoding(StandardCharsets.UTF_8);
        if (token != null) rb.header("Authorization", "Bearer " + token);
        if (json != null) rb.contentType(MediaType.APPLICATION_JSON).content(json);
        MvcResult r = mvc.perform(rb).andReturn();
        return new Kq(r.getResponse().getStatus(), r.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    Kq get(String url, String t) throws Exception { return goi(HttpMethod.GET, url, t, null); }
    Kq post(String url, String t, String j) throws Exception { return goi(HttpMethod.POST, url, t, j); }
    Kq put(String url, String t, String j) throws Exception { return goi(HttpMethod.PUT, url, t, j); }
    Kq del(String url, String t) throws Exception { return goi(HttpMethod.DELETE, url, t, null); }

    String dangNhap(String ten, String mk) throws Exception {
        Kq k = post("/api/auth/login", null, "{\"tenDangNhap\":\"" + ten + "\",\"matKhau\":\"" + mk + "\"}");
        assertEquals(200, k.status(), "Đăng nhập " + ten + ": " + k.body());
        return (String) k.map().get("token");
    }

    static long id(Object o) { return ((Number) o).longValue(); }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> rows(Kq k) {
        List<Map<String, Object>> ds = new ArrayList<>();
        for (Object o : k.list()) ds.add((Map<String, Object>) o);
        return ds;
    }

    static boolean coTieuDe(Kq k, String tieuDe) {
        return rows(k).stream().anyMatch(r -> tieuDe.equals(r.get("tieuDe")));
    }

    static String suKienJson(String ten, int soNgay, int soLuong) {
        LocalDateTime bd = LocalDateTime.now().plusDays(soNgay).withHour(8).withMinute(0);
        return "{\"tenSuKien\":\"" + ten + "\",\"diaDiem\":\"Hội trường E\",\"thoiGianBatDau\":\"" + bd.format(F)
                + "\",\"thoiGianKetThuc\":\"" + bd.plusHours(3).format(F) + "\",\"soLuongToiDa\":\"" + soLuong
                + "\",\"donViToChuc\":\"BCH LCĐ CNS\",\"moTa\":\"Kiểm thử\"}";
    }

    /** Kế hoạch cán bộ gửi duyệt: thông tin sự kiện + đủ 4 mục kế hoạch. */
    static String keHoachJson(String ten, int soNgay, int soLuong) {
        String sk = suKienJson(ten, soNgay, soLuong);
        return sk.substring(0, sk.length() - 1) + ",\"mucDich\":\"Giao luu\",\"chuongTrinh\":\"Khai mac, thi, trao giai\","
                + "\"phanCongNhiemVu\":\"Ban hau can, ban truyen thong\",\"kinhPhi\":\"2.000.000 d\"}";
    }

    /** Admin tạo sự kiện mới ở "Chưa có kế hoạch"; test chỉ cần sự kiện đã công bố thì đặt thẳng trong CSDL. */
    void duyetThang(long id) {
        var sk = suKienRepo.findById(id).orElseThrow();
        sk.setTrangThaiDuyet("Đã duyệt");
        suKienRepo.save(sk);
    }

    @BeforeEach
    void dangNhapTatCa() throws Exception {
        if (admin != null) return;
        admin = dangNhap("admin", "admin123");
        cb1 = dangNhap("canbo01", "canbo123");
        cb2 = dangNhap("canbo02", "canbo123");
        cb3 = dangNhap("canbo03", "canbo123");
        cb4 = dangNhap("canbo04", "canbo123");
        sv1 = dangNhap("hocsinh01", "hs123");
        sv5 = dangNhap("hocsinh05", "hs123");
    }

    // ---------------- 1 + 2. Admin đăng / sửa / gỡ thông báo ----------------

    @Test @Order(1)
    void t01_adminDangThongBao_dungDoiTuong_suaVaGo() throws Exception {
        assertEquals(400, post("/api/admin/thong-bao", admin,
                "{\"tieuDe\":\"TB khach\",\"noiDung\":\"x\",\"doiTuong\":\"Khách mời\"}").status(),
                "Không gửi theo nhóm ngoài 3 phân hệ");
        Kq tao = post("/api/admin/thong-bao", admin,
                "{\"tieuDe\":\"TB cho sinh vien\",\"noiDung\":\"Noi dung\",\"doiTuong\":\"Sinh viên\"}");
        assertEquals(200, tao.status(), tao.body());
        long tb = id(tao.map().get("id"));
        assertEquals("Đã duyệt", tao.map().get("trangThai"), "Admin tạo -> vào thẳng Đã duyệt, không tự duyệt");
        assertEquals(400, put("/api/admin/thong-bao/" + tb + "/duyet", admin, "{}").status(), "Không cần duyệt lại");
        assertFalse(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB cho sinh vien"), "Đã duyệt nhưng chưa đăng thì chưa phân phối");

        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/dang", admin, "{}").status());
        assertTrue(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB cho sinh vien"), "Sinh viên nhận thông báo đã đăng");
        assertFalse(coTieuDe(get("/api/thong-bao/nhan", cb1), "TB cho sinh vien"), "Cán bộ không nhận thông báo gửi riêng sinh viên");

        // Sửa thông báo đã đăng -> người nhận thấy nội dung mới
        assertEquals(200, put("/api/admin/thong-bao/" + tb, admin,
                "{\"tieuDe\":\"TB cho sinh vien (sua)\",\"noiDung\":\"Moi\",\"doiTuong\":\"Tất cả người tham gia\"}").status());
        assertTrue(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB cho sinh vien (sua)"));
        assertTrue(coTieuDe(get("/api/thong-bao/nhan", cb1), "TB cho sinh vien (sua)"), "Đổi đối tượng 'Tất cả' -> cán bộ nhận");

        // Gỡ -> biến mất ở cả hai phía
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/go", admin, "{}").status());
        assertFalse(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB cho sinh vien (sua)"));
        assertFalse(coTieuDe(get("/api/thong-bao/nhan", cb1), "TB cho sinh vien (sua)"));
    }

    // ---------------- 3. Cán bộ gửi thông báo -> Admin xét duyệt -> phân phối ----------------

    @Test @Order(3)
    void t03_canBoGuiThongBao_adminTuChoi_sua_duyet_dang() throws Exception {
        Kq nhap = post("/api/can-bo/thong-bao?gui=false", cb1,
                "{\"tieuDe\":\"TB can bo\",\"noiDung\":\"Hop ban to chuc\",\"doiTuong\":\"Cán bộ sự kiện\"}");
        assertEquals(200, nhap.status(), nhap.body());
        long tb = id(nhap.map().get("id"));
        assertEquals("Nháp", nhap.map().get("trangThai"));
        assertFalse(coTieuDe(get("/api/admin/thong-bao", admin), "TB can bo"), "Admin không thấy bản nháp");

        assertEquals(403, put("/api/can-bo/thong-bao/" + tb + "?gui=true", cb2,
                "{\"tieuDe\":\"x\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").status(), "Không sửa thông báo của người khác");

        Kq gui = put("/api/can-bo/thong-bao/" + tb + "?gui=true", cb1,
                "{\"tieuDe\":\"TB can bo\",\"noiDung\":\"Hop ban to chuc\",\"doiTuong\":\"Cán bộ sự kiện\"}");
        assertEquals("Chờ duyệt", gui.map().get("trangThai"));
        assertTrue(coTieuDe(get("/api/admin/thong-bao?trangThai=" + enc("Chờ duyệt"), admin), "TB can bo"));

        assertEquals(400, put("/api/admin/thong-bao/" + tb + "/tu-choi", admin, "{\"lyDo\":\"\"}").status(), "Từ chối phải có lý do");
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/tu-choi", admin, "{\"lyDo\":\"Bo sung thoi gian\"}").status());
        Map<String, Object> cuaToi = rows(get("/api/can-bo/thong-bao", cb1)).stream()
                .filter(r -> id(r.get("id")) == tb).findFirst().orElseThrow();
        assertEquals("Từ chối", cuaToi.get("trangThai"));
        assertEquals("Bo sung thoi gian", cuaToi.get("lyDoTuChoi"), "Cán bộ nhận lý do từ chối");

        Kq guiLai = put("/api/can-bo/thong-bao/" + tb + "?gui=true", cb1,
                "{\"tieuDe\":\"TB can bo v2\",\"noiDung\":\"Hop luc 14h\",\"doiTuong\":\"Cán bộ sự kiện\"}");
        assertEquals(tb, id(guiLai.map().get("id")), "Gửi lại cập nhật bản ghi cũ");
        assertEquals("Chờ duyệt", guiLai.map().get("trangThai"));

        put("/api/admin/thong-bao/" + tb + "/duyet", admin, "{}");
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/dang", admin, "{}").status());
        assertTrue(coTieuDe(get("/api/thong-bao/nhan", cb2), "TB can bo v2"), "Cán bộ khác nhận được");
        assertFalse(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB can bo v2"), "Sinh viên không thuộc đối tượng");
        assertEquals(400, put("/api/can-bo/thong-bao/" + tb + "?gui=true", cb1,
                "{\"tieuDe\":\"x\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").status(), "Đã đăng thì cán bộ không được sửa");
        assertEquals(400, del("/api/can-bo/thong-bao/" + tb, cb1).status(), "Đã đăng thì không được xóa");
    }

    // ---------------- 4 + 7. Kế hoạch: gửi -> từ chối -> sửa gửi lại -> duyệt -> sinh viên tra cứu ----------------

    @Test @Order(4)
    void t04_keHoach_tuChoi_guiLai_duyet_congBo() throws Exception {
        Kq tao = post("/api/can-bo/ke-hoach?gui=true", cb1, keHoachJson("Ke hoach Kiem thu", 20, 50));
        assertEquals(200, tao.status(), tao.body());
        keHoachId = id(tao.map().get("id"));
        long soKeHoachTruoc = rows(get("/api/can-bo/ke-hoach", cb1)).size();
        assertEquals("Chờ duyệt", tao.map().get("trangThaiDuyet"));
        assertFalse(rows(get("/api/su-kien/danh-sach?tuKhoa=" + enc("Ke hoach Kiem thu"), sv1)).stream().findAny().isPresent(),
                "Chưa duyệt thì sinh viên không thấy");

        assertEquals(400, put("/api/admin/su-kien/" + keHoachId + "/tu-choi", admin, "{\"lyDo\":\" \"}").status());
        assertEquals(200, put("/api/admin/su-kien/" + keHoachId + "/tu-choi", admin, "{\"lyDo\":\"Thieu kinh phi\"}").status());
        Map<String, Object> kh = rows(get("/api/can-bo/ke-hoach", cb1)).stream()
                .filter(r -> id(r.get("id")) == keHoachId).findFirst().orElseThrow();
        assertEquals("Từ chối", kh.get("trangThaiDuyet"));
        assertEquals("Thieu kinh phi", kh.get("lyDoTuChoi"));

        Kq guiLai = put("/api/can-bo/ke-hoach/" + keHoachId + "?gui=true", cb1, keHoachJson("Ke hoach Kiem thu", 21, 50));
        assertEquals(200, guiLai.status(), guiLai.body());
        assertEquals("Chờ duyệt", guiLai.map().get("trangThaiDuyet"));
        assertEquals(soKeHoachTruoc, rows(get("/api/can-bo/ke-hoach", cb1)).size(), "Không tạo bản ghi trùng");

        assertEquals(200, put("/api/admin/su-kien/" + keHoachId + "/duyet", admin, "{}").status());
        assertTrue(rows(get("/api/su-kien/danh-sach?tuKhoa=" + enc("Ke hoach Kiem thu"), sv1)).stream().findAny().isPresent(),
                "Đã duyệt -> sinh viên tra cứu được");
        assertEquals(400, put("/api/can-bo/ke-hoach/" + keHoachId + "?gui=true", cb1, suKienJson("x", 22, 5)).status(),
                "Đã duyệt thì không sửa kế hoạch");

        // Bản nháp: Admin không thấy, sinh viên không thấy
        Kq nhap = post("/api/can-bo/ke-hoach?gui=false", cb1, suKienJson("Ban nhap bi mat", 25, 10));
        assertEquals("Bản nháp", nhap.map().get("trangThaiDuyet"));
        assertFalse(get("/api/admin/su-kien", admin).body().contains("Ban nhap bi mat"));
        assertEquals(200, del("/api/can-bo/ke-hoach/" + id(nhap.map().get("id")), cb1).status());
    }

    // ---------------- 5 + 6. Phân công sự kiện / công việc, cập nhật tiến độ ----------------

    @Test @Order(5)
    void t05_phanCong_congViec_tienDo() throws Exception {
        assertEquals(200, post("/api/admin/su-kien/" + keHoachId + "/phan-cong", admin,
                "{\"tenDangNhap\":\"canbo03\",\"vaiTroPhuTrach\":\"Hau can\"}").status());
        assertTrue(rows(get("/api/can-bo/su-kien", cb3)).stream().anyMatch(r -> id(r.get("id")) == keHoachId), "Đúng cán bộ nhận");
        assertFalse(rows(get("/api/can-bo/su-kien", cb4)).stream().anyMatch(r -> id(r.get("id")) == keHoachId));
        assertEquals(403, get("/api/dang-ky/theo-su-kien?suKienId=" + keHoachId, cb4).status(), "Ngoài phạm vi");

        Kq cv = post("/api/cong-viec/them", admin, "{\"tenCongViec\":\"Chuan bi am thanh\",\"suKienId\":" + keHoachId
                + ",\"nhanSu\":\"Can bo 4 (canbo04)\",\"hanChot\":\"2000-01-01\"}");
        assertEquals(200, cv.status(), cv.body());
        long cvId = id(cv.map().get("id"));
        assertEquals(Boolean.TRUE, cv.map().get("quaHan"), "Quá hạn tính đúng");
        assertTrue(rows(get("/api/cong-viec/danh-sach", cb4)).stream().anyMatch(r -> id(r.get("id")) == cvId), "Người được giao thấy việc");
        assertTrue(rows(get("/api/cong-viec/danh-sach", cb3)).stream().anyMatch(r -> id(r.get("id")) == cvId), "Phụ trách sự kiện thấy việc");
        assertFalse(rows(get("/api/cong-viec/danh-sach", cb2)).stream().anyMatch(r -> id(r.get("id")) == cvId), "Ngoài phạm vi không thấy");

        assertEquals(403, put("/api/cong-viec/cap-nhat-trang-thai/" + cvId + "?trangThai=" + enc("Đang thực hiện") + "&tienDo=40",
                cb2, null).status());
        assertEquals(403, put("/api/cong-viec/cap-nhat/" + cvId, cb4, "{\"tenCongViec\":\"doi ten\",\"suKienId\":" + keHoachId + "}").status(),
                "Cán bộ không sửa toàn bộ việc Admin giao");
        assertEquals(200, put("/api/cong-viec/cap-nhat-trang-thai/" + cvId + "?trangThai=" + enc("Đang thực hiện") + "&tienDo=40",
                cb4, null).status());
        Map<String, Object> adminThay = rows(get("/api/cong-viec/danh-sach", admin)).stream()
                .filter(r -> id(r.get("id")) == cvId).findFirst().orElseThrow();
        assertEquals(40, ((Number) adminThay.get("tienDo")).intValue(), "Admin thấy tiến độ cán bộ cập nhật");
        assertEquals("Đang thực hiện", adminThay.get("trangThai"));

        put("/api/cong-viec/cap-nhat-trang-thai/" + cvId + "?trangThai=" + enc("Hoàn thành"), cb4, null);
        Map<String, Object> xong = rows(get("/api/cong-viec/danh-sach", admin)).stream()
                .filter(r -> id(r.get("id")) == cvId).findFirst().orElseThrow();
        assertEquals(100, ((Number) xong.get("tienDo")).intValue());
        assertEquals(Boolean.FALSE, xong.get("quaHan"), "Hoàn thành thì hết quá hạn");

        // Thu hồi công việc -> cán bộ không còn thấy
        assertEquals(200, del("/api/cong-viec/xoa/" + cvId, admin).status());
        assertFalse(rows(get("/api/cong-viec/danh-sach", cb4)).stream().anyMatch(r -> id(r.get("id")) == cvId));
    }

    // ---------------- 8 + 9. Đăng ký / hủy / điểm danh / đánh giá / thống kê ----------------

    @Test @Order(8)
    void t08_dangKy_huy_diemDanh_thongKe() throws Exception {
        int truoc = ((Number) get("/api/thongke/bao-cao", cb3).map().get("tongThamGia")).intValue();

        Kq dk = post("/api/dang-ky/dang-ky", sv5, "{\"suKienId\":" + keHoachId + ",\"tenDangNhap\":\"hocsinh01\"}");
        assertEquals(200, dk.status(), dk.body());
        assertEquals("hocsinh05", dk.map().get("tenDangNhap"), "Danh tính lấy từ token, không tin tenDangNhap client gửi");
        long dkId = id(dk.map().get("id"));
        assertEquals(400, post("/api/dang-ky/dang-ky", sv5, "{\"suKienId\":" + keHoachId + "}").status(), "Không đăng ký trùng");

        assertTrue(rows(get("/api/dang-ky/theo-su-kien?suKienId=" + keHoachId, cb3)).stream()
                .anyMatch(r -> "hocsinh05".equals(r.get("tenDangNhap"))), "Cán bộ thấy sinh viên đăng ký");
        assertEquals(truoc + 1, ((Number) get("/api/thongke/bao-cao", cb3).map().get("tongThamGia")).intValue(), "Thống kê tăng");

        assertEquals(400, put("/api/dang-ky/huy/" + dkId, sv1, null).status(), "Không hủy đăng ký của người khác");
        assertEquals(200, put("/api/dang-ky/huy/" + dkId, sv5, null).status());
        assertEquals(truoc, ((Number) get("/api/thongke/bao-cao", cb3).map().get("tongThamGia")).intValue(), "Thống kê giảm");

        // Đăng ký lại rồi cán bộ điểm danh -> sinh viên thấy kết quả
        assertEquals(200, post("/api/dang-ky/dang-ky", sv5, "{\"suKienId\":" + keHoachId + "}").status());
        assertEquals(403, put("/api/dang-ky/diem-danh/" + dkId, cb4, "{\"trangThai\":\"Đã tham gia\"}").status(), "Ngoài phạm vi");
        assertEquals(400, put("/api/dang-ky/diem-danh/" + dkId, cb3, "{\"trangThai\":\"Đã tham gia\"}").status(),
                "Sự kiện chưa bắt đầu thì chưa điểm danh");
        // Cho sự kiện bắt đầu (đang diễn ra) để điểm danh, xong trả lại thời gian cũ cho các test sau
        com.eventmanager.backend.entity.SuKien skDd = suKienRepo.findById(keHoachId).orElseThrow();
        LocalDateTime bdCu = skDd.getThoiGianBatDau(), ktCu = skDd.getThoiGianKetThuc();
        skDd.setThoiGianBatDau(LocalDateTime.now().minusHours(1));
        skDd.setThoiGianKetThuc(LocalDateTime.now().plusHours(2));
        suKienRepo.save(skDd);
        assertEquals(200, put("/api/dang-ky/diem-danh/" + dkId, cb3, "{\"trangThai\":\"Đã tham gia\"}").status());
        skDd.setThoiGianBatDau(bdCu);
        skDd.setThoiGianKetThuc(ktCu);
        suKienRepo.save(skDd);
        assertTrue(rows(get("/api/dang-ky/cua-toi?tenDangNhap=hocsinh01", sv5)).stream()
                .anyMatch(r -> id(r.get("id")) == dkId && "Đã tham gia".equals(r.get("trangThai"))), "Sinh viên nhận kết quả điểm danh");
        // (Chức năng đánh giá sự kiện đã được nhóm bỏ ở commit 95a92e4)
    }

    // ---------------- 10. Vượt số lượng khi đăng ký đồng thời ----------------

    @Test @Order(10)
    void t10_khongVuotSoLuong_khiDongThoi() throws Exception {
        long sk = id(post("/api/admin/su-kien", admin, suKienJson("Su kien 2 cho", 10, 2)).map().get("id"));
        duyetThang(sk);
        List<String> tokens = new ArrayList<>();
        for (int i = 6; i <= 13; i++) tokens.add(dangNhap(String.format("hocsinh%02d", i), "hs123"));

        ExecutorService pool = Executors.newFixedThreadPool(tokens.size());
        CountDownLatch batDau = new CountDownLatch(1);
        AtomicInteger thanhCong = new AtomicInteger();
        List<Future<?>> fs = new ArrayList<>();
        for (String t : tokens) {
            fs.add(pool.submit(() -> {
                batDau.await();
                if (post("/api/dang-ky/dang-ky", t, "{\"suKienId\":" + sk + "}").status() == 200) thanhCong.incrementAndGet();
                return null;
            }));
        }
        batDau.countDown();
        for (Future<?> f : fs) f.get(30, TimeUnit.SECONDS);
        pool.shutdown();
        assertEquals(2, thanhCong.get(), "Chỉ đúng 2 người đăng ký được");
        assertEquals(2, dangKyRepo.countBySuKienIdAndTrangThaiNot(sk, "Đã hủy"));
    }

    // ---------------- 11. Tài liệu: tải lên / tải xuống / xuất / xóa ----------------

    @Test @Order(11)
    void t11_taiLieu() throws Exception {
        byte[] noiDung = "Bien ban hop to chuc".getBytes(StandardCharsets.UTF_8);
        MvcResult up = mvc.perform(multipart("/api/tai-lieu/tai-len")
                .file(new MockMultipartFile("file", "BienBan.docx", "application/octet-stream", noiDung))
                .param("suKienId", String.valueOf(keHoachId))
                .header("Authorization", "Bearer " + cb3)).andReturn();
        assertEquals(200, up.getResponse().getStatus(), up.getResponse().getContentAsString());
        long tl = id(JSON.parseMap(up.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("id"));

        assertTrue(get("/api/tai-lieu/danh-sach", cb3).body().contains("BienBan.docx"));
        assertFalse(get("/api/tai-lieu/danh-sach", cb4).body().contains("BienBan.docx"), "Ngoài phạm vi không thấy");

        MvcResult dl = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/tai-lieu/" + tl + "/tai-xuong").header("Authorization", "Bearer " + cb3)).andReturn();
        assertEquals(200, dl.getResponse().getStatus());
        assertArrayEquals(noiDung, dl.getResponse().getContentAsByteArray(), "Tải xuống đúng nội dung đã lưu");
        assertEquals(403, get("/api/tai-lieu/" + tl + "/tai-xuong", cb4).status());

        assertTrue(get("/api/tai-lieu/xuat", cb3).body().contains("BienBan.docx"), "Xuất CSV có tài liệu");
        assertEquals(200, del("/api/tai-lieu/" + tl, cb3).status());
        assertFalse(get("/api/tai-lieu/danh-sach", cb3).body().contains("BienBan.docx"));
        assertEquals(404, get("/api/tai-lieu/" + tl + "/tai-xuong", cb3).status());
    }

    // ---------------- 12. Khóa tài khoản / thu hồi quyền / phân quyền backend ----------------

    @Test @Order(12)
    void t12_khoaTaiKhoan_thuHoi_phanQuyen() throws Exception {
        assertEquals(401, get("/api/admin/tai-khoan", null).status(), "Không token");
        assertEquals(403, get("/api/admin/tai-khoan", sv1).status(), "Sinh viên gọi API Admin");
        assertEquals(403, get("/api/admin/tai-khoan", cb1).status(), "Cán bộ gọi API Admin");
        assertEquals(403, put("/api/thong-bao/gui/1", cb1, "{}").status(), "API đăng thẳng cũ đã chặn cán bộ");
        assertEquals(403, get("/api/can-bo/su-kien", sv1).status());

        TaiKhoan tk = taiKhoanRepo.findByTenDangNhap("canbo03").orElseThrow();
        assertTrue(tk.getMatKhau().startsWith("$2"), "Mật khẩu đã băm BCrypt");
        assertEquals(200, put("/api/admin/tai-khoan/" + tk.getId() + "/trang-thai", admin, "{\"trangThai\":\"BI_KHOA\"}").status());
        assertEquals(401, get("/api/can-bo/su-kien", cb3).status(), "Token cũ của tài khoản bị khóa bị từ chối");
        assertEquals(403, post("/api/auth/login", null, "{\"tenDangNhap\":\"canbo03\",\"matKhau\":\"canbo123\"}").status());
        assertEquals(200, put("/api/admin/tai-khoan/" + tk.getId() + "/trang-thai", admin, "{\"trangThai\":\"HOAT_DONG\"}").status());
        assertEquals(200, get("/api/can-bo/su-kien", cb3).status());

        // Thu hồi phân công -> mất quyền quản lý sự kiện
        long pcId = id(rows(get("/api/admin/su-kien/" + keHoachId + "/phan-cong", admin)).stream()
                .filter(r -> "canbo03".equals(r.get("tenDangNhap"))).findFirst().orElseThrow().get("id"));
        assertEquals(200, del("/api/admin/su-kien/phan-cong/" + pcId, admin).status());
        assertEquals(403, get("/api/dang-ky/theo-su-kien?suKienId=" + keHoachId, cb3).status());

        // Đổi mật khẩu không đổi được của người khác (tên đăng nhập lấy từ token)
        assertEquals(200, put("/api/tai-khoan/doi-mat-khau", admin,
                "{\"tenDangNhap\":\"canbo01\",\"matKhauCu\":\"admin123\",\"matKhauMoi\":\"admin456\"}").status());
        dangNhap("admin", "admin456");
        dangNhap("canbo01", "canbo123");
        put("/api/tai-khoan/doi-mat-khau", admin, "{\"matKhauCu\":\"admin456\",\"matKhauMoi\":\"admin123\"}");

        // Cán bộ / sinh viên tự đổi mật khẩu của mình
        assertEquals(400, put("/api/tai-khoan/doi-mat-khau", sv5, "{\"matKhauCu\":\"sai\",\"matKhauMoi\":\"hs123456\"}").status());
        assertEquals(200, put("/api/tai-khoan/doi-mat-khau", sv5, "{\"matKhauCu\":\"hs123\",\"matKhauMoi\":\"hs123456\"}").status());
        dangNhap("hocsinh05", "hs123456");
        put("/api/tai-khoan/doi-mat-khau", sv5, "{\"matKhauCu\":\"hs123456\",\"matKhauMoi\":\"hs123\"}");
    }

    // ---------------- 12b. Quyền Admin cấp riêng có tác dụng thật ----------------

    @Test @Order(14)
    void t12b_capQuyenRieng_coHieuLuc() throws Exception {
        long idCb2 = taiKhoanRepo.findByTenDangNhap("canbo02").orElseThrow().getId();
        assertEquals(403, get("/api/admin/tai-khoan", cb2).status(), "Chưa có quyền");
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + idCb2 + "/quyen", admin,
                "{\"dsMaQuyen\":[\"QL_TAI_KHOAN\"]}").status());
        assertEquals(200, get("/api/admin/tai-khoan", cb2).status(), "Được cấp QL_TAI_KHOAN -> dùng được API tài khoản");
        assertEquals(403, get("/api/admin/phan-quyen/quyen", cb2).status(), "Quyền khác vẫn bị chặn");
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + idCb2 + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());
        assertEquals(403, get("/api/admin/tai-khoan", cb2).status(), "Thu hồi quyền có hiệu lực ngay");
    }

    // ---------------- 12c. Sinh viên đổi thông tin phải qua Admin duyệt ----------------

    @Test @Order(15)
    void t12c_yeuCauThayDoiThongTin() throws Exception {
        String hoTenCu = (String) get("/api/sinh-vien/thong-tin", sv1).map().get("hoTen");
        put("/api/sinh-vien/cap-nhat", sv1, "{\"hoTen\":\"Ten Tu Sua\",\"ngaySinh\":\"2004-05-20\"}");
        Map<String, Object> sau = get("/api/sinh-vien/thong-tin", sv1).map();
        assertEquals(hoTenCu, sau.get("hoTen"), "Không sửa thẳng họ tên");
        assertEquals("2004-05-20", sau.get("ngaySinh"), "Ngày sinh sửa trực tiếp được");

        assertEquals(400, post("/api/yeu-cau-thay-doi/gui", sv1, "{\"lyDo\":\"khong doi gi\"}").status(), "Phải có ít nhất 1 trường");
        Kq gui = post("/api/yeu-cau-thay-doi/gui", sv1, "{\"hoTenMoi\":\"Nguyen Van Moi\",\"lyDo\":\"Sai chinh ta\"}");
        assertEquals(200, gui.status(), gui.body());
        long ycId = id(gui.map().get("id"));
        assertEquals("Chờ duyệt", get("/api/yeu-cau-thay-doi/cua-toi", sv1).map().get("trangThai"));
        assertEquals(200, put("/api/admin/yeu-cau/" + ycId + "/chap-nhan", admin, "{}").status());
        assertEquals("Nguyen Van Moi", get("/api/sinh-vien/thong-tin", sv1).map().get("hoTen"), "Admin duyệt -> hồ sơ đổi");
    }

    // ---------------- 12d. Sự kiện cũ có trạng thái duyệt NULL -> Chờ duyệt, Admin duyệt mới công bố ----------------

    @Test @Order(16)
    void t12d_suKienNull_thanhChoDuyet() throws Exception {
        com.eventmanager.backend.entity.SuKien sk = new com.eventmanager.backend.entity.SuKien();
        sk.setMaSuKien("SK-NULL-01");
        sk.setTenSuKien("Su kien du lieu cu");
        sk.setDiaDiem("Hoi truong");
        sk.setThoiGianBatDau(LocalDateTime.now().plusDays(9));
        sk.setThoiGianKetThuc(LocalDateTime.now().plusDays(9).plusHours(2));
        sk.setSoLuongToiDa(10);
        sk.setTrangThai("Sắp diễn ra");
        long id = suKienRepo.save(sk).getId(); // trang_thai_duyet = NULL
        assertEquals(404, get("/api/su-kien/" + id, sv1).status(), "NULL không được công bố");

        dongBoDuLieuCu.chuanHoa();
        assertEquals("Chờ duyệt", suKienRepo.findById(id).orElseThrow().getTrangThaiDuyet(), "NULL -> Chờ duyệt");
        assertEquals(404, get("/api/su-kien/" + id, sv1).status(), "Chờ duyệt vẫn bị ẩn");

        assertEquals(400, put("/api/admin/su-kien/" + id + "/duyet", admin, "{}").status(), "Chưa có nội dung kế hoạch");
        sk = suKienRepo.findById(id).orElseThrow();
        sk.setMucDich("x");
        sk.setChuongTrinh("x");
        sk.setPhanCongNhiemVu("x");
        sk.setKinhPhi("x");
        suKienRepo.save(sk);
        assertEquals(200, put("/api/admin/su-kien/" + id + "/duyet", admin, "{}").status());
        assertEquals(200, get("/api/su-kien/" + id, sv1).status(), "Admin duyệt -> sinh viên thấy");
    }

    // ---------------- 12e. Phân công cũ chỉ có cột ten_dang_nhap_can_bo vẫn dùng được ----------------

    @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test @Order(17)
    void t12e_phanCongCotCu() throws Exception {
        com.eventmanager.backend.entity.SuKien sk = new com.eventmanager.backend.entity.SuKien();
        sk.setMaSuKien("SK-PC-CU");
        sk.setTenSuKien("Su kien phan cong cu");
        sk.setDiaDiem("Hoi truong");
        sk.setThoiGianBatDau(LocalDateTime.now().plusDays(8));
        sk.setThoiGianKetThuc(LocalDateTime.now().plusDays(8).plusHours(2));
        sk.setSoLuongToiDa(10);
        sk.setTrangThai("Sắp diễn ra");
        sk.setTrangThaiDuyet("Đã duyệt");
        long id = suKienRepo.save(sk).getId();
        // Dòng cũ: cột mới rỗng, tên cán bộ chỉ nằm ở cột cũ
        jdbc.update("INSERT INTO phan_cong (su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach, ngay_phan_cong)"
                + " VALUES (?, '', 'canbo03', 'Hau can', NOW())", id);

        assertTrue(rows(get("/api/can-bo/su-kien", cb3)).stream().anyMatch(r -> id(r.get("id")) == id), "Cán bộ thấy sự kiện từ dòng cũ");
        assertEquals("canbo03", rows(get("/api/admin/su-kien/" + id + "/phan-cong", admin)).get(0).get("tenDangNhap"), "Admin thấy tên cán bộ");
        assertEquals(400, post("/api/admin/su-kien/" + id + "/phan-cong", admin,
                "{\"tenDangNhap\":\"canbo03\",\"vaiTroPhuTrach\":\"Lap\"}").status(), "Không phân công trùng với dòng cũ");

        assertEquals(200, post("/api/admin/su-kien/" + id + "/phan-cong", admin,
                "{\"tenDangNhap\":\"canbo01\",\"vaiTroPhuTrach\":\"Truyen thong\"}").status(), "Phân công mới thành công");
        assertEquals("canbo01", jdbc.queryForObject("SELECT ten_dang_nhap_can_bo FROM phan_cong WHERE su_kien_id = ? AND ten_dang_nhap = 'canbo01'",
                String.class, id), "Dòng mới ghi cả cột cũ");
    }

    // ---------------- 12f. Được cấp quyền quản lý tài khoản nhưng không leo thang thành Admin ----------------

    @Test @Order(18)
    void t12f_khongLeoThangThanhAdmin() throws Exception {
        long cb2Id = taiKhoanRepo.findByTenDangNhap("canbo02").orElseThrow().getId();
        long adminId = taiKhoanRepo.findByTenDangNhap("admin").orElseThrow().getId();
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + cb2Id + "/quyen", admin,
                "{\"dsMaQuyen\":[\"QL_TAI_KHOAN\",\"PHAN_QUYEN\"]}").status());
        String c = dangNhap("canbo02", "canbo123");

        assertEquals(403, post("/api/admin/tai-khoan", c, "{\"tenDangNhap\":\"admin_gia\",\"matKhau\":\"123456\","
                + "\"vaiTro\":\"ADMIN\",\"hoTen\":\"Gia\",\"email\":\"gia@epu.edu.vn\"}").status(), "Không tạo được Admin");
        assertEquals(403, put("/api/admin/tai-khoan/" + adminId + "/dat-lai-mat-khau", c,
                "{\"matKhauMoi\":\"hack123\"}").status(), "Không đặt lại mật khẩu Admin");
        assertEquals(401, post("/api/auth/login", null, "{\"tenDangNhap\":\"admin\",\"matKhau\":\"hack123\"}").status());
        assertEquals(403, put("/api/admin/phan-quyen/tai-khoan/" + cb2Id + "/vai-tro", c,
                "{\"vaiTro\":\"ADMIN\"}").status(), "Không tự đổi thành Admin");
        assertEquals(403, put("/api/admin/phan-quyen/tai-khoan/" + cb2Id + "/quyen", c,
                "{\"dsMaQuyen\":[\"QL_SU_KIEN\"]}").status(), "Không tự cấp quyền cho mình");
        assertEquals("CAN_BO", taiKhoanRepo.findByTenDangNhap("canbo02").orElseThrow().getVaiTro());

        // Quyền ủy thác vẫn dùng được cho tài khoản thường
        assertEquals(200, post("/api/admin/tai-khoan", c, "{\"tenDangNhap\":\"sv_uythac\",\"matKhau\":\"123456\","
                + "\"vaiTro\":\"HOC_SINH\",\"hoTen\":\"SV Uy Thac\",\"email\":\"svuythac@epu.edu.vn\",\"maSo\":\"SV9001\"}").status());

        // Thu hồi quyền để không ảnh hưởng test khác
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + cb2Id + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());
    }

    // ---------------- 12g. Trạng thái tài khoản kiểu cũ được chuẩn hóa ----------------

    @Test @Order(19)
    void t12g_trangThaiTaiKhoanCu() throws Exception {
        TaiKhoan tk = taiKhoanRepo.findByTenDangNhap("hocsinh02").orElseThrow();
        tk.setTrangThai("Hoạt động");
        taiKhoanRepo.save(tk);
        dongBoDuLieuCu.chuanHoa();
        assertEquals("HOAT_DONG", taiKhoanRepo.findByTenDangNhap("hocsinh02").orElseThrow().getTrangThai());
        Map<String, Object> tkStat = get("/api/admin/tai-khoan/thong-ke", admin).map();
        assertEquals(((Number) tkStat.get("tongTaiKhoan")).longValue(),
                ((Number) tkStat.get("dangHoatDong")).longValue() + ((Number) tkStat.get("biKhoa")).longValue(),
                "Hoạt động + Bị khóa = Tổng");
    }

    // ---------------- 12h. Đổi vai trò: thu hồi quyền cấp riêng và phân công cũ ----------------

    @Test @Order(20)
    void t12h_doiVaiTro_thuHoiQuyenVaPhanCong() throws Exception {
        assertEquals(400, post("/api/admin/tai-khoan", admin, "{\"tenDangNhap\":\"sv_thieuma\",\"matKhau\":\"123456\","
                + "\"vaiTro\":\"HOC_SINH\",\"hoTen\":\"Thieu Ma\",\"email\":\"thieuma@epu.edu.vn\"}").status(), "Sinh viên bắt buộc có Mã SV");
        long tkId = id(post("/api/admin/tai-khoan", admin, "{\"tenDangNhap\":\"cb_doivt\",\"matKhau\":\"123456\","
                + "\"vaiTro\":\"CAN_BO\",\"hoTen\":\"CB Doi Vai Tro\",\"email\":\"cbdoivt@epu.edu.vn\",\"maSo\":\"NV9001\"}").map().get("id"));
        long sk = id(post("/api/admin/su-kien", admin, suKienJson("Su kien doi vai tro", 12, 30)).map().get("id"));
        assertEquals(200, post("/api/admin/su-kien/" + sk + "/phan-cong", admin,
                "{\"tenDangNhap\":\"cb_doivt\",\"vaiTroPhuTrach\":\"Hau can\"}").status());
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + tkId + "/quyen", admin,
                "{\"dsMaQuyen\":[\"QL_SU_KIEN\"]}").status());
        assertEquals(200, get("/api/admin/su-kien", dangNhap("cb_doivt", "123456")).status(), "Có quyền riêng QL_SU_KIEN");

        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + tkId + "/vai-tro", admin, "{\"vaiTro\":\"HOC_SINH\"}").status());
        String moi = dangNhap("cb_doivt", "123456");
        assertEquals(403, get("/api/admin/su-kien", moi).status(), "Quyền riêng cũ bị thu hồi");
        assertFalse(rows(get("/api/admin/su-kien/" + sk + "/phan-cong", admin)).stream()
                .anyMatch(r -> "cb_doivt".equals(r.get("tenDangNhap"))), "Phân công cũ bị thu hồi");
        assertEquals(200, get("/api/sinh-vien/thong-tin", moi).status(), "Dùng được chức năng sinh viên");
    }

    // ---------------- 12i. Được cấp quyền duyệt nhưng không tự duyệt bài của mình ----------------

    @Test @Order(21)
    void t12i_khongTuDuyet() throws Exception {
        long cb1Id = taiKhoanRepo.findByTenDangNhap("canbo01").orElseThrow().getId();
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + cb1Id + "/quyen", admin,
                "{\"dsMaQuyen\":[\"DUYET_KE_HOACH\",\"DUYET_THONG_BAO\"]}").status());
        String c = dangNhap("canbo01", "canbo123");
        long kh = id(post("/api/can-bo/ke-hoach?gui=true", c, keHoachJson("Tu duyet ke hoach", 30, 10)).map().get("id"));
        assertEquals(403, put("/api/admin/su-kien/" + kh + "/duyet", c, "{}").status(), "Không tự duyệt kế hoạch");
        long tb = id(post("/api/can-bo/thong-bao?gui=true", c,
                "{\"tieuDe\":\"Tu duyet TB\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").map().get("id"));
        assertEquals(403, put("/api/admin/thong-bao/" + tb + "/duyet", c, "{}").status(), "Không tự duyệt thông báo");

        // Duyệt bài của người khác vẫn được (quyền ủy thác có tác dụng)
        long khKhac = id(post("/api/can-bo/ke-hoach?gui=true", cb3, keHoachJson("Ke hoach cb3", 31, 10)).map().get("id"));
        assertEquals(200, put("/api/admin/su-kien/" + khKhac + "/duyet", c, "{}").status());
        // Admin vẫn duyệt được kế hoạch của canbo01
        assertEquals(200, put("/api/admin/su-kien/" + kh + "/duyet", admin, "{}").status());
        assertEquals(200, put("/api/admin/phan-quyen/tai-khoan/" + cb1Id + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());
    }

    // ---------------- 12j. Cấp / thu hồi quyền đồng bộ: dùng được đúng phần được cấp, không vượt quyền ----------------

    @Test @Order(22)
    void t12j_capThuHoiQuyenDongBo() throws Exception {
        long cb4Id = taiKhoanRepo.findByTenDangNhap("canbo04").orElseThrow().getId();
        long cb2Id = taiKhoanRepo.findByTenDangNhap("canbo02").orElseThrow().getId();
        long sv2Id = taiKhoanRepo.findByTenDangNhap("hocsinh02").orElseThrow().getId();
        String q = "/api/admin/phan-quyen/tai-khoan/";

        // Chỉ cấp được quyền có màn hình cho vai trò đó
        assertEquals(400, put(q + sv2Id + "/quyen", admin, "{\"dsMaQuyen\":[\"QL_SU_KIEN\"]}").status(), "Sinh viên không nhận quyền quản trị");
        assertEquals(400, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[\"DANG_KY_SU_KIEN\"]}").status(), "Cán bộ không nhận quyền đăng ký");

        // DUYET_KE_HOACH: xem được, duyệt được, không sửa / tạo / phân công
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[\"DUYET_KE_HOACH\"]}").status());
        String c4 = dangNhap("canbo04", "canbo123");
        assertTrue(get("/api/tai-khoan/toi", c4).body().contains("DUYET_KE_HOACH"), "Giao diện nhận được quyền");
        assertEquals(200, get("/api/admin/su-kien", c4).status(), "Xem danh sách kế hoạch cần duyệt");
        long kh = id(post("/api/can-bo/ke-hoach?gui=true", cb1, keHoachJson("Ke hoach cho cb4 duyet", 32, 10)).map().get("id"));
        assertEquals(200, get("/api/admin/su-kien/" + kh, c4).status(), "Xem chi tiết kế hoạch");
        assertEquals(403, put("/api/admin/su-kien/" + kh, c4, suKienJson("Sua trai quyen", 32, 10)).status(), "Không sửa");
        assertEquals(403, post("/api/admin/su-kien", c4, suKienJson("Tao trai quyen", 33, 10)).status(), "Không tạo");
        assertEquals(403, post("/api/admin/su-kien/" + kh + "/phan-cong", c4,
                "{\"tenDangNhap\":\"canbo03\",\"vaiTroPhuTrach\":\"x\"}").status(), "Không phân công");
        assertEquals(200, put("/api/admin/su-kien/" + kh + "/duyet", c4, "{}").status(), "Duyệt kế hoạch người khác");

        // Thu hồi -> bị chặn ngay (token cũ vẫn dùng nhưng quyền đọc lại từ CSDL)
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());
        assertEquals(403, get("/api/admin/su-kien", c4).status(), "Thu hồi thì bị chặn");
        assertFalse(get("/api/tai-khoan/toi", c4).body().contains("DUYET_KE_HOACH"));

        // DUYET_THONG_BAO: xem / duyệt / đăng, không soạn hay sửa bằng API của Admin
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[\"DUYET_THONG_BAO\"]}").status());
        long tb = id(post("/api/can-bo/thong-bao?gui=true", cb1,
                "{\"tieuDe\":\"TB cho cb4 duyet\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").map().get("id"));
        assertEquals(200, get("/api/admin/thong-bao", c4).status());
        assertEquals(403, post("/api/admin/thong-bao", c4, "{\"tieuDe\":\"x\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").status(),
                "Không soạn thông báo kiểu Admin (bỏ qua duyệt)");
        assertEquals(403, put("/api/admin/thong-bao/" + tb, c4, "{\"tieuDe\":\"x\",\"noiDung\":\"x\",\"doiTuong\":\"Sinh viên\"}").status());
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/duyet", c4, "{}").status());
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/dang", c4, "{}").status());

        // PHAN_QUYEN: xem tài khoản để chọn, chỉ cấp / thu hồi quyền mình đang có
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[\"PHAN_QUYEN\"]}").status());
        assertEquals(200, get("/api/admin/tai-khoan", c4).status(), "Xem danh sách tài khoản");
        assertEquals(403, post("/api/admin/tai-khoan", c4, "{\"tenDangNhap\":\"x_cb4\",\"matKhau\":\"123456\","
                + "\"vaiTro\":\"CAN_BO\",\"hoTen\":\"X\",\"email\":\"xcb4@epu.edu.vn\"}").status(), "Không tạo tài khoản");
        assertEquals(403, put(q + cb2Id + "/quyen", c4, "{\"dsMaQuyen\":[\"QL_TAI_KHOAN\"]}").status(), "Không cấp quyền mình không có");
        assertEquals(200, put(q + cb2Id + "/quyen", c4, "{\"dsMaQuyen\":[\"PHAN_QUYEN\"]}").status());
        assertEquals(200, put(q + cb2Id + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());

        // QL_SU_KIEN (không phải Admin): tạo sự kiện phải chờ duyệt, xem được danh sách cán bộ để phân công
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[\"QL_SU_KIEN\"]}").status());
        Kq tao = post("/api/admin/su-kien", c4, suKienJson("Su kien cb4 tao", 34, 10));
        assertEquals(200, tao.status(), tao.body());
        assertEquals("Chưa có kế hoạch", tao.map().get("trangThaiDuyet"), "Không tự công bố");
        assertEquals(200, get("/api/admin/can-bo", c4).status());
        assertEquals(200, put(q + cb4Id + "/quyen", admin, "{\"dsMaQuyen\":[]}").status());
    }

    // ---------------- 14. Admin tạo -> chờ duyệt, phân công trước, cán bộ sửa kế hoạch, duyệt; xóa sự kiện ----------------

    @Test @Order(23)
    void t14_taoChoDuyet_phanCongTruoc_xoaSuKien() throws Exception {
        Kq tao = post("/api/admin/su-kien", admin, suKienJson("SK phan cong truoc", 40, 30));
        assertEquals("Chưa có kế hoạch", tao.map().get("trangThaiDuyet"), "Sự kiện mới tạo: chưa có kế hoạch");
        long sk = id(tao.map().get("id"));
        assertEquals(404, get("/api/su-kien/" + sk, sv1).status(), "Sinh viên chưa thấy");
        assertEquals(200, post("/api/admin/su-kien/" + sk + "/phan-cong", admin,
                "{\"tenDangNhap\":\"canbo02\",\"vaiTroPhuTrach\":\"Lập kế hoạch\"}").status(), "Phân công trước khi duyệt");
        assertTrue(rows(get("/api/can-bo/ke-hoach", cb2)).stream().anyMatch(r -> id(r.get("id")) == sk), "Cán bộ thấy kế hoạch được giao");
        assertEquals(400, put("/api/admin/su-kien/" + sk + "/duyet", admin, "{}").status(), "Chưa có kế hoạch thì không duyệt");
        assertEquals(400, put("/api/can-bo/ke-hoach/" + sk + "?gui=true", cb2, suKienJson("Thieu ke hoach", 40, 30)).status(),
                "Gửi duyệt phải đủ 4 mục kế hoạch");
        Kq lap = put("/api/can-bo/ke-hoach/" + sk + "?gui=true", cb2, keHoachJson("SK phan cong truoc (CB sua)", 40, 30));
        assertEquals(200, lap.status(), lap.body());
        assertEquals("Chờ duyệt", lap.map().get("trangThaiDuyet"));
        assertEquals("Giao luu", get("/api/admin/su-kien/" + sk, admin).map().get("mucDich"), "Admin đọc được nội dung kế hoạch");
        assertEquals(403, put("/api/can-bo/ke-hoach/" + sk + "?gui=true", cb4, keHoachJson("x", 40, 30)).status(), "Không được giao thì không sửa");
        assertEquals(403, del("/api/can-bo/ke-hoach/" + sk, cb2).status(), "Cán bộ được giao không xóa được sự kiện của Admin");
        assertEquals(200, put("/api/admin/su-kien/" + sk + "/duyet", admin, "{}").status());
        assertEquals(200, get("/api/su-kien/" + sk, sv1).status(), "Duyệt xong sinh viên mới thấy");

        // Xóa: có người đăng ký thì chặn, hủy hết đăng ký thì xóa được (kèm phân công)
        assertEquals(200, post("/api/dang-ky/dang-ky", sv1, "{\"suKienId\":" + sk + "}").status());
        Kq chan = del("/api/admin/su-kien/" + sk, admin);
        assertEquals(400, chan.status(), chan.body());
        var dk = dangKyRepo.findBySuKienIdAndTenDangNhap(sk, "hocsinh01").orElseThrow();
        assertEquals(200, put("/api/dang-ky/huy/" + dk.getId(), sv1, null).status());
        assertEquals(200, del("/api/admin/su-kien/" + sk, admin).status());
        assertEquals(404, get("/api/admin/su-kien/" + sk, admin).status());
        assertFalse(rows(get("/api/can-bo/ke-hoach", cb2)).stream().anyMatch(r -> id(r.get("id")) == sk), "Phân công bị xóa theo");
        assertEquals(403, del("/api/admin/su-kien/" + sk, cb1).status(), "Cán bộ không xóa được sự kiện");
    }

    // ---------------- 15. Thông báo gửi đích danh nhiều người ----------------

    @Test @Order(24)
    void t15_thongBaoNhieuNguoiNhan() throws Exception {
        long tb = id(post("/api/admin/thong-bao", admin, "{\"tieuDe\":\"TB dich danh\",\"noiDung\":\"x\","
                + "\"doiTuong\":\"2 người được chọn\",\"nguoiNhan\":[\"canbo01\",\"hocsinh01\"]}").map().get("id"));
        assertEquals(200, put("/api/admin/thong-bao/" + tb + "/dang", admin, "{}").status());
        assertTrue(coTieuDe(get("/api/thong-bao/nhan", cb1), "TB dich danh"), "Cán bộ được chọn nhận được");
        assertTrue(coTieuDe(get("/api/sinh-vien/thong-bao", sv1), "TB dich danh"), "Sinh viên được chọn nhận được");
        assertFalse(coTieuDe(get("/api/thong-bao/nhan", cb2), "TB dich danh"), "Cán bộ không được chọn không nhận");
        assertFalse(coTieuDe(get("/api/sinh-vien/thong-bao", sv5), "TB dich danh"), "Sinh viên không được chọn không nhận");
        assertEquals(400, post("/api/admin/thong-bao", admin, "{\"tieuDe\":\"x\",\"noiDung\":\"x\","
                + "\"doiTuong\":\"1 người\",\"nguoiNhan\":[\"khong_ton_tai\"]}").status());
    }

    // ---------------- 13. Hồi quy: các màn hình chính trả dữ liệu ----------------

    @Test @Order(13)
    void t13_hoiQuy() throws Exception {
        for (String u : List.of("/api/admin/tong-quan", "/api/admin/bao-cao", "/api/admin/su-kien", "/api/admin/thong-bao",
                "/api/admin/thong-bao/dem", "/api/admin/tai-khoan", "/api/admin/yeu-cau", "/api/admin/phan-quyen/quyen",
                "/api/admin/can-bo", "/api/cong-viec/thong-ke", "/api/thongke/tong-quan", "/api/thongke/bao-cao")) {
            assertEquals(200, get(u, admin).status(), u);
        }
        for (String u : List.of("/api/can-bo/tong-quan", "/api/can-bo/su-kien", "/api/can-bo/thong-bao", "/api/can-bo/ke-hoach",
                "/api/thong-bao/nhan", "/api/cong-viec/danh-sach", "/api/cong-viec/su-kien", "/api/cong-viec/nhan-su",
                "/api/dang-ky/theo-su-kien", "/api/tai-lieu/danh-sach", "/api/thongke/bao-cao?tuNgay=2026-01-01&denNgay=2026-12-31")) {
            assertEquals(200, get(u, cb1).status(), u);
        }
        for (String u : List.of("/api/su-kien/danh-sach", "/api/dang-ky/cua-toi",
                "/api/sinh-vien/thong-tin", "/api/sinh-vien/thong-bao", "/api/tai-khoan/toi")) {
            assertEquals(200, get(u, sv1).status(), u);
        }
        // Sinh viên không thấy sự kiện chưa duyệt (dữ liệu mẫu SK101/SK102 đang chờ duyệt)
        assertFalse(get("/api/su-kien/danh-sach", sv1).body().contains("SK101"));
        // Báo cáo cán bộ chỉ tính sự kiện được giao: cán bộ không được giao gì thì 0
        assertEquals(0, ((Number) get("/api/thongke/bao-cao", cb4).map().get("tongSuKien")).intValue());
    }

    /** MockMvc tự mã hóa URL, nên chỉ trả nguyên chuỗi. */
    private static String enc(String s) {
        return s;
    }
}
