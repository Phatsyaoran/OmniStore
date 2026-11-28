# Nguyên tắc dự án
- Mọi thông tin thương hiệu (tên shop, logo, màu sắc, font chữ, phong cách giao diện) đều phải lưu trong database và tải động lên web, không viết cứng trong giao diện.
- Sản phẩm phải hỗ trợ thuộc tính linh hoạt (dạng JSON) để hôm nay bán quần áo, mai đổi sang đồ công nghệ hay đồ trang trí đều hiển thị và lọc được bình thường.
- Giao diện ưu tiên hiển thị đẹp và dễ bấm trên điện thoại trước, sau đó mới mở rộng cho máy tính.
- Có sẵn cơ chế lưu đệm (cache) cho các dữ liệu hay đọc để web tải nhanh, và tự làm mới cache khi chủ shop lưu thay đổi.
- Cấu hình sẵn để dễ dàng đưa lên Render (đọc cổng từ biến môi trường) và Vercel.