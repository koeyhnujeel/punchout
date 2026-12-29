const TIMEOUT_MS = 10_000

/** 서버의 닉네임 규칙과 같아야 한다. input의 pattern에 그대로 넣는다. */
export const NICKNAME_PATTERN = '[A-Za-z0-9_.]{3,24}'

/** 아무도 쓰지 않는 랜덤 닉네임을 받아 온다. 직접 입력할 수도 있으므로, 받지 못하면 null로 알린다. */
export async function suggestNickname(): Promise<string | null> {
  try {
    const response = await fetch('/api/users/nicknames/suggestion', {
      signal: AbortSignal.timeout(TIMEOUT_MS),
    })
    if (!response.ok) return null

    const { nickname }: { nickname: string } = await response.json()
    return nickname
  } catch {
    return null
  }
}
