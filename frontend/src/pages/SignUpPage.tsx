import { useEffect } from 'react'
import { Link } from 'react-router'
import styles from './SignUpPage.module.css'

// 가입 API와 입력 화면을 만들기 전까지 로그인 콜백이 도착하는 자리만 둔다.
export default function SignUpPage() {
  useEffect(() => {
    document.title = 'Sign up · Punchout'
  }, [])

  return (
    <main className={styles.main}>
      <h1>Sign up</h1>
      <p>The sign-up form isn't ready yet.</p>
      <Link to="/">Back to the countdown</Link>
    </main>
  )
}
