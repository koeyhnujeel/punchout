import { afterEach, describe, expect, it, vi } from 'vitest'
import { NICKNAME_PATTERN, suggestNickname } from './nickname.ts'

describe('닉네임 제안 요청', () => {
  afterEach(() => {
    vi.unstubAllGlobals()
  })

  it('서버가 제안한 닉네임을 돌려준다', async () => {
    const fetchMock = vi.fn(async (_url: string, _init: RequestInit) => Response.json({ nickname: 'DreamingPenguin0042' }))
    vi.stubGlobal('fetch', fetchMock)

    expect(await suggestNickname()).toBe('DreamingPenguin0042')
    expect(fetchMock).toHaveBeenCalledWith('/api/users/nicknames/suggestion', {
      signal: expect.any(AbortSignal),
    })
  })

  it('서버가 거절하면 null을 돌려준다', async () => {
    vi.stubGlobal('fetch', async () =>
      Response.json({ code: 'INTERNAL_SERVER_ERROR' }, { status: 500 }),
    )

    expect(await suggestNickname()).toBeNull()
  })

  it('서버에 연결하지 못하면 null을 돌려준다', async () => {
    vi.stubGlobal('fetch', async () => {
      throw new TypeError('Failed to fetch')
    })

    expect(await suggestNickname()).toBeNull()
  })
})

describe('닉네임 규칙', () => {
  // 브라우저는 pattern을 v 플래그로 해석하고 값 전체와 비교한다.
  const rule = new RegExp(`^(?:${NICKNAME_PATTERN})$`, 'v')

  it.each(['abc', 'jake.exe', 'Inmate_42', 'a'.repeat(24)])('%s은 쓸 수 있다', (nickname) => {
    expect(rule.test(nickname)).toBe(true)
  })

  it.each(['', 'ab', 'a'.repeat(25), 'has space', 'jake-exe', '닉네임입니다'])(
    '"%s"은 쓸 수 없다',
    (nickname) => {
      expect(rule.test(nickname)).toBe(false)
    },
  )
})
