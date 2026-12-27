import { createContext, useContext } from 'react'
import { fromLocalTime, type Shift } from './shift.ts'

export type Session =
  /** 회원인지 아직 모른다. */
  | { status: 'loading' }
  | { status: 'guest' }
  | { status: 'member'; accessToken: string; nickname: string; shift: Shift }

type RefreshResponse = {
  accessToken: string
  user: { nickname: string; workStart: string; workEnd: string }
}

type SessionContextValue = {
  session: Session
  reloadSession: () => Promise<void>
  /** 로그아웃하지 못했으면 false. 이때는 아직 로그인된 상태다. */
  signOut: () => Promise<boolean>
}

const LOCK_NAME = 'punchout.refresh'
const TIMEOUT_MS = 10_000

/**
 * 쿠키의 리프레시 토큰으로 회원인지 확인하고 액세스 토큰을 받는다.
 * 리프레시 토큰은 쓸 때마다 바뀌므로, 여러 탭이 같은 토큰을 동시에 쓰지 않게 한 번에 하나씩 부른다.
 */
export function refreshSession(): Promise<Session> {
  return oneAtATime(requestSession)
}

/** 다른 탭의 재발급과 겹치지 않게 차례를 기다렸다가 로그아웃하고, 성공했는지 알려준다. */
export function logout(): Promise<boolean> {
  return oneAtATime(requestLogout)
}

function oneAtATime<T>(task: () => Promise<T>): Promise<T> {
  // http로 연 개발 주소(예: 휴대폰에서 접속)에는 navigator.locks가 없다.
  if (!navigator.locks) return task()
  return navigator.locks.request(LOCK_NAME, task)
}

async function requestSession(): Promise<Session> {
  try {
    const response = await fetch('/api/auth/refresh', {
      method: 'POST',
      // 응답이 없는 요청 하나가 다른 탭까지 계속 기다리게 하지 않는다.
      signal: AbortSignal.timeout(TIMEOUT_MS),
    })
    if (!response.ok) return { status: 'guest' }

    const { accessToken, user }: RefreshResponse = await response.json()
    return {
      status: 'member',
      accessToken,
      nickname: user.nickname,
      shift: { start: fromLocalTime(user.workStart), end: fromLocalTime(user.workEnd) },
    }
  } catch {
    // 서버에 연결하지 못해도 카운트다운은 쓸 수 있어야 한다.
    return { status: 'guest' }
  }
}

async function requestLogout(): Promise<boolean> {
  try {
    const response = await fetch('/api/auth/logout', {
      method: 'POST',
      signal: AbortSignal.timeout(TIMEOUT_MS),
    })
    return response.ok
  } catch {
    return false
  }
}

export const SessionContext = createContext<SessionContextValue | null>(null)

export function useSession(): SessionContextValue {
  const value = useContext(SessionContext)
  if (!value) throw new Error('SessionProvider 안에서만 쓸 수 있습니다')
  return value
}
