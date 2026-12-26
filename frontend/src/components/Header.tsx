import { Link } from 'react-router'
import styles from './Header.module.css'

export default function Header() {
  return (
    <header className={styles.header}>
      <Link to="/" className={styles.logo}>
        <img src="/favicon.svg" alt="" width="22" height="22" />
        punchout
      </Link>
      <Link to="/signin" className={styles.signIn}>
        Sign in
      </Link>
    </header>
  )
}
