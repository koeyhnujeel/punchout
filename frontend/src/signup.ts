import { toLocalTime, type Shift } from './shift.ts'

export type SignupForm = {
  shift: Shift
  timeZone: string
  /** null이면 Prefer not to say */
  industry: string | null
  city: string | null
}

/**
 * expired: 로그인한 지 오래돼 가입 정보가 사라졌으니 다시 로그인해야 한다.
 * alreadySignedUp: 다른 기기에서 먼저 가입했으니 로그인하면 된다.
 */
export type SignupResult = 'completed' | 'expired' | 'alreadySignedUp' | 'failed'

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
    if (response.status === 401) return 'expired'
    if (response.status === 409) return 'alreadySignedUp'
    return 'failed'
  } catch {
    return 'failed'
  }
}
