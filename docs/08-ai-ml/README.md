# Tài Liệu Triển Khai AI/ML (`docs/08-ai-ml/`)

## Mục tiêu

Thư mục này hướng dẫn xây dựng, đánh giá và vận hành dữ liệu/mô hình cho pipeline OCR của LocketPay. Đây là tài liệu triển khai bổ trợ cho các yêu cầu hiện hành, không thay thế đặc tả nghiệp vụ, API, schema, consent hay bảo mật trong các phân hệ trước.

## Phạm vi

- OCR/KIE cho ảnh hóa đơn và ảnh giao dịch được người dùng chủ động gửi.
- Chuẩn hóa text OCR trên thiết bị và trích xuất JSON giao dịch ở `ai-service`.
- Tập dữ liệu có nguồn gốc, quyền sử dụng và nhãn kiểm chứng được.
- Đánh giá chất lượng, chi phí, độ trễ và phát hành model/prompt có rollback.

RAG không phải thành phần bắt buộc của OCR hiện tại. Nếu sau này làm trợ lý hỏi đáp chi tiêu, đó là use case mới cần đặc tả API, quyền truy cập, consent và dữ liệu riêng trước khi triển khai.

## Thứ tự đọc

1. [`01.dataset-sources.md`](01.dataset-sources.md): nguồn dữ liệu và kiểm tra quyền.
2. [`02.data-governance.md`](02.data-governance.md): quản trị, PII, consent và retention.
3. [`03.training-workflow.md`](03.training-workflow.md): xây tập dữ liệu, baseline và huấn luyện.
4. [`04.evaluation-and-release.md`](04.evaluation-and-release.md): đánh giá, tích hợp và phát hành.
5. [`05.public-references.md`](05.public-references.md): bài báo, benchmark và triển khai công khai để tham khảo.
6. [`06.expense-image-ml-design.md`](06.expense-image-ml-design.md): phân loại ảnh chi tiêu, đề xuất schema và kế hoạch dataset/train.

## Ranh giới với đặc tả hiện hành

- Luồng runtime vẫn theo [`REQ-OCR-02`](../01-business-requirements/04.ocr-and-expenses.md#req-ocr-02) và [`API-INT-01`](../04-api-and-events/02.endpoints-specification.md#api-int-01).
- Kết quả AI luôn cần người dùng xác nhận theo [`REQ-OCR-03`](../01-business-requirements/04.ocr-and-expenses.md#req-ocr-03); không tự chuyển giao dịch sang `CONFIRMED` hoặc `GROUP`.
- Consent Tier 2 chỉ cho phép gửi ảnh gốc để xử lý multimodal theo thiết kế hiện tại; không mặc định cho phép dùng ảnh/text giao dịch để huấn luyện.
- `V-OCR-EVAL-SANITIZED` phục vụ metrics đã giảm thiểu, không phải nguồn ảnh hay raw text cho supervised training.

