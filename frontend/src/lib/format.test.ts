import { expect, test } from 'vitest'
import { formatDate, formatRatio, formatWon } from './format.ts'

test('금액은 천 단위 쉼표와 원', () => {
  expect(formatWon(1234567)).toBe('1,234,567원')
  expect(formatWon(0)).toBe('0원')
})

test('비율은 소수 2자리 퍼센트, 없는 값은 —', () => {
  expect(formatRatio(0.0345)).toBe('3.45%')
  expect(formatRatio(0.03)).toBe('3.00%')
  expect(formatRatio(-0.1234)).toBe('-12.34%')
  expect(formatRatio(null)).toBe('—')
})

test('날짜는 점으로 구분', () => {
  expect(formatDate('2026-12-24')).toBe('2026.12.24')
})
