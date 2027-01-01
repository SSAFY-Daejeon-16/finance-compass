# 금융나침반 개념 ERD v0.4 (안)

최초 작성일: 2026-11-30 | 개정일: 2027-01-01 | 담당: 2A (장윤영) | 개정안 작성: 김순하 (2B) | 상태: 장윤영 확인 전

v0.3에 테이블 설계서 v0.3의 내용을 맞춘 개정안이다. 엔티티는 67개에서 68개가 됐다.

| 바뀐 곳 | 내용 | 근거 |
| --- | --- | --- |
| 3.5, 4 | ENT-068 app.recovery_code(복구 코드) 추가 | 팀 대조 합의 1번, 테이블 설계서 v0.3 |
| 3.5 | app.mail_outbox의 회원 관계를 선택에서 필수로 | 논리 ERD와 테이블 설계서는 이미 필수 |
| 3.7 | 탈퇴할 때 바로 지우는 대상에 복구 코드 추가 | 테이블 설계서 v0.3 탈퇴 규칙 |
| 팀 결정 3·7번, 수익률 계약 | 지원 기간, 같은 거리일 때의 규칙, 이어 저장 7일을 확정 값으로. 세후 연환산 수익률 추가 | 테이블 설계서 v0.3 |
| 코드 후보 | 공통코드 설계서 v1.0의 이름으로 맞춤 | 공통코드 설계서 v1.0 |

## 1. 설계 범위

기존 66개 후보, 데이터 명세서 v0.2의 ENT-067, 테이블 설계서 v0.3의 ENT-068을 기준으로 68개 엔티티를 설계한다. 팀 결정사항(2026-12-08) 15건 중 4번은 사용자 수정안, 나머지 14건은 추천안을 반영한다. 추가 상위 문서를 전제하지 않는다. SRS 7.1\~7.3, SAD 5장·6장·10장, ADR-002·008·011·013·014·016·017을 주요 근거로 한다. 관계는 업무 수준의 제안이며 물리 FK나 최종 테이블 수를 확정하지 않는다. Must/Should/Could 구분은 엔티티 목록을 따른다. v0.2는 사용자가 제공한 Claude 검토 추천안 7건(B/A/A/B/A/A/B)을 반영한다. ADR-020·021은 첨부 이미지에서 제안 상태로 언급되므로 채택된 ADR로 간주하지 않는다.

## 2. 전체 개념 ERD

```mermaid
erDiagram
    APP_ASSESSMENT["app.assessment"]
    CORE_ISA_DISCLOSURE["core.isa_disclosure"]
    CORE_ISA_MODEL_PORTFOLIO["core.isa_model_portfolio"]
    CORE_IRP_DISCLOSURE["core.irp_disclosure"]
    OPS_AUDIT_LOG["ops.audit_log"]
    APP_RECOMMENDATION_LOG["app.recommendation_log"]
    APP_SNAPSHOT["app.snapshot"]
    APP_USER["app.user"]
    APP_WATCHLIST["app.watchlist"]
    CORE_FINANCIAL_COMPANY["core.financial_company"]
    CORE_INSTRUMENT["core.instrument"]
    CORE_PRICE_DAILY["core.price_daily"]
    CORE_PRODUCT["core.product"]
    CORE_PRODUCT_HISTORY["core.product_history"]
    CORE_PRODUCT_SOURCE["core.product_source"]
    CORE_RATE_OPTION["core.rate_option"]
    MART_PRODUCT_METRIC["mart.product_metric"]
    MART_PRODUCT_RETURN["mart.product_return"]
    MART_RISK_GRADE["mart.risk_grade"]
    MART_SIMULATION_RESULT["mart.simulation_result"]
    MART_STRESS_RESULT["mart.stress_result"]
    OPS_CRAWL_TARGET["ops.crawl_target"]
    OPS_DQ_ISSUE["ops.dq_issue"]
    OPS_EVENT_OUTBOX["ops.event_outbox"]
    OPS_NOTIFICATION_LOG["ops.notification_log"]
    OPS_PIPELINE_RUN["ops.pipeline_run"]
    OPS_TASK_RUN["ops.task_run"]
    CORE_FINANCIAL_COMPANY ||--o{ CORE_ISA_DISCLOSURE : "ISA 비교 공시"
    CORE_ISA_DISCLOSURE ||--o{ CORE_ISA_MODEL_PORTFOLIO : "일임형 모델"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_IRP_DISCLOSURE : "IRP 비교 공시"
    APP_USER o|--o{ OPS_AUDIT_LOG : "관리자 조치 추적"
    CORE_FINANCIAL_COMPANY o|--o{ CORE_PRODUCT : "제공"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_HISTORY : "이력"
    CORE_PRODUCT ||--o{ CORE_RATE_OPTION : "금리"
    CORE_PRODUCT ||--o| CORE_INSTRUMENT : "종목"
    CORE_INSTRUMENT ||--o{ CORE_PRICE_DAILY : "시세"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_SOURCE : "출처"
    CORE_PRODUCT ||--o{ MART_PRODUCT_METRIC : "위험 분석"
    CORE_PRODUCT ||--o{ MART_PRODUCT_RETURN : "기간별 수익률"
    CORE_PRODUCT ||--o{ MART_RISK_GRADE : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_STRESS_RESULT : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_SIMULATION_RESULT : "상품별 분석"
    OPS_PIPELINE_RUN ||--o{ APP_SNAPSHOT : "공개 실행"
    APP_USER o|--o{ APP_ASSESSMENT : "회원 진단 또는 비회원"
    APP_USER ||--o{ APP_WATCHLIST : "회원 관계"
    APP_ASSESSMENT o|--o{ APP_RECOMMENDATION_LOG : "진단 기반 추천 및 탈퇴 연결 해제"
    CORE_PRODUCT ||--o{ APP_WATCHLIST : "암호화 논리 참조"
    OPS_PIPELINE_RUN ||--o{ OPS_TASK_RUN : "태스크 실행"
    OPS_CRAWL_TARGET o|..o{ OPS_TASK_RUN : "수집 대상별 실행"
    APP_USER o|..o{ OPS_DQ_ISSUE : "관리자 처리 추적"
    OPS_PIPELINE_RUN ||--o{ OPS_DQ_ISSUE : "품질 이슈"
    OPS_EVENT_OUTBOX ||--o{ OPS_NOTIFICATION_LOG : "이벤트 추적"
    APP_USER ||--o{ OPS_NOTIFICATION_LOG : "수신 회원 및 탈퇴 삭제"
```

## 3. 영역별 개념 ERD

관계 표기: || = 정확히 하나, o| = 0 또는 1, o{ = 0 이상. 관계선은 논리적 연관이며 실제 FK 구현 여부는 논리·물리 설계에서 결정한다.

### 3.1 수집 및 표준화 (raw / staging / ops)

```mermaid
erDiagram
    OPS_CRAWL_TARGET["ops.crawl_target"]
    OPS_PIPELINE_RUN["ops.pipeline_run"]
    RAW_API_RESPONSE["raw.api_response"]
    RAW_WEB_PAGE["raw.web_page"]
    RAW_WEB_PRODUCT["raw.web_product"]
    STAGING_EXTENDED_PRODUCT["staging.extended_product"]
    STAGING_INDEX_DAILY["staging.index_daily"]
    STAGING_MACRO_SERIES["staging.macro_series"]
    STAGING_PRICE_DAILY["staging.price_daily"]
    STAGING_PRODUCT["staging.product"]
    STAGING_RATE_OPTION["staging.rate_option"]
    OPS_CRAWL_TARGET ||--o{ RAW_WEB_PAGE : "수집 대상"
    RAW_WEB_PAGE ||--o{ RAW_WEB_PRODUCT : "추출"
    OPS_PIPELINE_RUN ||--o{ RAW_API_RESPONSE : "수집 실행"
    OPS_PIPELINE_RUN ||--o{ RAW_WEB_PAGE : "수집 실행"
    OPS_PIPELINE_RUN ||--o{ STAGING_PRODUCT : "실행 단위"
    OPS_PIPELINE_RUN ||--o{ STAGING_RATE_OPTION : "실행 단위"
    OPS_PIPELINE_RUN ||--o{ STAGING_PRICE_DAILY : "실행 단위"
    OPS_PIPELINE_RUN ||--o{ STAGING_INDEX_DAILY : "실행 단위"
    OPS_PIPELINE_RUN ||--o{ STAGING_MACRO_SERIES : "실행 단위"
    OPS_PIPELINE_RUN ||--o{ STAGING_EXTENDED_PRODUCT : "실행 단위"
```

staging은 실행 단위의 임시 데이터이다. 실행 관계는 추적 목적의 논리 관계이며 TRUNCATE 및 보존기간 차이 때문에 FK를 확정하지 않는다. 원본에서 표준화로의 변환은 ER 관계가 아닌 데이터 흐름이다.

### 3.2 금융상품 및 시장 데이터 (core)

```mermaid
erDiagram
    CORE_FINANCIAL_COMPANY["core.financial_company"]
    CORE_FUND_DISTRIBUTOR["core.fund_distributor"]
    CORE_FUND_PRICE_DAILY["core.fund_price_daily"]
    CORE_INDEX_DAILY["core.index_daily"]
    CORE_INSTRUMENT["core.instrument"]
    CORE_MACRO_SERIES["core.macro_series"]
    CORE_PRICE_DAILY["core.price_daily"]
    CORE_PRODUCT["core.product"]
    CORE_PRODUCT_HISTORY["core.product_history"]
    CORE_PRODUCT_SOURCE["core.product_source"]
    CORE_PRODUCT_SOURCE_MAPPING["core.product_source_mapping"]
    CORE_RATE_OPTION["core.rate_option"]
    CORE_TRADING_CALENDAR["core.trading_calendar"]
    CORE_FINANCIAL_COMPANY o|--o{ CORE_PRODUCT : "제공"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_HISTORY : "이력"
    CORE_PRODUCT ||--o{ CORE_RATE_OPTION : "금리"
    CORE_PRODUCT ||--o| CORE_INSTRUMENT : "종목"
    CORE_INSTRUMENT ||--o{ CORE_PRICE_DAILY : "시세"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_SOURCE : "출처"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_SOURCE_MAPPING : "원천 매핑"
    CORE_PRODUCT ||--o{ CORE_FUND_DISTRIBUTOR : "펀드 판매 관계"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_FUND_DISTRIBUTOR : "판매사"
    CORE_PRODUCT ||--o{ CORE_FUND_PRICE_DAILY : "펀드 기준가"
```

금융회사 없는 시장 지수는 index_daily로 독립 관리한다. 상품 유형별 금융회사 필수 여부는 논리 설계에서 확정한다. index_daily, macro_series, trading_calendar는 독립 기준 데이터로 표현한다.

### 3.3 확대 상품 및 정책 (core 확장)

```mermaid
erDiagram
    CORE_BALANCE_RATE_TIER["core.balance_rate_tier"]
    CORE_DEMAND_DEPOSIT_DETAIL["core.demand_deposit_detail"]
    CORE_EXCHANGE_RATE_DAILY["core.exchange_rate_daily"]
    CORE_FINANCIAL_COMPANY["core.financial_company"]
    CORE_FOREIGN_RATE_OPTION["core.foreign_rate_option"]
    CORE_IRP_DISCLOSURE["core.irp_disclosure"]
    CORE_ISA_DISCLOSURE["core.isa_disclosure"]
    CORE_ISA_MODEL_PORTFOLIO["core.isa_model_portfolio"]
    CORE_PRODUCT["core.product"]
    CORE_TAX_BENEFIT_RULE["core.tax_benefit_rule"]
    CORE_YOUTH_POLICY["core.youth_policy"]
    CORE_YOUTH_PRODUCT_DETAIL["core.youth_product_detail"]
    CORE_PRODUCT ||--o{ CORE_BALANCE_RATE_TIER : "잔액 구간"
    CORE_PRODUCT ||--o{ CORE_DEMAND_DEPOSIT_DETAIL : "수시입출금 이력"
    CORE_PRODUCT ||--o{ CORE_YOUTH_PRODUCT_DETAIL : "정책 연결"
    CORE_YOUTH_POLICY ||--o{ CORE_YOUTH_PRODUCT_DETAIL : "정책 적용"
    CORE_PRODUCT ||--o{ CORE_FOREIGN_RATE_OPTION : "통화별 금리"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_ISA_DISCLOSURE : "ISA 공시"
    CORE_ISA_DISCLOSURE ||--o{ CORE_ISA_MODEL_PORTFOLIO : "일임형 모델"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_IRP_DISCLOSURE : "IRP 공시"
```

외화 환율과 세제혜택 규칙은 통화·상품 유형·유효기간으로 참조하는 독립 엔티티이다. ISA/IRP 계좌 자체의 위험등급 및 추천은 제외한다. 금융회사별 공시와 일임형 모델포트폴리오의 공시 위험등급은 유지한다. core.product와 ISA/IRP 공시 간 상품 FK를 추가하지 않는다. 전용 조회 API(유형 ISA 또는 IRP)를 신설하여 비교·안내를 제공하며 기존 상품 조회·추천 경로와 분리한다. API 번호와 상세 계약은 인터페이스 설계에서 확정한다(SFR-090·091·095·096, ADR-021 제안). 정책 요건은 상품 정보이며 사용자 나이·소득 실측값이 아니다.

### 3.4 분석 및 공개 (mart / app.snapshot)

```mermaid
erDiagram
    APP_SNAPSHOT["app.snapshot"]
    CORE_PRODUCT["core.product"]
    MART_BACKTEST_RESULT["mart.backtest_result"]
    MART_BALANCE_RETURN_METRIC["mart.balance_return_metric"]
    MART_FOREIGN_RETURN_METRIC["mart.foreign_return_metric"]
    MART_PRODUCT_METRIC["mart.product_metric"]
    MART_PRODUCT_RETURN["mart.product_return"]
    MART_RISK_GRADE["mart.risk_grade"]
    MART_SIMULATION_PARAMETER["mart.simulation_parameter"]
    MART_SIMULATION_RESULT["mart.simulation_result"]
    MART_STRESS_RESULT["mart.stress_result"]
    MART_VOLATILITY_PARAMETER["mart.volatility_parameter"]
    MART_YOUTH_RETURN_METRIC["mart.youth_return_metric"]
    OPS_PIPELINE_RUN["ops.pipeline_run"]
    CORE_PRODUCT ||--o{ MART_PRODUCT_METRIC : "위험 분석"
    CORE_PRODUCT ||--o{ MART_PRODUCT_RETURN : "기간별 수익률"
    CORE_PRODUCT ||--o{ MART_RISK_GRADE : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_STRESS_RESULT : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_SIMULATION_RESULT : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_SIMULATION_PARAMETER : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_VOLATILITY_PARAMETER : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_BALANCE_RETURN_METRIC : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_YOUTH_RETURN_METRIC : "상품별 분석"
    CORE_PRODUCT ||--o{ MART_FOREIGN_RETURN_METRIC : "상품별 분석"
    OPS_PIPELINE_RUN ||--o{ APP_SNAPSHOT : "공개 실행"
    OPS_PIPELINE_RUN o|..o{ MART_PRODUCT_RETURN : "논리 실행 추적"
    OPS_PIPELINE_RUN ||--o{ MART_BACKTEST_RESULT : "계산 실행"
```

snapshot은 상품군별 공개 포인터이며 개별 mart 행에 대한 FK가 아니다. 조회 조건은 상품군·기준일과 필요 시 run_id/버전으로 구성하는 안을 검토한다. backtest_result는 SRS의 상품군·분기 단위와 SFR-020의 전 상품 검증 요구를 대조해야 한다.

### 3.5 회원 및 추천 (app)

```mermaid
erDiagram
    APP_ASSESSMENT["app.assessment"]
    APP_CONSENT["app.consent"]
    APP_KNOWN_DEVICE["app.known_device"]
    APP_LOGIN_SECURITY["app.login_security"]
    APP_MAIL_OUTBOX["app.mail_outbox"]
    APP_NOTIFICATION_SETTING["app.notification_setting"]
    APP_RECOMMENDATION_LOG["app.recommendation_log"]
    APP_RECOVERY_CODE["app.recovery_code"]
    APP_SPRING_SESSION["app.spring_session"]
    APP_SPRING_SESSION_ATTRIBUTES["app.spring_session_attributes"]
    APP_USER["app.user"]
    APP_VERIFICATION_TOKEN["app.verification_token"]
    APP_WATCHLIST["app.watchlist"]
    CORE_PRODUCT["core.product"]
    APP_USER ||--o{ APP_CONSENT : "회원 관계"
    APP_USER o|--o{ APP_ASSESSMENT : "회원 진단 또는 비회원"
    APP_USER ||--o{ APP_WATCHLIST : "회원 관계"
    APP_USER ||--o{ APP_NOTIFICATION_SETTING : "회원 관계"
    APP_USER ||--o{ APP_VERIFICATION_TOKEN : "회원 관계"
    APP_USER ||--o| APP_LOGIN_SECURITY : "회원 관계"
    APP_USER ||--o{ APP_KNOWN_DEVICE : "회원 관계"
    APP_USER ||--o{ APP_RECOVERY_CODE : "2단계 인증 복구"
    APP_USER ||--o{ APP_MAIL_OUTBOX : "회원 관계"
    APP_USER o|--o{ APP_SPRING_SESSION : "회원 관계"
    APP_SPRING_SESSION ||--o{ APP_SPRING_SESSION_ATTRIBUTES : "세션 속성"
    APP_ASSESSMENT o|--o{ APP_RECOMMENDATION_LOG : "진단 기반 추천 및 탈퇴 연결 해제"
    CORE_PRODUCT ||--o{ APP_WATCHLIST : "암호화 논리 참조"
```

비회원 진단의 회원 관계는 선택이다. 추천 기록의 진단 관계는 탈퇴 익명화를 위해 선택 관계로 제안한다. 세션의 회원 관계는 principal 기반 논리 관계이며 기본 JDBC 스키마를 유지한다. 추천 목록은 SRS에 따라 recommendation_log 내부 속성으로 유지한다. 복구 코드는 2단계 인증을 켠 회원에게 10개를 발급하고 해시만 저장한다. 다시 발급하거나 탈퇴하면 지운다. 관리자에게는 발급하지 않는 안을 2B가 제안했고 아직 확정하지 않았다.

- ERD-13(B): 회원의 추천 기록에 일시 금액, 투자 기간, 월 납입액, 목적 코드, 중도 인출 필요 여부를 저장한다(팀 결정 1번으로 기존 ERD-13의 항목 변경). 목표 금액은 시뮬레이션 입력으로 분리한다. 금액은 AES-256-GCM 암호화 대상으로 둔다. 비회원에는 조건을 저장하지 않는다. 추천 기록의 소유자는 진단 관계로 확인하며, 회원 추천은 해당 회원의 진단과 연결되어야 한다. 탈퇴 시 조건 전체를 제거하고 연결을 해제한다. 같은 조건의 재추천과 과거 결과 재현은 구분한다.
- ERD-12(A): 설문 문항·선택지·배점·성향 판정 기준은 버전 관리되는 설정 파일에 두고, 버전별 문구는 리소스 파일에 둔다. app.assessment에 설문 버전을 기록한다. 운영 중 직접 수정하는 설문 테이블이나 관리자 메뉴는 만들지 않는다. 비회원은 DAR-003 범위만 저장한다. 변경은 코드 리뷰·테스트 후 배포하며 적합성 필터는 설정으로 해제할 수 없다.
- ERD-17(A): app.user는 MEMBER/ADMIN 역할을 가진 통합 계정이다. 관리자 전용 테이블은 추가하지 않는다. 관리자는 별도 진입 경로, 역할 검사, 필수 TOTP, 허용 IP 검사를 적용하고 관심상품·일반 회원 탈퇴 등 회원 전용 기능 접근을 차단한다. 조치자는 감사 로그의 추적값으로 기록한다(ADR-020 제안, SFR-067·069).
- ERD-16(A): 비교함은 회원·비회원 모두 브라우저에 상품 키 2\~3개만 임시 저장한다. DB 엔티티 및 비교함 저장 API를 추가하지 않는다. 실제 비교 요청은 기존 비교 조회 기능을 사용하고 공개 스냅샷 값을 다시 읽는다. 다른 기기 간 동기화는 하지 않는다. 브라우저 저장 방식 및 만료 정책은 2B에서 결정한다.

### 3.6 운영 및 이벤트 (ops)

```mermaid
erDiagram
    APP_USER["app.user"]
    CORE_FINANCIAL_COMPANY["core.financial_company"]
    OPS_ACCESS_LOG["ops.access_log"]
    OPS_AUDIT_LOG["ops.audit_log"]
    OPS_CRAWL_TARGET["ops.crawl_target"]
    OPS_DQ_ISSUE["ops.dq_issue"]
    OPS_EVENT_OUTBOX["ops.event_outbox"]
    OPS_NOTIFICATION_LOG["ops.notification_log"]
    OPS_PIPELINE_HEARTBEAT["ops.pipeline_heartbeat"]
    OPS_PIPELINE_RUN["ops.pipeline_run"]
    OPS_PROCESSED_EVENT["ops.processed_event"]
    OPS_REPROCESS_REQUEST["ops.reprocess_request"]
    OPS_TASK_RUN["ops.task_run"]
    OPS_PIPELINE_RUN ||--o{ OPS_TASK_RUN : "태스크 실행"
    OPS_CRAWL_TARGET o|..o{ OPS_TASK_RUN : "수집 대상별 실행"
    APP_USER o|..o{ OPS_DQ_ISSUE : "관리자 처리 추적"
    OPS_PIPELINE_RUN ||--o{ OPS_DQ_ISSUE : "품질 이슈"
    OPS_TASK_RUN o|--o{ OPS_DQ_ISSUE : "작업 연계"
    OPS_REPROCESS_REQUEST o|--o{ OPS_PIPELINE_RUN : "재처리 실행"
    CORE_FINANCIAL_COMPANY ||--o{ OPS_CRAWL_TARGET : "수집 대상"
    OPS_PIPELINE_RUN ||--o{ OPS_EVENT_OUTBOX : "이벤트 발생"
    OPS_EVENT_OUTBOX ||--o{ OPS_PROCESSED_EVENT : "소비 추적"
    OPS_EVENT_OUTBOX ||--o{ OPS_NOTIFICATION_LOG : "이벤트 추적"
    APP_USER ||--o{ OPS_NOTIFICATION_LOG : "수신 회원 및 탈퇴 삭제"
    APP_USER o|--o{ OPS_AUDIT_LOG : "관리자 조치 및 월간 점검 추적"
    APP_USER o|--o{ OPS_ACCESS_LOG : "접속 주체"
```

접속기록은 법정·SRS 보존 정책에 따라 유지하며 회원 삭제 연쇄 FK를 가정하지 않는다. 감사 로그는 관리자 조치의 추가 전용 기록으로 유지하되 탈퇴 회원 개인정보를 기록하지 않도록 설계한다. 회원별 알림 발송 이력은 탈퇴 시 즉시 삭제한다. 이벤트 아웃박스 파기 이후에도 개인정보 없는 소비 중복 방지 식별자를 유지할 수 있어야 한다. heartbeat는 독립 상태 엔티티이다.

ERD-11(B): 월간 접속기록 점검은 ops.audit_log의 조치 유형(ACCESS_LOG_REVIEW)으로 기록한다. 점검 월·점검자·점검 시각·결과·후속 조치를 기록할 수 있어야 한다. 별도 점검 엔티티는 만들지 않는다. 기존 API-44 조회와 구분되는 점검 결과 등록 API가 필요하며 요구사항 변경 요청으로 관리한다. 감사 로그의 추가 전용 권한 및 보존 정책을 적용한다. 결과를 기존 내용/사유에 기록하는 구체 형식은 논리 설계에서 확정한다.

### 3.7 회원 탈퇴 생명주기 (ERD-14, A안)

| 처리 | 대상 | 정책 |
| --- | --- | --- |
| 즉시 삭제 (기존 DAR-004) | app.user, app.consent, app.spring_session, app.spring_session_attributes, app.assessment, app.watchlist | 세션 속성 포함, 회원 식별 관계를 제거한다. |
| 즉시 삭제 (추가 6종 해석안) | app.notification_setting, app.verification_token, app.login_security, app.known_device, app.mail_outbox, ops.notification_log | 회원별 설정·인증·기기·메일 및 발송 이력 제거. |
| 즉시 삭제 (v0.4 추가) | app.recovery_code | 2단계 인증 복구 코드 해시 제거. |
| 익명화 | app.recommendation_log | assessment 연결 해제, 투자 목표 및 조건 전체 제거, 목록과 기타 속성의 재식별 요소 제거. |
| 보존 | ops.access_log | DAR-005 보존 기간 및 접근 제한 적용. |
| 운영 데이터 | ops.audit_log, ops.event_outbox, ops.processed_event 등 | 회원별 운영 통계 보존을 위한 예외를 만들지 않는다. 개인정보 없는 운영 기록은 각 정책에 따라 유지한다. |

첨부 추천안에는 추가 삭제 대상 6종의 이름이 열거되어 있지 않아 기존 엔티티 목록에서 회원 관련 추가 엔티티 6종을 도출했다. 팀 검토 시 대조한다. 탈퇴 처리는 단일 트랜잭션을 원칙으로 하며 비동기 메일 발송 및 재시도에서 탈퇴 회원에게 발송되지 않도록 검증한다. 백업 복원 후 삭제 재적용, 관리자 감사 기록에 회원 정보가 남는 경우의 처리 정책은 보안 설계에서 협의한다.

## 4. 엔티티 추적표

| ID | 엔티티 | 포함 영역 | 우선순위 | 근거 |
| --- | --- | --- | --- | --- |
| ENT-001 | raw.api_response | 1 | 기반 필수 | SAD 5.1; ADR-002 |
| ENT-002 | raw.web_page | 1 | Must(안) | ADR-008; SRS 7.1 |
| ENT-003 | raw.web_product | 1 | Must(안) | SRS 7.1 |
| ENT-004 | staging.product | 1 | 기반 필수 | SAD 5.1; SFR-083 |
| ENT-005 | staging.rate_option | 1 | Must | SFR-001 |
| ENT-006 | staging.price_daily | 1 | Must | SFR-002 |
| ENT-007 | staging.index_daily | 1 | Must | SFR-005 |
| ENT-008 | staging.macro_series | 1 | Must | SFR-004 |
| ENT-009 | staging.extended_product | 1 | Must/Should | SFR-087\~091 |
| ENT-010 | core.financial_company | 2, 3, 6 | Must | SRS 7.1 |
| ENT-011 | core.product | 2, 3, 4, 5 | Must | SRS 7.1 |
| ENT-012 | core.product_history | 2 | 기반 필수 | DAR-007; ADR-002 |
| ENT-013 | core.rate_option | 2 | Must | SRS 7.1; ADR-002 |
| ENT-014 | core.instrument | 2 | Must | SRS 7.1 |
| ENT-015 | core.price_daily | 2 | Must | SRS 7.1 |
| ENT-016 | core.index_daily | 2 | Must | SRS 7.1 |
| ENT-017 | core.macro_series | 2 | Must | SRS 7.1 |
| ENT-018 | core.trading_calendar | 2 | 기반 필수 | SAD 10 |
| ENT-019 | core.product_source | 2 | Must(안) | SFR-083·086; SRS 7.1 |
| ENT-020 | core.product_source_mapping | 2 | 기반 필수 | DQ-008; SRS 5.10.5 |
| ENT-021 | core.fund_distributor | 2 | 조건부 | SRS 7.1 |
| ENT-022 | core.fund_price_daily | 2 | Should | SFR-006 |
| ENT-023 | core.balance_rate_tier | 3 | Must | SFR-087; DQ-017 |
| ENT-024 | core.demand_deposit_detail | 3 | Must | SFR-087 |
| ENT-025 | core.youth_policy | 3 | Must | SFR-088 |
| ENT-026 | core.youth_product_detail | 3 | Must | SFR-088 |
| ENT-027 | core.foreign_rate_option | 3 | Should | SFR-089 |
| ENT-028 | core.exchange_rate_daily | 3 | Should | SFR-089 |
| ENT-029 | core.isa_disclosure | 3 | Should | SFR-090 |
| ENT-030 | core.isa_model_portfolio | 3 | Should | SFR-090 |
| ENT-031 | core.irp_disclosure | 3 | Should | SFR-091 |
| ENT-032 | core.tax_benefit_rule | 3 | Should | SFR-095 |
| ENT-033 | mart.product_metric | 4 | Must | SRS 7.1; 위험 지표 |
| ENT-067 | mart.product_return | 4 | Must(개정안) | 데이터 명세서 v0.2; 팀 결정 4번 수정안 |
| ENT-034 | mart.risk_grade | 4 | Must | SRS 7.1; SAD 5.3 |
| ENT-035 | mart.stress_result | 4 | Must | SRS 7.1 |
| ENT-036 | mart.simulation_result | 4 | Must | SRS 7.1; SFR-016\~018 |
| ENT-037 | mart.backtest_result | 4 | Must | SRS 7.1; SFR-020 |
| ENT-038 | mart.simulation_parameter | 4 | Should | ADR-013 |
| ENT-039 | mart.volatility_parameter | 4 | Must | SFR-014 |
| ENT-040 | mart.balance_return_metric | 4 | Must | SFR-092 |
| ENT-041 | mart.youth_return_metric | 4 | Must | SFR-093 |
| ENT-042 | mart.foreign_return_metric | 4 | Should | SFR-094 |
| ENT-043 | app.snapshot | 4 | 기반 필수 | SRS 7.1; SAD 5.2 |
| ENT-044 | app.user | 5, 6 | Must | SRS 7.1; SFR-069 |
| ENT-045 | app.consent | 5 | Must | SRS 7.1; SFR-062 |
| ENT-046 | app.spring_session | 5 | Must | ADR-011 |
| ENT-047 | app.spring_session_attributes | 5 | Must | ADR-011 |
| ENT-048 | app.assessment | 5 | Must | SRS 7.1; DAR-003 |
| ENT-049 | app.recommendation_log | 5 | Must | SFR-039; SAD 10 |
| ENT-050 | app.watchlist | 5 | Should | SRS 7.1; DAR-002 |
| ENT-051 | app.notification_setting | 5 | Should 제안 | SRS 7.1; ADR-016 |
| ENT-052 | app.verification_token | 5 | Must | SFR-062·064 |
| ENT-053 | app.login_security | 5 | Must | SFR-068; ADR-009 |
| ENT-054 | app.known_device | 5 | Must | SFR-068 |
| ENT-068 | app.recovery_code | 5 | Should | SFR-067; 기준선 S-2; 팀 대조 합의 1번 |
| ENT-055 | app.mail_outbox | 5 | 기반 필수 | SAD 3 |
| ENT-056 | ops.pipeline_run | 1, 4, 6 | Must | SRS 5.7·7.1 |
| ENT-057 | ops.task_run | 6 | Must | SRS 5.7·7.1 |
| ENT-058 | ops.dq_issue | 6 | Must | SRS 7.1 |
| ENT-059 | ops.reprocess_request | 6 | Could 관리자 화면 | SAD 6.4; API-43 |
| ENT-060 | ops.access_log | 6 | Must | DAR-005 |
| ENT-061 | ops.audit_log | 6 | Must | SFR-070; SAD 8.6 |
| ENT-062 | ops.crawl_target | 1, 6 | Must(안) | SRS 5.10.4·7.1 |
| ENT-063 | ops.event_outbox | 6 | 기반 필수 | SRS 7.1; ADR-016 |
| ENT-064 | ops.notification_log | 6 | Should 제안 | SRS 7.1; ADR-016 |
| ENT-065 | ops.processed_event | 6 | 기반 필수 | ADR-016 |
| ENT-066 | ops.pipeline_heartbeat | 6 | 기반 필수 | ADR-005; SAD 9.5 |

## 5. 논리 설계 전 검토 사항

| ID | 검토 항목 | 방향 |
| --- | --- | --- |
| ERD-01 | 동일 기준일 재처리 | 공개 run_id와 모델 버전 일관성 검증 |
| ERD-02 | 상품 및 금리 이력 | 업무키 및 유효기간 중복 방지 |
| ERD-03 | 관심상품 | 암호화된 상품 키와 회원별 HMAC 중복 방지 검토 |
| ERD-04 | 회원 탈퇴 | ERD-14로 구체화; 삭제·익명화의 FK 정책 검증 |
| ERD-05 | staging | 동시 DAG 간 TRUNCATE 충돌 방지 |
| ERD-06 | 신규 상품 | 외화 금리 옵션 통합, 정책 이력; ISA/IRP 전용 조회 API 방향 반영 |
| ERD-07 | 알림 | 발행 완료 아웃박스 삭제와 소비·발송 중복 방지 |
| ERD-08 | 분석 | backtest 상품 단위 및 모델 버전, 통계 정밀도 |
| ERD-09 | 원천 추적 | 값별 출처와 공시일·수집일, 원본 파기와 이력 유지 |
| ERD-10 | 화면 연계 | 2B의 SCR별 표시·검색·정렬 필드를 대조 |

## 6. 추천안 반영 및 후속 설계 추적

| 항목 | 선택 | 대상 엔티티/저장소 | 후속 변경 |
| --- | --- | --- | --- |
| ERD-13 | B | app.recommendation_log | 회원 전용 조건 속성(팀 결정 1번으로 수정)·금액 암호화·탈퇴 시 제거 |
| ERD-12 | A | app.assessment, 설정/리소스 파일 | 설문 버전 속성 및 버전별 테스트 |
| ERD-14 | A | 3.7절 참조 | 추가 6종 삭제, 익명화 및 발송 차단 테스트 |
| ERD-11 | B | ops.audit_log | 조치 유형과 점검 결과 등록 API |
| ERD-17 | A | app.user, app.login_security, ops.audit_log | 역할별 기능 및 접근제어 검증 |
| ERD-16 | A | 브라우저 | 비교함 DB 및 저장 API 없음 |
| ISA·IRP | B | core.isa_disclosure, core.isa_model_portfolio, core.irp_disclosure, core.tax_benefit_rule | 전용 조회 API 및 추천 제외 검증 |

### 요구사항 변경 요청 후보

| 요청 | 내용 | 관련 근거 |
| --- | --- | --- |
| CR 후보 1 | 접속기록 월간 점검 결과 등록 API 추가 (API-44 조회 유지) | ERD-11; DAR-005; SFR-070 |
| CR 후보 2 | ISA/IRP 전용 조회 API 추가 (유형 파라미터) | SFR-090·091·095·096; ADR-021 제안 |

두 API는 상세설계서 v0.1에서 API-48, API-15·16으로 번호와 계약을 제안했다. 이 문서는 논리 ERD v0.4(안), 테이블 설계서 v0.3, 데이터 명세서 v0.4, 공통코드 설계서 v1.0과 짝을 이룬다.

## 7. 변경 이력

v0.1: 개념 ERD 초안 작성. 원천 응답과 실제 화면은 미검증이며 Mermaid 렌더링 및 DDL 실행은 하지 않았다.

v0.2 (2026-12-07): Claude 추천안 7건 반영. 기존 66개 엔티티 유지, 전체 ERD에 ISA/IRP 및 감사 로그 관계 명시, 회원·운영 관계 설명과 삭제 정책 개정. 원천 응답·화면 및 Mermaid 렌더링·DDL 실행은 미검증.

v0.3 (2026-12-13): 팀 결정 15건 및 4번 사용자 수정안 반영. 67개 엔티티.

v0.4 (안, 2027-01-01): 테이블 설계서 v0.3에 맞춰 ENT-068 추가, 메일 큐의 회원 관계와 탈퇴 삭제 대상 수정, 확정된 기간·만료 값 반영. 68개 엔티티. 김순하 작성, 장윤영 확인 전.

## 팀 결정사항 15건 반영 계약 (2026-12-08)

4번은 사용자 지정 수정안, 나머지는 추천안 채택 기준으로 설계한다. 문서상의 예시 숫자와 미결 사항은 확정하지 않는다.

| 번호 | 선택 | 설계 반영 및 제약 |
| --- | --- | --- |
| 1 | A | app.recommendation_log: goal_amount_enc와 minimum_subscription_amount_enc 대신 lump_sum_amount_enc(일시 금액), purpose_code(목적 코드); 월 납입액·투자 기간·중도 인출 여부 유지. 두 금액 AES-256-GCM, 회원만 5개 조건 저장. 비회원·탈퇴 시 5개 모두 NULL. 목표 금액은 시뮬레이션 입력으로 분리. 데이터 명세서 5.1 변경 승인 기록 필요. |
| 2 | A | 청년 요건 해당 여부 자체도 저장하지 않음. 재추천 시 재확인; 요청 원문·로그·추천 JSON에 저장 금지. |
| 3 | A | 추천은 입력 기간에 대응하는 사전 계산 period_months 사용, 목록·비교·상세 기본 12개월, 상세 기간 선택. 정확한 기간 없으면 가장 가까운 지원 기간을 실제 계산 기간으로 명시. 지원 기간은 투자상품 12·36·60개월, 예적금 12·24·36개월이고 같은 거리면 짧은 기간(2026-12-26 반영). |
| 4 | 사용자 수정안 | ENT-067 mart.product_return 신설, ENT-033에서 수익률 5종 이동. 기간(개월)과 기간 기준을 표시; 위험 지표 및 특수 수익률 엔티티 유지. |
| 5 | B | 대표 as_of는 조회에 사용한 상품군 기준일 중 최솟값; 다른 기준일은 안내, 비교표는 열마다 실제 기준일. snapshot_refs로 실행·버전 추적. |
| 6 | B | recommendations JSON에 당시 상품명·위험등급·세후 수익률·원금 손실 확률 및 기존 상품키·점수·사유 코드 보존. 기간·기간 기준·기준일도 함께 저장해 해석 가능하게 함(추가 계약 제안). 과거 화면 조회 시 현재 mart로 덮어쓰지 않음. 개인정보 및 청년 해당 여부 저장 금지. |
| 7 | A | app.assessment에 일회용 이어 저장 키 해시·만료·완료 시각. 브라우저 localStorage에는 원문만 보관하고 성공·만료 시 삭제; 인증 완료 회원만 원자적으로 미연결 진단을 연결하고 해시를 폐기. 만료는 7일(2026-12-26 반영). 비회원 원문을 소급 저장하지 않음. |
| 8 | A | ops.dq_issue 처리 관리자 추적값 추가, 인증된 관리자로부터 서버가 기록. 감사 로그도 동일 조치에 추가; 회원 삭제로 운영 이력 연쇄 삭제하지 않음. |
| 9 | B | 매칭 승인 화면·상태/유사도/검증자 추가는 출시 후. MVP 매칭 실패는 DQ 이슈로 제외·재처리. |
| 10 | A | 현재 선택 알림 수신 여부는 app.notification_setting, app.consent는 이력. 가입 선택 동의 변경과 설정 갱신을 같은 트랜잭션으로 처리; 발송 직전 재확인. 필수 보안·운영 알림과 구분. |
| 11 | A | ops.task_run.target_id → ops.crawl_target 논리 참조(수집 태스크는 필수, 기타 NULL). raw.web_page.target_id 참조 선언 유지. 대상별 실패·소요 시간은 task_run, 추출 건수·추출률은 raw.web_page/web_product 집계. 원본 파기 후에도 필요한 집계 보존 방식 및 API 소스 단위 식별은 후속 검토. |
| 12 | B | ops.pipeline_run에 관리자 알림 발송 시각·상태 추가, 실제 발송은 mail_outbox 활용 가능. 발송 성공과 큐 등록을 구분; 실패 발생 시각 대비 10분 검증에 필요한 기준 시각 및 다중 발송 집계 정책은 후속 확정. |
| 13 | B | core.youth_policy / core.tax_benefit_rule은 개발팀 설정 파일·Flyway 마이그레이션으로 등록, 유효기간 이력 및 코드 리뷰 유지. 관리자 입력 화면은 출시 후. |
| 14 | A | app.user.language 서버 기본 ko, MVP 선택 UI 없음. 다국어는 확장 범위(F-49). |
| 15 | A | app.consent에 만 14세 이상 확인 항목(AGE_14_OR_OVER), 약관 버전·시각 기록. 생년월일 신규 수집 없음. |

### 기간별 수익률 계약 (데이터 명세서 v0.4와 동일)

- ENT-067 PK = (product_key, as_of, run_id, model_version, period_months). code_version 필수. period_basis는 HISTORICAL / SUBSCRIPTION 중 하나이며 PK에는 넣지 않는다. 동일 키로 두 기준을 저장해야 하면 키 변경 승인 필요.
- ENT-033은 변동성·MDD·VaR·CVaR·Sharpe·Sortino·Beta 및 history_days를 유지하고 수익률 5개는 제거한다. ENT-067에는 after_tax_return, annualized_after_tax_return, effective_return, annualized_return, real_return, net_return, observation_days를 둔다. after_tax_return은 기간 전체, annualized_after_tax_return은 연환산한 세후 수익률이다. 특수 수익률 ENT-040\~042 유지.
- 두 엔티티는 core.product를 각각 참조하며 서로 물리 FK 없음. 공개 실행·모델·상품 키·기준일 일치 조건으로 조회. 기간 양수, 관측 일수 음수 금지, 적용 불가 NULL, 비율 1=100% 기준, 소수 8자리. 지원 기간은 투자상품 12·36·60개월, 예적금 12·24·36개월이다. 대표 금리 옵션은 미결. 기간 기준과 수익률 종류가 다른 경우 명시적으로 구분한다.

### 추가 요청·미결 (팀 결정사항 4부)

- API-43 재처리 요청 reason 필수 변경 요청, dag_id는 이슈의 실행에서 가져와 검증. SRS 4.2 목표 금액 예시 수정, SRS 4.1 매칭 승인 출시 후 표시 요청. 기존 SRS 자체는 이번에 수정하지 않는다.
- ERD-16: 비교함 상품 키, 화면 설정, 미제출 설문, 비회원 추천 조건, 청년 요건 응답, 이어 저장 키 원문은 서버 DB에 저장하지 않는다. 설문 구성은 버전 설정 파일. 이어 저장 키 해시는 DB에 저장하는 예외. ERD-15 원문은 확보된 문서에서 확인되지 않아 원래 요구 내용을 받아 별도 반영한다.
- 화면별 필드는 화면설계서 v0.2와 대조했다(2026-12-22). 투자성향은 1이 안정형, 5가 공격투자형이고 위험등급은 6이 최저 위험이다. access_log.actor_ref는 회원 UUID이며, 비밀번호와 TOTP 실패는 합산해 5회에 15분 잠근다. actor_ref의 상세 가림 규칙은 보안 설계에서 확정한다.
- 데이터 명세서 v0.4와 테이블 설계서 v0.3에 팀 결정 15건에 따른 속성이 반영돼 있다. 공통코드는 v1.0으로 확정했고, 남은 것은 상세설계서 7.3의 2A 요청이다.
