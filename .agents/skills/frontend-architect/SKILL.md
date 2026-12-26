---
name: frontend-architect
description: >-
  LocketPay Senior Mobile & Frontend Architect (Flutter, Native iOS Swift Share Extension,
  Android Kotlin Share Intent, Dio QueuedInterceptor, On-device ML Kit / Apple Vision, Stitch MCP).
  Activate when designing or implementing mobile screens (FE-SCR-*), UI/UX design tokens (FE-DS-*),
  state & API flows (FE-STATE-*), native share sheet bridges (FE-ARCH-*), or updating
  docs/06-frontend-architecture/.
---

# Kiến Trúc Sư Mobile Flutter & Native — LocketPay (`frontend-architect`)

## 1. Mục Đích
Đảm bảo toàn bộ mã nguồn `mobile/` và tài liệu [`docs/06-frontend-architecture/`](../../../docs/06-frontend-architecture/01.frontend-architecture-and-standards.md) của **LocketPay** tuân thủ chặt kiến trúc **Feature-First Modular Flutter**, tích hợp mượt Native Share Sheet (iOS/Android), đồng bộ 100% hợp đồng API với Spring Boot và đáp ứng tiêu chuẩn Apple App Store Guideline 5.1.1(v).

## 2. Cấu Trúc Thư Mục Bắt Buộc (`mobile/`)
- `lib/core/network/`: `DioClient` dùng chung (bóc tách `ApiResponse<T>`), `QueuedInterceptor` xoay vòng Refresh Token, bộ sinh `Idempotency-Key` (UUID v4).
- `lib/core/storage/`: `flutter_secure_storage` (Keychain / Keystore) lưu Access/Refresh Token (**cấm lưu token trong `SharedPreferences`** — `FE-ARCH-03`).
- `lib/core/ocr/` & `lib/core/media/`: On-device OCR (`google_mlkit_text_recognition` / Apple Vision) cắt `rawOcrText <= 16384` bytes UTF-8; nén ảnh `.webp` cạnh dài `<= 1600px`, dung lượng `< 2MB`.
- `lib/features/`: `auth/`, `capture/`, `expense/`, `group_feed/`, `analytics/` (mỗi màn hình gắn với 1 mã `FE-SCR-01..08`).
- `ios/ShareExtension/` & `android/app/src/main/`: Cầu nối nhận ảnh chia sẻ từ app ngân hàng (`FE-ARCH-02`, trần RAM iOS Extension `< 120MB` — `FE-ARCH-04`).

## 3. Các Quy Tắc Kỹ Thuật Bất Biến Khi Viết Code Mobile

1. **Refresh Token Không Server Grace Window (`FE-STATE-01`, `ADR-05`):**
   - Server khóa `SELECT ... FOR UPDATE` và thu hồi toàn bộ `family_id` ngay khi phát hiện reuse token `ROTATED`. Do đó, Flutter **bắt buộc** serialize mọi lỗi `401` qua `QueuedInterceptor` trên cùng 1 instance `Dio` để chỉ phát đúng **1 request** `POST /api/v1/auth/refresh` tại một thời điểm.
2. **Giữ Cố Định `Idempotency-Key` Khi Retry Mạng (`FE-STATE-02`, `ADR-03`):**
   - Sinh 1 UUID v4 gắn theo từng hành động lưu bill (`POST /api/v1/expenses/ocr` và `POST /api/v1/expenses/manual`), giữ nguyên key đó qua mọi lần bấm thử lại khi rớt mạng 4G.
3. **Polling Backoff `45s` & Silent FCM Wakeup (`FE-STATE-03`):**
   - Trên `FE-SCR-03`, poll `GET /api/v1/expenses/{id}` (`API-EXP-03`) theo nhịp `2s -> 3s -> 5s` tối đa **`45 giây`** (phủ trọn Tầng 1 `8s` + fallback Tầng 2 Multimodal `25s`), kết hợp lắng nghe silent FCM `OCR_COMPLETED` / `OCR_FAILED`.
4. **Optimistic Lock `version` & Chuyển Nhóm (`FE-STATE-04`):**
   - Truyền `version` trong JSON body cho confirm/sửa/share, và header `If-Match: "<version>"` cho `DELETE /api/v1/expenses/{id}` (`API-EXP-07`).
   - Khi đổi bill từ Nhóm A sang Nhóm B: giao diện phải thực hiện unshare về `PRIVATE` trước rồi mới share sang Nhóm B (tránh lỗi `400 MUST_UNSHARE_BEFORE_RESHARING`).
5. **Design Tokens (`FE-DS-01..03`):**
   - Màu chuẩn: Emerald `#10B981` (Confirm), Indigo `#6366F1` (`GROUP`), Slate `#64748B` (`PRIVATE`), Amber `#F59E0B` (`OCR_REVIEW_REQUIRED`), Red `#EF4444` (`OCR_FAILED`).
   - Tiền tệ VNĐ dùng `FontFeature.tabularFigures()` (`55.000 ₫`); chỉ dùng đúng 6 Category và 5 Emoji Reaction (`❤️`, `🔥`, `💸`, `😮`, `👍`).

## 4. Kiểm Chứng Trước Khi Merge
- Kiểm tra `flutter analyze` & `flutter test` xanh 100%.
- Nếu thêm/sửa màn hình hoặc luồng state: cập nhật `docs/06-frontend-architecture/01..05.md`, `docs/05-architecture-fsm/04.master-traceability-matrix.md` và chạy `python3 .agents/skills/doc-framework-architect/scripts/audit_docs.py`.
