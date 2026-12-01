package com.eventmanager.backend.security;

import com.eventmanager.backend.admin.common.TrangThaiSuKien;
import com.eventmanager.backend.admin.common.HangSo;
import com.eventmanager.backend.admin.common.LoiNghiepVu;
import com.eventmanager.backend.entity.PhanCong;
import com.eventmanager.backend.repository.PhanCongRepository;
import com.eventmanager.backend.repository.SuKienRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Danh tính và phạm vi dữ liệu của người đang gọi API.
 * Tên đăng nhập luôn lấy từ token (không tin giá trị client gửi lên).
 */
@Component
public class PhamVi {

    private final PhanCongRepository phanCongRepo;
    private final SuKienRepository suKienRepo;

    public PhamVi(PhanCongRepository phanCongRepo, SuKienRepository suKienRepo) {
        this.phanCongRepo = phanCongRepo;
        this.suKienRepo = suKienRepo;
    }

    public static String ten(Authentication auth) {
        if (auth == null || auth.getName() == null) throw new LoiNghiepVu(401, "Bạn chưa đăng nhập");
        return auth.getName();
    }

    public static boolean co(Authentication auth, String vaiTro) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + vaiTro));
    }

    public static boolean laAdmin(Authentication auth) {
        return co(auth, HangSo.ADMIN);
    }

    /**
     * Người không phải Admin được cấp quyền duyệt (DUYET_KE_HOACH / DUYET_THONG_BAO)
     * không được tự duyệt kế hoạch / thông báo do chính mình tạo.
     */
    public static void chanTuDuyet(String nguoiTao, String loai) {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || laAdmin(auth) || nguoiTao == null) return;
        if (nguoiTao.equals(auth.getName())) {
            throw new LoiNghiepVu(403, "Không được tự duyệt " + loai + " do chính mình tạo");
        }
    }

    /** Id các sự kiện đã duyệt mà cán bộ đang được phân công. */
    public Set<Long> suKienDuocGiao(String tenDangNhap) {
        Set<Long> ids = new LinkedHashSet<>();
        for (PhanCong pc : phanCongRepo.findByTenDangNhap(tenDangNhap)) {
            suKienRepo.findById(pc.getSuKienId())
                    .filter(sk -> TrangThaiSuKien.daDuyet(sk))
                    .ifPresent(sk -> ids.add(sk.getId()));
        }
        return ids;
    }

    /** null = Admin (xem tất cả); ngược lại là tập sự kiện được giao của cán bộ. */
    public Set<Long> phamViSuKien(Authentication auth) {
        return laAdmin(auth) ? null : suKienDuocGiao(ten(auth));
    }

    public void kiemTraSuKien(Authentication auth, Long suKienId) {
        if (laAdmin(auth)) return;
        if (suKienId == null || !suKienDuocGiao(ten(auth)).contains(suKienId)) {
            throw new LoiNghiepVu(403, "Sự kiện này không thuộc phạm vi bạn được phân công");
        }
    }
}
