# LAB 4: Trao đổi khóa Diffie–Hellman và TCP Socket

- **Sinh viên:** Hồ Ngọc Thái Thông - MSSV: 1150080077

---

## 1. Yêu cầu hệ thống
- **Java:** JDK 17 trở lên
- **Build tool:** Apache Maven 3.8+
- **CSDL (Tùy chọn):** Microsoft SQL Server (dùng cho chức năng lưu lịch sử thao tác)

---

## 2. Cài đặt Cơ sở Dữ liệu (Tùy chọn)
Nếu sử dụng chức năng lưu lịch sử, mở **SQL Server Management Studio (SSMS)** và chạy lần lượt các script trong thư mục `03_SQL_SERVER/`:
1. `01_Tao_CSDL.sql`: Tạo database `LAB4_DHSocket` và bảng `dbo.EventHistory`.
2. `02_Tao_User_SQL.sql`: Tạo tài khoản đăng nhập `lab4_user` (mật khẩu: `LabUser@2026`).
3. `03_Kiem_Tra.sql`: Kiểm tra 20 sự kiện gần nhất và tổng số dòng trong `dbo.EventHistory`.

---

## 3. Hướng dẫn chạy chương trình

### Cách 1: Chạy bằng IDE (NetBeans / IntelliJ / Eclipse / VS Code)
1. Mở IDE và chọn **Open Project** trỏ đến thư mục chứa file `pom.xml`.
2. Bấm **Run Project** (hoặc phím `F6`) để khởi động Menu giao diện chính (`week_04.frm_Menu`).

### Cách 2: Chạy bằng dòng lệnh (Terminal / Command Prompt)

```bash
# 1. Khởi chạy Menu giao diện chính:
mvn compile exec:java -Dexec.mainClass="week_04.frm_Menu"

# 2. Chạy Server dòng lệnh (Bài 4.2):
mvn compile exec:java -Dexec.mainClass="week_04.socket_Server"

# 3. Chạy Client dòng lệnh (Bài 4.2 - mở terminal thứ hai):
mvn compile exec:java -Dexec.mainClass="week_04.socket_Client"

# 4. Chạy kiểm thử tự động (Unit Tests):
mvn test
```

---
