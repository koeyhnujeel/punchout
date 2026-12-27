import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { SessionContext, logout, refreshSession, type Session } from '../session.ts'

/** 화면을 열 때 회원인지 확인하고, 그 결과를 모든 화면에 알려 준다. */
export default function SessionProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session>({ status: 'loading' })

  const reloadSession = useCallback(async () => setSession(await refreshSession()), [])

  const signOut = useCallback(async () => {
    const signedOut = await logout()
    if (signedOut) setSession({ status: 'guest' })
    return signedOut
  }, [])

  useEffect(() => {
    void refreshSession().then(setSession)
  }, [])

  const value = useMemo(
    () => ({ session, reloadSession, signOut }),
    [session, reloadSession, signOut],
  )

  return <SessionContext value={value}>{children}</SessionContext>
}
