# FE-SCR-16 — Phân tích chi tiêu

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. So sánh tháng, phân biệt dữ liệu thiếu và số 0. Cho xem giải thích, phương án gia hạn và tải lại báo cáo. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ chi tiết bằng goalId hoặc analysisId, mở ngân sách nháp. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-22`](../04-api-and-events/02.endpoints-specification.md#api-fin-22), [`API-FIN-23`](../04-api-and-events/02.endpoints-specification.md#api-fin-23), [`API-FIN-24`](../04-api-and-events/02.endpoints-specification.md#api-fin-24)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

POST trả 202. GET trả 200 và trạng thái. Nếu thiếu lịch sử, nêu INSUFFICIENT_DATA. Khi sửa đích giữa chừng, không được dùng kết quả cũ. Timeout ngoài vẫn có dự toán Java nếu đủ dữ liệu. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Quy tắc theo kỳ

Nếu tắt AI hoặc hết quota, cho mở nháp quy tắc khi đủ dữ liệu. Tách gợi ý theo giả định và dự báo từ sổ. Xem [nghiệp vụ](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).

## Dữ liệu và tình huống biên

Đọc API-FIN-24. Hiển thị monthlyComparison, coveredMonths, categoryAdjustments, shortfall và phương án extensionOption riêng với forecastMonths. Ghi rõ source, giải thích fallbackReason và không suy ra số chi ở tháng thiếu. contentExpired=true thì xóa nội dung khỏi cache, hiển thị tháng báo cáo và cho tạo yêu cầu mới nếu hợp lệ. Không tự gửi lại. Khi mất mạng giữ khóa của chính ý định, kể cả khi cùng analysisId. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
