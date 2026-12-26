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
      {session.status === 'member' && <span className={styles.nickname}>{session.nickname}</span>}
    </header>
  )
}
