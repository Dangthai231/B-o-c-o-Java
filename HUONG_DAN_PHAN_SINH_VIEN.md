# Phần Sinh viên – Hệ thống quản lý sự kiện LCĐ CNTT (EPU)

## 1. Luồng dữ liệu

```
Swing (FE)  --HTTP/JSON + JWT-->  Spring Boot Controller  -->  Repository (JPA)  -->  MySQL
TraCuuSuKien   GET /api/su-kien/danh-sach   SuKienController   SuKienRepository   bảng su_kien
```

- FE **không** kết nối thẳng DB. FE gọi REST API qua `ApiClient`, nhận JSON, đổ lên `JTable`.
- Đăng nhập (`POST /api/auth/login`) trả về token JWT; `ApiClient` tự gửi token kèm mọi request.
  Backend lấy **người dùng từ token**, nên các API dưới đây không cần (và không nhận) tham số `tenDangNhap`.
- BE: `Entity` = 1 bảng, `Repository` = câu truy vấn (Spring tự sinh SQL từ tên hàm), `Controller` = API.
- Bảng tự được tạo nhờ `spring.jpa.hibernate.ddl-auto=update` khi chạy backend.

## 2. Use case → API → màn hình

| Use case | API | Màn hình FE |
|---|---|---|
| Xem danh sách / Tìm kiếm / Lọc theo ngày | `GET /api/su-kien/danh-sach?tuKhoa=&tuNgay=yyyy-MM-dd&denNgay=` | `TraCuuSuKien` |
| Xem chi tiết sự kiện | `GET /api/su-kien/{id}` | hộp thoại chi tiết (`HocSinhUI.hienChiTietSuKien`) |
| Đăng ký tham gia | `POST /api/dang-ky/dang-ky` `{suKienId}` | nút "Đăng ký tham gia" |
| Xem thông tin đăng ký | `GET /api/dang-ky/cua-toi` | `SuKienCuaToi` |
| Hủy đăng ký | `PUT /api/dang-ky/huy/{id}` | nút "Hủy đăng ký" |
| Xem trạng thái tham gia | `GET /api/dang-ky/trang-thai?suKienId=` | cột Trạng thái + hộp thoại chi tiết |
| Xem thông báo | `GET /api/sinh-vien/thong-bao` | `ThongBaoSinhVien` |
| Xem thông tin cá nhân | `GET /api/sinh-vien/thong-tin` | `ThongTinCaNhan` |
| Cập nhật ngày sinh | `PUT /api/sinh-vien/cap-nhat` | nút "Lưu thay đổi" |
| Đổi họ tên / email / SĐT / lớp | `POST /api/yeu-cau-thay-doi/gui`, `GET /api/yeu-cau-thay-doi/cua-toi` (Admin duyệt) | nút "Lưu thay đổi" |
| Đổi mật khẩu | `PUT /api/tai-khoan/doi-mat-khau` | menu tài khoản → "Đổi mật khẩu" (`DashboardHocSinh`) |

## 3. Bảng sử dụng

| Bảng | Cột chính |
|---|---|
| `su_kien` | ma_su_kien, ten_su_kien, mo_ta, dia_diem, thoi_gian_bat_dau, thoi_gian_ket_thuc, so_luong_toi_da, don_vi_to_chuc, trang_thai, trang_thai_duyet |
| `dang_ky_su_kien` | su_kien_id, ten_dang_nhap, ngay_dang_ky, trang_thai (UNIQUE su_kien_id + ten_dang_nhap) |
| `sinh_vien` | ten_dang_nhap (UNIQUE), ma_sinh_vien, ho_ten, ngay_sinh, lop, email, so_dien_thoai |
| `yeu_cau_thay_doi` | ten_dang_nhap, ho_ten_moi, email_moi, so_dien_thoai_moi, lop_moi, trang_thai |

## 4. Quy tắc nghiệp vụ (kiểm tra ở backend)

- Sinh viên chỉ thấy sự kiện Admin đã duyệt ("Đã duyệt").
- Không đăng ký sự kiện đã hủy / đã kết thúc / đã bắt đầu; không đăng ký trùng; không vượt `so_luong_toi_da`
  (kể cả khi nhiều người đăng ký cùng lúc).
- Hủy rồi đăng ký lại thì dùng lại dòng cũ.
- Chỉ hủy khi trạng thái "Đã đăng ký" và sự kiện chưa bắt đầu.
- Trạng thái "Đã tham gia" / "Vắng mặt" do Cán bộ điểm danh.
- Thông tin cá nhân: họ tên bắt buộc, email đúng dạng, SĐT 10 số bắt đầu bằng 0.

## 5. Chạy thử

1. Bật MySQL, tạo DB `event_management_db` (nếu chưa có); tạo `backend/db.local.properties` (xem README).
2. Chạy backend (`BackendApplication`). Lần đầu các seeder tạo sự kiện mẫu và hồ sơ 14 sinh viên.
3. Chạy frontend (`Login`), đăng nhập `hocsinh01` / `hs123`.
4. Kiểm tra trong MySQL: `SELECT * FROM dang_ky_su_kien;` sau khi bấm Đăng ký / Hủy.
