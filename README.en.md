# LocketPay — Project Overview

> [!WARNING]
> **DEPRECATED / OUTDATED — DO NOT USE FOR IMPLEMENTATION:** This English draft reflects an earlier revision and has not yet been synchronized with the finalized architecture (`ADR-01..08`). Always use the **Vietnamese Single Source of Truth (SSOT)**: [`README.md`](README.md) and [`docs/`](docs/05-architecture-fsm/04.master-traceability-matrix.md).

**Language:** [Tiếng Việt (SSOT)](README.md) | English (Outdated)

> **Summary:** A personal and small-group (Couples / Families) expense tracking application combining **AI OCR** (reading paper receipts and bank transfer screenshots) with a **Locket-style receipt sharing feed**. This document outlines the problem statement, user flows, 1-month MVP scope, and system architecture.

---

## Table of Contents
- [1. Problem Statement & Core Value](#1-problem-statement--core-value)
- [2. User Experience & Core Workflows](#2-user-experience--core-workflows)
  - [2.1. Main Flow Diagram](#21-main-flow-diagram)
  - [2.2. Step-by-Step Breakdown](#22-step-by-step-breakdown)
- [3. MVP Scope (1 Month) & Privacy Rules](#3-mvp-scope-1-month--privacy-rules)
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

## 3. MVP Scope (1 Month) & Privacy Rules

### 3.1. MVP vs. Phase 2 Breakdown

To ship a stable core product within **4 weeks**, features are strictly scoped:

| Module | MVP Scope (1 Month) | Phase 2 (Post-MVP Expansion) |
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
- **Access Revocation & Group Lifecycle:** When a member leaves a group, they immediately lose access to that group's Feed/Analytics and their shared expenses revert to `PRIVATE`. If a 2-member group drops to 1 member, it is **soft-deleted**; if an Admin leaves a 3–5 member group, admin rights automatically transfer to the earliest joined member.

---

## 4. System Architecture & Tech Stack

### 4.1. High-Level Architecture Diagram

All backend services and data stores are containerized with **Docker Compose** on a **single VPS** to minimize cost and deployment overhead:

```mermaid
flowchart TB
    Mobile["Mobile App (Flutter)\n+ Native Share Sheet & ML Kit/Vision"]
    Spring["Core Backend (Java Spring Boot)\nModular Monolith: Auth, Group, Expense, S3, FCM"]
    Python["AI & Data Service (Python)\nFastAPI (Clean + LLM) & Pandas (Eval/Dataset)"]
    DB[("PostgreSQL\nCore Data + JSONB for AI")]
    Redis[("Redis\nCache + Queue + Idempotency")]
    S3[("AWS S3\nreceipts/ (Presigned URL)")]

    Mobile <-- "REST API / Presigned URL" --> Spring
    Mobile -. "Direct Image Upload / Fetch" .-> S3
    Spring <--> DB
    Spring <--> Redis
    Spring -- "Internal HTTP (Worker -> FastAPI)" --> Python
    Python -- "Read History (Read-only)" --> DB
```

### 4.2. Tech Stack Summary

| Component | Technology | Primary Role |
| :--- | :--- | :--- |
| **Mobile App** | **Flutter** | Cross-platform UI (iOS/Android), Camera, OCR confirmation screen, Group Feed, Analytics. |
| **Native Extensions** | **Swift (Share Extension)** & **Kotlin (Share Intent)** | Receives receipt images shared directly from banking apps into LocketPay. |
| **Core Backend** | **Java 21 + Spring Boot 3 (Bounded Context Maven Multi-Module)** | Organized into `shared-kernel` + 4 `context-*` modules (`identity`, `group`, `expense-ocr`, `feed-media`) + `locketpay-start`, with 4-layer Clean Hexagonal architecture inside each context. |
| **AI & Data Service** | **Python (FastAPI + Pydantic + Pandas)** | **Runtime:** Cleans OCR text, calls LLM, validates JSON Schema. **Offline:** Uses **Pandas** to evaluate OCR accuracy & export datasets. |
| **Database** | **PostgreSQL** | Stores core business data and `JSONB` pairs (`raw_ocr_json`, `user_corrected_json`) for AI improvement. |
| **Cache & Queue** | **Redis** | Stores `Idempotency-Key`, caches S3 Presigned URLs for Group Feeds, and manages async OCR jobs. |
| **Object Storage** | **AWS S3** | Stores receipt images at `receipts/{user_id}/{uuid}.webp`, accessed securely via short-lived Presigned URLs. |
| **Push Notifications** | **Firebase Cloud Messaging (FCM)** | Delivers push notifications when new bills are shared to a group or receive reactions. |
| **Infrastructure** | **VPS + Docker Compose** | Hosts Spring Boot, Python FastAPI, PostgreSQL, Redis, and Reverse Proxy (Nginx/Caddy). |

### 4.3. Key Engineering Decisions

1. **Why 2-Tier Hybrid AI OCR instead of sending raw images straight to LLMs?**
   - *Tier 1 (Ultra-low cost):* The phone extracts raw text for free via ML Kit / Apple Vision $\to$ Python FastAPI cleans noise and normalizes Vietnamese currency/date formats (`50k`, `50.000đ`) $\to$ sends text to a lightweight LLM (`Gemini Flash-Lite` / `GPT-4o-mini`) for JSON extraction. This reduces **70–90% of token costs**.
   - *Tier 2 (Fallback):* Compressed images are sent to a Multimodal LLM only when extracted text is incomplete or the receipt layout is blurry/complex.
2. **Why use Presigned URLs with AWS S3?**
   - Mobile uploads and fetches images directly with S3 using short-lived **Presigned URLs** (offloading media bandwidth from the backend), while the backend strictly enforces `PRIVATE`/`GROUP` permissions before issuing URLs.
3. **Why persist both `raw_ocr_json` and `user_corrected_json` in PostgreSQL?**
   - Every time a user fixes a misread amount or category, the system captures labeled ground-truth data (*human-in-the-loop*).
   - Using **Pandas**, the AI/Data pipeline measures per-bank accuracy, identifies recurring parsing failures, and exports clean `JSONL` datasets for prompt refinement or future fine-tuning.

---

## 5. Technical Documentation (`docs/en/`)
- [MVP Functional Requirements](docs/en/01-business-requirements/01.functional-requirements.md)
- [System Architecture & Code Structure (Backend / AI / Mobile / Deploy)](docs/en/05-architecture-fsm/01.backend-architecture-and-fsm.md)
- [PostgreSQL Database Design & ERD](docs/en/03-database-design/01.schema-and-erd.md)
