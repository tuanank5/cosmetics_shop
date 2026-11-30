# UI-05 · Sticky header

Đưa fragment header ra trước home-stage trong home/index.html để vùng sticky kéo dài hết trang. home-carousel.js tìm lại cùng header qua data-storefront. reference-pages.css dùng position: sticky, top: 0, z-index 40 và hiệu ứng viền/bóng. app.js dùng ResizeObserver để tính scroll-padding và chiều cao carousel còn lại. Trên mobile, menu mở có thể cuộn khi nội dung dài. Admin tiếp tục dùng navigation riêng.

Khi carousel khởi tạo trên desktop, trang bắt đầu ở vị trí 0. Sau khi đưa header ra ngoài stage, cuộn đến offset của stage từng làm trang dịch xuống bằng chiều cao header ngay khi mở.

WebKit và Chrome headless kiểm tra vị trí cuộn thực và vị trí header tại 0, 500, 1500 rồi trở lại 500 px, ở các chiều rộng 360, 390, 768 và 1440 px. Cả hai đi từ ô tìm kiếm tới chi tiết sản phẩm, giỏ và wishlist. Chrome kiểm tra chuyển chương carousel. [Đầu trang desktop](../ui/screenshots/UI-05/home-top-1440.png) · [Sau cuộn desktop](../ui/screenshots/UI-05/home-scroll-1440.png) · [Sau cuộn mobile](../ui/screenshots/UI-05/home-scroll-390.png)

[Bằng chứng QA và kết quả chung](../qa/UI-05/results.md)
