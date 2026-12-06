-- =====================================================================
-- CSDL: event_management_db  (Hệ thống quản lý sự kiện - Liên chi đoàn CNTT)
-- Cấu trúc bảng sinh từ các lớp @Entity (JPA/Hibernate, MySQL 8).
-- Dữ liệu mẫu lấy từ DataSeeder / SuKienSeeder / AdminSeeder, chỉ gồm các chức năng đang dùng
-- (không có công việc, yêu cầu đổi thông tin, thông báo cán bộ chờ duyệt - các phần đã ẩn).
-- Ngày giờ tính theo ngày chạy file nên không bị "cũ" theo thời gian.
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
        chuong_trinh TEXT,
        kinh_phi TEXT,
        ly_do_tu_choi TEXT,
        ma_su_kien varchar(255),
        muc_dich TEXT,
        mo_ta TEXT,
        nguoi_tao varchar(255),
        phan_cong_nhiem_vu TEXT,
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
        nguoi_nhan TEXT,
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
-- Ngày giờ viết theo ngày chạy file (CURDATE()), vd TIMESTAMPADD(DAY, 3, CURDATE()) = 3 ngày sau hôm chạy,
-- nên chạy file lúc nào cũng có sự kiện sắp diễn ra để sinh viên đăng ký.
-- Bảng dang_ky_su_kien
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (1, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -23, CURDATE())), 4, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (2, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -10, CURDATE())), 5, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (3, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 10, 'hocsinh01', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (4, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -33, CURDATE())), 2, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (5, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -17, CURDATE())), 3, 'hocsinh01', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (6, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -52, CURDATE())), 1, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (7, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -21, CURDATE())), 3, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (8, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -27, CURDATE())), 4, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (9, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -10, CURDATE())), 6, 'hocsinh02', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (10, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 9, 'hocsinh02', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (11, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 13, 'hocsinh02', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (12, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -36, CURDATE())), 2, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (13, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -20, CURDATE())), 3, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (14, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -13, CURDATE())), 5, 'hocsinh03', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (15, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -9, CURDATE())), 6, 'hocsinh03', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (16, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 8, 'hocsinh03', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (17, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 12, 'hocsinh03', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (18, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 15, 'hocsinh03', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (19, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -50, CURDATE())), 1, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (20, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -35, CURDATE())), 2, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (21, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -25, CURDATE())), 4, 'hocsinh04', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (22, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -12, CURDATE())), 5, 'hocsinh04', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (23, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 10, 'hocsinh04', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (24, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 14, 'hocsinh04', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (25, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -49, CURDATE())), 1, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (26, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -18, CURDATE())), 3, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (27, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -24, CURDATE())), 4, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (28, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -7, CURDATE())), 6, 'hocsinh05', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (29, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 9, 'hocsinh05', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (30, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 13, 'hocsinh05', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (31, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -33, CURDATE())), 2, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (32, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -17, CURDATE())), 3, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (33, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -10, CURDATE())), 5, 'hocsinh06', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (34, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -6, CURDATE())), 6, 'hocsinh06', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (35, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 8, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (36, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 12, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (37, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 15, 'hocsinh06', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (38, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -52, CURDATE())), 1, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (39, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -37, CURDATE())), 2, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (40, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -27, CURDATE())), 4, 'hocsinh07', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (41, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -14, CURDATE())), 5, 'hocsinh07', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (42, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 10, 'hocsinh07', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (43, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 14, 'hocsinh07', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (44, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -51, CURDATE())), 1, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (45, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -20, CURDATE())), 3, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (46, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -26, CURDATE())), 4, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (47, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -9, CURDATE())), 6, 'hocsinh08', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (48, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 9, 'hocsinh08', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (49, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 13, 'hocsinh08', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (50, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -35, CURDATE())), 2, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (51, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -19, CURDATE())), 3, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (52, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -12, CURDATE())), 5, 'hocsinh09', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (53, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -8, CURDATE())), 6, 'hocsinh09', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (54, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 8, 'hocsinh09', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (55, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 12, 'hocsinh09', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (56, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 15, 'hocsinh09', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (57, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -48, CURDATE())), 1, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (58, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -33, CURDATE())), 2, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (59, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -23, CURDATE())), 4, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (60, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -10, CURDATE())), 5, 'hocsinh10', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (61, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 10, 'hocsinh10', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (62, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 14, 'hocsinh10', 'Đã hủy');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (63, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -52, CURDATE())), 1, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (64, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -21, CURDATE())), 3, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (65, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -27, CURDATE())), 4, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (66, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -10, CURDATE())), 6, 'hocsinh11', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (67, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 9, 'hocsinh11', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (68, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 13, 'hocsinh11', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (69, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -36, CURDATE())), 2, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (70, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -20, CURDATE())), 3, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (71, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -13, CURDATE())), 5, 'hocsinh12', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (72, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -9, CURDATE())), 6, 'hocsinh12', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (73, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 8, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (74, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 12, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (75, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 15, 'hocsinh12', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (76, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -50, CURDATE())), 1, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (77, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -35, CURDATE())), 2, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (78, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -25, CURDATE())), 4, 'hocsinh13', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (79, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -12, CURDATE())), 5, 'hocsinh13', 'Vắng mặt');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (80, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 10, 'hocsinh13', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (81, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 14, 'hocsinh13', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (82, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -49, CURDATE())), 1, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (83, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -18, CURDATE())), 3, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (84, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -24, CURDATE())), 4, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (85, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -7, CURDATE())), 6, 'hocsinh14', 'Đã tham gia');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (86, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 9, 'hocsinh14', 'Đã đăng ký');
INSERT INTO dang_ky_su_kien (id, ngay_dang_ky, su_kien_id, ten_dang_nhap, trang_thai) VALUES (87, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -1, CURDATE())), 13, 'hocsinh14', 'Đã đăng ký');

-- Bảng phan_cong
INSERT INTO phan_cong (id, ngay_phan_cong, su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach) VALUES (1, TIMESTAMPADD(MINUTE, 1311, TIMESTAMPADD(DAY, -1, CURDATE())), 7, 'canbo01', 'canbo01', 'Trưởng ban tổ chức');
INSERT INTO phan_cong (id, ngay_phan_cong, su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach) VALUES (2, TIMESTAMPADD(MINUTE, 1311, TIMESTAMPADD(DAY, -1, CURDATE())), 7, 'canbo02', 'canbo02', 'Hậu cần');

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
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8362, CURDATE()), 12, 'hocsinh12@epu.edu.vn', 'Nguyễn Thị Lan', 'D17CNPM1', '2281010012', '0901234512', 'hocsinh12');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8342, CURDATE()), 1, 'hocsinh01@epu.edu.vn', 'Nguyễn Văn An', 'D17CNPM2', '2281010001', '0901234501', 'hocsinh01');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8330, CURDATE()), 13, 'hocsinh13@epu.edu.vn', 'Trần Văn Minh', 'D17CNPM2', '2281010013', '0901234513', 'hocsinh13');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8312, CURDATE()), 2, 'hocsinh02@epu.edu.vn', 'Trần Thị Bình', 'D17CNPM3', '2281010002', '0901234502', 'hocsinh02');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8300, CURDATE()), 14, 'hocsinh14@epu.edu.vn', 'Lê Thị Mai', 'D17CNPM3', '2281010014', '0901234514', 'hocsinh14');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8280, CURDATE()), 3, 'hocsinh03@epu.edu.vn', 'Lê Hoàng Cường', 'D17CNPM1', '2281010003', '0901234503', 'hocsinh03');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8249, CURDATE()), 4, 'hocsinh04@epu.edu.vn', 'Phạm Thị Dung', 'D17CNPM2', '2281010004', '0901234504', 'hocsinh04');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8217, CURDATE()), 5, 'hocsinh05@epu.edu.vn', 'Võ Minh Đức', 'D17CNPM3', '2281010005', '0901234505', 'hocsinh05');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8186, CURDATE()), 6, 'hocsinh06@epu.edu.vn', 'Bùi Thị Em', 'D17CNPM1', '2281010006', '0901234506', 'hocsinh06');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8154, CURDATE()), 7, 'hocsinh07@epu.edu.vn', 'Đặng Văn Phúc', 'D17CNPM2', '2281010007', '0901234507', 'hocsinh07');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8122, CURDATE()), 8, 'hocsinh08@epu.edu.vn', 'Hoàng Thị Giang', 'D17CNPM3', '2281010008', '0901234508', 'hocsinh08');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8091, CURDATE()), 9, 'hocsinh09@epu.edu.vn', 'Ngô Văn Hùng', 'D17CNPM1', '2281010009', '0901234509', 'hocsinh09');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8059, CURDATE()), 10, 'hocsinh10@epu.edu.vn', 'Vũ Thị Hương', 'D17CNPM2', '2281010010', '0901234510', 'hocsinh10');
INSERT INTO sinh_vien (ngay_sinh, id, email, ho_ten, lop, ma_sinh_vien, so_dien_thoai, ten_dang_nhap) VALUES (TIMESTAMPADD(DAY, -8028, CURDATE()), 11, 'hocsinh11@epu.edu.vn', 'Đỗ Văn Khánh', 'D17CNPM3', '2281010011', '0901234511', 'hocsinh11');

-- Bảng su_kien
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (2, 7, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 3, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 3, CURDATE())), 'Sân trường EPU', 'Liên Chi đoàn CNTT', NULL, 'SK007', 'Đêm nhạc chào đón tân sinh viên khóa mới (chỉ 2 chỗ để thử trường hợp hết chỗ).', NULL, 'Đêm nhạc chào tân sinh viên', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (30, 11, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 12, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 12, CURDATE())), 'Khu CNC Hòa Lạc', 'Liên Chi đoàn CNTT', NULL, 'SK015', 'Chuyến tham quan bị hủy do doanh nghiệp thay đổi lịch đón đoàn.', NULL, 'Tham quan doanh nghiệp phần mềm', 'Đã hủy', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (40, 10, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 10, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 10, CURDATE())), 'Phòng máy B305', 'Liên Chi đoàn CNTT', NULL, 'SK004', 'Thực hành xây dựng REST API với Spring Boot, JPA và MySQL.', NULL, 'Workshop Lập trình Java Spring Boot', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (50, 12, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 14, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 14, CURDATE())), 'Phòng máy B301-B305', 'Liên Chi đoàn CNTT', NULL, 'SK013', 'Thi lập trình 24 giờ theo đội 3-5 người, chủ đề chuyển đổi số ngành năng lượng.', NULL, 'Cuộc thi Hackathon EPU', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (60, 14, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 25, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 25, CURDATE())), 'Phòng máy B301-B303', 'Liên Chi đoàn CNTT', NULL, 'SK006', 'Vòng loại cấp trường, chọn đội tuyển tham dự Olympic Tin học sinh viên toàn quốc.', NULL, 'Cuộc thi Olympic Tin học', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (80, 6, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -3, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -3, CURDATE())), 'Khuôn viên EPU', 'Liên Chi đoàn CNTT', NULL, 'SK011', 'Đoàn viên cùng dọn vệ sinh, trồng cây xanh quanh khuôn viên trường.', NULL, 'Chủ nhật xanh - dọn vệ sinh khuôn viên', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (100, 9, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 7, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 7, CURDATE())), 'Phòng hội thảo nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK012', 'Nhận diện lừa đảo trực tuyến, bảo vệ tài khoản và dữ liệu cá nhân.', NULL, 'Seminar An toàn thông tin cho sinh viên', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (100, 13, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 18, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 18, CURDATE())), 'Hội trường nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK005', 'Tập huấn kỹ năng cho tình nguyện viên trước chiến dịch Mùa hè xanh.', NULL, 'Chiến dịch Mùa hè xanh - tập huấn', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 2, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -30, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -30, CURDATE())), 'Hội trường tầng 5 nhà M', 'Liên Chi đoàn CNTT', NULL, 'SK009', 'Chuyên gia tuyển dụng chia sẻ cách viết CV, chuẩn bị portfolio và trả lời phỏng vấn kỹ thuật.', NULL, 'Tọa đàm Kỹ năng viết CV và phỏng vấn IT', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 8, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 5, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 5, CURDATE())), 'Sân bóng EPU', 'Liên Chi đoàn CNTT', NULL, 'SK003', 'Giải bóng đá nam giữa các chi đoàn khoa CNTT, đăng ký theo cá nhân để cổ vũ hoặc thi đấu.', NULL, 'Giải bóng đá Liên chi đoàn CNTT', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (120, 17, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 29, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 29, CURDATE())), 'Phòng máy tầng 3 nhà B', 'BCH Liên chi đoàn CNTT', NULL, 'SK102', 'Thi lập trình theo đội 3 người, đề bài thuật toán và xây dựng ứng dụng nhỏ.', 'canbo02', 'Cuộc thi Lập trình Java mở rộng', 'Sắp diễn ra', 'Chờ duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (150, 5, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -7, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -7, CURDATE())), 'Hội trường tầng 5 nhà M', 'Liên Chi đoàn CNTT', NULL, 'SK002', 'Giới thiệu xu hướng trí tuệ nhân tạo, mô hình ngôn ngữ lớn và ứng dụng trong ngành điện.', NULL, 'Hội thảo AI và ứng dụng', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (200, 4, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -20, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -20, CURDATE())), 'Sảnh nhà A - EPU', 'Liên Chi đoàn CNTT', NULL, 'SK001', 'Chương trình hiến máu "Giọt hồng EPU" phối hợp cùng Viện Huyết học - Truyền máu Trung ương.', NULL, 'Ngày hội hiến máu tình nguyện', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (250, 15, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 30, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 30, CURDATE())), 'Hội trường nhà E', 'Liên Chi đoàn CNTT', NULL, 'SK014', 'Chương trình văn nghệ tri ân thầy cô nhân ngày Nhà giáo Việt Nam.', NULL, 'Giao lưu văn nghệ chào mừng 20/11', 'Sắp diễn ra', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (300, 1, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -45, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -45, CURDATE())), 'Khuôn viên EPU', 'Liên Chi đoàn CNTT', NULL, 'SK008', 'Hội trại 2 ngày gồm cắm trại, trò chơi lớn, thi nấu ăn và đêm lửa trại giữa các chi đoàn.', NULL, 'Hội trại Liên chi đoàn CNTT', 'Đã kết thúc', 'Đã duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (400, 16, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 20, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, 20, CURDATE())), 'Sân trường cơ sở 1', 'BCH Liên chi đoàn CNTT', NULL, 'SK101', 'Chào đón tân sinh viên: giới thiệu CLB, gian hàng chi đoàn, giao lưu văn nghệ.', 'canbo01', 'Ngày hội Tân sinh viên CNTT 2026', 'Sắp diễn ra', 'Chờ duyệt');
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (500, 3, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, -14, CURDATE())), TIMESTAMPADD(MINUTE, 720, TIMESTAMPADD(DAY, -14, CURDATE())), 'Sảnh nhà A - EPU', 'Liên Chi đoàn CNTT', NULL, 'SK010', 'Gặp gỡ hơn 20 doanh nghiệp công nghệ, phỏng vấn thực tập và việc làm tại chỗ.', NULL, 'Ngày hội việc làm ngành CNTT', 'Đã kết thúc', 'Đã duyệt');

-- Nội dung kế hoạch (4 mục) của 2 kế hoạch đang chờ Admin duyệt
UPDATE su_kien SET muc_dich = CONCAT('- Chào đón tân sinh viên khóa mới, giúp các bạn làm quen môi trường Khoa CNTT.', CHAR(10), '- Giới thiệu các câu lạc bộ và hoạt động của Liên chi đoàn.'),
    chuong_trinh = CONCAT('- 30 phút: đón tiếp, ổn định chỗ ngồi.', CHAR(10), '- 45 phút: khai mạc, giới thiệu Khoa và Liên chi đoàn.', CHAR(10), '- 90 phút: gian hàng câu lạc bộ, mini game.', CHAR(10), '- 60 phút: giao lưu văn nghệ, bốc thăm trúng thưởng.'),
    phan_cong_nhiem_vu = CONCAT('- Ban tổ chức: phụ trách chung, mời khách.', CHAR(10), '- Ban hậu cần: âm thanh, ánh sáng, bàn ghế, nước uống.', CHAR(10), '- Ban truyền thông: đăng bài, chụp ảnh, livestream.'),
    kinh_phi = CONCAT('- Âm thanh, ánh sáng: 3.000.000 đ', CHAR(10), '- Quà tặng, giải thưởng: 2.000.000 đ', CHAR(10), '- Nước uống, trang trí: 1.500.000 đ', CHAR(10), '- Tổng: 6.500.000 đ')
    WHERE ma_su_kien = 'SK101';
UPDATE su_kien SET muc_dich = CONCAT('- Khuyến khích sinh viên rèn luyện kỹ năng lập trình Java và làm việc nhóm.', CHAR(10), '- Chọn đội tiêu biểu tham gia cuộc thi cấp trường.'),
    chuong_trinh = CONCAT('- 30 phút: khai mạc, phổ biến thể lệ.', CHAR(10), '- 180 phút: thi theo đội 3 người (thuật toán + ứng dụng nhỏ).', CHAR(10), '- 60 phút: chấm điểm, công bố kết quả, trao giải.'),
    phan_cong_nhiem_vu = CONCAT('- Ban giám khảo: ra đề, chấm thi (giảng viên bộ môn CNPM).', CHAR(10), '- Ban kỹ thuật: chuẩn bị máy tính, môi trường lập trình.', CHAR(10), '- Ban thư ký: điểm danh, tổng hợp điểm.'),
    kinh_phi = CONCAT('- Giải thưởng: 4.500.000 đ', CHAR(10), '- In giấy chứng nhận: 500.000 đ', CHAR(10), '- Tổng: 5.000.000 đ')
    WHERE ma_su_kien = 'SK102';

-- Sự kiện Admin vừa tạo, đã phân công canbo01 nhưng cán bộ chưa lập kế hoạch
INSERT INTO su_kien (so_luong_toi_da, id, thoi_gian_bat_dau, thoi_gian_ket_thuc, dia_diem, don_vi_to_chuc, ly_do_tu_choi, ma_su_kien, mo_ta, nguoi_tao, ten_su_kien, trang_thai, trang_thai_duyet) VALUES (150, 18, TIMESTAMPADD(MINUTE, 480, TIMESTAMPADD(DAY, 25, CURDATE())), TIMESTAMPADD(MINUTE, 660, TIMESTAMPADD(DAY, 25, CURDATE())), 'Hội trường tầng 5 nhà A', 'BCH Liên chi đoàn CNTT', NULL, 'SK103', 'Mời chuyên gia chia sẻ về ứng dụng AI trong học tập và nghiên cứu.', 'admin', 'Hội thảo Trí tuệ nhân tạo cho sinh viên', 'Sắp diễn ra', 'Chưa có kế hoạch');
INSERT INTO phan_cong (id, ngay_phan_cong, su_kien_id, ten_dang_nhap, ten_dang_nhap_can_bo, vai_tro_phu_trach) VALUES (3, TIMESTAMPADD(MINUTE, 600, CURDATE()), 18, 'canbo01', NULL, 'Lập kế hoạch');

-- Bảng tai_khoan
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (1, TIMESTAMPADD(MINUTE, 510, TIMESTAMPADD(DAY, -50, CURDATE())), 'admin@epu.edu.vn', 'Trần Ngọc Anh', 'NV001', '$2a$10$GeY3DRsIsZ0va.FmBq4aOuaFWtG8mbeidwyd4x34j8Dq3wcM2avKu', NULL, 'admin', 'HOAT_DONG', 'ADMIN');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (2, TIMESTAMPADD(MINUTE, 547, TIMESTAMPADD(DAY, -49, CURDATE())), 'canbo01@epu.edu.vn', 'Nguyễn Hải Nam', 'CB002', '$2a$10$1NK0uMN2XI/LkCSihlxZneFzNOcUjdtrIFLg.eO6itw1wx5cIwRPy', NULL, 'canbo01', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (3, TIMESTAMPADD(MINUTE, 584, TIMESTAMPADD(DAY, -48, CURDATE())), 'canbo02@epu.edu.vn', 'Phạm Huy Hoàng', 'CB003', '$2a$10$IEHd0kNTULt2sBicC4FlH.O/ZSaK7qf2JeK1w8fRvXXdaGjWFcQD.', NULL, 'canbo02', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (4, TIMESTAMPADD(MINUTE, 621, TIMESTAMPADD(DAY, -47, CURDATE())), 'canbo03@epu.edu.vn', 'Dương Anh Tú', 'CB004', '$2a$10$h195Ea6800dVUvCouLcdIeWrBcB/UVvIbD8RCNaSecTdtzOZofyjW', NULL, 'canbo03', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (5, TIMESTAMPADD(MINUTE, 658, TIMESTAMPADD(DAY, -46, CURDATE())), 'canbo04@epu.edu.vn', 'Nguyễn Văn Linh', 'CB005', '$2a$10$3oF4R1vQo6crsWIg9XJouOrRF8VoiMFVuoBePG7ckMGcqkzA3iuhm', NULL, 'canbo04', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (6, TIMESTAMPADD(MINUTE, 695, TIMESTAMPADD(DAY, -45, CURDATE())), 'canbo05@epu.edu.vn', 'Hoàng Thị Huế', 'CB006', '$2a$10$866.3FI7NT9z43qY496mxe826/zxGpK8QlDK./vl6E99Swt3JxKsS', NULL, 'canbo05', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (7, TIMESTAMPADD(MINUTE, 732, TIMESTAMPADD(DAY, -44, CURDATE())), 'canbo06@epu.edu.vn', 'Lê Văn Đức', 'CB007', '$2a$10$W0zZzceUot7VJ/8N/flDxO8.Pfa/uDYwxLkxNXDERvHpmApFI.nMC', NULL, 'canbo06', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (8, TIMESTAMPADD(MINUTE, 769, TIMESTAMPADD(DAY, -43, CURDATE())), 'canbo07@epu.edu.vn', 'Trần Thị Mai', 'CB008', '$2a$10$UldRg6aH48Pkkz1.58t.uuBL/eOZBveDXH.qzbiNC6SbZP1HhX6rG', NULL, 'canbo07', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (9, TIMESTAMPADD(MINUTE, 806, TIMESTAMPADD(DAY, -42, CURDATE())), 'canbo08@epu.edu.vn', 'Lê Minh Bảo', 'CB009', '$2a$10$k73YhSY6/JDRbYVabNkvFe494POgx03obb27JrUmGLvv/IWPtObOa', NULL, 'canbo08', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (10, TIMESTAMPADD(MINUTE, 543, TIMESTAMPADD(DAY, -41, CURDATE())), 'canbo09@epu.edu.vn', 'Phạm Thị Dung', 'CB010', '$2a$10$FqwYa82ztyU1u1CnrMbVyOjRfuc.SYHSwyrqOsaoK0jvyGgm/RvS2', NULL, 'canbo09', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (11, TIMESTAMPADD(MINUTE, 580, TIMESTAMPADD(DAY, -40, CURDATE())), 'canbo10@epu.edu.vn', 'Đỗ Quang Huy', 'CB011', '$2a$10$cybNjJec/YxMhtANafuZh.XMkKW1FQkROsi9JxEavOheEeeBItUcG', NULL, 'canbo10', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (12, TIMESTAMPADD(MINUTE, 617, TIMESTAMPADD(DAY, -39, CURDATE())), 'canbo11@epu.edu.vn', 'Vũ Thu Trang', 'CB012', '$2a$10$IJ5fM6.BDXQZnZ3jCdlUPuj2YTWBpYykxxER8Vgq4QJULDs62uU5K', NULL, 'canbo11', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (13, TIMESTAMPADD(MINUTE, 654, TIMESTAMPADD(DAY, -38, CURDATE())), 'canbo12@epu.edu.vn', 'Bùi Đức Mạnh', 'CB013', '$2a$10$Z.CZG3XsFEnSNWkmlKZyxeINgiJKOJN4z6e1iicZxTVvMR4RYRpzG', NULL, 'canbo12', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (14, TIMESTAMPADD(MINUTE, 691, TIMESTAMPADD(DAY, -37, CURDATE())), 'canbo13@epu.edu.vn', 'Ngô Thanh Hương', 'CB014', '$2a$10$3NKJqe6Qv1mhDnMwDVcEXerarhdjb4TD5l40svSYPIIyvBNN/pv4.', NULL, 'canbo13', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (15, TIMESTAMPADD(MINUTE, 728, TIMESTAMPADD(DAY, -36, CURDATE())), 'canbo14@epu.edu.vn', 'Đinh Công Sơn', 'CB015', '$2a$10$naEvlWYW.VLtZfwHX7qPYuCUh4Vh0mAbLiBzq/0mIVY5EhqzePR3i', NULL, 'canbo14', 'HOAT_DONG', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (16, TIMESTAMPADD(MINUTE, 765, TIMESTAMPADD(DAY, -35, CURDATE())), 'canbo15@epu.edu.vn', 'Mai Phương Thảo', 'CB016', '$2a$10$7LomUyi3kTCR60/pN3LDNex4UizKEA84Vx3tuIEHhaxYoLAghy7k6', NULL, 'canbo15', 'BI_KHOA', 'CAN_BO');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (17, TIMESTAMPADD(MINUTE, 802, TIMESTAMPADD(DAY, -34, CURDATE())), 'hocsinh01@epu.edu.vn', 'Nguyễn Văn An', '2281010001', '$2a$10$e33pIzvbP/qulfMysgXrDu/XkXjmNnUi7UwzcOr.n256Fz0tQvP5m', '0901234501', 'hocsinh01', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (18, TIMESTAMPADD(MINUTE, 539, TIMESTAMPADD(DAY, -33, CURDATE())), 'hocsinh02@epu.edu.vn', 'Trần Thị Bình', '2281010002', '$2a$10$LPAUnjtHB82PEC7UHpvKa.Q7dMbF/bek6D7DoX69sf4hPYRWJ86ea', '0901234502', 'hocsinh02', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (19, TIMESTAMPADD(MINUTE, 576, TIMESTAMPADD(DAY, -32, CURDATE())), 'hocsinh03@epu.edu.vn', 'Lê Hoàng Cường', '2281010003', '$2a$10$JXbwaaBAfF.Ve0OZ294AI.Nieu7WSSx0wNjzc/xzUYUslFuvKHV.S', '0901234503', 'hocsinh03', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (20, TIMESTAMPADD(MINUTE, 613, TIMESTAMPADD(DAY, -31, CURDATE())), 'hocsinh04@epu.edu.vn', 'Phạm Thị Dung', '2281010004', '$2a$10$mMBR2ihksjCby3k6V1hGH.0amrVfTpAayseDO2Bnbf0oClxPG1hva', '0901234504', 'hocsinh04', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (21, TIMESTAMPADD(MINUTE, 650, TIMESTAMPADD(DAY, -30, CURDATE())), 'hocsinh05@epu.edu.vn', 'Võ Minh Đức', '2281010005', '$2a$10$oeWyGBRgnO18oVmT.Am/luq.e5I8Fq/c9prt/GRcZNZKCQTvgFp5y', '0901234505', 'hocsinh05', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (22, TIMESTAMPADD(MINUTE, 687, TIMESTAMPADD(DAY, -29, CURDATE())), 'hocsinh06@epu.edu.vn', 'Bùi Thị Em', '2281010006', '$2a$10$65fOOOXE.yfxvf7Af8XXB.ONGI04TKlGcj/ps2jDBcwMW8qeDIkY.', '0901234506', 'hocsinh06', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (23, TIMESTAMPADD(MINUTE, 724, TIMESTAMPADD(DAY, -28, CURDATE())), 'hocsinh07@epu.edu.vn', 'Đặng Văn Phúc', '2281010007', '$2a$10$LL4WY4i3folIPv/9MZ2jjOuIJZzIaLk.S5g0L3wrWAiwO9hlPrS5.', '0901234507', 'hocsinh07', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (24, TIMESTAMPADD(MINUTE, 761, TIMESTAMPADD(DAY, -27, CURDATE())), 'hocsinh08@epu.edu.vn', 'Hoàng Thị Giang', '2281010008', '$2a$10$YOrsj3duq4MhFDkmkEbFIOPb787gi8L38Te1eWXhT0.uwKZIWSabe', '0901234508', 'hocsinh08', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (25, TIMESTAMPADD(MINUTE, 798, TIMESTAMPADD(DAY, -26, CURDATE())), 'hocsinh09@epu.edu.vn', 'Ngô Văn Hùng', '2281010009', '$2a$10$xapO8aCBOWBcdCFmLQKyeeLPlIhAtz8NHSGSFK/idgxwFCIwYrIdq', '0901234509', 'hocsinh09', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (26, TIMESTAMPADD(MINUTE, 535, TIMESTAMPADD(DAY, -25, CURDATE())), 'hocsinh10@epu.edu.vn', 'Vũ Thị Hương', '2281010010', '$2a$10$aRLJ2ZBCU/EBLSLFoszU8uC0EqLdeaqM3HMox/yzqTdy5crld5NFG', '0901234510', 'hocsinh10', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (27, TIMESTAMPADD(MINUTE, 572, TIMESTAMPADD(DAY, -24, CURDATE())), 'hocsinh11@epu.edu.vn', 'Đỗ Văn Khánh', '2281010011', '$2a$10$QRQL44TryOoNgz3QQmjJi.Sq9aZ9O31MZaLl0PeC7MgUm.JVpih.6', '0901234511', 'hocsinh11', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (28, TIMESTAMPADD(MINUTE, 609, TIMESTAMPADD(DAY, -23, CURDATE())), 'hocsinh12@epu.edu.vn', 'Nguyễn Thị Lan', '2281010012', '$2a$10$vgmTZPN.FR4Ny.MNZtmhwuXUuHInux6KI1Cm21r2OSvBrTIWZLBEy', '0901234512', 'hocsinh12', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (29, TIMESTAMPADD(MINUTE, 646, TIMESTAMPADD(DAY, -22, CURDATE())), 'hocsinh13@epu.edu.vn', 'Trần Văn Minh', '2281010013', '$2a$10$dX2aiPCNzR525itQ3GPRKe92nphfgjZDkFX8NSZrFu6VE9LuYdSK.', '0901234513', 'hocsinh13', 'HOAT_DONG', 'HOC_SINH');
INSERT INTO tai_khoan (id, ngay_tao, email, ho_ten, ma_so, mat_khau, so_dien_thoai, ten_dang_nhap, trang_thai, vai_tro) VALUES (30, TIMESTAMPADD(MINUTE, 683, TIMESTAMPADD(DAY, -21, CURDATE())), 'hocsinh14@epu.edu.vn', 'Lê Thị Mai', '2281010014', '$2a$10$R1V3GRB9cuKf8JdDfv6H8e0gj.KtiqEokm4U8IX0AT3Kf3CQZFm6K', '0901234514', 'hocsinh14', 'HOAT_DONG', 'HOC_SINH');

-- Bảng thong_bao
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES (TIMESTAMPADD(DAY, -2, CURDATE()), 1, TIMESTAMPADD(MINUTE, 600, TIMESTAMPADD(DAY, -2, CURDATE())), 'Tất cả người tham gia', NULL, 'TBSV01', 'canbo01', 'Liên Chi đoàn CNTT mở đăng ký Cuộc thi Hackathon EPU. Các bạn đăng ký trong mục Tra cứu sự kiện trước ngày thi 3 ngày.', 'Mở đăng ký Cuộc thi Hackathon EPU', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES (TIMESTAMPADD(DAY, -2, CURDATE()), 4, TIMESTAMPADD(MINUTE, 1311, TIMESTAMPADD(DAY, -1, CURDATE())), 'Tất cả người tham gia', NULL, 'TB-AD03', 'admin', 'BTC công bố danh sách đội đạt giải và lịch trao giải tại hội trường.', 'Kết quả cuộc thi Ý tưởng sáng tạo', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES (TIMESTAMPADD(DAY, -1, CURDATE()), 2, TIMESTAMPADD(MINUTE, 600, TIMESTAMPADD(DAY, -1, CURDATE())), 'Sinh viên', NULL, 'TBSV02', 'canbo01', 'Các bạn vào mục Sự kiện của tôi để xem lịch và trạng thái tham gia. Không tham gia được thì hủy đăng ký trước khi sự kiện bắt đầu để nhường chỗ cho bạn khác.', 'Nhắc nhở kiểm tra lịch sự kiện đã đăng ký', 'Đã đăng');
INSERT INTO thong_bao (ngay_gui, id, ngay_dang, doi_tuong, ly_do_tu_choi, ma_thong_bao, nguoi_tao, noi_dung, tieu_de, trang_thai) VALUES (TIMESTAMPADD(DAY, -1, CURDATE()), 3, TIMESTAMPADD(MINUTE, 600, TIMESTAMPADD(DAY, -1, CURDATE())), 'Cán bộ sự kiện', NULL, 'TBSV03', 'canbo01', 'Cán bộ phụ trách có mặt tại văn phòng Liên Chi đoàn lúc 17h để phân công nhiệm vụ.', 'Họp phân công hậu cần Hackathon', 'Đã đăng');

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
