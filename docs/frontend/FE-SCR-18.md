# FE-SCR-18 — Sổ tích lũy

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. Xem lịch sử theo thời gian và ghi gửi hoặc rút. Hiển thị số dư sau phản hồi, từ chối rút vượt số dư. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ chi tiết bằng goalId, làm mới tiến độ khi trở lại. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-16`](../04-api-and-events/02.endpoints-specification.md#api-fin-16), [`API-FIN-17`](../04-api-and-events/02.endpoints-specification.md#api-fin-17)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

Ban đầu 6 triệu, ghi thêm 4 triệu trả 201, tiến độ 10/30 triệu. Hai lệnh rút 6 triệu chỉ một lệnh thành công, lệnh còn lại trả 422. Replay khoản cuối sau khi hoàn thành trả 200. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Quy tắc theo kỳ

Chỉ nhận bút toán tháng hiện tại từ ngày bắt đầu, không ghi vào kỳ đã đóng. Sau ghi tải lại tiến độ, ngân sách và số dư. Xem [nghiệp vụ](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).

## Dữ liệu và tình huống biên

Gửi vượt mức làm giảm khả năng chi tiêu, không sửa bản đã duyệt. Rút tiền cũ không tăng thu. Khi bù OVERDUE chỉ ghi theo thời điểm thực. Luôn lấy lại số dư và trần từ server. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
