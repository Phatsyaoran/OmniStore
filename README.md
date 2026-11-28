# OmniStore — Nền tảng bán hàng đa năng tùy biến trực tiếp

OmniStore cho phép chủ shop tự biến hóa toàn bộ cửa hàng (thương hiệu, logo, màu sắc, font chữ, bo góc, phong cách giao diện, banner và danh mục sản phẩm theo ngành hàng) ngay trên trình duyệt mà không cần sửa code.

## Kiến trúc dự án

- `database/schema.sql`: Cấu trúc bảng PostgreSQL (`store_configs`, `categories`, `products`) sử dụng `JSONB` + GIN index cho cấu hình giao diện và thuộc tính sản phẩm linh hoạt.
- `backend/`: Spring Boot 3.4 (Java 21), Spring Data JPA, Caffeine Cache (tự làm mới cache khi lưu cấu hình hoặc chuyển ngành hàng), tự đồng bộ schema và nạp dữ liệu mẫu lần đầu.
- `frontend/`: Vue 3 + Vite (mobile-first), gồm:
  - `/` — Trang bán hàng động theo dữ liệu PostgreSQL (tìm kiếm, lọc danh mục, lọc động theo thuộc tính JSONB, xem chi tiết thông số).
  - `/admin/customize` — Studio tùy biến trực tiếp (xem trước tức thì trên giao diện máy tính/điện thoại, lưu vào database, nút đổi nhanh 3 ngành mẫu: **Thời trang**, **Đồ công nghệ**, **Đồ trang trí**).

## Chạy nhanh trên máy local

1. **Cấu hình PostgreSQL** (Local hoặc [Neon.tech](https://neon.tech)):
   - Sao chép `.env.example` thành `.env` và điền `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`.
   - (Tùy chọn) Chạy trực tiếp `database/schema.sql` trên Neon SQL Editor; hoặc để Backend tự tạo bảng và nạp dữ liệu mẫu ngay lần khởi động đầu tiên.

2. **Chạy Backend (Spring Boot Java 21)**:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
   API chạy tại `http://localhost:8080` (health check: `GET /api/health`).

3. **Chạy Frontend (Vue 3 + Vite)**:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   Truy cập `http://localhost:5173` (Trang bán hàng) và `http://localhost:5173/admin/customize` (Trang tùy biến).

## Triển khai lên Render & Vercel

- **Render (Backend)**: Đã cấu hình sẵn `render.yaml` và `backend/Dockerfile`, đọc cổng tự động từ biến môi trường `PORT`. Thiết lập các biến `DATABASE_URL`, `DB_USERNAME`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGINS`.
- **Vercel (Frontend)**: Chọn Root Directory là `frontend` (đã có sẵn `frontend/vercel.json` cho SPA routing) và đặt biến môi trường `VITE_API_BASE_URL` trỏ tới URL backend trên Render.
