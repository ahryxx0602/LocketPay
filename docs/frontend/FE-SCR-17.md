# FE-SCR-17 — Ngân sách tháng

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. So sánh thực tế với sáu hạn mức. Chỉ cho sửa nháp. Hiển thị riêng thao tác duyệt và giải thích phần thiếu nếu chưa khả thi. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ báo cáo hoặc chi tiết bằng budgetId, trở về chi tiết sau duyệt. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-19`](../04-api-and-events/02.endpoints-specification.md#api-fin-19), [`API-FIN-20`](../04-api-and-events/02.endpoints-specification.md#api-fin-20), [`API-FIN-21`](../04-api-and-events/02.endpoints-specification.md#api-fin-21), [`API-FIN-25`](../04-api-and-events/02.endpoints-specification.md#api-fin-25), [`API-EXP-08`](../04-api-and-events/02.endpoints-specification.md#api-exp-08)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

Thu 12 triệu, đích 30 triệu, đã có 6 triệu trước kỳ và còn 6 kỳ cho trần 8 triệu. Duyệt trả 200. Vượt trần trả 422. Mỗi mốc 80%, 90%, 100% chỉ cảnh báo một lần mỗi tháng. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Quy tắc theo kỳ

Tải nháp RULE_BASED kể cả khi tắt AI. Sửa hạn mức chuyển MANUAL. Khi chỉ duyệt gửi status và If-Match. Khi 409 tải lại, khi 422 hiện khoản thiếu. Không tự duyệt. Xem [nghiệp vụ](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).

## Dữ liệu và tình huống biên

Dùng API-EXP-08 cùng tháng với API-FIN-20 để ghép theo mã sáu danh mục, tính còn lại = hạn mức − thực chi. Danh mục vắng ở phản hồi thành công hiển thị 0 đã ghi. Nếu tải lỗi hiển thị chưa có số liệu. Dùng API-FIN-25 để so sánh approvedSpendingLimit, calculatedSpendingLimit và effectiveSpendingLimit. Hiển thị availableToSpend âm, không cộng lại chi cố định. Chặn duyệt khi isStale, ARCHIVED hoặc kỳ đã đóng. Sau 409 tải lại nháp, yêu cầu xác nhận lại. Khi trần giảm, giữ nguyên bản duyệt và hiển thị nguyên nhân. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
