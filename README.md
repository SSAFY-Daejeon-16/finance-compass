# 금융나침반

예금부터 주식·ETF까지 **수익률과 위험을 같은 기준으로 비교**하고, 사용자의 투자성향에 맞는 상품만 쉽게 알려주는 반응형 웹 서비스입니다.

> **상태**: 개발 0단계(함께 만드는 바탕)입니다. 설계 문서 17개를 마쳤고, 저장소 틀과 개발 환경 초안이 있습니다. 할 일과 담당은 [기능별 개발 분담표](<docs/5_개발/02_기능별 개발 분담표.md>)에 있습니다.
>
> **고지**: 2인 팀의 비상업 포트폴리오 프로젝트입니다. 정보 제공과 비교만 하며, 투자를 권유하거나 상품 가입을 중개하지 않습니다. 과거 데이터는 미래 수익을 보장하지 않습니다.

## 왜 만드나

| 문제 | 해결 방향 |
| --- | --- |
| 은행 상품은 금리로, 투자상품은 과거 수익률로 표시되어 위험을 반영한 비교가 어렵다 | 모든 상품을 세후 수익률과 1~6등급 공통 위험등급으로 환산해 한 화면에서 비교 |
| 고령층·청년층·장애인의 금융이해력과 디지털 접근성 격차 | 같은 분석 결과를 일반·시니어·금융초보·시청각장애인 4개 버전으로 제공 |
| 성향에 맞지 않는 고위험 상품 가입(불완전판매) | 판매사와 무관한 중립 분석, 성향을 넘는 상품은 추천에서 제외하고 경고 |

## 주요 기능 (MVP)

- **상품 비교**: 예금·적금·연금저축, 수시입출금(파킹통장 포함)·청년 정책상품·외화예금, 국내 상장 주식·ETF의 세후·연환산·실질 수익률, 변동성, 최대낙폭(MDD), VaR·CVaR, 샤프지수, 1~6등급 공통 위험등급
- **투자성향 진단과 추천**: 금융투자협회 표준투자권유준칙을 참고한 5단계 성향 진단, 적합성 필터 → 조건 필터 → 점수 정렬 → 다양화 순서의 추천, 추천 이유와 주의사항 제공
- **리스크 모델**: EWMA·GARCH(1,1) 변동성 예측, 역사적·가상 스트레스 테스트, 몬테카를로 원금 손실 확률(분산 감소 기법 포함), 분기 VaR 백테스팅, 레버리지·인버스 상품 경고
- **세제혜택 계좌 안내**: ISA·IRP의 금융회사별 수수료·수익률 비교와 세제혜택 설명 (계좌 자체는 추천하지 않음)
- **4개 버전**: 글씨 크기, 대비, 정보량, 문체만 다르고 수치는 같습니다. 웹 접근성(KWCAG 2.2) 준수
- **회원 기능**: 비회원도 진단·추천을 모두 이용할 수 있고, 회원은 관심상품 저장과 진단 기록, 관심상품 변동 알림을 받습니다

## 지키는 원칙

- 적합성 필터는 어떤 설정으로도 끌 수 없는 절대 조건입니다. 후보를 만들 때 한 번, 응답 직전에 한 번 더 검사합니다.
- 개별 주식은 분석 정보만 제공하고 추천하지 않습니다. 가입 링크와 수수료 수취 기능을 두지 않습니다.
- 지표를 계산하는 분석 코드는 화면 버전과 회원 정보를 모릅니다.
- 모든 분석 화면에 데이터 기준일과 고지문을 표시합니다.
- 장애 여부, 주민등록번호, 계좌번호, 외국인등록번호는 수집하지 않습니다.

## 아키텍처

```mermaid
flowchart LR
    SRC["공공 API·은행 홈페이지"] -->|수집| AF["Python 파이프라인<br/>Airflow DAG"]
    AF -->|하루치 계산| NP["NumPy"]
    AF -->|여러 기준일 계산| SP["Spark"]
    AF -->|기준일 단위 적재·검증·공개| DB[("PostgreSQL<br/>raw·staging·core·mart·app·ops")]
    DB -->|트랜잭셔널 아웃박스| KF["Kafka"]
    KF -->|캐시 무효화·관심상품 알림| API["Java API 서버<br/>Spring Boot"]
    DB -->|공개된 스냅샷만 조회| API
    WEB["React 화면"] -->|리버스 프록시, 같은 도메인| API
```

- **두 갈래 구조**: 외부 호출과 무거운 계산은 Python 파이프라인이, 사용자 요청과 보안은 Java API 서버가 맡습니다. 두 갈래는 서로의 코드를 호출하지 않고 **DB 스키마, Kafka 이벤트, 공통 설정 파일, 공통 테스트 벡터** 네 가지로만 맞물립니다.
- **검증 후 공개**: 파이프라인은 기준일 단위로 수집 → 표준화 → 검증 → 적재 → 계산 → 공개를 진행합니다. 화면은 상품군별 공개 포인터가 가리키는 스냅샷만 읽습니다. 모든 작업은 기준일을 인자로 받고 다시 실행해도 결과가 같습니다.
- **Kafka·Spark는 하루 공개 경로 밖에** 둡니다. 둘이 멈춰도 공개와 조회는 계속됩니다.
- 아키텍처 규칙은 CI에서 자동 검사(적합도 함수 FF-01~21)로 지킵니다.

## 기술 스택

아래 기술은 모두 팀 합의로 채택한 ADR을 따릅니다 (ADR-002~017, 2026-11-19~20). 버전은 ADR-010에서 정했고, 2027-01-01에 Spring Boot 4.1.4, PostgreSQL 18, Airflow 3.4.1, Kafka 4.4.0, Spark 4.3.0으로 고정했습니다.

| 영역 | 기술 | 근거 ADR |
| --- | --- | --- |
| API 서버 | Java 25 LTS + Spring Boot 4.1 (Spring Security, Spring Session JDBC, Flyway) | ADR-012, ADR-010 |
| 데이터 파이프라인·분석 | Python 3.13 (NumPy, SciPy, arch 등) | ADR-012, ADR-010 |
| 배치 오케스트레이션 | Apache Airflow 3.4 | ADR-014 |
| 이벤트 | Apache Kafka 4.4 (KRaft) + 트랜잭셔널 아웃박스 | ADR-016 |
| 여러 기준일 계산 | Apache Spark 4.3 (PySpark) | ADR-017 |
| 데이터베이스 | PostgreSQL 18 | ADR-002 |
| 화면 | React + TypeScript, Vite로 빌드한 단일 페이지 앱 | ADR-003, ADR-004 |
| 웹 수집 | httpx, BeautifulSoup, Playwright for Python, pdfplumber. 원본은 파일 볼륨에 저장 | ADR-012, ADR-008 |
| 캐시·요청 수 제한 | Redis 없이 ETag + 서버 메모리 캐시(Caffeine), Bucket4j | ADR-009 |
| 실행 단위 | API 서버와 파이프라인을 별도 컨테이너로 두고 서로 호출하지 않음 | ADR-005 |
| 제외·보류 | Hadoop(확장 단계), Elasticsearch(조건부), Flink(사용 안 함) | ADR-015 |

## 배포

| 단계 | 방식 | 근거 ADR |
| --- | --- | --- |
| 개발 중 | 전체 구성을 로컬 Docker Compose로 실행. proxy·api·db·Airflow가 기본이고 Kafka·Spark는 필요할 때 켬 | ADR-006 |
| 개발 완료 후 | 같은 Compose 구성으로 AWS Free Plan(1순위) 또는 Oracle Cloud Always Free(2순위)에 배포. 서버 수와 사양은 배치 성능 PoC로 결정 | ADR-006 |
| DB 운영 | Docker 컨테이너로 시작(암호화 일일 백업), 추후 클라우드 관리형으로 전환 | ADR-007 |

## 저장소 구조

```text
finance-compass/
├── backend/      # Java API 서버 (Gradle 모듈 9개: fc-common, fc-sim, fc-recommend,
│                 #   fc-narrative, fc-catalog, fc-member, fc-notify, fc-ops, fc-api)
├── pipeline/     # Python 파이프라인 (fc_common, fc_analytics, fc_collect, fc_pipeline,
│                 #   fc_events, fc_spark_jobs, dags)
├── frontend/     # React 화면
├── db/           # DB 계정 초기화(init)와 Flyway 마이그레이션(migration)
├── proxy/        # 리버스 프록시 (Nginx). 화면 정적 파일과 /api
├── compose.yaml  # 로컬 전체 구성
├── docs/         # 기획·요구사항·설계 문서
└── .claude/      # 개발 보조 설정 (ADR 작성·검토 스킬)
```

## 개발 환경

### 필요한 도구

| 도구 | 버전 | 쓰는 곳 |
| --- | --- | --- |
| Docker Desktop | Compose v2 이상 | 전체 실행 |
| JDK (Eclipse Temurin) | 25 | backend |
| Node.js | 24 | frontend |
| uv | 0.13 이상 | pipeline (Python 3.13은 uv가 받음) |

Gradle은 따로 설치하지 않고 `backend/gradlew`를 씁니다.

### 전체를 한 번에 띄우기

```sh
cp .env.example .env      # 처음 한 번
docker compose up -d --build
```

| 주소 | 내용 |
| --- | --- |
| http://localhost:8000 | 화면 (프록시 뒤) |
| http://localhost:8080/actuator/health | API 서버 상태 |
| http://localhost:8081 | Airflow. 계정은 `admin`, 비밀번호는 아래 명령으로 확인 |
| localhost:5432 | PostgreSQL. DB `fincompass`, 계정 `fc_migrator`·`fc_api`·`fc_batch` |

```sh
docker compose exec airflow cat /opt/airflow/simple_auth_manager_passwords.json.generated
docker compose --profile kafka up -d     # Kafka까지 (localhost:9092)
docker compose --profile spark up -d     # Spark까지 (화면 localhost:8082)
docker compose down                      # 끄기. DB까지 지우려면 -v
```

DB 구조를 바꾸면 `db/migration/`에 `V2__설명.sql`처럼 새 파일을 더합니다. 이미 병합된 파일은 고치지 않습니다.

### 하나씩 띄워 개발하기

DB만 Compose로 띄우고 나머지는 직접 실행합니다.

```sh
docker compose up -d db migrate

cd backend && ./gradlew :fc-api:bootRun     # http://localhost:8080
cd frontend && npm install && npm run dev # http://localhost:5173, /api는 8080으로 넘김
cd pipeline && uv sync
```

### PR을 올리기 전에

| 위치 | 명령 |
| --- | --- |
| frontend | `npm run lint && npm test && npm run build` |
| backend | `./gradlew build` |
| pipeline | `uv run pytest && uv run mypy && uv run lint-imports` |

같은 검사가 PR마다 GitHub Actions에서 돕니다.

### 브랜치와 PR

- `dev`에서 개발합니다. 기능 브랜치를 `dev`에서 만들고, PR도 `dev`로 올립니다.
- `master`에는 단계가 끝날 때 `dev`에서 PR로 병합합니다.
- `master`와 `dev`에는 직접 푸시하지 않습니다.
- 브랜치 이름은 `종류/할일번호-짧은설명`입니다. 예: `feat/A1-F2-search-filter`, `fix/B1-D3-split-adjust`, `docs/adr-029`
- 종류는 `feat`(기능), `fix`(버그), `docs`(문서), `chore`(설정·빌드)입니다.
- 할 일 번호는 분담표의 번호이고 GitHub 이슈 제목으로도 씁니다.
- PR은 상대가 읽고 승인한 뒤 병합합니다. CI가 실패하면 병합하지 않습니다.
- DB 구조(`db/`)와 공통 설정 파일은 누가 바꾸든 먼저 알립니다.

## 문서

전체 목록과 읽는 순서는 [문서 안내](<docs/00_문서 안내.md>)에 있습니다.

| 문서 | 언제 보나 |
| --- | --- |
| [상세설계서](<docs/5_개발/01_상세설계서 v0.1.md>) | 코드를 짤 때. API, 클래스, 배치, 산식, 보안, 시험 |
| [기능별 개발 분담표](<docs/5_개발/02_기능별 개발 분담표.md>) | 다음에 할 일과 담당, 끝난 기준 |
| [테이블 설계서](<docs/3_데이터/01_테이블 설계서 v0.3.md>) | DB를 만들 때 |
| [화면설계서](<docs/4_화면/01_화면설계서 v0.2.md>) | 화면을 만들 때 |
| [아키텍처 설계서](<docs/2_아키텍처/01_아키텍처 설계서 v0.2.md>) | 시스템 구성과 모듈 경계 |
| [아키텍처 결정 기록](<docs/2_아키텍처/02_아키텍처 결정 기록 ADR.md>) | 그 기술을 고른 까닭 |
| [요구사항 명세서](<docs/1_요구사항/01_요구사항 명세서 SRS v0.5.md>) | 기능의 범위와 기준 |

`docs/`의 md가 정본입니다. 설계와 다르게 만들었으면 같은 PR에서 문서를 고칩니다.

## 개발 방식

- **단계**: 착수 → 아키텍처 설계 → 데이터 설계(2A)·화면 설계(2B) → 인터페이스 설계 → 상세 설계 → 검토·기준선 순서로 진행하고, 단계마다 대응하는 시험을 미리 정의합니다(V-모델). 구현은 2주 스프린트로 반복합니다.
- **결정 기록**: 아키텍처 결정은 ADR로 남깁니다. 새 ADR은 "제안"으로 시작해 팀 합의로 "채택"하고, 결정을 바꿀 때는 기존 ADR을 고치지 않고 새 ADR로 대체합니다.
- **품질 기준**: 지표 계산값은 기준 데이터셋과 0.01%p 이내, 성향보다 위험한 상품 추천 0건(성향 5개 × 위험등급 6개, 30개 조합 전수 테스트), 추천 API p95 2초 이내, 자동 접근성 검사 오류 0건.

## 데이터 출처

| 데이터 | 출처 | 이용 조건 |
| --- | --- | --- |
| 예금·적금·연금저축 | 금융감독원 금융상품통합비교공시 오픈 API | 무료 인증키 |
| 주식·ETF 일별 시세 | 공공데이터포털 (금융위원회 주식·증권상품 시세정보) | 공공누리 제4유형: 출처 표시, **상업적 이용 금지**, 변경 금지 |
| 기준금리·물가·국고채 금리 | 한국은행 경제통계시스템(ECOS) Open API | 인증키 |
| 은행 상품 상세 | 은행 홈페이지 | robots.txt와 이용약관 준수, 요청 속도 제한, 차단 우회 금지 |
| 수시입출금·청년 정책상품·외화예금 금리 | 은행연합회·저축은행중앙회 소비자포털 | 은행 홈페이지와 같음 (이용 조건 확인 중) |
| ISA·IRP 수수료·수익률 | 금융투자협회 ISA 다모아, 통합연금포털 | 은행 홈페이지와 같음 (이용 조건 확인 중) |

공공누리 제4유형 데이터 때문에 이 프로젝트는 비상업 MVP로만 운영합니다. 상업 서비스로 바꾸려면 유료 데이터로 교체하고 법률 검토를 거쳐야 합니다.

## 팀

| 이름 | 역할 |
| --- | --- |
| 김순하 | 예금·적금, 진단과 추천, 은행 홈페이지 수집, 확대 상품, 첫 화면과 버전 마무리 |
| 장윤영 | 주식·ETF 위험 분석, 시뮬레이션, 회원과 로그인, 관심상품과 알림, 미리 계산해 보기 |

## 라이선스

프로젝트 라이선스는 아직 정하지 않았습니다.

`.claude/skills/adr/references/`의 참고 자료는 [architecture-decision-record](https://github.com/architecture-decision-record/architecture-decision-record) 저장소에서 가져온 것으로, 원저작물의 라이선스(CC BY-NC-SA 4.0 등)를 따릅니다. 자세한 내용은 `.claude/skills/adr/SOURCE.md`를 봅니다.
