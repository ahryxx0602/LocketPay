# FE-SCR-12 — Hồ sơ tài chính và dòng thu

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. Nhập thu dự kiến, thu thực nhận, tiền thiết yếu và chi phí cố định. Bật hoặc rút đồng ý AI riêng biệt với OCR. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ hồ sơ hoặc bước thiết lập, quay lại mục tiêu. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-01`](../04-api-and-events/02.endpoints-specification.md#api-fin-01), [`API-FIN-02`](../04-api-and-events/02.endpoints-specification.md#api-fin-02), [`API-FIN-03`](../04-api-and-events/02.endpoints-specification.md#api-fin-03), [`API-FIN-04`](../04-api-and-events/02.endpoints-specification.md#api-fin-04), [`API-FIN-05`](../04-api-and-events/02.endpoints-specification.md#api-fin-05), [`API-FIN-06`](../04-api-and-events/02.endpoints-specification.md#api-fin-06), [`API-FIN-07`](../04-api-and-events/02.endpoints-specification.md#api-fin-07), [`API-FIN-08`](../04-api-and-events/02.endpoints-specification.md#api-fin-08), [`API-FIN-09`](../04-api-and-events/02.endpoints-specification.md#api-fin-09), [`API-FIN-10`](../04-api-and-events/02.endpoints-specification.md#api-fin-10), [`API-FIN-25`](../04-api-and-events/02.endpoints-specification.md#api-fin-25)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

PUT trả 200. Rút đồng ý trong lúc job chờ, số lần gọi mô hình ngoài mới bằng 0. GET vẫn trả 200 với số liệu cơ bản. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Quy tắc theo kỳ

Phân biệt thu 0 và chưa khai. Chỉ lưu gợi ý trung vị ba tháng đủ dữ liệu sau khi người dùng xác nhận. Xem [nghiệp vụ](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).

## Dữ liệu và tình huống biên

Tạm ngừng và tiếp tục dự toán bằng PATCH isActive với If-Match, nhận 200 và vẫn hiện trong danh sách. Xóa cần xác nhận riêng, DELETE trả 204. Giữ phân biệt trống và 0 khi tổng hợp thu. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
