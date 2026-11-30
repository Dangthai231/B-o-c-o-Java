package com.eventmanager.backend.controller;

import com.eventmanager.backend.admin.common.TrangThaiSuKien;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.common.LoiNghiepVu;
import com.eventmanager.backend.entity.SuKien;
import com.eventmanager.backend.entity.TaiLieuSuKien;
import com.eventmanager.backend.repository.SuKienRepository;
import com.eventmanager.backend.repository.TaiLieuRepository;
import com.eventmanager.backend.security.PhamVi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Tài liệu sự kiện: file được lưu thật trong thư mục app.upload-dir (vẫn còn sau khi khởi động lại),
 * thông tin lưu ở bảng tai_lieu_su_kien. Cán bộ chỉ thao tác tài liệu của sự kiện được phân công.
 */
@RestController
@RequestMapping("/api/tai-lieu")
public class TaiLieuController {

    private final TaiLieuRepository repo;
    private final SuKienRepository suKienRepo;
    private final PhamVi phamVi;
    private final Path thuMuc;

    public TaiLieuController(TaiLieuRepository repo, SuKienRepository suKienRepo, PhamVi phamVi,
                             @Value("${app.upload-dir:uploads/tai-lieu}") String uploadDir) {
        this.repo = repo;
        this.suKienRepo = suKienRepo;
        this.phamVi = phamVi;
        this.thuMuc = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    // Danh sách tài liệu (tùy chọn lọc theo sự kiện), giới hạn theo phạm vi người gọi
    @GetMapping("/danh-sach")
    public List<Map<String, Object>> getDanhSach(@RequestParam(required = false) Long suKienId, Authentication auth) {
        if (suKienId != null) phamVi.kiemTraSuKien(auth, suKienId);
        Set<Long> phamViSk = phamVi.phamViSuKien(auth);
        Map<Long, String> tenSk = new HashMap<>();
        List<Map<String, Object>> kq = new ArrayList<>();
        for (TaiLieuSuKien t : repo.findAllByOrderByIdDesc()) {
            if (suKienId != null && !suKienId.equals(t.getSuKienId())) continue;
            if (phamViSk != null && (t.getSuKienId() == null || !phamViSk.contains(t.getSuKienId()))) continue;
            kq.add(sangMap(t, tenSk));
        }
        return kq;
    }

    // Tải lên: multipart "file" + "suKienId"
    @PostMapping(value = "/tai-len", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> taiLen(@RequestParam("file") MultipartFile file, @RequestParam("suKienId") Long suKienId,
                                      Authentication auth) throws IOException {
        SuKien sk = suKienRepo.findById(suKienId).orElseThrow(() -> LoiNghiepVu.khongTimThay("sự kiện"));
        if (!TrangThaiSuKien.daDuyet(sk)) throw new LoiNghiepVu("Sự kiện chưa được duyệt");
        phamVi.kiemTraSuKien(auth, suKienId);
        if (file == null || file.isEmpty()) throw new LoiNghiepVu("Vui lòng chọn file cần tải lên");

        String tenGoc = Paths.get(Objects.requireNonNullElse(file.getOriginalFilename(), "tai-lieu")).getFileName().toString();
        if (tenGoc.length() > 200) tenGoc = tenGoc.substring(tenGoc.length() - 200);
        String duoi = tenGoc.contains(".") ? tenGoc.substring(tenGoc.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        String tenLuu = UUID.randomUUID() + (duoi.isEmpty() ? "" : "." + duoi.replaceAll("[^a-z0-9]", ""));

        Files.createDirectories(thuMuc);
        Path dich = thuMuc.resolve(tenLuu).normalize();
        if (!dich.startsWith(thuMuc)) throw new LoiNghiepVu("Tên file không hợp lệ");
        file.transferTo(dich);

        TaiLieuSuKien t = new TaiLieuSuKien();
        t.setTenTaiLieu(tenGoc);
        t.setLoai(duoi.isEmpty() ? "FILE" : duoi.toUpperCase(Locale.ROOT));
        t.setSoByte(file.getSize());
        t.setKichThuoc(dinhDangKichThuoc(file.getSize()));
        t.setNgayTaiLen(LocalDate.now());
        t.setNguoiTai(PhamVi.ten(auth));
        t.setSuKienId(suKienId);
        t.setTenFileLuu(tenLuu);
        return sangMap(repo.save(t), new HashMap<>());
    }

    @GetMapping("/{id}/tai-xuong")
    public ResponseEntity<byte[]> taiXuong(@PathVariable Long id, Authentication auth) throws IOException {
        TaiLieuSuKien t = layVaKiemTra(id, auth);
        if (!t.isCoFile()) throw new LoiNghiepVu(404, "Tài liệu này không có file đính kèm (dữ liệu cũ)");
        Path p = thuMuc.resolve(t.getTenFileLuu()).normalize();
        if (!p.startsWith(thuMuc) || !Files.exists(p)) throw new LoiNghiepVu(404, "File không còn trên máy chủ");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(t.getTenTaiLieu(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(Files.readAllBytes(p));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> xoa(@PathVariable Long id, Authentication auth) throws IOException {
        TaiLieuSuKien t = layVaKiemTra(id, auth);
        if (t.isCoFile()) {
            Path p = thuMuc.resolve(t.getTenFileLuu()).normalize();
            if (p.startsWith(thuMuc)) Files.deleteIfExists(p);
        }
        repo.delete(t);
        return Map.of("message", "Đã xóa tài liệu");
    }

    // Xuất danh sách tài liệu ra CSV (UTF-8 có BOM, mở trực tiếp bằng Excel)
    @GetMapping("/xuat")
    public ResponseEntity<byte[]> xuat(@RequestParam(required = false) Long suKienId, Authentication auth) {
        StringBuilder sb = new StringBuilder("﻿Tên tài liệu,Sự kiện,Loại,Kích thước,Ngày tải lên,Người tải\r\n");
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Map<String, Object> m : getDanhSach(suKienId, auth)) {
            sb.append(csv(m.get("tenTaiLieu"))).append(',').append(csv(m.get("tenSuKien"))).append(',')
                    .append(csv(m.get("loai"))).append(',').append(csv(m.get("kichThuoc"))).append(',')
                    .append(csv(m.get("ngayTaiLen") == null ? "" : ((LocalDate) m.get("ngayTaiLen")).format(f))).append(',')
                    .append(csv(m.get("nguoiTai"))).append("\r\n");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"DanhSachTaiLieu.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    // ==================== HÀM PHỤ ====================

    private TaiLieuSuKien layVaKiemTra(Long id, Authentication auth) {
        TaiLieuSuKien t = repo.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("tài liệu"));
        if (!PhamVi.laAdmin(auth)) phamVi.kiemTraSuKien(auth, t.getSuKienId());
        return t;
    }

    private Map<String, Object> sangMap(TaiLieuSuKien t, Map<Long, String> tenSk) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", t.getId());
        m.put("tenTaiLieu", t.getTenTaiLieu());
        m.put("loai", t.getLoai());
        m.put("kichThuoc", t.getKichThuoc());
        m.put("ngayTaiLen", t.getNgayTaiLen());
        m.put("nguoiTai", t.getNguoiTai());
        m.put("suKienId", t.getSuKienId());
        m.put("tenSuKien", t.getSuKienId() == null ? "" : tenSk.computeIfAbsent(t.getSuKienId(),
                k -> suKienRepo.findById(k).map(SuKien::getTenSuKien).orElse("")));
        m.put("coFile", t.isCoFile());
        return m;
    }

    private static String dinhDangKichThuoc(long b) {
        if (b < 1024) return b + " B";
        if (b < 1024 * 1024) return Math.round(b / 1024.0) + " KB";
        return String.format(Locale.ROOT, "%.1f MB", b / (1024.0 * 1024));
    }

    private static String csv(Object v) {
        String s = v == null ? "" : v.toString();
        if (s.startsWith("=") || s.startsWith("+") || s.startsWith("-") || s.startsWith("@")) s = "'" + s; // chống chèn công thức
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
