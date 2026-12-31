import { afterEach, describe, expect, it, vi } from 'vitest'
import {
  DEFAULT_SHIFT,
  formatDuration,
  formatTime,
  fromLocalTime,
  loadSavedShift,
  loadShift,
  saveShift,
  secondsUntilFreedom,
  toLocalTime,
  type Shift,
} from './shift.ts'

const time = (hour: number, minute = 0) => hour * 60 + minute

// 2026-12-24는 목요일
const THU = '2026-12-24'
const FRI = '2026-12-25'
const SAT = '2026-12-26'
const SUN = '2026-12-27'
const MON = '2026-12-28'

const timeLeft = (shift: Shift, date: string, clock: string) =>
  formatDuration(secondsUntilFreedom(new Date(`${date}T${clock}`), shift))

describe('낮 근무의 남은 시간', () => {
  const nineToFive: Shift = { start: time(9), end: time(17) }

  it('퇴근 시각까지 남은 시간을 센다', () => {
    expect(timeLeft(nineToFive, THU, '15:12:28')).toBe('1:47:32')
  })

  it('출근 전에도 오늘 퇴근 시각까지 센다', () => {
    expect(timeLeft(nineToFive, THU, '08:00:00')).toBe('9:00:00')
  })

  it('퇴근 시각이 되면 0이다', () => {
    expect(timeLeft(nineToFive, THU, '16:59:59')).toBe('0:00:01')
    expect(timeLeft(nineToFive, THU, '17:00:00')).toBe('0:00:00')
  })

  it('새벽 4시 전까지는 전날 근무로 보고, 4시부터 새 근무일을 센다', () => {
    expect(timeLeft(nineToFive, THU, '03:59:59')).toBe('0:00:00')
    expect(timeLeft(nineToFive, THU, '04:00:00')).toBe('13:00:00')
  })

  it('새벽 4시 전에 출근하면 출근 시각부터 새 근무일을 센다', () => {
    const threeToEleven: Shift = { start: time(3), end: time(11) }

    expect(timeLeft(threeToEleven, THU, '02:59:59')).toBe('0:00:00')
    expect(timeLeft(threeToEleven, THU, '03:00:00')).toBe('8:00:00')
  })

  it('주말은 쉬는 날이라 0이다', () => {
    expect(timeLeft(nineToFive, SAT, '12:00:00')).toBe('0:00:00')
    expect(timeLeft(nineToFive, SUN, '12:00:00')).toBe('0:00:00')
  })

  it('월요일 새벽 4시 전은 아직 일요일이라 0이다', () => {
    expect(timeLeft(nineToFive, MON, '03:59:59')).toBe('0:00:00')
    expect(timeLeft(nineToFive, MON, '04:00:00')).toBe('13:00:00')
  })
})

// 야간 근무의 근무일 규칙이 정해지면 이 묶음도 함께 고친다.
describe('야간 근무의 남은 시간 (임시 규칙)', () => {
  const tenToSix: Shift = { start: time(22), end: time(6) }

  it('출근하면 다음 날 퇴근 시각까지 센다', () => {
    expect(timeLeft(tenToSix, THU, '22:00:00')).toBe('8:00:00')
    expect(timeLeft(tenToSix, FRI, '05:00:00')).toBe('1:00:00')
  })

  it('퇴근한 뒤부터 다음 출근 전까지는 0이다', () => {
    expect(timeLeft(tenToSix, THU, '06:00:00')).toBe('0:00:00')
    expect(timeLeft(tenToSix, THU, '21:59:59')).toBe('0:00:00')
  })

  it('금요일 밤에 출근했으면 토요일 아침까지 센다', () => {
    expect(timeLeft(tenToSix, SAT, '01:00:00')).toBe('5:00:00')
  })

  it('일요일 밤은 쉬는 날이라 월요일 새벽에도 0이다', () => {
    expect(timeLeft(tenToSix, SUN, '23:00:00')).toBe('0:00:00')
    expect(timeLeft(tenToSix, MON, '01:00:00')).toBe('0:00:00')
  })
})

describe('출퇴근 시각 저장', () => {
  const STORAGE_KEY = 'punchout.shift'

  const stubStorage = (initial: string | null) => {
    const saved = new Map([[STORAGE_KEY, initial]])
    vi.stubGlobal('localStorage', {
      getItem: (key: string) => saved.get(key) ?? null,
      setItem: (key: string, value: string) => {
        saved.set(key, value)
      },
    })
  }

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('저장한 시각을 그대로 불러온다', () => {
    stubStorage(null)
    const shift: Shift = { start: time(10), end: time(18, 30) }

    saveShift(shift)

    expect(loadShift()).toEqual(shift)
  })

  // 키 이름이나 형식이 바뀌면 사용자가 저장해 둔 값을 잃는다.
  it('예전에 저장해 둔 시각을 계속 불러온다', () => {
    stubStorage('{"start":600,"end":1110}')

    expect(loadSavedShift()).toEqual({ start: time(10), end: time(18, 30) })
  })

  it.each([
    ['저장한 적이 없음', null],
    ['JSON이 아님', '{bad'],
    ['출근과 퇴근이 같음', '{"start":540,"end":540}'],
    ['고를 수 없는 시각', '{"start":545,"end":1020}'],
    ['퇴근 시각이 없음', '{"start":540}'],
  ])('쓸 수 없는 값이면 기본값을 쓴다: %s', (_reason, saved) => {
    stubStorage(saved)

    expect(loadShift()).toEqual(DEFAULT_SHIFT)
    expect(loadSavedShift()).toBeNull()
  })
})

describe('서버와 주고받는 시각', () => {
  it.each([
    [time(0), '00:00'],
    [time(9), '09:00'],
    [time(17, 30), '17:30'],
  ])('%i분과 %s를 서로 바꾼다', (minutes, localTime) => {
    expect(toLocalTime(minutes)).toBe(localTime)
    expect(fromLocalTime(localTime)).toBe(minutes)
  })
})

describe('시각 표시', () => {
  it.each([
    [time(0), '12:00 AM'],
    [time(9), '9:00 AM'],
    [time(12), '12:00 PM'],
    [time(17, 30), '5:30 PM'],
  ])('%i분을 12시간제로 적는다: %s', (minutes, expected) => {
    expect(formatTime(minutes)).toBe(expected)
  })
})
