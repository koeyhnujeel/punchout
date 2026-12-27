import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { logout, refreshSession } from './session.ts'

const memberResponse = () =>
  Response.json({
    accessToken: 'access-token',
    user: {
      nickname: 'NappingPenguin1234',
      workStart: '09:00',
      workEnd: '17:30',
      timeZone: 'America/New_York',
    },
  })

/** Fake: 브라우저처럼 앞선 작업이 끝나야 다음 작업을 시작한다. */
const fakeLocks = () => {
  let last: Promise<unknown> = Promise.resolve()
  return {
    request: (_name: string, task: () => Promise<unknown>) => {
      const result = last.then(task)
      last = result
      return result
    },
  }
}

describe('로그인 상태 확인', () => {
  beforeEach(() => {
    vi.stubGlobal('navigator', { locks: fakeLocks() })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('재발급에 성공하면 회원으로 보고 토큰과 회원 정보를 알려준다', async () => {
    const fetchMock = vi.fn(async (_url: string, _init: RequestInit) => memberResponse())
    vi.stubGlobal('fetch', fetchMock)

    expect(await refreshSession()).toEqual({
      status: 'member',
      accessToken: 'access-token',
      nickname: 'NappingPenguin1234',
      shift: { start: 9 * 60, end: 17 * 60 + 30 },
    })
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/auth/refresh',
      expect.objectContaining({ method: 'POST' }),
    )
  })

  it.each([401, 500])('응답이 %i이면 게스트로 본다', async (status) => {
    vi.stubGlobal('fetch', async () => new Response(null, { status }))

    expect(await refreshSession()).toEqual({ status: 'guest' })
  })

  it('서버에 연결하지 못하면 게스트로 본다', async () => {
    vi.stubGlobal('fetch', async () => {
      throw new TypeError('Failed to fetch')
    })

    expect(await refreshSession()).toEqual({ status: 'guest' })
  })

  it('앞선 재발급이 끝날 때까지 다음 재발급을 보내지 않는다', async () => {
    const responses: Array<(response: Response) => void> = []
    const fetchMock = vi.fn(() => new Promise<Response>((resolve) => responses.push(resolve)))
    vi.stubGlobal('fetch', fetchMock)

    const first = refreshSession()
    const second = refreshSession()
    await vi.waitFor(() => expect(fetchMock).toHaveBeenCalled())
    await new Promise((resolve) => setTimeout(resolve))
    expect(fetchMock).toHaveBeenCalledTimes(1)

    responses[0](memberResponse())
    await first
    await vi.waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(2))
    responses[1](memberResponse())
    await second
  })

  it('잠금을 쓸 수 없는 브라우저에서도 재발급한다', async () => {
    vi.stubGlobal('navigator', {})
    vi.stubGlobal('fetch', async () => memberResponse())

    expect(await refreshSession()).toMatchObject({ status: 'member' })
  })
})

describe('로그아웃', () => {
  beforeEach(() => {
    vi.stubGlobal('navigator', { locks: fakeLocks() })
  })

  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it.each([
    [204, true],
    [500, false],
  ])('응답이 %i이면 성공 여부는 %s이다', async (status, expected) => {
    const fetchMock = vi.fn(async (_url: string, _init: RequestInit) => new Response(null, { status }))
    vi.stubGlobal('fetch', fetchMock)

    expect(await logout()).toBe(expected)
    expect(fetchMock).toHaveBeenCalledWith(
      '/api/auth/logout',
      expect.objectContaining({ method: 'POST' }),
    )
  })

  it('서버에 연결하지 못하면 아직 로그인된 것으로 본다', async () => {
    vi.stubGlobal('fetch', async () => {
      throw new TypeError('Failed to fetch')
    })

    expect(await logout()).toBe(false)
  })

  it('다른 탭의 재발급이 끝난 뒤에 로그아웃한다', async () => {
    const finished: string[] = []
    vi.stubGlobal('fetch', async (url: string) => {
      if (url === '/api/auth/refresh') await new Promise((resolve) => setTimeout(resolve, 10))
      finished.push(url)
      return url === '/api/auth/refresh' ? memberResponse() : new Response(null, { status: 204 })
    })

    await Promise.all([refreshSession(), logout()])

    expect(finished).toEqual(['/api/auth/refresh', '/api/auth/logout'])
  })
})
