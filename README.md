# Hệ thống quản lý sự kiện Liên chi đoàn CNTT (EPU)

Bài tập lớn môn Java. Ứng dụng có ba phân hệ: **Quản trị viên**, **Cán bộ sự kiện** và **Sinh viên**.

## Thành viên nhóm

| Vai trò | Họ và tên |
|---|---|
| Nhóm trưởng | Trần Ngọc Anh |
| Thành viên | Đặng Hồng Thái |
| Thành viên | Vương Thanh Thúy |

## Cấu trúc dự án

| Thư mục | Nội dung |
|---|---|
| `backend/` | Spring Boot (Gradle): REST API, Spring Security + JWT, JPA/Hibernate, MySQL |
| `frontend/` | Java Swing (Maven): giao diện desktop, gọi backend qua `ApiClient` |

Luồng dữ liệu:

```
Swing (FE)  --HTTP/JSON + JWT-->  Controller  -->  Service  -->  Repository (JPA)  -->  MySQL
```

Frontend không kết nối thẳng CSDL. Bảng được Hibernate tự tạo / bổ sung cột (`ddl-auto=update`).

## Cài đặt và chạy

### 1. Yêu cầu

- JDK 17
- MySQL 8

### 2. Tạo CSDL

```sql
CREATE DATABASE IF NOT EXISTS event_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Cấu hình kết nối

Chép `backend/db.local.properties.example` thành `backend/db.local.properties` rồi điền mật khẩu MySQL của máy bạn.
File này đã nằm trong `.gitignore`, không đẩy lên Git.

Các biến môi trường tùy chọn:

| Biến | Ý nghĩa | Mặc định |
|---|---|---|
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | Kết nối MySQL | `localhost:3306/event_management_db`, `root` |
| `JWT_SECRET` | Khóa ký JWT (>= 32 ký tự). Bỏ trống thì mỗi lần khởi động sinh khóa mới (phải đăng nhập lại) | trống |
| `SEED_DEMO` | `true`: tạo dữ liệu mẫu để demo. `false`: không tạo dữ liệu mẫu | `true` |
| `ADMIN_MAT_KHAU` | Khi `SEED_DEMO=false` và CSDL chưa có tài khoản: tạo tài khoản `admin` với mật khẩu này (>= 6 ký tự) | trống |
| `UPLOAD_DIR` | Thư mục lưu file tài liệu sự kiện | `uploads/tai-lieu` |

### 4. Chạy backend (cổng 8080)

```powershell
cd backend; .\gradlew.bat bootRun
```

### 5. Chạy frontend

```powershell
cd frontend; .\mvnw.cmd compile exec:java
```

### 6. Tài khoản demo (khi `SEED_DEMO=true`)

| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên | `admin` | `admin123` |
| Cán bộ sự kiện | `canbo01` … `canbo14` (`canbo15` bị khóa sẵn để demo) | `canbo123` |
| Sinh viên | `hocsinh01` … `hocsinh14` | `hs123` |

Mật khẩu được lưu dạng BCrypt. Mỗi người tự đổi mật khẩu ở menu tài khoản → **Đổi mật khẩu**.
Khi dùng dữ liệu thật, hãy đặt `SEED_DEMO=false`.

### 7. Chạy kiểm thử backend

```powershell
cd backend; .\gradlew.bat test
```

Test dùng CSDL H2 trong bộ nhớ, không đụng tới MySQL.

## Phân quyền

- Danh tính người dùng luôn lấy từ **JWT** (header `Authorization: Bearer <token>`), API không nhận `tenDangNhap` do client gửi lên.
- Mỗi tài khoản có một vai trò: `ADMIN`, `CAN_BO`, `HOC_SINH`. Mỗi vai trò có bộ quyền mặc định.
- Admin có thể **cấp thêm quyền riêng** cho tài khoản **Cán bộ** (màn Phân quyền): `QL_TAI_KHOAN`, `PHAN_QUYEN`, `QL_SU_KIEN`, `DUYET_KE_HOACH`, `DUYET_THONG_BAO`. Các quyền khác hiện "không cấp cho vai trò này" và không tích được. Quyền cấp riêng có hiệu lực ở API (backend đọc lại quyền ở mỗi request nên cấp / thu hồi có tác dụng ngay); giao diện mỗi vai trò giữ nguyên các màn hình của vai trò đó.
- Chống vượt quyền: người không phải Admin không thao tác trên tài khoản Admin, không tự đổi quyền của mình, chỉ cấp / thu hồi quyền chính mình có, không tự duyệt kế hoạch / thông báo của mình; `DUYET_KE_HOACH` chỉ xem và duyệt / từ chối (không sửa, tạo, phân công); sự kiện do người không phải Admin tạo phải chờ duyệt.
- Ngoài quyền theo URL, backend còn giới hạn phạm vi dữ liệu: cán bộ chỉ thao tác sự kiện được phân công, sinh viên chỉ dữ liệu của mình.

## Phân hệ Sinh viên

### Use case → API → màn hình

| Use case | API | Màn hình |
|---|---|---|
| Xem danh sách / tìm kiếm / lọc theo ngày | `GET /api/su-kien/danh-sach?tuKhoa=&tuNgay=yyyy-MM-dd&denNgay=` | `TraCuuSuKien` |
| Xem chi tiết sự kiện | `GET /api/su-kien/{id}` | hộp thoại `ChiTietSuKien` |
| Đăng ký tham gia | `POST /api/dang-ky/dang-ky` `{suKienId}` | nút "Đăng ký tham gia" |
| Xem thông tin đăng ký | `GET /api/dang-ky/cua-toi` | `SuKienCuaToi` |
| Hủy đăng ký | `PUT /api/dang-ky/huy/{id}` | nút "Hủy đăng ký" |
| Xem trạng thái tham gia | `GET /api/dang-ky/trang-thai?suKienId=` | cột Trạng thái + hộp thoại chi tiết |
| Xem thông tin cá nhân | `GET /api/sinh-vien/thong-tin` | `ThongTinCaNhan` |
| Cập nhật ngày sinh | `PUT /api/sinh-vien/cap-nhat` `{ngaySinh}` | nút "Lưu / Gửi yêu cầu" |
| Gửi yêu cầu đổi họ tên / email / SĐT / lớp | `POST /api/yeu-cau-thay-doi/gui`, xem kết quả: `GET /api/yeu-cau-thay-doi/cua-toi` | nút "Lưu / Gửi yêu cầu" (Admin duyệt ở màn Tài khoản) |
| Xem thông báo | `GET /api/sinh-vien/thong-bao` | `ThongBaoSinhVien` |
| Đổi mật khẩu | `PUT /api/tai-khoan/doi-mat-khau` `{matKhauCu, matKhauMoi}` | menu tài khoản → Đổi mật khẩu |

### Bảng dữ liệu chính

| Bảng | Cột chính |
|---|---|
| `su_kien` | ma_su_kien, ten_su_kien, mo_ta, dia_diem, thoi_gian_bat_dau, thoi_gian_ket_thuc, so_luong_toi_da, don_vi_to_chuc, trang_thai, trang_thai_duyet |
| `dang_ky_su_kien` | su_kien_id, ten_dang_nhap, ngay_dang_ky, trang_thai (UNIQUE su_kien_id + ten_dang_nhap) |
| `sinh_vien` | ten_dang_nhap (UNIQUE), ma_sinh_vien, ho_ten, ngay_sinh, lop, email, so_dien_thoai |
| `yeu_cau_thay_doi` | ten_dang_nhap, ho_ten_moi, email_moi, so_dien_thoai_moi, lop_moi, ly_do, trang_thai |

Bảng cũ `nguoi_tham_gia` không còn được dùng (dữ liệu đăng ký / điểm danh nằm ở `dang_ky_su_kien`).

### Quy tắc nghiệp vụ (kiểm tra ở backend)

- Chỉ sự kiện đã được Admin duyệt mới hiện cho sinh viên.
- Không đăng ký sự kiện đã hủy / đã kết thúc / đã bắt đầu; không đăng ký trùng; không vượt `so_luong_toi_da` (kể cả khi nhiều người đăng ký cùng lúc).
- Hủy rồi đăng ký lại thì dùng lại dòng cũ.
- Chỉ hủy khi trạng thái là "Đã đăng ký" và sự kiện chưa bắt đầu.
- Đổi họ tên / email / SĐT / lớp phải qua Admin duyệt; email đúng định dạng và không trùng tài khoản khác; SĐT gồm 10 số, bắt đầu bằng 0.
