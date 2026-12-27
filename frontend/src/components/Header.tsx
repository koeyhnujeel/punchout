import { useState } from 'react'
import { Link } from 'react-router'
import { useSession } from '../session.ts'
import styles from './Header.module.css'

export default function Header() {
  const { session } = useSession()

  return (
    <header className={styles.header}>
      <Link to="/" className={styles.logo}>
        <img src="/favicon.svg" alt="" width="22" height="22" />
        punchout
      </Link>
      {session.status === 'guest' && (
        <Link to="/signin" className={styles.signIn}>
          Sign in
        </Link>
      )}
      {session.status === 'member' && <Account nickname={session.nickname} />}
    </header>
  )
}

function Account({ nickname }: { nickname: string }) {
  const { signOut } = useSession()
  const [status, setStatus] = useState<'idle' | 'signingOut' | 'failed'>('idle')

  const handleSignOut = async () => {
    setStatus('signingOut')
    // 성공하면 이 컴포넌트가 사라지므로 실패했을 때만 상태를 바꾼다.
    if (!(await signOut())) setStatus('failed')
  }

  return (
    <div className={styles.account}>
      {status === 'failed' ? (
        <span role="alert" className={styles.error}>
          Couldn't sign out. Try again.
        </span>
      ) : (
        <span className={styles.nickname}>{nickname}</span>
      )}
      <button
        type="button"
        className={styles.signOut}
        onClick={handleSignOut}
        disabled={status === 'signingOut'}
      >
        Sign out
      </button>
    </div>
  )
}
