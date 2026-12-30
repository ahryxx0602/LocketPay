# FE-SCR-14 — Tạo mục tiêu

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. Nhập đích, số ban đầu, ngày bắt đầu và hạn. Hiển thị kỳ đầu, số kỳ và xác nhận ngày quy đổi từ thời lượng. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ danh sách, mở chi tiết sau 201. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-12`](../04-api-and-events/02.endpoints-specification.md#api-fin-12)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

Hai yêu cầu song song có khóa khác nhau cho cùng chủ chỉ tạo được một ACTIVE (201, 409). Đọc mục tiêu người khác trả 404. Gia hạn mục tiêu quá hạn hợp lệ trả 200. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Dữ liệu và tình huống biên

Xem trước kỳ bỏ qua khi chọn ngày quá khứ. Ngày tương lai giữ chỗ nhưng chưa cho gửi hoặc duyệt. Hạn đã qua hiển thị OVERDUE và cho gia hạn nếu còn thiếu. Không POST lại INITIAL. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
