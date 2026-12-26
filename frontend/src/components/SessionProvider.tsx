import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { SessionContext, refreshSession, type Session } from '../session.ts'

/** 화면을 열 때 회원인지 확인하고, 그 결과를 모든 화면에 알려 준다. */
export default function SessionProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session>({ status: 'loading' })

  const reloadSession = useCallback(async () => setSession(await refreshSession()), [])

  useEffect(() => {
    void refreshSession().then(setSession)
  }, [])

  const value = useMemo(() => ({ session, reloadSession }), [session, reloadSession])

  return <SessionContext value={value}>{children}</SessionContext>
}
