/** 출퇴근 시각. 자정부터 지난 분으로 나타낸다. 퇴근이 출근보다 이르면 다음 날 퇴근한다. */
export type Shift = {
  start: number
  end: number
}

export const DEFAULT_SHIFT: Shift = { start: 9 * 60, end: 17 * 60 }

const TIME_STEP = 30
const MINUTES_PER_DAY = 24 * 60

/** 새벽 4시 전까지는 전날 근무로 본다. */
const WORK_DATE_CUTOFF = 4 * 60

const STORAGE_KEY = 'punchout.shift'

export const TIME_OPTIONS = Array.from(
  { length: MINUTES_PER_DAY / TIME_STEP },
  (_, index) => index * TIME_STEP,
)

export function loadShift(): Shift {
  return loadSavedShift() ?? DEFAULT_SHIFT
}

/** 이 브라우저에 저장한 적이 없으면 null이다. */
export function loadSavedShift(): Shift | null {
  try {
    const saved: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? 'null')
    return isShift(saved) ? saved : null
  } catch {
    return null
  }
}

export function saveShift(shift: Shift) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(shift))
}

/**
 * 퇴근까지 남은 초. 이미 퇴근 시각이 지났거나 쉬는 날이면 0이다.
 * 야간 근무는 근무일 규칙이 정해지지 않아, 근무 중일 때만 남은 시간을 센다.
 */
export function secondsUntilFreedom(now: Date, { start, end }: Shift): number {
  const minutes = now.getHours() * 60 + now.getMinutes()
  const overnight = end < start

  const workDateChangesAt = overnight ? end : Math.min(WORK_DATE_CUTOFF, start)
  const belongsToYesterday = minutes < workDateChangesAt
  const workDate = addDays(now, belongsToYesterday ? -1 : 0)

  if (isWeekend(workDate)) return 0
  if (overnight && !belongsToYesterday && minutes < start) return 0

  const freedom = addDays(workDate, overnight ? 1 : 0)
  freedom.setHours(0, end)

  return Math.max(0, Math.ceil((freedom.getTime() - now.getTime()) / 1000))
}

export function formatTime(minutes: number): string {
  const hour = Math.floor(minutes / 60)
  const minute = String(minutes % 60).padStart(2, '0')
  return `${hour % 12 || 12}:${minute} ${hour < 12 ? 'AM' : 'PM'}`
}

/** 서버와 주고받는 형식. 540 → 09:00 */
export function toLocalTime(minutes: number): string {
  const pad = (value: number) => String(value).padStart(2, '0')
  return `${pad(Math.floor(minutes / 60))}:${pad(minutes % 60)}`
}

/** 09:00 → 540 */
export function fromLocalTime(time: string): number {
  const [hour, minute] = time.split(':').map(Number)
  return hour * 60 + minute
}

/** 1:47:32 */
export function formatDuration(seconds: number): string {
  const pad = (value: number) => String(value).padStart(2, '0')
  const hours = Math.floor(seconds / 3600)
  return `${hours}:${pad(Math.floor((seconds % 3600) / 60))}:${pad(seconds % 60)}`
}

function isShift(value: unknown): value is Shift {
  if (typeof value !== 'object' || value === null) return false
  const { start, end } = value as Partial<Shift>
  return isTimeOption(start) && isTimeOption(end) && start !== end
}

function isTimeOption(value: unknown): boolean {
  return TIME_OPTIONS.includes(value as number)
}

function isWeekend(date: Date): boolean {
  return date.getDay() === 0 || date.getDay() === 6
}

/** 날짜만 옮기고 시각은 자정으로 맞춘다. */
function addDays(date: Date, days: number): Date {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate() + days)
}
