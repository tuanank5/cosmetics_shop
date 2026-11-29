# REFUND · Phương án và quyết định đã chốt

Owner chốt **REFUND-3 A · REFUND-13 A+B · REFUND-14 A điều chỉnh** ngày 29/11/2026. REFUND-14 A điều chỉnh thay cho lựa chọn B trước đó. [Quyết định owner](../DECISIONS.md#refund--quyết-định-owner-ngày-29112026)

| Quyết định | Quy tắc triển khai |
|---|---|
| REFUND-3 A | Giữ lượt voucher HÀNG và SHIP đã `CONSUMED`. Hủy COD chưa thu và đối soát lượt `HELD` theo luồng hiện hành. |
| REFUND-13 A+B | Chỉ hoàn toàn phần. Cộng số hàng đúng SKU đã nhận và xác nhận kiểm định thuộc hồ sơ hợp lệ. Tính đủ bán, đã mở và hỏng. Cách ly khác hoặc chưa nhận chưa đủ bao phủ. Khi còn thiếu, giao diện hướng Admin xử lý đổi hàng hoặc hỗ trợ. |
| REFUND-14 A điều chỉnh | Mọi Admin đang hiệu lực có thể lập hoặc xác minh, kể cả cùng một người. Bằng chứng độc lập phải cuối cùng, duy nhất, đúng yêu cầu, attempt, người nhận, VND và số tiền. Chưa xác minh giữ PENDING. |

Khi đủ toàn đơn trong luồng hàng trả, số hoàn bằng số thực thu của attempt. Ví dụ tiền hàng sau giảm 100.000 ₫, phí giao 25.000 ₫ và voucher SHIP 10.000 ₫ thì ghi yêu cầu 115.000 ₫. Kho chỉ nhập lượng đủ bán từ giao dịch RETURN. Ledger không sửa tồn, lượt voucher hay trạng thái đơn khi xác minh COD.

Nhóm vận hành có thể cấp quan hệ chứng từ chỉ đọc từ nguồn độc lập hiện có. Ứng dụng dùng ROLE_ADMIN đang hiệu lực, giữ actor tạo và cập nhật cùng audit theo correlation. Mặc định tắt xác minh thực chi. Chứng từ tổng hợp chỉ tồn tại trong fixture. [Nguồn chứng từ và giới hạn vận hành](REFUND-ket-qua.md#nguồn-chứng-từ-cod)
