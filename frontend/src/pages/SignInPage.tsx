import { useEffect } from 'react'
import { Link, Navigate } from 'react-router'
import { GOOGLE_LOGIN_URL } from '../auth.ts'
import { useSession } from '../session.ts'
import styles from './SignInPage.module.css'

export default function SignInPage() {
  const { session } = useSession()

  useEffect(() => {
    document.title = 'Sign in · Punchout'
  }, [])

  if (session.status === 'member') return <Navigate to="/" replace />

  return (
    <main className={styles.main}>
      <section className={styles.card}>
        <img src="/favicon.svg" alt="" width="40" height="40" />
        <h1 className={styles.heading}>Sign in to Punchout</h1>
        <p className={styles.description}>First time here? The same button signs you up.</p>
        <a href={GOOGLE_LOGIN_URL} className={styles.google}>
          <img src="/google.svg" alt="" width="20" height="20" />
          Continue with Google
        </a>
        <p className={styles.note}>We only get an ID from Google. Never your email.</p>
        <Link to="/" className={styles.notNow}>
          Not now
        </Link>
      </section>
    </main>
  )
}
