rootProject.name = "fc"

include(
    "fc-common",
    // 계산 모듈
    "fc-sim", "fc-recommend", "fc-narrative",
    // 업무 모듈
    "fc-catalog", "fc-member", "fc-notify", "fc-ops",
    // 실행 모듈
    "fc-api",
)
