// 금액·비율·날짜는 이 파일로만 표시한다 (상세설계서 3.1). 다른 곳의 toFixed, toLocaleString은 린트가 막는다.

// 수익률 표시 자릿수. 팀 결정 전 임시 값이다 (상세설계서 3.5).
export const RATIO_DIGITS = 2

const won = new Intl.NumberFormat('ko-KR')
const percent = new Intl.NumberFormat('ko-KR', {
  style: 'percent',
  minimumFractionDigits: RATIO_DIGITS,
  maximumFractionDigits: RATIO_DIGITS,
})

/** 원 단위 정수 → "1,234,567원" */
export function formatWon(amount: number): string {
  return `${won.format(amount)}원`
}

/** 소수 비율 → "3.45%". 값이 없으면 "—" (API는 계산하지 않은 값을 null로 준다) */
export function formatRatio(ratio: number | null): string {
  return ratio === null ? '—' : percent.format(ratio)
}

/** "2026-12-24" → "2026.12.24" */
export function formatDate(isoDate: string): string {
  return isoDate.replaceAll('-', '.')
}
