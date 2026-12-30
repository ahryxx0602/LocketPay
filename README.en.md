# LocketPay — Project Overview

> [!NOTE]
> **Single Source of Truth (SSOT — `ADR-08`):** This English overview is synchronized with [`README.md`](README.md). For detailed technical specifications, always refer to the **Vietnamese SSOT** in [`docs/`](docs/README.md), [`AGENTS.md`](AGENTS.md), and [`04.master-traceability-matrix.md`](docs/05-architecture-fsm/04.master-traceability-matrix.md). *(Legacy drafts under `docs/en/` are `DEPRECATED`.)*


**Personal savings.** Set a target and deadline, record contributions and withdrawals, compare recent spending and approve monthly budgets. External AI explanations require separate consent. [Planning specification](docs/01-business-requirements/07.financial-planning-and-savings.md) covers the proposed extension to 7 Java modules, 27 tables and 81 public HTTP operations.
**Language:** [Tiếng Việt (SSOT)](README.md) | English

> **Summary:** A personal and small-group (Couples / Families) expense tracking application combining **AI OCR** (reading paper receipts and bank transfer screenshots) with a **Locket-style receipt sharing feed**. This document outlines the problem statement, user flows, MVP scope, and system architecture.

---

## Table of Contents
- [1. Problem Statement & Core Value](#1-problem-statement--core-value)
- [2. User Experience & Core Workflows](#2-user-experience--core-workflows)
  - [2.1. Main Flow Diagram](#21-main-flow-diagram)
  - [2.2. Step-by-Step Breakdown](#22-step-by-step-breakdown)
- [3. MVP Scope & Privacy Rules](#3-mvp-scope--privacy-rules)
  - [3.1. MVP vs. Phase 2 Breakdown](#31-mvp-vs-phase-2-breakdown)
  - [3.2. Privacy Model for Couples & Families](#32-privacy-model-for-couples--families)
- [4. System Architecture & Tech Stack](#4-system-architecture--tech-stack)
  - [4.1. High-Level Architecture Diagram](#41-high-level-architecture-diagram)
  - [4.2. Tech Stack Summary](#42-tech-stack-summary)
  - [4.3. Key Engineering Decisions](#43-key-engineering-decisions)
- [5. Technical Documentation (`docs/en/`)](#5-technical-documentation-docsen)

---

## 1. Problem Statement & Core Value

### Real-World Pain Points
1. **Traditional expense trackers have too much friction:** Most users abandon manual finance apps after 1–2 weeks because typing every field (amount, category, merchant, date) is tedious.
2. **Couples & Families lack a lightweight shared spending feed:** People often screenshot bank transfer receipts and send them via chat apps (Zalo/Messenger)—causing messages to get buried, making monthly summaries painful, and mixing financial records with everyday chats.

### LocketPay Value Proposition
- **3-Second Logging:** Snap a paper receipt or tap *Share* directly from a banking app into LocketPay $\to$ **AI extracts** structured JSON data $\to$ Confirm in 1–2 taps.
- **Privacy-First, Flexible Sharing:** Every new expense defaults to **Private (`PRIVATE`)**. Only when the user explicitly toggles sharing to a group (*Couple*, *Family*) does the receipt appear on the shared Group Feed with push notifications and emoji reactions.

---

## 2. User Experience & Core Workflows

### 2.1. Main Flow Diagram

```mermaid
flowchart LR
    A["1. Sign In\n(Email / Google)"] --> B["2. Snap Receipt or\nShare from Banking App"]
    B --> C["3. On-device Text OCR"]
    C --> D["4. Python + LLM\nClean & Normalize JSON"]
    D --> E["5. 1-Tap Confirm / Edit"]
    E --> F{"Visibility Mode?"}
    F -- "Default: Private" --> G["Visible Only to You\n& Personal Analytics"]
    F -- "Share to Group" --> H["Visible on Group Feed\n+ FCM Push + Reactions"]
```

### 2.2. Step-by-Step Breakdown
1. **Fast Authentication:** Supports **Email & Password** as well as **Google OAuth 2.0 Sign-In**, issuing short-lived JWT Access Tokens and rotatable Refresh Tokens.
2. **Zero-Friction Capture:**
   - Open the in-app camera for paper receipts.
   - Or directly from any banking app (after a transfer), tap *Share Image* to **LocketPay** via **Native Share Sheet** (iOS Share Extension / Android Share Intent).
3. **Secure Image Storage on S3:**
   - Images are compressed on-device (`< 2MB`) and uploaded directly to AWS S3 via short-lived Presigned URLs. Access is restricted strictly to the owner (`PRIVATE`) or group members (`GROUP`).
4. **AI OCR & 1-Tap Confirmation:**
   - Processed asynchronously (protected against duplicate submissions via `Idempotency-Key`), extracting `amount`, `currency`, `merchant`, `category`, `occurred_at`, and `note`.
   - Users review, make quick edits if needed, and tap **Confirm**.
5. **Group Feed, Reactions & Analytics:**
   - Shared transactions appear on the **in-app Group Feed** with FCM push notifications; group members can react with emojis (`❤️`, `🔥`, `💸`, `😮`, `👍`).
   - Analytics summarizes spending by month and category for both **Personal** (`PRIVATE` + `GROUP`) and **Group** (`GROUP` only) views.

---

## 3. MVP Scope & Privacy Rules

### 3.1. MVP vs. Phase 2 Breakdown

Week 4 is a core integration milestone. The full MVP including savings, financial AI and verification is estimated at 6–8 weeks. See the [delivery plan](docs/07-operations-and-quality/03.deployment-and-operations.md#delivery-plan).

| Module | MVP Scope | Phase 2 (Post-MVP Expansion) |
| :--- | :--- | :--- |
| **Auth & Devices** | Email + **Google OAuth** sign-in, user profile, multi-device FCM token registration. | Apple Sign-In, advanced biometrics. |
| **Capture & AI OCR** | In-app Camera + **Native Share Sheet**, Hybrid AI OCR returning JSON + 1-tap confirmation screen. | Voice logging, automated bank notification listener (Android). |
| **Image Security** | Presigned POST Policy locking image types & `< 2MB` size, RBAC access via `PRIVATE`/`GROUP`. | Automated sensitive data redaction (blurring account numbers/QR). |
| **Groups & Social** | Small groups of 2–5 members (Couples / Families), **In-app Group Bill Feed** + Emoji Reactions + FCM Push. | **Home Screen Widgets (`WidgetKit` iOS / `Glance` Android)**, threaded comments on bills. |
| **Privacy Controls** | 2 levels: **`PRIVATE`** (default) and **`GROUP`** (supports joining up to 5 small groups). | Per-member visibility (`SELECTED_MEMBERS`), category-based auto-share rules. |
| **Finance Analytics** | Personal & Group spending totals by month and category. | Automated bill splitting, debt settlement, AI budget alerts. |

### 3.2. Privacy Model for Couples & Families
- **Safe by Default (`PRIVATE`):** Newly captured expenses are never automatically pushed to a group, preventing accidental exposure of personal spending.
- **Separation via Multiple Small Groups:** A user can belong to both a *Couple* group and a *Family* group simultaneously. Only expenses explicitly assigned to a group appear in that group's Feed and Analytics.
- **Access Revocation & Group Lifecycle:** When a member leaves or is kicked from a group, they immediately lose access to the group's Feed/Analytics and cannot request new image URLs (previously issued S3 Presigned URLs remain valid for up to `90 seconds` until TTL expiry per `ADR-04`), and their shared expenses revert to `PRIVATE`. If a 2-member group drops to 1 member, it is **soft-deleted**; if an Admin leaves a 3–5 member group, admin rights automatically transfer to the earliest joined member.

---

## 4. System Architecture & Tech Stack

### 4.1. High-Level Architecture Diagram

All backend services and data stores are containerized with **Docker Compose** on a **single VPS** to minimize cost and deployment overhead:

```mermaid
flowchart TB
    Mobile["Mobile App (React Native + TypeScript)\n+ Native Share Sheet & ML Kit/Vision"]
    AdminWeb["Admin Web Portal (React + TypeScript)\nZero-Trust (CF Access / Tailscale VPN)"]
    Caddy["Caddy Reverse Proxy\nAuto-TLS + Block /internal/*"]
    Spring["Core Backend (Java Spring Boot)\nModular Monolith: Auth, Group, Expense, S3, FCM, Admin"]
    Python["AI & Data Service (Python)\nFastAPI (Clean + LLM) & Pandas (Eval/Dataset)"]
    DB[("PostgreSQL 16\n16 Tables + JSONB + Audit")]
    Redis[("Redis 7 (noeviction)\nCache + Streams + Quota")]
    S3[("AWS S3\nreceipts/ + Tombstone Ledger")]

    Mobile <-- "REST API / Presigned URL" --> Caddy
    AdminWeb <-- "HTTPS + Cf-Access-Jwt" --> Caddy
    Caddy --> Spring
    Mobile -. "Direct Image Upload / Fetch" .-> S3
    Spring <--> DB
    Spring <--> Redis
    Spring -- "Internal HTTP (Worker -> FastAPI)" --> Python
    Python -. "Offline Pandas Eval only (profile: eval)" .-> DB
```

### 4.2. Tech Stack Summary

| Component | Technology | Primary Role |
| :--- | :--- | :--- |
| **Mobile App** | **React Native + TypeScript** | Cross-platform UI (iOS/Android), Camera, OCR confirmation screen, Group Feed, Analytics. |
| **Native Extensions** | **Swift (Share Extension)** & **Kotlin (Share Intent)** | Receives receipt images shared directly from banking apps into LocketPay. |
| **Core Backend** | **Java 21 + Spring Boot 3 (Bounded Context Maven Multi-Module)** | Organized into `shared-kernel` + 5 `context-*` modules (`identity`, `group`, `expense-ocr`, `feed-media`, `financial-planning`) + `locketpay-start`, with 4-layer Clean Hexagonal architecture inside each context. |
| **AI & Data Service** | **Python 3.11+ (FastAPI + Pydantic + Pandas)** | **Runtime:** Cleans OCR text, calls LLM, validates JSON Schema. **Offline:** Uses **Pandas** on pseudonymized metrics (`V_OCR_EVAL_SANITIZED`) to evaluate per-bank OCR accuracy. |
| **Database** | **PostgreSQL 16** | Stores 27 core/operational tables (including Transactional Outbox, OCR DLQ, Recon Jobs, Audit Logs, Deletion Tombstones) and `JSONB` for AI. |
| **Cache & Queue** | **Redis 7** (`noeviction`) | Stores `Idempotency-Key`, `token_version` (2-layer sync + Outbox), Rate Limits, OCR Quota `30/10`, and Redis Streams. |
| **Object Storage** | **AWS S3** | Stores receipts at `receipts/{user_id}/{uuid}.webp` (local HMAC Presigned URLs `60–90s`) & an independent External Tombstone Ledger bucket. |
| **Push Notifications** | **Firebase Cloud Messaging (FCM)** | Delivers privacy-safe push notifications (no `amount`/`merchant`/image URLs) with delivery status logging. |
| **Admin Web Portal** | **React + TypeScript (`admin-web/`)** | Isolated from `mobile/`, protected via Zero-Trust (Cloudflare Access / Tailscale): Outbox/OCR DLQ, S3 Recon, fail-closed Kill-Switch, AI Cost & Eval, User Moderation, Audit Logs & System Health. |
| **Infrastructure** | **VPS + Docker Compose** | Hosts `spring-core`, `python-ai`, `admin-web`, `postgres`, `redis`, and Reverse Proxy (`caddy`). |

### 4.3. Key Engineering Decisions

1. **Why 2-Tier Hybrid AI OCR instead of sending raw images straight to LLMs?**
   - *Tier 1 (Ultra-low cost):* The phone extracts raw text for free via ML Kit / Apple Vision $\to$ Python FastAPI cleans noise, masks basic account/phone patterns, and normalizes Vietnamese currency/date formats (`50k`, `50.000đ`) $\to$ sends text to a lightweight LLM (`Gemini Flash-Lite` / `GPT-4o-mini`) for JSON extraction. This targets an **estimated 70–90% reduction in token costs** *(to be benchmarked in Phase 4 against direct multimodal image calls)*.
   - *Tier 2 (Fallback):* Compressed images are sent to a Multimodal LLM only when extracted text is incomplete/complex, **the user has opted into `tier2_multimodal_consent_at`**, and the **fail-closed Kill-Switch (`TBL-SYSTEM-CONFIGS`)** is enabled. Spring rechecks consent and configuration after text extraction before dispatching a separate image request.
2. **Why use local HMAC Presigned URLs with AWS S3?**
   - Mobile uploads and fetches images directly with S3 using short-lived **Presigned URLs** (`60s–90s`, never cached in Redis to prevent post-leave leakage), offloading media bandwidth from the backend while enforcing `PRIVATE`/`GROUP` permissions on every request.
3. **Why persist both `raw_ocr_json` and `user_corrected_json` in PostgreSQL?**
   - Every time a user fixes a misread amount or category, the system captures labeled ground-truth data (*human-in-the-loop*).
   - Using **Pandas**, the AI/Data pipeline reads the **minimized & pseudonymized** `V_OCR_EVAL_SANITIZED` view (numeric/enum/diff metrics and `occurred_month`, `180-day` retention, zero PII) to measure per-bank accuracy and refine Tier 1 prompts *(raw text export for fine-tuning is deferred to Phase 2 with dedicated opt-in/masking)*.

---

## 5. Technical Documentation (Vietnamese SSOT — `docs/`)
> **Start here:** See [`docs/README.md`](docs/README.md) and [`AGENTS.md`](AGENTS.md) (`ADR-01..12`). *(Note: `docs/en/` is deprecated and kept only for historical reference.)*

- **Business Requirements:** [`01-business-requirements/`](docs/01-business-requirements/00.index.md)
- **Domain Model & Events:** [`02-domain-model/`](docs/02-domain-model/01.ubiquitous-language.md)
- **Database & Redis:** [`03-database-design/`](docs/03-database-design/01.schema-and-erd.md)
- **API, Events & Postman:** [`02.endpoints-specification.md`](docs/04-api-and-events/02.endpoints-specification.md) | [`locketpay-postman-collection.json`](docs/locketpay-postman-collection.json)
- **Architecture, FSM & Traceability:** [`04.master-traceability-matrix.md`](docs/05-architecture-fsm/04.master-traceability-matrix.md)
- **Frontend Mobile & Admin Web:** [`06-frontend-architecture/`](docs/06-frontend-architecture/01.frontend-architecture-and-standards.md)
- **Testing, Security, Operations & Metrics:** [`07-operations-and-quality/`](docs/07-operations-and-quality/01.testing-strategy.md)
