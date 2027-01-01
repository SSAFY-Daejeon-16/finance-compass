# 금융나침반 논리 ERD v0.4 (안)

개정일: 2027-01-01 | 담당: 2A (장윤영) | 개정안 작성: 김순하 (2B) | 상태: 장윤영 확인 전

v0.3에 테이블 설계서 v0.3의 내용을 맞춘 개정안이다. 엔티티 68개, 속성 563개로 테이블 설계서 v0.3과 이름, 키, 선택성이 모두 같다.

| 바뀐 곳 | 내용 |
| --- | --- |
| 2.3 | core.tax_benefit_rule에 separate_tax_rate(분리과세율) 추가 |
| 2.4 | mart.product_return에 annualized_after_tax_return(세후 연환산 수익률) 추가 |
| 2.5, 3 | ENT-068 app.recovery_code(복구 코드, 속성 4개) 추가 |
| LD-01·08·15, 5.2, 5.4 | 엔티티 수, 탈퇴 삭제 대상, 검증 항목을 맞춤 |
| 팀 결정 3·7번, 수익률 계약 | 지원 기간, 같은 거리일 때의 규칙, 이어 저장 7일을 확정 값으로 |
| 코드 후보 | 공통코드 설계서 v1.0의 이름으로 맞춤 |

참조: FC-PLN-001 v1.5, FC-SRS-001 v0.5 §7.1\~7.3 및 관련 SFR, FC-SAD-001 v0.2 §5·6·10, ADR-002\~017, 2A 문서 01\~04 v0.1, 개념 ERD v0.4(안), 테이블 설계서 v0.3, 데이터 명세서 v0.4, 공통코드 설계서 v1.0, 팀 결정사항(2026-12-08) 및 사용자 4번 수정안, 기존 Claude 추천안 7건.

## 1. 목적 및 표기

기존 66개에 ENT-067과 ENT-068을 추가한 68개 엔티티의 업무 식별자와 속성, 관계의 선택성을 정의한다. 각 ERD 속성 타입은 논리 도메인(문자열/정수/비율 등)으로 표시하며 물리 자료형은 테이블 설계서와 연결한다. 실선/점선은 Mermaid의 식별/비식별 관계 표기이며 FK 유무는 관계 라벨로 구분한다. 외부 참조 엔티티는 영역별 그림에 반복될 수 있다.

## 2. 영역별 논리 ERD

### 2.1 수집 및 표준화

```mermaid
erDiagram
    RAW_API_RESPONSE {
        uuid response_id PK "응답 ID"
        string source_id "원천 ID"
        uuid run_id "실행 추적 ID"
        date as_of "기준일"
        json payload "원천 JSON"
        datetime collected_at "수집 시각"
        integer http_status "HTTP 상태 / 선택"
        string payload_hash "SHA-256 해시"
    }
    RAW_WEB_PAGE {
        uuid page_id PK "페이지 ID"
        uuid target_id "수집 대상"
        uuid run_id "실행 추적 ID"
        string url "수집 URL"
        string blob_key "파일 저장 키"
        string hash "SHA-256"
        integer size "파일 바이트"
        datetime collected_at "수집 시각"
    }
    RAW_WEB_PRODUCT {
        uuid page_id PK, FK "페이지 ID"
        integer extract_no PK "추출 순번"
        json extracted_fields "추출 원본"
        string parser_version "파서 버전"
    }
    STAGING_PRODUCT {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string product_key "상품 키"
        json normalized_fields "표준 상품 필드"
    }
    STAGING_RATE_OPTION {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string product_key "상품 키"
        string option_key "옵션 키"
        integer term_months "기간 / 선택"
        json rates "금리 및 조건"
    }
    STAGING_PRICE_DAILY {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string instrument_code "종목코드"
        date as_of "기준일"
        decimal open_price "시가 / 선택"
        decimal high_price "고가 / 선택"
        decimal low_price "저가 / 선택"
        decimal close_price "종가 / 선택"
        integer volume "거래량 / 선택"
        integer trading_value "거래대금 / 선택"
    }
    STAGING_INDEX_DAILY {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string index_code "지수 코드"
        date as_of "기준일"
        decimal value "지수 값 / 선택"
    }
    STAGING_MACRO_SERIES {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string series_code "통계 코드"
        date as_of "기준일"
        decimal value "관측값 / 선택"
        string unit "단위"
    }
    STAGING_EXTENDED_PRODUCT {
        uuid run_id PK "실행 ID"
        integer row_no PK "실행 내 행 번호"
        string source_id "원천 ID"
        uuid raw_ref "원천 추적 ID / 선택"
        string product_key "상품 키"
        string product_type "상품 유형"
        json normalized_fields "유형별 표준 속성"
    }
    RAW_WEB_PAGE ||--o{ RAW_WEB_PRODUCT : "FK page_id"
    OPS_PIPELINE_RUN o|..o{ RAW_API_RESPONSE : "논리 추적 ID"
    OPS_PIPELINE_RUN o|..o{ RAW_WEB_PAGE : "논리 추적 ID"
    OPS_CRAWL_TARGET o|..o{ RAW_WEB_PAGE : "논리 수집 대상 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_PRODUCT : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_RATE_OPTION : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_PRICE_DAILY : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_INDEX_DAILY : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_MACRO_SERIES : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ STAGING_EXTENDED_PRODUCT : "논리 실행 추적"
```

### 2.2 금융상품 및 시장

```mermaid
erDiagram
    CORE_FINANCIAL_COMPANY {
        string company_code PK "금융회사 코드"
        string company_name "회사명"
        string sector "권역"
    }
    CORE_PRODUCT {
        string product_key PK "상품 키"
        string company_code FK "금융회사 코드 / 선택"
        string product_group "상품군"
        string product_type "상품 유형"
        string product_name "상품명"
        string eligibility_text "가입 대상 / 선택"
        json eligibility_rule "가입 자격 조건 / 선택"
        integer min_amount_krw "최소 가입금액 / 선택"
        integer max_amount_krw "최고 한도 / 선택"
        integer min_term_months "최소 기간 / 선택"
        integer max_term_months "최대 기간 / 선택"
        boolean deposit_protected "예금자보호 여부 / 선택"
        json subscription_methods "가입 방법 목록 / 선택"
        string preferential_terms "우대조건 원문 / 선택"
        date disclosed_on "공시일 / 선택"
        date sale_from "판매 시작일 / 선택"
        date sale_to "판매 종료일 / 선택"
        string sale_status "판매 상태"
        decimal expense_ratio "총보수 / 선택"
        decimal leverage_ratio "레버리지 배수 / 선택"
        boolean early_withdrawal_allowed "중도 인출 가능 여부 / 선택"
        date valid_from "현재 속성 적용일"
        date valid_to "현재 속성 종료일 / 선택"
    }
    CORE_PRODUCT_HISTORY {
        string product_key PK, FK "상품 키"
        json attributes "변경 시점 상품 속성 전체"
        datetime recorded_at "이력 기록 시각"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_RATE_OPTION {
        string product_key PK, FK "상품 키"
        string option_key PK "안정적인 옵션 업무키"
        integer term_months "가입 기간"
        string interest_method "이자 계산 방식"
        string saving_method "적립 방식 / 선택"
        decimal base_rate "기본금리"
        decimal max_rate "최고금리 / 선택"
        string preferential_summary "우대조건 요약 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_INSTRUMENT {
        string instrument_code PK "종목코드"
        string product_key FK "상품 키"
        string isin "ISIN / 선택"
        string market "시장"
        date listed_on "상장일 / 선택"
        date delisted_on "상장폐지일 / 선택"
        string warning_status "투자경고 상태 / 선택"
    }
    CORE_PRICE_DAILY {
        string instrument_code PK, FK "종목코드"
        date as_of PK "기준일"
        decimal open_price "시가 / 선택"
        decimal high_price "고가 / 선택"
        decimal low_price "저가 / 선택"
        decimal close_price "종가"
        integer volume "거래량 / 선택"
        integer trading_value "거래대금 / 선택"
        decimal nav "순자산가치 / 선택"
        decimal adjustment_factor "보정계수 / 선택"
        decimal adjusted_close "보정 종가 / 선택"
    }
    CORE_INDEX_DAILY {
        string index_code PK "원천 표준 코드"
        date as_of PK "기준일"
        decimal value "관측값"
        string unit "단위"
        string source_id "원천 ID"
        datetime collected_at "수집 시각"
    }
    CORE_MACRO_SERIES {
        string series_code PK "원천 표준 코드"
        date as_of PK "기준일"
        decimal value "관측값"
        string unit "단위"
        string source_id "원천 ID"
        datetime collected_at "수집 시각"
    }
    CORE_TRADING_CALENDAR {
        date calendar_date PK "달력 날짜"
        boolean is_trading_day "KRX 영업일 여부"
        string description "휴장 사유 / 선택"
    }
    CORE_PRODUCT_SOURCE {
        uuid source_record_id PK "출처 기록 ID"
        string product_key FK "상품 키"
        string source_id "원천 ID"
        string source_type "출처 유형"
        string institution "출처 기관"
        string source_url "출처 URL / 선택"
        string field_name "항목명"
        json field_value "원천 항목값"
        date as_of "공시 기준일 / 선택"
        datetime collected_at "수집 시각"
    }
    CORE_PRODUCT_SOURCE_MAPPING {
        string source_id PK "원천 ID"
        string external_key PK "기관 범위 포함 원천 업무키"
        string product_key FK "내부 상품 키"
        string match_method "매칭 방식"
        string match_evidence "매칭 근거 / 선택"
        datetime verified_at "검증 시각 / 선택"
    }
    CORE_FUND_DISTRIBUTOR {
        string product_key PK, FK "상품 키"
        string company_code PK, FK "판매사"
        string sale_status "판매 상태"
        datetime confirmed_at "확인 시각"
    }
    CORE_FUND_PRICE_DAILY {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        decimal nav "기준가"
        decimal return_rate "수익률 / 선택"
    }
    CORE_FINANCIAL_COMPANY o|..o{ CORE_PRODUCT : "FK company_code"
    CORE_PRODUCT ||--o{ CORE_PRODUCT_HISTORY : "FK product_key"
    CORE_PRODUCT ||--o{ CORE_RATE_OPTION : "FK product_key"
    CORE_PRODUCT ||..o| CORE_INSTRUMENT : "FK product_key"
    CORE_INSTRUMENT ||--o{ CORE_PRICE_DAILY : "FK instrument_code"
    CORE_PRODUCT ||..o{ CORE_PRODUCT_SOURCE : "FK product_key"
    CORE_PRODUCT ||..o{ CORE_PRODUCT_SOURCE_MAPPING : "FK product_key"
    CORE_PRODUCT ||--o{ CORE_FUND_DISTRIBUTOR : "FK product_key"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_FUND_DISTRIBUTOR : "FK company_code"
    CORE_PRODUCT ||--o{ CORE_FUND_PRICE_DAILY : "FK product_key"
```

### 2.3 확대 상품 및 정책

```mermaid
erDiagram
    CORE_BALANCE_RATE_TIER {
        string product_key PK, FK "상품 키"
        string tier_key PK "구간 업무키"
        integer lower_amount_krw "포함 하한"
        integer upper_amount_krw "제외 상한 / 선택"
        decimal base_rate "기본금리"
        decimal max_rate "최고금리 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_DEMAND_DEPOSIT_DETAIL {
        string product_key PK, FK "상품 키"
        string interest_payment_cycle "이자 지급 주기"
        string preferential_terms "우대조건 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_YOUTH_POLICY {
        string policy_key PK "정책 키"
        string policy_name "정책명"
        json eligibility_rule "나이·소득 등 정책 요건"
        json contribution_rule "정부 기여금 규칙"
        boolean tax_exempt "비과세 여부 / 선택"
        date sale_from "판매 시작일 / 선택"
        date sale_to "판매 종료일 / 선택"
        string source_url "공식 출처 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_YOUTH_PRODUCT_DETAIL {
        string product_key PK, FK "상품 키"
        string policy_key PK, FK "정책 키"
        date policy_valid_from PK, FK "정책 버전 시작일"
    }
    CORE_FOREIGN_RATE_OPTION {
        string product_key PK, FK "상품 키"
        string currency PK "ISO 통화"
        string option_key PK "옵션 키"
        integer term_months "기간 / 선택"
        string interest_method "이자 방식 / 선택"
        decimal base_rate "기본금리"
        decimal max_rate "최고금리 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_EXCHANGE_RATE_DAILY {
        string currency PK "통화"
        date as_of PK "기준일"
        decimal krw_rate "원화 매매기준율"
        integer quote_units "고시 통화 단위"
        decimal applied_buy_rate "적용 매입 환율 / 선택"
        decimal applied_sell_rate "적용 매도 환율 / 선택"
        string source_id "원천 ID"
    }
    CORE_ISA_DISCLOSURE {
        uuid isa_disclosure_id PK "공시 ID"
        string company_code FK "회사 코드"
        string isa_type "ISA 유형"
        date as_of "공시일"
        decimal fee_rate "수수료율 / 선택"
        json fee_detail "수수료 세부 / 선택"
        string source_url "출처 / 선택"
    }
    CORE_ISA_MODEL_PORTFOLIO {
        uuid isa_disclosure_id PK, FK "공시 ID"
        string portfolio_key PK "모델 키"
        integer period_months PK "수익률 기간"
        string portfolio_name "모델명"
        decimal return_rate "공시 수익률 / 선택"
        integer risk_grade "공시 위험등급 / 선택"
    }
    CORE_IRP_DISCLOSURE {
        string company_code PK, FK "사업자"
        string return_type PK "보장 구분"
        date as_of PK "공시일"
        integer period_months PK "수익률 기간"
        decimal return_rate "공시 수익률 / 선택"
        decimal total_cost_ratio "총비용부담률 / 선택"
        string source_url "출처 / 선택"
    }
    CORE_TAX_BENEFIT_RULE {
        string product_type PK "상품 유형"
        integer tax_free_limit_krw "비과세 한도 / 선택"
        decimal separate_tax_rate "분리과세율(1=100%) / 선택"
        integer tax_credit_limit_krw "세액공제 한도 / 선택"
        integer mandatory_term_months "의무 기간 / 선택"
        string withdrawal_rule "인출 제한 / 선택"
        string source_url "출처 / 선택"
        date valid_from PK "유효 시작일"
        date valid_to "유효 종료일(미종료 NULL) / 선택"
    }
    CORE_PRODUCT ||--o{ CORE_BALANCE_RATE_TIER : "FK product_key"
    CORE_PRODUCT ||--o{ CORE_DEMAND_DEPOSIT_DETAIL : "FK product_key"
    CORE_PRODUCT ||--o{ CORE_YOUTH_PRODUCT_DETAIL : "FK product_key"
    CORE_YOUTH_POLICY ||--o{ CORE_YOUTH_PRODUCT_DETAIL : "FK policy_key,policy_valid_from"
    CORE_PRODUCT ||--o{ CORE_FOREIGN_RATE_OPTION : "FK product_key"
    CORE_FINANCIAL_COMPANY ||..o{ CORE_ISA_DISCLOSURE : "FK company_code"
    CORE_ISA_DISCLOSURE ||--o{ CORE_ISA_MODEL_PORTFOLIO : "FK isa_disclosure_id"
    CORE_FINANCIAL_COMPANY ||--o{ CORE_IRP_DISCLOSURE : "FK company_code"
```

### 2.4 분석 및 공개

```mermaid
erDiagram
    MART_PRODUCT_METRIC {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        decimal volatility "연환산 변동성 / 선택"
        decimal mdd "최대낙폭 / 선택"
        decimal var_975 "97.5% VaR / 선택"
        decimal cvar_975 "97.5% CVaR / 선택"
        decimal sharpe "샤프지수 / 선택"
        decimal sortino "소르티노지수 / 선택"
        decimal beta "베타 / 선택"
        integer history_days "이력 일수"
    }
    MART_PRODUCT_RETURN {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        integer period_months PK "기간(개월)"
        string period_basis "HISTORICAL / SUBSCRIPTION"
        decimal after_tax_return "세후 수익률 / 선택"
        decimal annualized_after_tax_return "세후 연환산 수익률 / 선택"
        decimal effective_return "실효수익률 / 선택"
        decimal annualized_return "연환산 수익률 / 선택"
        decimal real_return "실질수익률 / 선택"
        decimal net_return "비용 차감 수익률 / 선택"
        integer observation_days "관측 일수 / 선택"
    }
    MART_RISK_GRADE {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        integer risk_grade "위험등급"
        string rule_code "산정 규칙"
        decimal var_975 "산정 VaR / 선택"
    }
    MART_STRESS_RESULT {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        string scenario_code PK "시나리오 코드"
        decimal loss_rate "손실률"
        string stress_method "실측/추정 방식"
    }
    MART_SIMULATION_RESULT {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        integer period_months PK "분석 기간"
        string scenario_code PK "μ 시나리오"
        decimal loss_probability "원금 손실 확률"
        decimal goal_probability "목표 달성 확률 / 선택"
        json goal_definition "사전 계산 목표 정의 / 선택"
        decimal q10 "10% 분위수"
        decimal q50 "50% 분위수"
        decimal q90 "90% 분위수"
        decimal period_cvar "기간 CVaR"
        decimal mdd_q90 "낙폭 90% 분위 / 선택"
        decimal recovery_median "회복 기간 중앙값 / 선택"
        json standard_errors "추정치별 표준오차"
        integer seed "고정 시드"
        integer path_count "경로 수"
    }
    MART_BACKTEST_RESULT {
        string product_group PK "상품군"
        date as_of PK "분기 계산 기준일"
        uuid run_id PK "실행 ID"
        string model_version PK "모델 버전"
        string code_version "코드 버전"
        string scope_key PK "상품군 요약 또는 상품별 식별자"
        string product_key FK "상품별 결과 키 / 선택"
        date quarter_start "분기 시작일"
        integer observation_count "관측 일수"
        integer exceedance_count "초과 횟수"
        decimal z_value "z 통계량 / 선택"
        decimal lr_value "LR 통계량 / 선택"
        string verdict "검정 판정"
    }
    MART_SIMULATION_PARAMETER {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        string scenario_code PK "μ 시나리오"
        decimal mu "기대수익률 모수"
        decimal forecast_volatility "예측 변동성"
        decimal cvar "CVaR / 선택"
        string time_unit "모수 시간 단위"
    }
    MART_VOLATILITY_PARAMETER {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        decimal ewma_lambda "EWMA 감쇠계수"
        decimal ewma_volatility "EWMA 변동성 / 선택"
        decimal garch_omega "GARCH 상수 / 선택"
        decimal garch_alpha "GARCH alpha / 선택"
        decimal garch_beta "GARCH beta / 선택"
        decimal forecast_volatility "예측 변동성 / 선택"
        boolean warning_flag "변동성 경고"
        decimal leverage_drag "변동성 끌림 / 선택"
        boolean leverage_warning "레버리지 경고"
    }
    MART_BALANCE_RETURN_METRIC {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        integer balance_krw PK "예시 잔액"
        decimal after_tax_return "세후 연수익률"
    }
    MART_YOUTH_RETURN_METRIC {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        string scenario_code PK "납입 시나리오"
        integer monthly_payment_krw "예시 월 납입액"
        integer period_months "기간"
        decimal effective_return "실효수익률"
        integer contribution_krw "정부 기여금"
        decimal comparison_return "일반 적금 비교 수익률 / 선택"
        string comparison_product_key "비교 대상 상품 / 선택"
    }
    MART_FOREIGN_RETURN_METRIC {
        string product_key PK, FK "상품 키"
        date as_of PK "기준일"
        uuid run_id PK "공개 실행 식별자"
        string model_version PK "모델 버전"
        string code_version "커밋 해시"
        string currency PK "통화"
        integer period_months PK "기간"
        decimal krw_return "원화 환산 수익률"
        decimal loss_probability "원화 손실 확률 / 선택"
        decimal exchange_cost_rate "환전 비용률 / 선택"
    }
    APP_SNAPSHOT {
        string product_group PK "상품군"
        date as_of "공개 기준일"
        uuid run_id "공개 실행 ID"
        string model_version "공개 모델 버전"
        datetime published_at "공개 시각"
    }
    CORE_PRODUCT ||--o{ MART_PRODUCT_METRIC : "FK product_key"
    CORE_PRODUCT ||--o{ MART_PRODUCT_RETURN : "FK product_key"
    CORE_PRODUCT ||--o{ MART_RISK_GRADE : "FK product_key"
    CORE_PRODUCT ||--o{ MART_STRESS_RESULT : "FK product_key"
    CORE_PRODUCT ||--o{ MART_SIMULATION_RESULT : "FK product_key"
    CORE_PRODUCT o|..o{ MART_BACKTEST_RESULT : "FK product_key"
    CORE_PRODUCT ||--o{ MART_SIMULATION_PARAMETER : "FK product_key"
    CORE_PRODUCT ||--o{ MART_VOLATILITY_PARAMETER : "FK product_key"
    CORE_PRODUCT ||--o{ MART_BALANCE_RETURN_METRIC : "FK product_key"
    CORE_PRODUCT ||--o{ MART_YOUTH_RETURN_METRIC : "FK product_key"
    CORE_PRODUCT ||--o{ MART_FOREIGN_RETURN_METRIC : "FK product_key"
    OPS_PIPELINE_RUN o|..o{ APP_SNAPSHOT : "논리 공개 실행"
    OPS_PIPELINE_RUN o|..o{ MART_PRODUCT_METRIC : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_PRODUCT_RETURN : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_RISK_GRADE : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_STRESS_RESULT : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_SIMULATION_RESULT : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_BACKTEST_RESULT : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_SIMULATION_PARAMETER : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_VOLATILITY_PARAMETER : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_BALANCE_RETURN_METRIC : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_YOUTH_RETURN_METRIC : "논리 실행 추적"
    OPS_PIPELINE_RUN o|..o{ MART_FOREIGN_RETURN_METRIC : "논리 실행 추적"
```

### 2.5 회원 서비스

```mermaid
erDiagram
    APP_USER {
        uuid user_id PK "회원 ID"
        string email "이메일"
        string password_hash "Argon2id 해시"
        string status "계정 상태"
        string role "MEMBER 또는 ADMIN"
        datetime created_at "가입 시각"
        datetime last_login_at "마지막 로그인 / 선택"
        datetime email_verified_at "이메일 인증 시각 / 선택"
        binary totp_secret_enc "TOTP 암호문 / 선택"
        boolean totp_enabled "2단계 인증 여부"
        string language "언어: MVP 서버 기본값 ko"
    }
    APP_CONSENT {
        uuid consent_id PK "동의 기록 ID"
        uuid user_id FK "회원 ID"
        string consent_type "동의 항목"
        string terms_version "약관 버전"
        boolean agreed "동의 여부"
        datetime consented_at "동의 변경 시각"
    }
    APP_SPRING_SESSION {
        string primary_id PK "내부 세션 키"
        string session_id "세션 ID"
        integer creation_time "생성 epoch ms"
        integer last_access_time "최근 접근 epoch ms"
        integer max_inactive_interval "무활동 제한 초"
        integer expiry_time "만료 epoch ms"
        string principal_name "인증 주체 / 선택"
    }
    APP_SPRING_SESSION_ATTRIBUTES {
        string session_primary_id PK, FK "세션 내부 키"
        string attribute_name PK "속성명"
        binary attribute_bytes "직렬화 속성"
    }
    APP_ASSESSMENT {
        uuid assessment_id PK "진단 ID"
        uuid user_id FK "회원 ID / 선택"
        integer profile_grade "성향 1~5"
        binary response_enc "설문 암호문 / 선택"
        string audience "표현 버전"
        datetime created_at "진단 시각"
        string survey_version "설문·배점 설정 버전 (비식별 버전 메타데이터)"
        string claim_token_hash "이어 저장 키 해시 / 선택"
        datetime claim_expires_at "이어 저장 만료 시각 / 선택"
        datetime claimed_at "이어 저장 완료 시각 / 선택"
    }
    APP_RECOMMENDATION_LOG {
        uuid recommendation_id PK "추천 ID"
        uuid assessment_id FK "진단 ID / 선택"
        integer profile_grade "성향"
        date as_of "대표 기준일(참조 상품군 중 최솟값)"
        json snapshot_refs "상품군별 기준일·실행·버전"
        string model_version "모델 버전"
        string code_version "코드 버전"
        json recommendations "당시 추천 목록·점수·사유·표시값 JSON"
        integer excluded_count "제외 건수"
        json excluded_summary "제외 사유별 건수 / 선택"
        datetime created_at "기록 시각"
        binary lump_sum_amount_enc "일시 금액 암호문 (복호화 후 원 단위 정수) / 선택"
        binary monthly_amount_enc "월 납입액 암호문 (복호화 후 원 단위 정수) / 선택"
        integer investment_period_months "추천 요청 투자 기간(개월) / 선택"
        string purpose_code "투자 목적 코드 / 선택"
        boolean withdrawal_required "중도 인출 필요 여부 (미입력 NULL) / 선택"
    }
    APP_WATCHLIST {
        uuid watchlist_id PK "관심상품 ID"
        uuid user_id FK "회원 ID"
        binary product_key_enc "상품 키 암호문"
        binary product_key_hmac "회원별 검색용 HMAC"
        datetime created_at "등록 시각"
    }
    APP_NOTIFICATION_SETTING {
        uuid user_id PK, FK "회원 ID"
        string notification_type PK "알림 유형"
        boolean enabled "수신 동의"
        datetime updated_at "변경 시각"
    }
    APP_VERIFICATION_TOKEN {
        uuid token_id PK "토큰 ID"
        uuid user_id FK "회원 ID"
        binary token_hash "일회용 토큰 해시"
        string purpose "이메일 인증/재설정"
        datetime created_at "발급 시각"
        datetime expires_at "만료 시각"
        datetime used_at "사용 시각 / 선택"
    }
    APP_LOGIN_SECURITY {
        uuid user_id PK, FK "회원 ID"
        integer failed_count "연속 실패 횟수"
        datetime locked_until "잠금 만료 / 선택"
        datetime updated_at "변경 시각"
    }
    APP_KNOWN_DEVICE {
        uuid user_id PK, FK "회원 ID"
        binary device_hash PK "최소 기기 식별 HMAC"
        datetime first_seen_at "최초 확인"
        datetime last_seen_at "최근 확인"
    }
    APP_RECOVERY_CODE {
        uuid user_id PK, FK "회원 ID"
        binary code_hash PK "복구 코드 해시"
        datetime created_at "발급 시각"
        datetime used_at "사용 시각 / 선택"
    }
    APP_MAIL_OUTBOX {
        uuid mail_id PK "메일 ID"
        uuid user_id FK "회원 ID"
        string purpose "발송 목적"
        binary payload_enc "민감 발송 정보 암호문 / 선택"
        string status "발송 상태"
        integer retry_count "재시도 횟수"
        datetime created_at "생성 시각"
        datetime next_attempt_at "다음 시도 / 선택"
        datetime sent_at "발송 완료 / 선택"
    }
    APP_USER ||..o{ APP_CONSENT : "FK user_id"
    APP_SPRING_SESSION ||--o{ APP_SPRING_SESSION_ATTRIBUTES : "FK session_primary_id"
    APP_USER o|..o{ APP_ASSESSMENT : "FK user_id"
    APP_ASSESSMENT o|..o{ APP_RECOMMENDATION_LOG : "FK assessment_id"
    APP_USER ||..o{ APP_WATCHLIST : "FK user_id"
    APP_USER ||--o{ APP_NOTIFICATION_SETTING : "FK user_id"
    APP_USER ||..o{ APP_VERIFICATION_TOKEN : "FK user_id"
    APP_USER ||--o| APP_LOGIN_SECURITY : "FK user_id"
    APP_USER ||--o{ APP_KNOWN_DEVICE : "FK user_id"
    APP_USER ||--o{ APP_RECOVERY_CODE : "FK user_id"
    APP_USER ||..o{ APP_MAIL_OUTBOX : "FK user_id"
    CORE_PRODUCT o|..o{ APP_WATCHLIST : "논리 암호화 참조"
    APP_USER o|..o{ APP_SPRING_SESSION : "논리 principal 참조"
```

### 2.6 운영 및 이벤트

```mermaid
erDiagram
    OPS_PIPELINE_RUN {
        uuid run_id PK "실행 ID"
        string dag_id "DAG 이름"
        string airflow_run_id "Airflow 실행 키"
        date as_of "기준일"
        string product_group "상품군 / 선택"
        uuid request_id FK "재처리 요청 ID / 선택"
        string status "실행 상태"
        datetime started_at "시작 / 선택"
        datetime finished_at "종료 / 선택"
        integer row_count "처리 건수 / 선택"
        string error_summary "마스킹 오류 / 선택"
        datetime alert_sent_at "관리자 알림 발송 시각 / 선택"
        string alert_status "관리자 알림 상태 / 선택"
    }
    OPS_TASK_RUN {
        uuid task_id PK "태스크 실행 ID"
        uuid run_id FK "실행 ID"
        string task_name "태스크명"
        integer attempt_no "시도 번호"
        string status "상태"
        datetime started_at "시작 / 선택"
        datetime finished_at "종료 / 선택"
        integer row_count "처리 건수 / 선택"
        string error_summary "마스킹 오류 / 선택"
        uuid target_id "수집 대상 논리 참조 / 선택"
    }
    OPS_DQ_ISSUE {
        uuid issue_id PK "이슈 ID"
        uuid run_id FK "실행 ID"
        uuid task_id FK "작업 ID / 선택"
        string rule_id "DQ 규칙 ID"
        string severity "심각도"
        string target_key "대상 업무키 / 선택"
        json detail "위반 내용"
        string status "처리 상태"
        string action "조치 / 선택"
        string action_reason "조치 사유 / 선택"
        datetime acted_at "조치 시각 / 선택"
        datetime created_at "발견 시각"
        uuid acted_by "처리 관리자 추적 ID / 선택"
    }
    OPS_REPROCESS_REQUEST {
        uuid request_id PK "요청 ID"
        uuid requested_by "관리자 추적 ID"
        date as_of "재처리 기준일"
        string dag_id "대상 DAG"
        string task_name "대상 작업 / 선택"
        string reason "요청 사유"
        string status "요청 상태"
        datetime created_at "요청 시각"
        datetime claimed_at "수락 시각 / 선택"
        datetime finished_at "종료 / 선택"
    }
    OPS_ACCESS_LOG {
        uuid log_id PK "접속 로그 ID"
        string actor_ref "접속 계정 추적값"
        datetime occurred_at "접속 시각"
        ip_address ip_address "접속지"
        string operation "처리 내역"
        string resource_ref "대상 참조 / 선택"
        string request_id "요청 ID / 선택"
    }
    OPS_AUDIT_LOG {
        uuid audit_id PK "감사 로그 ID"
        string actor_ref "관리자 추적값"
        datetime occurred_at "조치 시각"
        string action "관리자 조치 (ACCESS_LOG_REVIEW 등)"
        string target_ref "조치 대상 (점검 시 YYYY-MM)"
        string reason "조치 사유 (점검 시 결과·후속 조치)"
        string request_id "요청 ID / 선택"
    }
    OPS_CRAWL_TARGET {
        uuid target_id PK "대상 ID"
        string company_code FK "기관 코드 / 선택"
        string source_id "원천 ID"
        string url "대상 URL"
        string collect_method "수집 방식"
        string parser_name "파서 이름 / 선택"
        string parser_version "파서 버전 / 선택"
        datetime robots_checked_at "robots 확인 / 선택"
        datetime terms_checked_at "약관 확인 / 선택"
        string permission_record "허락 기록 / 선택"
        string compliance_evidence "준수 확인 근거 / 선택"
        string decision "수집 결정"
        string status "활성 여부"
        datetime last_checked_at "최근 점검 / 선택"
    }
    OPS_EVENT_OUTBOX {
        uuid event_id PK "이벤트 ID"
        string event_type "이벤트 종류"
        string event_key "Kafka 키"
        integer schema_version "계약 버전"
        date as_of "기준일"
        uuid run_id "실행 추적 ID"
        string model_version "모델 버전"
        string code_version "코드 버전"
        json payload "이벤트 내용"
        datetime created_at "발생 시각"
        datetime published_at "발행 시각 / 선택"
        integer retry_count "재시도 횟수"
    }
    OPS_NOTIFICATION_LOG {
        uuid notification_id PK "알림 ID"
        uuid user_id FK "수신 회원 ID"
        uuid event_id "이벤트 추적 ID"
        string channel "발송 채널"
        string status "발송 결과"
        datetime created_at "생성 시각"
        datetime sent_at "발송 시각 / 선택"
        integer retry_count "재시도 횟수"
    }
    OPS_PROCESSED_EVENT {
        string consumer PK "소비자 이름"
        uuid event_id PK "이벤트 ID"
        string status "처리 상태"
        datetime received_at "수신 시각"
        datetime processed_at "완료 시각 / 선택"
        json payload "공개 대기 이벤트 내용 / 선택"
    }
    OPS_PIPELINE_HEARTBEAT {
        string component PK "구성 요소"
        datetime last_seen_at "최근 생존 신호"
        string status "상태"
    }
    OPS_REPROCESS_REQUEST o|..o{ OPS_PIPELINE_RUN : "FK request_id"
    OPS_PIPELINE_RUN ||..o{ OPS_TASK_RUN : "FK run_id"
    OPS_CRAWL_TARGET o|..o{ OPS_TASK_RUN : "논리 target_id"
    APP_USER o|..o{ OPS_DQ_ISSUE : "논리 acted_by"
    OPS_PIPELINE_RUN ||..o{ OPS_DQ_ISSUE : "FK run_id"
    OPS_TASK_RUN o|..o{ OPS_DQ_ISSUE : "FK task_id"
    CORE_FINANCIAL_COMPANY o|..o{ OPS_CRAWL_TARGET : "FK company_code"
    APP_USER ||..o{ OPS_NOTIFICATION_LOG : "FK user_id"
    OPS_PIPELINE_RUN o|..o{ OPS_EVENT_OUTBOX : "논리 실행 추적"
    APP_USER o|..o{ OPS_ACCESS_LOG : "논리 계정 추적"
    APP_USER o|..o{ OPS_AUDIT_LOG : "논리 관리자 추적"
    OPS_EVENT_OUTBOX o|..o{ OPS_NOTIFICATION_LOG : "논리 이벤트 추적"
    OPS_EVENT_OUTBOX o|..o{ OPS_PROCESSED_EVENT : "논리 이벤트 추적"
```

## 3. 엔티티별 식별자 및 행 단위

| ID | 엔티티 | 논리 식별자(안) | 행 단위 | 근거 |
| --- | --- | --- | --- | --- |
| ENT-001 | `raw.api_response` | response_id | 원천 응답 단위 | SAD 5.1; ADR-002 |
| ENT-002 | `raw.web_page` | page_id | 기관·URL·수집 시각 | ADR-008; SRS 7.1 |
| ENT-003 | `raw.web_product` | page_id, extract_no | 페이지별 추출 상품 | SRS 7.1 |
| ENT-004 | `staging.product` | run_id, row_no | 실행별 상품 | SAD 5.1; SFR-083 |
| ENT-005 | `staging.rate_option` | run_id, row_no | 실행별 옵션 | SFR-001 |
| ENT-006 | `staging.price_daily` | run_id, row_no | 종목·기준일 | SFR-002 |
| ENT-007 | `staging.index_daily` | run_id, row_no | 지수·기준일 | SFR-005 |
| ENT-008 | `staging.macro_series` | run_id, row_no | 코드·기준일 | SFR-004 |
| ENT-009 | `staging.extended_product` | run_id, row_no | 실행·상품·조건 | SFR-087\~091 |
| ENT-010 | `core.financial_company` | company_code | 회사 코드 | SRS 7.1 |
| ENT-011 | `core.product` | product_key | 상품 키 | SRS 7.1 |
| ENT-012 | `core.product_history` | product_key, valid_from | 상품·유효 시작일 | DAR-007; ADR-002 |
| ENT-013 | `core.rate_option` | product_key, option_key, valid_from | 상품·옵션·유효 시작일 | SRS 7.1; ADR-002 |
| ENT-014 | `core.instrument` | instrument_code | 종목코드 | SRS 7.1 |
| ENT-015 | `core.price_daily` | instrument_code, as_of | 종목·기준일 | SRS 7.1 |
| ENT-016 | `core.index_daily` | index_code, as_of | 지수·기준일 | SRS 7.1 |
| ENT-017 | `core.macro_series` | series_code, as_of | 통계코드·기준일 | SRS 7.1 |
| ENT-018 | `core.trading_calendar` | calendar_date | 날짜 | SAD 10 |
| ENT-019 | `core.product_source` | source_record_id | 상품·출처·기관·이력 후보 | SFR-083·086; SRS 7.1 |
| ENT-020 | `core.product_source_mapping` | source_id, external_key | 소스·외부 식별자 | DQ-008; SRS 5.10.5 |
| ENT-021 | `core.fund_distributor` | product_key, company_code | 펀드·판매사 | SRS 7.1 |
| ENT-022 | `core.fund_price_daily` | product_key, as_of | 펀드·기준일 | SFR-006 |
| ENT-023 | `core.balance_rate_tier` | product_key, tier_key, valid_from | 상품·잔액 구간·유효기간 | SFR-087; DQ-017 |
| ENT-024 | `core.demand_deposit_detail` | product_key, valid_from | 상품·유효기간 | SFR-087 |
| ENT-025 | `core.youth_policy` | policy_key, valid_from | 정책·유효기간 | SFR-088 |
| ENT-026 | `core.youth_product_detail` | product_key, policy_key, policy_valid_from | 상품·정책 | SFR-088 |
| ENT-027 | `core.foreign_rate_option` | product_key, currency, option_key, valid_from | 상품·통화·기간·유효기간 | SFR-089 |
| ENT-028 | `core.exchange_rate_daily` | currency, as_of | 통화·기준일 | SFR-089 |
| ENT-029 | `core.isa_disclosure` | isa_disclosure_id | 회사·계좌 유형·공시일 | SFR-090 |
| ENT-030 | `core.isa_model_portfolio` | isa_disclosure_id, portfolio_key, period_months | 공시·모델 식별자 | SFR-090 |
| ENT-031 | `core.irp_disclosure` | company_code, return_type, as_of, period_months | 사업자·보장 구분·공시일 | SFR-091 |
| ENT-032 | `core.tax_benefit_rule` | product_type, valid_from | 상품 유형·유효기간 | SFR-095 |
| ENT-033 | `mart.product_metric` | product_key, as_of, run_id, model_version | 상품·기준일·실행·모델별 위험 지표 | SRS 7.1 |
| ENT-067 | `mart.product_return` | product_key, as_of, run_id, model_version, period_months | 상품·기준일·실행·모델·기간별 수익률 | 데이터 명세서 v0.2 |
| ENT-034 | `mart.risk_grade` | product_key, as_of, run_id, model_version | 상품·기준일·모델 후보 | SRS 7.1; SAD 5.3 |
| ENT-035 | `mart.stress_result` | product_key, as_of, run_id, model_version, scenario_code | 상품·기준일·시나리오·모델 후보 | SRS 7.1 |
| ENT-036 | `mart.simulation_result` | product_key, as_of, run_id, model_version, period_months, scenario_code | 상품·기준일·기간·시나리오·모델 후보 | SRS 7.1; SFR-016\~018 |
| ENT-037 | `mart.backtest_result` | product_group, as_of, run_id, model_version, scope_key | 상품군·분기·모델 후보 | SRS 7.1; SFR-020 |
| ENT-038 | `mart.simulation_parameter` | product_key, as_of, run_id, model_version, scenario_code | 상품·기준일·모델·시나리오 후보 | ADR-013 |
| ENT-039 | `mart.volatility_parameter` | product_key, as_of, run_id, model_version | 상품·기준일·모델 후보 | SFR-014 |
| ENT-040 | `mart.balance_return_metric` | product_key, as_of, run_id, model_version, balance_krw | 상품·기준일·예시 잔액·모델 | SFR-092 |
| ENT-041 | `mart.youth_return_metric` | product_key, as_of, run_id, model_version, scenario_code | 상품·기준일·납입 시나리오·모델 | SFR-093 |
| ENT-042 | `mart.foreign_return_metric` | product_key, as_of, run_id, model_version, currency, period_months | 상품·통화·기준일·기간·모델 | SFR-094 |
| ENT-043 | `app.snapshot` | product_group | 상품군 | SRS 7.1; SAD 5.2 |
| ENT-044 | `app.user` | user_id | 회원 ID | SRS 7.1; SFR-069 |
| ENT-045 | `app.consent` | consent_id | 회원·항목·버전·시각 후보 | SRS 7.1; SFR-062 |
| ENT-046 | `app.spring_session` | primary_id | 라이브러리 기본 키 | ADR-011 |
| ENT-047 | `app.spring_session_attributes` | session_primary_id, attribute_name | 라이브러리 기본 키 | ADR-011 |
| ENT-048 | `app.assessment` | assessment_id | 진단 ID | SRS 7.1; DAR-003 |
| ENT-049 | `app.recommendation_log` | recommendation_id | 추천 ID 후보 | SFR-039; SAD 10 |
| ENT-050 | `app.watchlist` | watchlist_id | 관심상품 ID 후보 | SRS 7.1; DAR-002 |
| ENT-051 | `app.notification_setting` | user_id, notification_type | 회원·종류 | SRS 7.1; ADR-016 |
| ENT-052 | `app.verification_token` | token_id | 토큰 식별자 | SFR-062·064 |
| ENT-053 | `app.login_security` | user_id | 회원 ID | SFR-068; ADR-009 |
| ENT-054 | `app.known_device` | user_id, device_hash | 회원·기기 식별자 후보 | SFR-068 |
| ENT-068 | `app.recovery_code` | user_id, code_hash | 회원별 복구 코드 1개 | SFR-067; 기준선 S-2 |
| ENT-055 | `app.mail_outbox` | mail_id | 메일 ID | SAD 3 |
| ENT-056 | `ops.pipeline_run` | run_id | run_id | SRS 5.7·7.1 |
| ENT-057 | `ops.task_run` | task_id | task_id/run_id 후보 | SRS 5.7·7.1 |
| ENT-058 | `ops.dq_issue` | issue_id | issue_id | SRS 7.1 |
| ENT-059 | `ops.reprocess_request` | request_id | 요청 ID | SAD 6.4; API-43 |
| ENT-060 | `ops.access_log` | log_id | 로그 ID 후보 | DAR-005 |
| ENT-061 | `ops.audit_log` | audit_id | 로그 ID 후보 | SFR-070; SAD 8.6 |
| ENT-062 | `ops.crawl_target` | target_id | 대상 ID | SRS 5.10.4·7.1 |
| ENT-063 | `ops.event_outbox` | event_id | event_id | SRS 7.1; ADR-016 |
| ENT-064 | `ops.notification_log` | notification_id | 회원·이벤트·채널 후보 | SRS 7.1; ADR-016 |
| ENT-065 | `ops.processed_event` | consumer, event_id | event_id·소비자 후보 | ADR-016 |
| ENT-066 | `ops.pipeline_heartbeat` | component | 실행 구성 요소 | ADR-005; SAD 9.5 |

## 4. 논리 참조(물리 FK 제외)

| 대상 | 참조 엔티티 | 속성 | 이유 |
| --- | --- | --- | --- |
| ops.pipeline_run | raw.api_response | run_id | 추적 ID; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | raw.web_page | run_id | 추적 ID; 보존·암호화·라이브러리 제약 고려 |
| ops.crawl_target | raw.web_page | target_id | 수집 대상 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | app.snapshot | run_id | 공개 실행; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | ops.event_outbox | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| core.product | app.watchlist | product_key_enc | 암호화 참조; 보존·암호화·라이브러리 제약 고려 |
| app.user | app.spring_session | principal_name | principal 참조; 보존·암호화·라이브러리 제약 고려 |
| app.user | ops.access_log | actor_ref | 계정 추적; 보존·암호화·라이브러리 제약 고려 |
| app.user | ops.audit_log | actor_ref | 관리자 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.event_outbox | ops.notification_log | event_id | 이벤트 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.event_outbox | ops.processed_event | event_id | 이벤트 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.product | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.rate_option | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.price_daily | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.index_daily | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.macro_series | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | staging.extended_product | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.crawl_target | ops.task_run | target_id | 수집 대상 추적; 비수집 작업 NULL, 대상 삭제 대신 비활성화 권장 |
| app.user | ops.dq_issue | acted_by | 관리자 조치 추적; 계정 삭제와 독립 보존 |
| ops.pipeline_run | mart.product_return | run_id | 실행 추적; 영구 이력과 운영 로그 보존 차이 |
| ops.pipeline_run | mart.product_metric | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.risk_grade | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.stress_result | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.simulation_result | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.backtest_result | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.simulation_parameter | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.volatility_parameter | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.balance_return_metric | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.youth_return_metric | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |
| ops.pipeline_run | mart.foreign_return_metric | run_id | 실행 추적; 보존·암호화·라이브러리 제약 고려 |

## 설계 결정 및 승인 필요 사항

| ID | 결정/제안 | 검토 및 영향 |
| --- | --- | --- |
| LD-01 | 기존 66개 후보, ENT-067, ENT-068 유지 | 기간별 수익률과 복구 코드 테이블 신설; Should/Could 구현은 일정 및 데이터 확보 조건부 |
| LD-02 | 상품 업무키 VARCHAR(128), 금융회사 코드 VARCHAR(40), 실행/회원/이벤트 ID UUID | 원천 식별자 길이·정규화·UUID 생성 방식 PoC 필요; ID는 애플리케이션에서 생성하는 안 |
| LD-03 | 모든 mart 결과에 as_of, run_id, model_version, code_version | 동일일 재처리 시 포인터가 가리키는 실행 결과만 조회. 공개 실행과 결과 행의 대응을 P01에서 확인. 여러 DAG가 한 상품군 결과를 구성할 경우 공통 publication run_id를 할당하는 안. 기존 결과를 복제/재사용하는 경우에도 공개 실행에 귀속해야 함. SAD 5.2\~5.3의 기준일만 조회하는 규칙 보완 승인 필요 |
| LD-04 | 상품 이력은 product_history에 완전한 속성 스냅샷을 남기고 product는 현재 조회용 | 공개 시점 상품 속성·금리·출처는 해당 공개 실행에 일치해야 한다. 동일일 수정 시 유효기간만으로 구분 불가: core 변경과 공개를 원자적으로 처리하거나 별도 버전 저장 구조 승인 필요. 검증 전 core 현재값을 화면에 노출하지 않음 |
| LD-05 | mart 영구 이력과 파티션 교체 | 월 파티션 교체 시 다른 기준일·상품군·공개 실행 데이터를 포함해 보존. 기존 공개 run을 삭제하지 않음. DAR-007과 SAD의 삭제·재삽입 문구는 팀 확인 |
| LD-06 | staging 테이블별 잠금 + TRUNCATE | 모든 작성·검증·적재 작업이 동일 잠금 규약을 따르는 동안만 안전. DAG 간 전체 실행 잠금 또는 실행별 격리 상세 합의 필요. 잠금 없이 동시 TRUNCATE 금지 |
| LD-07 | 관심상품 암호문 + 회원별 HMAC 중복키 | HMAC 키는 AES 키와 별도, 정규화된 상품키·회원 범위 포함. 키 교체 시 중복 방지 및 전체 재색인 검증. 상품 FK는 논리 참조만 |
| LD-08 | 회원 탈퇴: CASCADE 및 추천 진단 FK SET NULL | 추천 조건 5개와 assessment 연결을 한 트랜잭션에서 제거한 후 탈퇴 처리. 추천 JSON에도 개인 식별 정보·원문·자산 금액이 없어야 함. 세션 principal로 직접 삭제, 복구 코드와 추가 6종 삭제, 접속기록 보존. 익명화 기록의 파기 기준 합의 |
| LD-09 | 원천/운영 추적키 및 이벤트 ID 일부 FK 생략 | raw 1년·웹 90일·아웃박스 7일(안)·ops 1년 이상과 영구 core/mart의 수명 차이. 공개 포인터의 run은 ops 정리에서 보호하거나 별도 영속 식별 계약 필요 |
| LD-10 | 비율 0.0345=3.45%, 통계 NUMERIC(20,8), 가격 NUMERIC(24,8) | 원천 단위·부호·정밀도, 외화 고시 단위, 분위수 단위 및 반올림은 분석 담당과 확정. 금액은 원 단위 BIGINT, 외화 원금 필드가 필요하면 추가 협의 |
| LD-11 | ISA·IRP 공시 및 펀드 조건부 | ISA·IRP 계좌 자체는 core.product 및 추천·등급 경로에서 제외; 전용 조회 API로 공시와 세제혜택 안내, 모델포트폴리오 공시 등급만 별도 표시. 펀드·외화·계좌 공시 확보 경로 및 공시의 행 단위 미확정 |
| LD-12 | Spring Session JDBC 기본 스키마 유지 | 실제 프로젝트 의존 버전의 PostgreSQL SQL과 대조 후 Flyway에 포함; principal은 불변 회원 ID 사용 제안 |
| LD-13 | 추천 목록·가변 원천 값·정책 조건 JSONB | 스키마 계약 및 필수 속성 검증 필요; 검색/정렬이 필요한 필드는 논리 컬럼으로 승격. 임의 문자열 구조 허용 아님 |
| LD-14 | 청년 정책 정보는 상품 조건으로만 저장 | 가입 요건 해당 여부는 요청 입력에서 검증, 실제 나이·소득 값은 청년 정책 기능에서 수집·저장 금지. 진단 연령 문항과 별도 |
| LD-15 | FK·CHECK·기본값은 본 문서에서 제안 | 원천 API 샘플 및 2B 화면 필드 확인 전 최종 확정 아님. 코드값은 공통코드 설계서 v1.0을 따름 |

## 5. 개념 ERD v0.2 변경 계약 (논리 설계)

| 검토 ID | 선택 | 반영 위치 | 관계·속성 및 적용 규칙 |
| --- | --- | --- | --- |
| ERD-13 | B | ENT-049 | 회원의 추천 조건 5개(팀 결정 1번으로 항목 교체); 금액 2개 암호화; 회원 소유 진단을 통해 소유자 확인. 비회원·탈퇴 익명화 기록에는 모두 NULL |
| ERD-12 | A | ENT-048 | survey_version 필수, 설문/배점은 형상 관리 설정 파일, 문구는 리소스 파일. 별도 설문 테이블 없음 |
| ERD-14 | A | ENT-044\~055, 064 | 기존 회원 데이터와 추가 6종 즉시 삭제. 추천 기록은 조건 제거 및 assessment_id NULL, 접속기록 보존 |
| ERD-11 | B | ENT-061 | action=ACCESS_LOG_REVIEW, actor_ref=점검자, occurred_at=점검 시각, target_ref=점검 월 YYYY-MM, reason=결과와 후속 조치(텍스트) |
| ERD-17 | A | ENT-044,053,061 | MEMBER/ADMIN 통합 계정, 관리자 별도 진입·필수 TOTP·허용 IP, 회원 기능 차단 |
| ERD-16 | A | 브라우저 | 최대 3개 상품 키만 저장, 비교 시 공개 데이터 재조회. 서버 저장 테이블/API 없음 |
| ISA·IRP | B | ENT-029\~032,043 | 회사별 공시와 모델포트폴리오 관계 유지; core.product와 연결하지 않음. 별도 조회 API, 계좌 추천 제외 |

### 5.1 회원 추천의 선택성과 소유자 규칙

- 기존 APP_USER → APP_ASSESSMENT (0..1:N), APP_ASSESSMENT → APP_RECOMMENDATION_LOG (0..1:N) 관계 및 PK/FK를 유지한다. 회원 추천은 해당 회원의 진단이 반드시 연결돼야 하며 다른 회원의 진단을 참조할 수 없다. 비회원 추천은 진단과 연결될 수 있으나 조건을 보존하지 않는다.
- assessment_id가 NULL이면 5개 조건 컬럼이 모두 NULL이어야 한다. 진단의 user_id가 NULL인 경우도 동일하다(교차 테이블 조건은 서비스 트랜잭션 검증). 회원도 요청에 실제 포함된 조건만 저장한다. 미입력 NULL과 0, false는 구분한다. 요청 시 받은 금액 및 기간은 유효 범위 검증 후 저장한다. 실제 나이·소득 및 청년 요건 해당 여부(예/아니오 포함)는 추천에 저장하지 않는다. 재추천 시 다시 확인한다. 추가 필터의 재실행 필요성이 확인되면 별도 승인 후 확장한다.
- 조건을 사용한 재추천은 최신 공개 데이터로 다시 계산하는 기능이며, 과거 결과의 정확한 재현은 snapshot_refs, 모델/코드/설문·추천 설정 버전과 과거 입력 및 이력 보존 여부에 좌우된다. 완전 재현을 보장하지 않는다.
- survey_version은 비식별 버전 메타데이터이며 비회원 설문 원문·회원 식별자를 보존하지 않는다. 기존 DAR-003의 최소 기록 범위와 버전 보존 정합성은 팀 검토 대상이다. 기존 audience도 비회원 저장 필요성을 재검토한다.

### 5.2 회원 탈퇴 및 비동기 처리

| 대상 | 처리 |
| --- | --- |
| app.recommendation_log | 먼저 해당 회원 진단을 통해 기록을 찾아 조건 5개를 NULL로 변경; recommendations/excluded_summary 등 재식별 요소 제거; assessment_id 해제. SET NULL만으로 암호문이 삭제되지 않으므로 명시적 갱신 필수 |
| app.spring_session, app.spring_session_attributes | 불변 principal로 회원 세션 삭제, 속성 CASCADE; 인증 무효화 |
| app.consent, app.assessment, app.watchlist | 회원 FK CASCADE 또는 동일 트랜잭션 명시 삭제 |
| app.notification_setting, app.verification_token, app.login_security, app.known_device, app.mail_outbox, ops.notification_log | 추가 6종 회원 FK CASCADE; 실제 추가 6종 명칭은 원본 검토 이미지에 없으므로 개념 ERD v0.2의 해석안 유지 |
| app.recovery_code | 회원 FK CASCADE. 재발급 때는 기존 코드를 지우고 10개를 한 트랜잭션으로 넣음 |
| app.user | 모든 선행 정리 성공 후 삭제, 실패 시 롤백 |
| ops.access_log | 회원 FK 없이 보존 기간 유지; 제한 조회·전용 파기 |
| ops.audit_log / 이벤트 운영 기록 | 개인정보 없는 운영 기록만 기존 정책으로 보존; 회원 관련 예외 통계 추가 금지 |

발송 워커와 탈퇴를 동일한 계정 단위 동시성 규약으로 조정하고 발송 직전 계정 존재 및 수신 동의를 확인한다. 이미 외부 서비스에 인계된 메일은 회수할 수 없으므로 경합 테스트와 발송 경계 정의가 필요하다. 백업 복원 후 삭제 재적용 및 접근 제한은 보안 상세 설계에서 협의한다.

### 5.3 화면·API 연계 및 변경 요청

- CR 후보 1: API-44 조회 유지, 월간 접속기록 점검 등록 API 신설. 조치자는 인증된 관리자에서 서버가 결정하고, 점검 월과 결과·후속 조치 입력을 검증한다. 정정은 새 감사 행으로 추가한다. `ACCESS_LOG_REVIEW`는 공통코드 AUDIT_ACTION의 값이며 별도 테이블 없음.
- CR 후보 2: ISA·IRP 전용 조회 API 신설(유형 파라미터 ISA/IRP). 공개된 세제혜택 계좌 기준의 공시·수수료·수익률·혜택 제공. 공시와 포인터 실행의 대응 방식은 기존 LD-04와 함께 확인; 미공개 공시 노출 금지. 추천 엔진은 계좌 및 모델포트폴리오를 후보로 읽지 않는다. ADR-021 제안 상태 유지.
- 비교함은 브라우저 localStorage(제안)에 공개 상품 키만 저장, 최대 3개 중복 없는 목록; 삭제·판매 종료 상품은 조회 결과 안내. 회원/비회원 같은 방식, 기기 간 동기화 없음. 기존 비교 조회 API 활용(저장 API 없음).
- 관리자 계정은 app.user에 통합; ADMIN은 일반 회원용 추천 기록·관심상품·탈퇴 기능 이용 금지, 관리자 진입 시 역할·TOTP·IP 확인. ADR-020 제안 상태 유지.

### 5.4 검증 계획 및 후속 문서

| ID | 검증 |
| --- | --- |
| V2-01 | 회원 조건 저장·복호화·다른 회원 접근 차단, 비회원 5개 컬럼 NULL |
| V2-02 | 설문 설정 변경 후 version 추적, 설정 변경으로 적합성 필터 우회 불가 |
| V2-03 | 회원 탈퇴 원자적 삭제/익명화, 추가 6종 0건, 세션 폐기, 접속기록 유지, 발송 경합 |
| V2-04 | 월간 점검 입력 검증 및 감사 로그 UPDATE/DELETE 금지 |
| V2-05 | ADMIN 필수 TOTP·허용 IP 및 MEMBER 경로 차단, MEMBER 관리자 경로 차단 |
| V2-06 | 브라우저 비교함 최대 3개, 최신 공개 스냅샷 재조회, 서버 저장 없음 |
| V2-07 | ISA/IRP 전용 조회, 추천 후보 및 일반 상품 목록 미포함, 미공개 값 차단 |
| V2-08 | 복구 코드 동시 사용 시 1건만 성공, 재발급 시 이전 코드 무효, 탈퇴 시 0건, 원문 미저장 |

속성과 키는 테이블 설계서 v0.3, 데이터 명세서 v0.4와 같다. 테이블 설계서 v0.3의 68개 테이블은 PostgreSQL 16에서 오류 없이 만들어졌고, 화면설계서 v0.2와도 대조했다(2026-12-22). 원천 응답 검증은 하지 않았다.

## 변경 이력

- v0.1 (2026-11-30): 기존 66개 후보 기준 속성·식별자·관계·물리 설계 초안 작성.
- v0.2 (2026-12-07): 개념 ERD v0.2 추천안 7건 적용; 66개 엔티티, 신규 속성 6개, 관계 및 삭제·API 정책 수정.

* v0.3 (2026-12-13): 팀 결정 15건 및 4번 사용자 수정안 반영.
* v0.4 (안, 2027-01-01): 테이블 설계서 v0.3에 맞춰 ENT-068과 속성 2개 추가, 확정된 기간·만료 값과 공통코드 이름 반영. 68개 엔티티, 563개 속성. 김순하 작성, 장윤영 확인 전.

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

### 신규·변경 속성 (데이터 명세서 v0.4에 반영됨)

| 엔티티 | 속성 | 자료형 후보 / NULL | 규칙 |
| --- | --- | --- | --- |
| app.recommendation_log | lump_sum_amount_enc | BYTEA / Y | 기존 목표·최소 가입금액 대체, 복호화 원 단위 정수, 음수 금지 |
| app.recommendation_log | purpose_code | VARCHAR(40) / Y | 공통코드 PURPOSE의 값 5개 |
| app.assessment | claim_token_hash | VARCHAR(128) / Y | 고엔트로피 일회용 키 해시, 활성 키 중복 금지 후보 |
| app.assessment | claim_expires_at | TIMESTAMPTZ / Y | 해시 존재 시 필수; 만료 시 해시 폐기 |
| app.assessment | claimed_at | TIMESTAMPTZ / Y | 성공 시 기록, 기존 회원 진단은 NULL |
| ops.dq_issue | acted_by | UUID / Y | 관리자 논리 참조; 조치 시 필수 |
| ops.task_run | target_id | UUID / Y | 수집 대상 논리 참조; 동적 태스크의 실행 식별·유일성 재검토 |
| ops.pipeline_run | alert_sent_at | TIMESTAMPTZ / Y | 실제 발송 성공 시각 |
| ops.pipeline_run | alert_status | VARCHAR(40) / Y | 공통코드 ALERT_STATUS, 알림 대상 아닌 실행 NULL |
| app.recovery_code | 속성 4개 | 2.5 참조 | 해시만 저장, used_at이 NULL일 때만 사용 처리 |
| core.tax_benefit_rule | separate_tax_rate | NUMERIC(20,8) / Y | 0\~1, 1=100% |
| mart.product_return | annualized_after_tax_return | NUMERIC(20,8) / Y | 일시 투자 (1+세후 누적수익률)^(12/개월)-1, 분할 납입은 별도 산식 |

추천 표시값 JSON 키 후보: product_key, score, reason_codes, product_name, risk_grade, after_tax_return, annualized_after_tax_return, loss_probability, return_period_months, period_basis, simulation_period_months, as_of. 실제 JSON 계약은 데이터 명세서 5.1 승인 후 확정. 기존 JSON 필드명과 호환성을 유지하도록 구현 전 대조한다.

검증 추가: 기간별 중복·결측·스냅샷 일치; 청년 여부 미저장; 과거 추천 표시값 불변; 이어 저장 토큰 만료·재사용·동시 사용 거부; 관리자 조치와 감사 로그 일치; 대상별 실패 및 소요 시간 추적; 발송 10분 검증; 동의·설정 원자성; ko 기본값 및 연령 확인 기록. 실제 DB와 Mermaid 렌더링은 미실행.

## 다음 개정 후보

2B가 요청했지만 아직 합의하지 않아 그림에 넣지 않았다. 까닭은 상세설계서 7.3에 있다.

| 요청 | 바뀌는 곳 | 필요한 때 |
| --- | --- | --- |
| A-3 ETF 과세 구분 | core에 과세 구분 속성 1개 추가 | 1단계 |
| A-1 시험 수집 결과 | ops.reprocess_request에 target_id, result_detail 추가 | 3단계 |
| A-12 ISA 가입 자격 | core.tax_benefit_rule에 eligibility_type을 더하고 기본 키에 포함 | 4단계 |
