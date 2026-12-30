# FE-SCR-15 — Chi tiết và tiến độ

## 1. Phạm vi và thiết kế

Chỉ chủ tài khoản đã đăng nhập. Đối chiếu số dư với mốc kế hoạch, sửa đích, tạm dừng, tiếp tục, gia hạn hoặc hủy. Xác nhận riêng khi xóa. Áp dụng [quy chuẩn giao diện](DESIGN-SYSTEM.md). Bố cục cụ thể cần đối chiếu Figma khi có thiết kế được duyệt.

## 2. Điều hướng và dữ liệu

Từ danh sách bằng goalId, mở sổ, báo cáo hoặc ngân sách. Dùng ID tài nguyên, không truyền dữ liệu tài chính trên route. Sau logout xóa dữ liệu và trở về đăng nhập.

## 3. Hợp đồng và trạng thái

[`API-FIN-13`](../04-api-and-events/02.endpoints-specification.md#api-fin-13), [`API-FIN-14`](../04-api-and-events/02.endpoints-specification.md#api-fin-14), [`API-FIN-15`](../04-api-and-events/02.endpoints-specification.md#api-fin-15), [`API-FIN-18`](../04-api-and-events/02.endpoints-specification.md#api-fin-18)

Theo [FE-STATE-05](../06-frontend-architecture/04.state-management-and-data-flow.md#fe-state-05). Có trạng thái đang tải, chưa có dữ liệu, thành công, lỗi và mất quyền. Không tự gửi lại lệnh có nội dung thay đổi. Định dạng số theo locale nhưng giữ số VND nguyên trong JSON.

## 4. Kiểm thử liên thông

Ban đầu 6 triệu, ghi thêm 4 triệu trả 201, tiến độ 10/30 triệu. Hai lệnh rút 6 triệu chỉ một lệnh thành công, lệnh còn lại trả 422. Replay khoản cuối sau khi hoàn thành trả 200. Đối chiếu [checklist](../06-frontend-architecture/05.frontend-verification-and-qa-checklist.md#fe-qa-12) trước khi nghiệm thu.

## Quy tắc theo kỳ

Hiện riêng mốc đầu kỳ, đã gửi ròng và còn phải gửi từ API tiến độ. Không chia lại sau khi gửi hoặc rút. Xem [nghiệp vụ](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).

## Dữ liệu và tình huống biên

Phân biệt netContribution theo mục tiêu với reservedAcrossGoals toàn tài khoản. Kỳ ngắn, bị dừng hoặc thiếu dữ liệu không dùng để dự báo. Không hiện 0 cho forecastMonths=null. Khi ngừng mục tiêu chỉ cho xem lịch sử ngân sách. Xem [quy tắc theo kỳ và ngân sách](../01-business-requirements/07.financial-planning-and-savings.md#period-calculation).
