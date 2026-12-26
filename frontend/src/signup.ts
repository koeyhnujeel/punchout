import type { Shift } from './shift.ts'

export type SignupForm = {
  shift: Shift
  timeZone: string
  /** null이면 Prefer not to say */
  industry: string | null
  city: string | null
}

/** expired: 로그인한 지 오래돼 가입 정보가 사라졌으니 다시 로그인해야 한다. */
export type SignupResult = 'completed' | 'expired' | 'failed'

export async function signup({ shift, timeZone, industry, city }: SignupForm): Promise<SignupResult> {
  try {
    const response = await fetch('/api/auth/signup', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        workStart: toLocalTime(shift.start),
        workEnd: toLocalTime(shift.end),
        timeZone,
        industry,
        city,
      }),
    })

    if (response.ok) return 'completed'
    return response.status === 401 ? 'expired' : 'failed'
  } catch {
    return 'failed'
  }
}

/** 540 → 09:00 */
function toLocalTime(minutes: number): string {
  const pad = (value: number) => String(value).padStart(2, '0')
  return `${pad(Math.floor(minutes / 60))}:${pad(minutes % 60)}`
}
