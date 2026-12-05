-- =====================================================================
-- CSDL: event_management_db  (Hệ thống quản lý sự kiện - Liên chi đoàn CNTT)
-- Cấu trúc bảng sinh từ các lớp @Entity (JPA/Hibernate, MySQL 8).
-- Dữ liệu mẫu lấy từ DataSeeder / AdminSeeder.
-- Mật khẩu đã băm BCrypt (không lưu mật khẩu gốc).
-- Tài khoản demo: admin / admin123, canbo01 / canbo123, hocsinh01 / hs123
-- Lưu ý: backend dùng spring.jpa.hibernate.ddl-auto=update nên tự tạo bảng;
--        file này dùng để nộp / khôi phục CSDL bằng tay.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS event_management_db
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE event_management_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS cong_viec;
DROP TABLE IF EXISTS dang_ky_su_kien;
DROP TABLE IF EXISTS phan_cong;
DROP TABLE IF EXISTS quyen;
DROP TABLE IF EXISTS sinh_vien;
DROP TABLE IF EXISTS su_kien;
DROP TABLE IF EXISTS tai_khoan;
DROP TABLE IF EXISTS tai_khoan_quyen;
DROP TABLE IF EXISTS tai_lieu_su_kien;
DROP TABLE IF EXISTS thong_bao;
DROP TABLE IF EXISTS vai_tro_quyen;
DROP TABLE IF EXISTS yeu_cau_thay_doi;

-- ============================ CẤU TRÚC BẢNG ============================

create table cong_viec (
        han_chot date,
        tien_do integer,
        id bigint not null auto_increment,
        ngay_tao datetime(6),
        su_kien_id bigint,
        ma_cv varchar(255),
        mo_ta TEXT,
        muc_do_uu_tien varchar(255),
        nguoi_giao varchar(255),
        nhan_su varchar(255),
        ten_cong_viec varchar(255),
        ten_su_kien varchar(255),
        trang_thai varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table dang_ky_su_kien (
        id bigint not null auto_increment,
        ngay_dang_ky datetime(6),
        su_kien_id bigint not null,
        ten_dang_nhap varchar(255) not null,
        trang_thai varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table phan_cong (
        id bigint not null auto_increment,
        ngay_phan_cong datetime(6),
        su_kien_id bigint not null,
        ten_dang_nhap varchar(255) not null,
        ten_dang_nhap_can_bo varchar(255),
        vai_tro_phu_trach varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table quyen (
        id bigint not null auto_increment,
        ma_quyen varchar(255) not null,
        mo_ta varchar(255),
        nhom varchar(255),
        ten_quyen varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table sinh_vien (
        ngay_sinh date,
        id bigint not null auto_increment,
        email varchar(255),
        ho_ten varchar(255),
        lop varchar(255),
        ma_sinh_vien varchar(255),
        so_dien_thoai varchar(255),
        ten_dang_nhap varchar(255) not null,
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table su_kien (
        so_luong_toi_da integer,
        id bigint not null auto_increment,
        thoi_gian_bat_dau datetime(6),
        thoi_gian_ket_thuc datetime(6),
        dia_diem varchar(255),
        don_vi_to_chuc varchar(255),
        ly_do_tu_choi TEXT,
        ma_su_kien varchar(255),
        mo_ta TEXT,
        nguoi_tao varchar(255),
        ten_su_kien varchar(255),
        trang_thai varchar(255),
        trang_thai_duyet varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table tai_khoan (
        id bigint not null auto_increment,
        ngay_tao datetime(6),
        email varchar(255),
        ho_ten varchar(255),
        ma_so varchar(255),
        mat_khau varchar(255) not null,
        so_dien_thoai varchar(255),
        ten_dang_nhap varchar(255) not null,
        trang_thai varchar(255),
        vai_tro varchar(255) not null,
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table tai_khoan_quyen (
        id bigint not null auto_increment,
        ngay_cap datetime(6),
        tai_khoan_id bigint not null,
        ma_quyen varchar(255) not null,
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table tai_lieu_su_kien (
        ngay_tai_len date,
        id bigint not null auto_increment,
        so_byte bigint,
        su_kien_id bigint,
        kich_thuoc varchar(255),
        loai varchar(255),
        nguoi_tai varchar(255),
        ten_file_luu varchar(255),
        ten_tai_lieu varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table thong_bao (
        ngay_gui date,
        id bigint not null auto_increment,
        ngay_dang datetime(6),
        doi_tuong varchar(255),
        ly_do_tu_choi TEXT,
        ma_thong_bao varchar(255),
        nguoi_tao varchar(255),
        noi_dung TEXT,
        tieu_de varchar(255),
        trang_thai varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table vai_tro_quyen (
        id bigint not null auto_increment,
        ma_quyen varchar(255) not null,
        vai_tro varchar(255) not null,
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

    create table yeu_cau_thay_doi (
        id bigint not null auto_increment,
        ngay_gui datetime(6),
        ngay_xu_ly datetime(6),
        email_moi varchar(255),
        ho_ten_moi varchar(255),
        lop_moi varchar(255),
        ly_do TEXT,
        ly_do_tu_choi TEXT,
        so_dien_thoai_moi varchar(255),
        ten_dang_nhap varchar(255) not null,
        trang_thai varchar(255),
        primary key (id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Ràng buộc UNIQUE giữ tên do Hibernate sinh (UK...) để khi chạy app (ddl-auto=update)
-- Hibernate nhận ra, không tạo thêm chỉ mục trùng:
--   dang_ky_su_kien(su_kien_id, ten_dang_nhap): 1 SV chỉ đăng ký 1 sự kiện 1 lần
--   phan_cong(su_kien_id, ten_dang_nhap)      : 1 cán bộ chỉ được phân công 1 lần / sự kiện
--   quyen(ma_quyen), sinh_vien(ten_dang_nhap), su_kien(ma_su_kien),
--   tai_khoan(ten_dang_nhap), tai_khoan_quyen(tai_khoan_id, ma_quyen), thong_bao(ma_thong_bao)

    alter table dang_ky_su_kien 
       add constraint UKp6scj0wvaggj1tcifvc19g6s7 unique (su_kien_id, ten_dang_nhap);

    alter table phan_cong 
       add constraint UKmfpuhnknyow95362fmwta86fr unique (su_kien_id, ten_dang_nhap);

    alter table quyen 
       add constraint UK9294padgkdj0sibvh7k57awyd unique (ma_quyen);

    alter table sinh_vien 
       add constraint UK29ktf1kt0dqn2e6l140ga1vwy unique (ten_dang_nhap);

    alter table su_kien 
       add constraint UK507h9yybyb84cevtf2se93u5u unique (ma_su_kien);

    alter table tai_khoan 
       add constraint UKgkh4qh51gkiu8ccu1ybn1q7h7 unique (ten_dang_nhap);

    alter table tai_khoan_quyen 
       add constraint UKkhw6y7u1nnp0hup9bjyiusm9m unique (tai_khoan_id, ma_quyen);

    alter table thong_bao 
       add constraint UKh9i06rt2q95ta50oxc4a5fp7c unique (ma_thong_bao);

    alter table vai_tro_quyen 
       add constraint UKhp1h4tjp4qj1jdpwoisvat850 unique (vai_tro, ma_quyen);


-- ============================ DỮ LIỆU MẪU ==============================
-- Bảng cong_viec
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-04', 65, 4, '2026-12-05 21:12:03.950364', NULL, 'CV004', 'Xuất danh sách điểm danh QR và gửi email xác nhận cho sinh viên', 'Cao', NULL, 'Nguyễn Văn Thái (canbo01)', 'Chốt danh sách sinh viên đăng ký tham gia', 'Sự kiện Liên chi đoàn CNTT', 'Đang thực hiện');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-06', 100, 2, '2026-12-05 21:12:03.948345', NULL, 'CV002', 'Kiểm tra micro không dây, loa hội trường và chạy thử slide trình chiếu', 'Cao', NULL, 'Trần Minh Quân (canbo02)', 'Chuẩn bị âm thanh, ánh sáng hội trường', 'Sự kiện Liên chi đoàn CNTT', 'Hoàn thành');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-08', 80, 1, '2026-12-05 21:12:03.907955', NULL, 'CV001', 'Xây dựng timeline từng tiết mục, phân bổ thời lượng MC và khách mời', 'Cao', NULL, 'Nguyễn Văn Thái (canbo01)', 'Lập kịch bản chương trình chi tiết', 'Sự kiện Liên chi đoàn CNTT', 'Đang thực hiện');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-09', 0, 6, '2026-12-05 21:12:03.951873', NULL, 'CV006', 'Lập bảng dự trù chi phí in ấn, nước suối, tea-break trình BCH duyệt', 'Trung bình', NULL, 'Hoàng Thu Trang (canbo05)', 'Dự trù kinh phí và hậu cần nước uống', 'Sự kiện Liên chi đoàn CNTT', 'Chưa bắt đầu');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-10', 55, 3, '2026-12-05 21:12:03.949381', NULL, 'CV003', 'Hoàn thiện poster, standee, banner fanpage Liên chi đoàn CNTT', 'Trung bình', NULL, 'Lê Thị Hương (canbo03)', 'Thiết kế backdrop và ấn phẩm truyền thông', 'Sự kiện Liên chi đoàn CNTT', 'Đang thực hiện');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-11', 25, 7, '2026-12-05 21:12:03.952398', NULL, 'CV007', 'Bố trí 10 CTV trực bàn check-in, hướng dẫn chỗ ngồi cho đại biểu', 'Thấp', NULL, 'Vũ Quang Huy (canbo06)', 'Phân công tình nguyện viên đón tiếp', 'Sự kiện Liên chi đoàn CNTT', 'Tạm hoãn');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-12', 100, 5, '2026-12-05 21:12:03.950364', NULL, 'CV005', 'Gửi thư mời chính thức và xác nhận lịch trình đón tiếp đại biểu', 'Cao', NULL, 'Phạm Đức Anh (canbo04)', 'Liên hệ diễn giả và khách mời', 'Sự kiện Liên chi đoàn CNTT', 'Hoàn thành');
INSERT INTO cong_viec (han_chot, tien_do, id, ngay_tao, su_kien_id, ma_cv, mo_ta, muc_do_uu_tien, nguoi_giao, nhan_su, ten_cong_viec, ten_su_kien, trang_thai) VALUES ('2026-12-15', 0, 8, '2026-12-05 21:12:03.952398', NULL, 'CV008', 'Thu thập ảnh tư liệu, biên bản điểm danh và phiếu đánh giá sinh viên', 'Trung bình', NULL, 'Nguyễn Văn Thái (canbo01)', 'Tổng hợp báo cáo sau sự kiện', 'Sự kiện Liên chi đoàn CNTT', 'Chưa bắt đầu');

-- Bảng dang_ky_su_kien
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (1, '2026-11-12 08:00:00.0', 4, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (2, '2026-11-25 08:00:00.0', 5, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (3, '2026-12-04 08:00:00.0', 10, 'hocsinh01', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (4, '2026-11-02 08:00:00.0', 2, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (5, '2026-11-18 08:00:00.0', 3, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (6, '2026-10-14 08:00:00.0', 1, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (7, '2026-11-14 08:00:00.0', 3, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (8, '2026-11-08 08:00:00.0', 4, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (9, '2026-11-25 08:00:00.0', 6, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (10, '2026-12-04 08:00:00.0', 9, 'hocsinh02', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (11, '2026-12-04 08:00:00.0', 13, 'hocsinh02', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (12, '2026-10-30 08:00:00.0', 2, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (13, '2026-11-15 08:00:00.0', 3, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (14, '2026-11-22 08:00:00.0', 5, 'hocsinh03', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (15, '2026-11-26 08:00:00.0', 6, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (16, '2026-12-04 08:00:00.0', 8, 'hocsinh03', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (17, '2026-12-04 08:00:00.0', 12, 'hocsinh03', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (18, '2026-12-04 08:00:00.0', 15, 'hocsinh03', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (19, '2026-10-16 08:00:00.0', 1, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (20, '2026-10-31 08:00:00.0', 2, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (21, '2026-11-10 08:00:00.0', 4, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (22, '2026-11-23 08:00:00.0', 5, 'hocsinh04', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (23, '2026-12-04 08:00:00.0', 10, 'hocsinh04', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (24, '2026-12-04 08:00:00.0', 14, 'hocsinh04', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (25, '2026-10-17 08:00:00.0', 1, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (26, '2026-11-17 08:00:00.0', 3, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (27, '2026-11-11 08:00:00.0', 4, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (28, '2026-11-28 08:00:00.0', 6, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (29, '2026-12-04 08:00:00.0', 9, 'hocsinh05', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (30, '2026-12-04 08:00:00.0', 13, 'hocsinh05', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (31, '2026-11-02 08:00:00.0', 2, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (32, '2026-11-18 08:00:00.0', 3, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (33, '2026-11-25 08:00:00.0', 5, 'hocsinh06', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (34, '2026-11-29 08:00:00.0', 6, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (35, '2026-12-04 08:00:00.0', 8, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (36, '2026-12-04 08:00:00.0', 12, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (37, '2026-12-04 08:00:00.0', 15, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (38, '2026-10-14 08:00:00.0', 1, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (39, '2026-10-29 08:00:00.0', 2, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (40, '2026-11-08 08:00:00.0', 4, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (41, '2026-11-21 08:00:00.0', 5, 'hocsinh07', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (42, '2026-12-04 08:00:00.0', 10, 'hocsinh07', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (43, '2026-12-04 08:00:00.0', 14, 'hocsinh07', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (44, '2026-10-15 08:00:00.0', 1, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (45, '2026-11-15 08:00:00.0', 3, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (46, '2026-11-09 08:00:00.0', 4, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (47, '2026-11-26 08:00:00.0', 6, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (48, '2026-12-04 08:00:00.0', 9, 'hocsinh08', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (49, '2026-12-04 08:00:00.0', 13, 'hocsinh08', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (50, '2026-10-31 08:00:00.0', 2, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (51, '2026-11-16 08:00:00.0', 3, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (52, '2026-11-23 08:00:00.0', 5, 'hocsinh09', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (53, '2026-11-27 08:00:00.0', 6, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (54, '2026-12-04 08:00:00.0', 8, 'hocsinh09', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (55, '2026-12-04 08:00:00.0', 12, 'hocsinh09', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (56, '2026-12-04 08:00:00.0', 15, 'hocsinh09', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (57, '2026-10-18 08:00:00.0', 1, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (58, '2026-11-02 08:00:00.0', 2, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (59, '2026-11-12 08:00:00.0', 4, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (60, '2026-11-25 08:00:00.0', 5, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (61, '2026-12-04 08:00:00.0', 10, 'hocsinh10', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (62, '2026-12-04 08:00:00.0', 14, 'hocsinh10', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (63, '2026-10-14 08:00:00.0', 1, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (64, '2026-11-14 08:00:00.0', 3, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (65, '2026-11-08 08:00:00.0', 4, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (66, '2026-11-25 08:00:00.0', 6, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (67, '2026-12-04 08:00:00.0', 9, 'hocsinh11', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (68, '2026-12-04 08:00:00.0', 13, 'hocsinh11', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (69, '2026-10-30 08:00:00.0', 2, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (70, '2026-11-15 08:00:00.0', 3, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (71, '2026-11-22 08:00:00.0', 5, 'hocsinh12', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (72, '2026-11-26 08:00:00.0', 6, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (73, '2026-12-04 08:00:00.0', 8, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (74, '2026-12-04 08:00:00.0', 12, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (75, '2026-12-04 08:00:00.0', 15, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (76, '2026-10-16 08:00:00.0', 1, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (77, '2026-10-31 08:00:00.0', 2, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (78, '2026-11-10 08:00:00.0', 4, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (79, '2026-11-23 08:00:00.0', 5, 'hocsinh13', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (80, '2026-12-04 08:00:00.0', 10, 'hocsinh13', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (81, '2026-12-04 08:00:00.0', 14, 'hocsinh13', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (82, '2026-10-17 08:00:00.0', 1, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (83, '2026-11-17 08:00:00.0', 3, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (84, '2026-11-11 08:00:00.0', 4, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (85, '2026-11-28 08:00:00.0', 6, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (86, '2026-12-04 08:00:00.0', 9, 'hocsinh14', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (87, '2026-12-04 08:00:00.0', 13, 'hocsinh14', 'Đã đăng ký');

-- Bảng phan_cong
INSERT INTO phan_cong (id, ngay_phan_cong, su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach) VALUES (1, '2026-12-04 21:12:06.648834', 7, 'canbo01', 'canbo01', 'Trưởng ban tổ chức');
INSERT INTO phan_cong (id, ngay_phan_cong, su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach) VALUES (2, '2026-12-04 21:12:06.648834', 7, 'canbo02', 'canbo02', 'Hậu cần');

-- Bảng quyen
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (1, 'QL_TAI_KHOAN', 'Tạo, tra cứu, khóa / mở khóa tài khoản', 'Tài khoản', 'Quản lý tài khoản');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (2, 'PHAN_QUYEN', 'Cấp quyền, thay đổi quyền, tra cứu quyền', 'Tài khoản', 'Phân quyền người dùng');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (3, 'QL_SU_KIEN', 'Tạo và cập nhật thông tin sự kiện', 'Sự kiện', 'Quản lý sự kiện');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (4, 'DUYET_KE_HOACH', 'Duyệt hoặc từ chối kế hoạch do cán bộ lập', 'Sự kiện', 'Duyệt kế hoạch sự kiện');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (5, 'LAP_KE_HOACH', 'Lập kế hoạch, phân công nhiệm vụ, theo dõi tiến độ', 'Sự kiện', 'Lập kế hoạch sự kiện');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (6, 'DIEM_DANH', 'Điểm danh, quản lý người tham gia sự kiện', 'Sự kiện', 'Điểm danh người tham gia');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (7, 'QL_TAI_LIEU', 'Tải lên, cập nhật tài liệu sự kiện', 'Sự kiện', 'Quản lý tài liệu sự kiện');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (8, 'TAO_THONG_BAO', 'Soạn và cập nhật thông báo', 'Thông báo', 'Tạo thông báo');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (9, 'DUYET_THONG_BAO', 'Duyệt, đăng và gỡ thông báo', 'Thông báo', 'Duyệt và đăng thông báo');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (10, 'XEM_BAO_CAO', 'Xem số liệu tổng hợp các sự kiện', 'Báo cáo', 'Xem báo cáo thống kê');
INSERT INTO quyen (id, ma_quyen, mo_ta, nhom, ten_quyen) VALUES (11, 'DANG_KY_SU_KIEN', 'Tra cứu, đăng ký, hủy đăng ký sự kiện', 'Sinh viên', 'Đăng ký tham gia sự kiện');

-- Bảng sinh_vien
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-01-13', 12, 'hocsinh12@epu.edu.vn', 'Nguyễn Thị Lan', 'D17CNPM1', '2281010012', '0901234512', 'hocsinh12');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-02-02', 1, 'hocsinh01@epu.edu.vn', 'Nguyễn Văn An', 'D17CNPM2', '2281010001', '0901234501', 'hocsinh01');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-02-14', 13, 'hocsinh13@epu.edu.vn', 'Trần Văn Minh', 'D17CNPM2', '2281010013', '0901234513', 'hocsinh13');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-03-03', 2, 'hocsinh02@epu.edu.vn', 'Trần Thị Bình', 'D17CNPM3', '2281010002', '0901234502', 'hocsinh02');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-03-15', 14, 'hocsinh14@epu.edu.vn', 'Lê Thị Mai', 'D17CNPM3', '2281010014', '0901234514', 'hocsinh14');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-04-04', 3, 'hocsinh03@epu.edu.vn', 'Lê Hoàng Cường', 'D17CNPM1', '2281010003', '0901234503', 'hocsinh03');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-05-05', 4, 'hocsinh04@epu.edu.vn', 'Phạm Thị Dung', 'D17CNPM2', '2281010004', '0901234504', 'hocsinh04');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-06-06', 5, 'hocsinh05@epu.edu.vn', 'Võ Minh Đức', 'D17CNPM3', '2281010005', '0901234505', 'hocsinh05');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-07-07', 6, 'hocsinh06@epu.edu.vn', 'Bùi Thị Em', 'D17CNPM1', '2281010006', '0901234506', 'hocsinh06');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-08-08', 7, 'hocsinh07@epu.edu.vn', 'Đặng Văn Phúc', 'D17CNPM2', '2281010007', '0901234507', 'hocsinh07');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-09-09', 8, 'hocsinh08@epu.edu.vn', 'Hoàng Thị Giang', 'D17CNPM3', '2281010008', '0901234508', 'hocsinh08');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-10-10', 9, 'hocsinh09@epu.edu.vn', 'Ngô Văn Hùng', 'D17CNPM1', '2281010009', '0901234509', 'hocsinh09');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-11-11', 10, 'hocsinh10@epu.edu.vn', 'Vũ Thị Hương', 'D17CNPM2', '2281010010', '0901234510', 'hocsinh10');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES ('2004-12-12', 11, 'hocsinh11@epu.edu.vn', 'Đỗ Văn Khánh', 'D17CNPM3', '2281010011', '0901234511', 'hocsinh11');

-- Bảng su_kien
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (2, 7, '2026-12-08 08:00:00.0', '2026-12-08 12:00:00.0', 'Sân trường EPU', 'Liên Chi đoàn CNTT', NULL, 'SK007', 'Đêm nhạc chào đón tân sinh viên khóa mới (chỉ 2 chỗ để thử trường hợp hết chỗ).', NULL, 'Đêm nhạc chào tân sinh viên', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (30, 11, '2026-12-17 08:00:00.0', '2026-12-17 12:00:00.0', 'Khu CNC Hòa Lạc', 'Liên Chi đoàn CNTT', NULL, 'SK015', 'Chuyến tham quan bị hủy do doanh nghiệp thay đổi lịch đón đoàn.', NULL, 'Tham quan doanh nghiệp phần mềm', 'Đã hủy', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (40, 10, '2026-12-15 08:00:00.0', '2026-12-15 12:00:00.0', 'Phòng máy B305', 'Liên Chi đoàn CNTT', NULL, 'SK004', 'Thực hành xây dựng REST API với Spring Boot, JPA và MySQL.', NULL, 'Workshop Lập trình Java Spring Boot', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (50, 12, '2026-12-19 08:00:00.0', '2026-12-19 12:00:00.0', 'Phòng máy B301-B305', 'Liên Chi đoàn CNTT', NULL, 'SK013', 'Thi lập trình 24 giờ theo đội 3-5 người, chủ đề chuyển đổi số ngành năng lượng.', NULL, 'Cuộc thi Hackathon EPU', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (60, 14, '2026-12-30 08:00:00.0', '2026-12-30 12:00:00.0', 'Phòng máy B301-B303', 'Liên Chi đoàn CNTT', NULL, 'SK006', 'Vòng loại cấp trường, chọn đội tuyển tham dự Olympic Tin học sinh viên toàn quốc.', NULL, 'Cuộc thi Olympic Tin học', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (80, 6, '2026-12-02 08:00:00.0', '2026-12-02 12:00:00.0', 'Khuôn viên EPU', 'Liên Chi đoàn CNTT', NULL, 'SK011', 'Đoàn viên cùng dọn vệ sinh, trồng cây xanh quanh khuôn viên trường.', NULL, 'Chủ nhật xanh - dọn vệ sinh khuôn viên', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (100, 9, '2026-12-12 08:00:00.0', '2026-12-12 12:00:00.0', 'Phòng hội thảo nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK012', 'Nhận diện lừa đảo trực tuyến, bảo vệ tài khoản và dữ liệu cá nhân.', NULL, 'Seminar An toàn thông tin cho sinh viên', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (100, 13, '2026-12-23 08:00:00.0', '2026-12-23 12:00:00.0', 'Hội trường nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK005', 'Tập huấn kỹ năng cho tình nguyện viên trước chiến dịch Mùa hè xanh.', NULL, 'Chiến dịch Mùa hè xanh - tập huấn', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 2, '2026-11-05 08:00:00.0', '2026-11-05 12:00:00.0', 'Hội trường tầng 5 nhà M', 'Liên Chi đoàn CNTT', NULL, 'SK009', 'Chuyên gia tuyển dụng chia sẻ cách viết CV, chuẩn bị portfolio và trả lời phỏng vấn kỹ thuật.', NULL, 'Tọa đàm Kỹ năng viết CV và phỏng vấn IT', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 8, '2026-12-10 08:00:00.0', '2026-12-10 12:00:00.0', 'Sân bóng EPU', 'Liên Chi đoàn CNTT', NULL, 'SK003', 'Giải bóng đá nam giữa các chi đoàn khoa CNTT, đăng ký theo cá nhân để cổ vũ hoặc thi đấu.', NULL, 'Giải bóng đá Liên chi đoàn CNTT', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 17, '2027-01-03 08:00:00.0', '2027-01-03 12:00:00.0', 'Phòng máy tầng 3 nhà B', 'BCH Liên chi đoàn CNTT', NULL, 'SK102', 'Thi lập trình theo đội 3 người, đề bài thuật toán và xây dựng ứng dụng nhỏ.', 'canbo02', 'Cuộc thi Lập trình Java mở rộng', 'Sắp diễn ra', 'Chờ duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (150, 5, '2026-11-28 08:00:00.0', '2026-11-28 12:00:00.0', 'Hội trường tầng 5 nhà M', 'Liên Chi đoàn CNTT', NULL, 'SK002', 'Giới thiệu xu hướng trí tuệ nhân tạo, mô hình ngôn ngữ lớn và ứng dụng trong ngành điện.', NULL, 'Hội thảo AI và ứng dụng', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (200, 4, '2026-11-15 08:00:00.0', '2026-11-15 12:00:00.0', 'Sảnh nhà A - EPU', 'Liên Chi đoàn CNTT', NULL, 'SK001', 'Chương trình hiến máu "Giọt hồng EPU" phối hợp cùng Viện Huyết học - Truyền máu Trung ương.', NULL, 'Ngày hội hiến máu tình nguyện', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (250, 15, '2027-01-04 08:00:00.0', '2027-01-04 12:00:00.0', 'Hội trường nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK014', 'Chương trình văn nghệ tri ân thầy cô nhân ngày Nhà giáo Việt Nam.', NULL, 'Giao lưu văn nghệ chào mừng 20/11', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (300, 1, '2026-10-21 08:00:00.0', '2026-10-21 12:00:00.0', 'Khuôn viên EPU', 'Liên Chi đoàn CNTT', NULL, 'SK008', 'Hội trại 2 ngày gồm cắm trại, trò chơi lớn, thi nấu ăn và đêm lửa trại giữa các chi đoàn.', NULL, 'Hội trại Liên chi đoàn CNTT', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (400, 16, '2026-12-25 08:00:00.0', '2026-12-25 12:00:00.0', 'Sân trường cơ sở 1', 'BCH Liên chi đoàn CNTT', NULL, 'SK101', 'Chào đón tân sinh viên: giới thiệu CLB, gian hàng chi đoàn, giao lưu văn nghệ.', 'canbo01', 'Ngày hội Tân sinh viên CNTT 2026', 'Sắp diễn ra', 'Chờ duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (500, 3, '2026-11-21 08:00:00.0', '2026-11-21 12:00:00.0', 'Sảnh nhà A - EPU', 'Liên Chi đoàn CNTT', NULL, 'SK010', 'Gặp gỡ hơn 20 doanh nghiệp công nghệ, phỏng vấn thực tập và việc làm tại chỗ.', NULL, 'Ngày hội việc làm ngành CNTT', 'Đã kết thúc', 'Đã duyệt');

-- Bảng tai_khoan
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (1, '2026-10-16 08:30:00.0', 'admin@epu.edu.vn', 'Trần Ngọc Anh', 'NV001', '$2a$10$ZkAxbrLj1xNKtYSKmrfgUuIWVNaBCYQ2aW3mcaCrEEserBu9T7QFG', NULL, 'admin', 'HOAT_DONG', 'ADMIN');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (2, '2026-10-17 09:07:00.0', 'canbo01@epu.edu.vn', 'Nguyễn Hải Nam', 'CB002', '$2a$10$EKU/Vj2vzbcWFlS3DH1CeuNM2YmGSHbkSb33KEhs1tqGPCrwp2.BG', NULL, 'canbo01', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (3, '2026-10-18 09:44:00.0', 'canbo02@epu.edu.vn', 'Phạm Huy Hoàng', 'CB003', '$2a$10$RlEehFLfe40I6itW3y9JsukhR52vXidjLhRXrLrMfIEB8y9JKgPwi', NULL, 'canbo02', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (4, '2026-10-19 10:21:00.0', 'canbo03@epu.edu.vn', 'Dương Anh Tú', 'CB004', '$2a$10$w8rHmynOUeeSIBp2c2Weu.Dp4Yk6VFJWiOOMLN5qN8n4ieV.Fr7dC', NULL, 'canbo03', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (5, '2026-10-20 10:58:00.0', 'canbo04@epu.edu.vn', 'Nguyễn Văn Linh', 'CB005', '$2a$10$VhIbiG77otxZoDtbkIm04OrUyaImkbqGJEmqqsnLyaUSPSqKgoRJK', NULL, 'canbo04', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (6, '2026-10-21 11:35:00.0', 'canbo05@epu.edu.vn', 'Hoàng Thị Huế', 'CB006', '$2a$10$vSgb8vSMX5pRTtISy3FH1e.ETtGWTEyR.9aj5ZHMQts8NSXdJRbEi', NULL, 'canbo05', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (7, '2026-10-22 12:12:00.0', 'canbo06@epu.edu.vn', 'Lê Văn Đức', 'CB007', '$2a$10$cs3MXACqb8g7qpNnkcCiNe.13gWu90bAhyEyM/TmV9LFPP16kOqPC', NULL, 'canbo06', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (8, '2026-10-23 12:49:00.0', 'canbo07@epu.edu.vn', 'Trần Thị Mai', 'CB008', '$2a$10$dbzZMQyuTLxT9yREzvPZcuWC9Su.NAcKP3kp.1e3VExyAJ3nMOcKy', NULL, 'canbo07', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (9, '2026-10-24 13:26:00.0', 'canbo08@epu.edu.vn', 'Lê Minh Bảo', 'CB009', '$2a$10$ERE9WUPNUmGnCk4lk/eE4OK3hp8rpysrYp4RE0ZX3vwxFxGjo1Uou', NULL, 'canbo08', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (10, '2026-10-25 09:03:00.0', 'canbo09@epu.edu.vn', 'Phạm Thị Dung', 'CB010', '$2a$10$7/jZmq4BATsWiHwN3UEioOep817XByMIZYtA2ipyo2tL3xBJMAeVy', NULL, 'canbo09', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (11, '2026-10-26 09:40:00.0', 'canbo10@epu.edu.vn', 'Đỗ Quang Huy', 'CB011', '$2a$10$z8FrftYwCRd1hbC7usTw2u/VP0Alwr08i3z8YgE8KFUxo4D2tEZie', NULL, 'canbo10', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (12, '2026-10-27 10:17:00.0', 'canbo11@epu.edu.vn', 'Vũ Thu Trang', 'CB012', '$2a$10$9ry0MGjZMW3n0uBaQN79GO0zOvhLmD4MicL.6XjLZWxSaLcQzA.fC', NULL, 'canbo11', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (13, '2026-10-28 10:54:00.0', 'canbo12@epu.edu.vn', 'Bùi Đức Mạnh', 'CB013', '$2a$10$AB3.7ejTL0rJ0aw8vS4i8OrCF7iAy.nswrDdPWAuqv4LSEYT2CW.m', NULL, 'canbo12', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (14, '2026-10-29 11:31:00.0', 'canbo13@epu.edu.vn', 'Ngô Thanh Hương', 'CB014', '$2a$10$gSYg7zRfpDmiuCxVuDSGrecQqAvVUCNOdEARNXlfsTcFYYM3CZxbS', NULL, 'canbo13', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (15, '2026-10-30 12:08:00.0', 'canbo14@epu.edu.vn', 'Đinh Công Sơn', 'CB015', '$2a$10$kaVOunvr/XIvCTzhNrtAqu190tFE3rEYdrBcIPnAccdzcYuBGIXqC', NULL, 'canbo14', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (16, '2026-10-31 12:45:00.0', 'canbo15@epu.edu.vn', 'Mai Phương Thảo', 'CB016', '$2a$10$v4DIyZ5H1fNj5oUIOQeuWuONWCs253OQp1TogRvxdhQDRhfER913S', NULL, 'canbo15', 'BI_KHOA', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (17, '2026-11-01 13:22:00.0', 'hocsinh01@epu.edu.vn', 'Nguyễn Văn An', '2281010001', '$2a$10$Aqlmzo2U/wasJQOt9vrVYOiFnJXRrzjqxPcwstfWzK9nM6zXXvfOu', '0901234501', 'hocsinh01', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (18, '2026-11-02 08:59:00.0', 'hocsinh02@epu.edu.vn', 'Trần Thị Bình', '2281010002', '$2a$10$wdP9NFWiAGIrTAnQxP0TbeK1j9ywxXkTIRtusMNnPLfEzkom6Gkw6', '0901234502', 'hocsinh02', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (19, '2026-11-03 09:36:00.0', 'hocsinh03@epu.edu.vn', 'Lê Hoàng Cường', '2281010003', '$2a$10$al0bffE3LHAErmPmJwz2nukU.urLgebzrDlr1P1FYSTjZ2gaxS7.y', '0901234503', 'hocsinh03', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (20, '2026-11-04 10:13:00.0', 'hocsinh04@epu.edu.vn', 'Phạm Thị Dung', '2281010004', '$2a$10$l0Jiy0hYAACM1P7KnZwAh.WLiy.7rc9SCDA7p//l7XFSMYDyOJUIO', '0901234504', 'hocsinh04', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (21, '2026-11-05 10:50:00.0', 'hocsinh05@epu.edu.vn', 'Võ Minh Đức', '2281010005', '$2a$10$qZ.RpAUBe9RlATXLs1C.Nu0ER0tFT2yqqfPPrzTMSzMYCOZ3ZBRQG', '0901234505', 'hocsinh05', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (22, '2026-11-06 11:27:00.0', 'hocsinh06@epu.edu.vn', 'Bùi Thị Em', '2281010006', '$2a$10$SIDvFxT1ML5zlmIBd5jN/OpPqZP7SHbuBhiwVhvWqAPNRY9.EhRCC', '0901234506', 'hocsinh06', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (23, '2026-11-07 12:04:00.0', 'hocsinh07@epu.edu.vn', 'Đặng Văn Phúc', '2281010007', '$2a$10$CV7mWRBehWMbKqqAFkrvieuD9M3toOkg1s57Rhcplh7StsK6yEmp6', '0901234507', 'hocsinh07', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (24, '2026-11-08 12:41:00.0', 'hocsinh08@epu.edu.vn', 'Hoàng Thị Giang', '2281010008', '$2a$10$gqiHRUoEUVvo.9E1Y0kCs.Eo0jJjCyQvzABGB88OcFFRJcMTWDzoy', '0901234508', 'hocsinh08', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (25, '2026-11-09 13:18:00.0', 'hocsinh09@epu.edu.vn', 'Ngô Văn Hùng', '2281010009', '$2a$10$IptxBtpAxZnb5dlBUsi.JulcpUn1t4i3XqMoKJNyP7A5mKN92Gc3W', '0901234509', 'hocsinh09', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (26, '2026-11-10 08:55:00.0', 'hocsinh10@epu.edu.vn', 'Vũ Thị Hương', '2281010010', '$2a$10$nUD8EG0HpJgIDQFMWV9T4.MHavYA/n092xzU0ZWkuZVOu2sPzzltG', '0901234510', 'hocsinh10', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (27, '2026-11-11 09:32:00.0', 'hocsinh11@epu.edu.vn', 'Đỗ Văn Khánh', '2281010011', '$2a$10$f1VdhcV9bbKuKNXMtc0Ar.Ta6Af8AM7w.DBo6EcZka8wBkHFGME36', '0901234511', 'hocsinh11', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (28, '2026-11-12 10:09:00.0', 'hocsinh12@epu.edu.vn', 'Nguyễn Thị Lan', '2281010012', '$2a$10$Wm9OtxanclJ9EINryN0a3.FyZAyrvJbNLODfDiXxEjYiI498KDLLW', '0901234512', 'hocsinh12', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (29, '2026-11-13 10:46:00.0', 'hocsinh13@epu.edu.vn', 'Trần Văn Minh', '2281010013', '$2a$10$cF0WNSbW0a5Pjjd4NHC2S./RxfioZ0b9.1mtIi3afGwjIkdYuDk6u', '0901234513', 'hocsinh13', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (30, '2026-11-14 11:23:00.0', 'hocsinh14@epu.edu.vn', 'Lê Thị Mai', '2281010014', '$2a$10$7pGoeBJYGLUbYeD0o1c.M.4z4txTo8HI63YAq4b9Kpxu0ZOmYfRuy', '0901234514', 'hocsinh14', 'HOAT_DONG', 'HOC_SINH');

-- Bảng thong_bao
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-03', 1, '2026-12-03 10:00:00.0', 'Tất cả người tham gia', NULL, 'TBSV01', 'canbo01', 'Liên Chi đoàn CNTT mở đăng ký Cuộc thi Hackathon EPU. Các bạn đăng ký trong mục Tra cứu sự kiện trước ngày thi 3 ngày.', 'Mở đăng ký Cuộc thi Hackathon EPU', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-03', 5, NULL, 'Ban tổ chức', NULL, 'TB-AD01', 'canbo01', 'Kính mời các đồng chí BCH họp giao ban vào 14h thứ Sáu tại phòng Đoàn.', 'Lịch họp BCH Liên chi đoàn tháng 11', 'Chờ duyệt');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-03', 6, NULL, 'Sinh viên', NULL, 'TB-AD02', 'canbo03', 'Các chi đoàn đăng ký đội tham gia trước ngày 25. Mỗi chi đoàn tối đa 2 đội.', 'Mở đăng ký Hội thao sinh viên CNTT', 'Đã duyệt');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-03', 7, '2026-12-04 21:12:06.645725', 'Tất cả người tham gia', NULL, 'TB-AD03', 'admin', 'BTC công bố danh sách đội đạt giải và lịch trao giải tại hội trường.', 'Kết quả cuộc thi Ý tưởng sáng tạo', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-04', 2, '2026-12-04 10:00:00.0', 'Sinh viên', NULL, 'TBSV02', 'canbo01', 'Các bạn vào mục Sự kiện của tôi để xem lịch và trạng thái tham gia. Không tham gia được thì hủy đăng ký trước khi sự kiện bắt đầu để nhường chỗ cho bạn khác.', 'Nhắc nhở kiểm tra lịch sự kiện đã đăng ký', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-04', 3, '2026-12-04 10:00:00.0', 'Cán bộ sự kiện', NULL, 'TBSV03', 'canbo01', 'Cán bộ phụ trách có mặt tại văn phòng Liên Chi đoàn lúc 17h để phân công nhiệm vụ.', 'Họp phân công hậu cần Hackathon', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES ('2026-12-05', 4, NULL, 'Sinh viên', NULL, 'TBSV04', 'canbo01', 'Seminar chuyển sang Hội trường nhà M (chờ Admin duyệt trước khi gửi tới sinh viên).', 'Thay đổi địa điểm Seminar An toàn thông tin', 'Chờ duyệt');

-- Bảng vai_tro_quyen
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (1, 'QL_TAI_KHOAN', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (2, 'PHAN_QUYEN', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (3, 'QL_SU_KIEN', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (4, 'DUYET_KE_HOACH', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (5, 'LAP_KE_HOACH', 'CAN_BO');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (6, 'DIEM_DANH', 'CAN_BO');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (7, 'QL_TAI_LIEU', 'CAN_BO');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (8, 'TAO_THONG_BAO', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (9, 'TAO_THONG_BAO', 'CAN_BO');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (10, 'DUYET_THONG_BAO', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (11, 'XEM_BAO_CAO', 'ADMIN');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (12, 'XEM_BAO_CAO', 'CAN_BO');
INSERT INTO vai_tro_quyen (id, ma_quyen, vai_tro) VALUES (13, 'DANG_KY_SU_KIEN', 'HOC_SINH');

-- Bảng yeu_cau_thay_doi
INSERT INTO yeu_cau_thay_doi (id, ngay_gui, ngay_xu_ly, email_moi, ho_ten_moi, lop_moi, ly_do, ly_do_tu_choi, so_dien_thoai_moi, ten_dang_nhap, trang_thai) VALUES (1, '2026-12-03 18:12:06.618256', NULL, '', 'Trần Thị Bình An', '', 'Bổ sung tên đệm theo giấy khai sinh, đính kèm ảnh CCCD', NULL, '0912345602', 'hocsinh02', 'Chờ duyệt');
INSERT INTO yeu_cau_thay_doi (id, ngay_gui, ngay_xu_ly, email_moi, ho_ten_moi, lop_moi, ly_do, ly_do_tu_choi, so_dien_thoai_moi, ten_dang_nhap, trang_thai) VALUES (2, '2026-12-04 18:12:06.618256', NULL, 'cuong.lehoang@epu.edu.vn', '', '', 'Đổi sang email trường cấp', NULL, '', 'hocsinh03', 'Chờ duyệt');
INSERT INTO yeu_cau_thay_doi (id, ngay_gui, ngay_xu_ly, email_moi, ho_ten_moi, lop_moi, ly_do, ly_do_tu_choi, so_dien_thoai_moi, ten_dang_nhap, trang_thai) VALUES (3, '2026-12-05 18:12:06.618256', NULL, '', '', 'D19CNPM3', 'Chuyển lớp theo quyết định của khoa', NULL, '0987654305', 'hocsinh05', 'Chờ duyệt');

-- ============================ KHÓA NGOẠI ===============================
-- Ràng buộc toàn vẹn tham chiếu. Cách xử lý khi xóa khớp với logic ở tầng service:
--   CASCADE : xóa cha thì xóa luôn dữ liệu con (phân công, tài liệu, quyền, hồ sơ SV...)
--   RESTRICT: chặn xóa tài khoản đã có lượt đăng ký (app yêu cầu khóa thay vì xóa)
--   SET NULL: xóa người tạo thì giữ lại sự kiện / thông báo, chỉ bỏ trống người tạo
-- Các cột tên đăng nhập tham chiếu tai_khoan(ten_dang_nhap) (cột này UNIQUE).

-- Sự kiện -> các bảng con
ALTER TABLE dang_ky_su_kien
    ADD CONSTRAINT fk_dangky_sukien FOREIGN KEY (su_kien_id) REFERENCES su_kien (id) ON DELETE CASCADE;
ALTER TABLE dang_ky_su_kien
    ADD CONSTRAINT fk_dangky_taikhoan FOREIGN KEY (ten_dang_nhap) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE phan_cong
    ADD CONSTRAINT fk_phancong_sukien FOREIGN KEY (su_kien_id) REFERENCES su_kien (id) ON DELETE CASCADE;
ALTER TABLE phan_cong
    ADD CONSTRAINT fk_phancong_taikhoan FOREIGN KEY (ten_dang_nhap) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE CASCADE ON UPDATE CASCADE;
ALTER TABLE phan_cong
    ADD CONSTRAINT fk_phancong_canbo FOREIGN KEY (ten_dang_nhap_can_bo) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE tai_lieu_su_kien
    ADD CONSTRAINT fk_tailieu_sukien FOREIGN KEY (su_kien_id) REFERENCES su_kien (id) ON DELETE CASCADE;

ALTER TABLE cong_viec
    ADD CONSTRAINT fk_congviec_sukien FOREIGN KEY (su_kien_id) REFERENCES su_kien (id) ON DELETE CASCADE;

-- Người tạo sự kiện / thông báo
ALTER TABLE su_kien
    ADD CONSTRAINT fk_sukien_nguoitao FOREIGN KEY (nguoi_tao) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE thong_bao
    ADD CONSTRAINT fk_thongbao_nguoitao FOREIGN KEY (nguoi_tao) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE SET NULL ON UPDATE CASCADE;

-- Tài khoản -> hồ sơ sinh viên, yêu cầu đổi thông tin
ALTER TABLE sinh_vien
    ADD CONSTRAINT fk_sinhvien_taikhoan FOREIGN KEY (ten_dang_nhap) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE yeu_cau_thay_doi
    ADD CONSTRAINT fk_yeucau_taikhoan FOREIGN KEY (ten_dang_nhap) REFERENCES tai_khoan (ten_dang_nhap)
        ON DELETE CASCADE ON UPDATE CASCADE;

-- Phân quyền
ALTER TABLE tai_khoan_quyen
    ADD CONSTRAINT fk_tkquyen_taikhoan FOREIGN KEY (tai_khoan_id) REFERENCES tai_khoan (id) ON DELETE CASCADE;
ALTER TABLE tai_khoan_quyen
    ADD CONSTRAINT fk_tkquyen_quyen FOREIGN KEY (ma_quyen) REFERENCES quyen (ma_quyen)
        ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE vai_tro_quyen
    ADD CONSTRAINT fk_vtquyen_quyen FOREIGN KEY (ma_quyen) REFERENCES quyen (ma_quyen)
        ON DELETE CASCADE ON UPDATE CASCADE;


SET FOREIGN_KEY_CHECKS = 1;
