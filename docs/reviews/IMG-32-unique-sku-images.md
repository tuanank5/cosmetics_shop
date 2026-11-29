# IMG-32 — Ảnh minh họa riêng cho từng SKU

## Kết quả

- 31 sản phẩm nghiên cứu, 32 SKU được xử lý theo dữ liệu `docs/data/product-research.csv`.
- Đã tạo độc lập 32 ảnh AI; mỗi SKU có `assets-raw/products/{SKU}/main.png` riêng. Không sao chép ảnh mẫu giữa các SKU.
- Hai SKU Vanicream Moisturizing Cream có hình riêng: DEMO-026 là hũ lớn 16 oz; DEMO-026-B là hũ nhỏ 4 oz. Đây là mockup trung tính, không tái tạo bao bì hãng.
- Mọi ảnh được đánh dấu `AI_ILLUSTRATION`; không chứa logo hay chữ thương hiệu.
- Manifest: `assets-raw/products/manifest.json`.
- Contact sheet để xem trực quan: `assets-raw/products/contact-sheet.png`.
- Prompt theo SKU: `docs/qa/IMG-32/prompts.json`.
- Audit file/hash/kích thước: `docs/qa/IMG-32/image-audit.json`.

## Kiểm tra

- 32/32 file tồn tại, vuông 1:1.
- 32 SHA-256 duy nhất; manifest hash khớp file.
- Contact sheet đã xem trực quan: dạng chai, hũ, tuýp, vòi bơm, lọ xịt và màu/chất liệu khác nhau theo SKU; hai dung tích DEMO-026 phân biệt tỷ lệ.
- Chưa tính perceptual hash; đánh giá gần giống dựa trên contact sheet.
- Không sửa code hoặc dữ liệu sản phẩm. Chưa tích hợp đường dẫn ảnh vào DB/static storefront và chưa chạy kiểm thử website; task này chỉ tạo bộ asset nguồn cùng mapping.
