import { afterEach, describe, expect, it, vi } from 'vitest'
import { signup, type SignupForm } from './signup.ts'
import { timeZoneOptions } from './signupOptions.ts'

const form: SignupForm = {
  nickname: 'jake.exe',
  shift: { start: 9 * 60, end: 17 * 60 + 30 },
  timeZone: 'America/New_York',
  industry: 'finance',
  city: null,
}

describe('가입 요청', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('시각은 HH:mm으로, 고르지 않은 값은 null로 보낸다', async () => {
    const fetchMock = vi.fn(async (_url: string, _init: RequestInit) => new Response())
    vi.stubGlobal('fetch', fetchMock)

    await signup(form)

    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/auth/signup')
    expect(init.method).toBe('POST')
    expect(new Headers(init.headers).get('Content-Type')).toBe('application/json')
    expect(JSON.parse(init.body as string)).toEqual({
      nickname: 'jake.exe',
      workStart: '09:00',
      workEnd: '17:30',
      timeZone: 'America/New_York',
      industry: 'finance',
      city: null,
    })
  })

  it.each([
    [200, 'completed'],
    [401, 'expired'],
    [400, 'failed'],
    [500, 'failed'],
  ])('응답이 %i이면 %s로 본다', async (status, expected) => {
    vi.stubGlobal('fetch', async () => new Response(null, { status }))

    expect(await signup(form)).toBe(expected)
  })

  it.each([
    ['ALREADY_SIGNED_UP', 'alreadySignedUp'],
    ['DUPLICATE_NICKNAME', 'nicknameTaken'],
    ['SOMETHING_NEW', 'failed'],
  ])('409이고 오류 코드가 %s이면 %s로 본다', async (code, expected) => {
    vi.stubGlobal('fetch', async () => Response.json({ code }, { status: 409 }))

    expect(await signup(form)).toBe(expected)
  })

  it('서버에 연결하지 못하면 failed로 본다', async () => {
    vi.stubGlobal('fetch', async () => {
      throw new TypeError('Failed to fetch')
    })

    expect(await signup(form)).toBe('failed')
  })
})

describe('시간대 목록', () => {
  it('목록에 없는 브라우저 시간대는 맨 앞에 넣는다', () => {
    expect(timeZoneOptions('America/Detroit')[0].value).toBe('America/Detroit')
  })

  it('이미 있는 시간대는 두 번 넣지 않는다', () => {
    const zones = timeZoneOptions('America/Chicago').map(({ value }) => value)

    expect(zones.filter((zone) => zone === 'America/Chicago')).toHaveLength(1)
  })
})
