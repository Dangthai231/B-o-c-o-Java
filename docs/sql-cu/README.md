# SQL cũ (chỉ lưu tham khảo)

`V1__init_database.sql` là bản mysqldump cũ của CSDL `event_management_db`.

- **Không chạy file này**: script có lệnh `DROP TABLE` (cong_viec, nguoi_tham_gia, tai_khoan, tai_lieu_su_kien, thong_bao, users), chạy trên CSDL thật sẽ mất dữ liệu.
- Dữ liệu tiếng Việt trong file bị lỗi mã hóa ký tự.
- Cấu trúc bảng hiện do Hibernate quản lý (`spring.jpa.hibernate.ddl-auto=update`), dự án không dùng Flyway.
