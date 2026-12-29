---
name: frontend-architect
description: >-
  LocketPay Senior Mobile & Frontend Architect (React Native, TypeScript, native iOS Swift Share Extension,
  Android Kotlin Share Intent, on-device ML Kit / Apple Vision, React Web Admin, Stitch MCP).
  Activate when designing or implementing mobile screens (FE-SCR-*), UI/UX design tokens (FE-DS-*),
  state & API flows (FE-STATE-*), native share sheet bridges (FE-ARCH-*), React Web admin screens,
  or updating docs/06-frontend-architecture/.
---

# Kiến Trúc Sư React Native, React Web & Native — LocketPay (`frontend-architect`)

## 1. Mục Đích
Đảm bảo ứng dụng `mobile/` dùng React Native + TypeScript, portal `admin-web/` dùng React + TypeScript Web độc lập, tích hợp native Share Sheet trên iOS/Android, đồng bộ 100% với hợp đồng API hiện có và đáp ứng tiêu chuẩn Apple App Store Guideline 5.1.1(v). API contract là bất biến trong mọi thay đổi frontend.

## 2. Phân Tách Ứng Dụng
- `mobile/src/core/network/`: HTTP client dùng chung, bóc tách `ApiResponse<T>`, serialize refresh token, request cancellation và sinh `Idempotency-Key` UUID v4.
- `mobile/src/core/storage/`: Lưu Access/Refresh Token bằng secure storage dựa trên Keychain / Keystore; không lưu token trong AsyncStorage hay storage không bảo mật.
- `mobile/src/core/ocr/` và `mobile/src/core/media/`: On-device OCR (Google ML Kit / Apple Vision) cắt `rawOcrText <= 16384` bytes UTF-8; nén ảnh `.webp` cạnh dài `<= 1600px`, dung lượng `< 2MB`.
- `mobile/src/features/`: `auth/`, `capture/`, `expense/`, `group_feed/`, `analytics/` (màn mobile `FE-SCR-01..08`).
- `mobile/ios/ShareExtension/` và `mobile/android/app/src/main/`: Swift Share Extension dùng App Group và deep link; Android xử lý `ACTION_SEND` (`image/*`). POC phải xác nhận truyền file vào React Native app và RAM iOS Extension `< 120MB`.
- `admin-web/src/`: React + TypeScript web app riêng cho `FE-SCR-09..11`; không đóng gói code, route hay UI quản trị vào mobile app. Có thể chia sẻ kiểu API thuần TypeScript, không chia sẻ UI platform-specific.

## 3. Quy Tắc Bất Biến Khi Viết Frontend

1. **Không đổi hợp đồng API:** Giữ nguyên method/path, JSON field/casing, response envelope, error codes, headers, auth và semantics như được định nghĩa trong `docs/04-api-and-events/`. Không tạo API mới để thuận tiện cho frontend.
2. **Serialize Refresh Token Không Server Grace Window (`FE-STATE-01`, `ADR-05`):** Server dùng `SELECT ... FOR UPDATE` và thu hồi cả `family_id` nếu phát hiện reuse token `ROTATED`. Mobile HTTP client phải gom các lỗi `401` đồng thời để chỉ gửi đúng một request `POST /api/v1/auth/refresh`; lưu token mới trong Keychain/Keystore rồi replay các request đang chờ.
3. **Giữ Cố Định `Idempotency-Key` Khi Retry Mạng (`FE-STATE-02`, `ADR-03`):** Sinh một UUID v4 theo từng hành động lưu bill (`POST /api/v1/expenses/ocr`, `POST /api/v1/expenses/manual`) và giữ nguyên key đó qua retry của cùng hành động.
4. **Polling Backoff `45s` & Silent FCM Wakeup (`FE-STATE-03`):** Trên `FE-SCR-03`, poll `GET /api/v1/expenses/{id}` (`API-EXP-03`) theo nhịp `2s -> 3s -> 5s` tối đa `45 giây`, kết hợp lắng nghe silent FCM `OCR_COMPLETED` / `OCR_FAILED`. Không phụ thuộc riêng vào background delivery để bảo đảm kết quả.
5. **Optimistic Lock `version` & Chuyển Nhóm (`FE-STATE-04`):** Truyền `version` trong JSON cho confirm/sửa/share và `If-Match: "<version>"` cho `DELETE /api/v1/expenses/{id}`. Khi đổi bill từ Nhóm A sang Nhóm B, unshare về `PRIVATE` trước rồi mới share sang Nhóm B.
6. **Design Tokens (`FE-DS-01..03`):** Giữ màu Emerald `#10B981`, Indigo `#6366F1`, Slate `#64748B`, Amber `#F59E0B`, Red `#EF4444`; số tiền VNĐ dùng chữ số tabular và định dạng `55.000 ₫`; chỉ dùng đúng 6 Category và 5 Emoji Reaction (`❤️`, `🔥`, `💸`, `😮`, `👍`).
7. **Native Capture & OCR:** Camera, Share Sheet, nén WebP và on-device OCR là bước client. API OCR public vẫn nhận `imageKey` và `rawOcrText`; pipeline xử lý AI bất đồng bộ vẫn ở backend. Tier 2 chỉ chạy theo consent và chính sách backend hiện tại.
8. **Admin Web Isolation:** Admin portal dùng React Web riêng, có route guard phía client nhưng vẫn dựa vào backend authorization và Cloudflare Access / Tailscale VPN. Không xem hoặc hiển thị ảnh/chi tiết giao dịch PRIVATE; mọi thao tác nhạy cảm tiếp tục yêu cầu reason theo API contract.

## 4. POC Và Kiểm Chứng Nền Tảng
- Trước khi chốt capture pipeline, kiểm chứng iOS Share Extension (App Group, cold/warm launch, deep link), Android `ACTION_SEND`, WebP `< 2MB` / `<= 1600px`, RAM extension `< 120MB`, OCR và `rawOcrText <= 16384` UTF-8 bytes.
- Kiểm chứng silent FCM/polling trong foreground, background và network interruption; giữ OS minimum iOS 15.0+ / Android API 26+.
- Đáp ứng WCAG 2.1 AA, VoiceOver/TalkBack, vùng chạm tối thiểu 44x44pt / 48x48dp và text scaling 200%.

## 5. Kiểm Chứng Trước Khi Merge
- Chạy typecheck, lint, unit/component tests và native build checks phù hợp với workspace React Native / React Web hiện có.
- Khi thêm/sửa màn hình hoặc state flow: cập nhật `docs/06-frontend-architecture/01..05`, `docs/05-architecture-fsm/04.master-traceability-matrix.md`, giữ `docs/04-api-and-events/` không đổi và chạy `python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py`.
