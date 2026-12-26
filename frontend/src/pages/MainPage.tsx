import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router'
import Header from '../components/Header.tsx'
import ShiftPicker from '../components/ShiftPicker.tsx'
import { formatDuration, loadShift, saveShift, secondsUntilFreedom, type Shift } from '../shift.ts'
import { useNow } from '../useNow.ts'
import styles from './MainPage.module.css'

export default function MainPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const [shift, setShift] = useState(loadShift)
  const secondsLeft = secondsUntilFreedom(useNow(), shift)
  const isFree = secondsLeft === 0

  const title = isFree ? 'GO HOME. You are free.' : `${formatDuration(secondsLeft)} until freedom`
  useEffect(() => {
    document.title = title
  }, [title])

  const changeShift = (next: Shift) => {
    setShift(next)
    saveShift(next)
  }

  // 게스트 퇴근 API가 생기기 전까지는 로그인 화면으로 보낸다.
  const punchOut = () => navigate('/signin')

  return (
    <>
      <Header />
      <main className={styles.main}>
        {searchParams.get('error') === 'login_failed' && (
          <div role="alert" className={styles.error}>
            <span>Sign-in didn't go through. Please try again.</span>
            <button type="button" onClick={() => setSearchParams({}, { replace: true })}>
              Dismiss
            </button>
          </div>
        )}
        <section className={styles.card}>
          <h1 className={styles.srOnly}>Punchout</h1>
          <ShiftPicker shift={shift} onChange={changeShift} />
          <p role="timer" className={isFree ? `${styles.countdown} ${styles.free}` : styles.countdown}>
            {formatDuration(secondsLeft).padStart(8, '0')}
          </p>
          <button type="button" className={styles.punchOut} onClick={punchOut}>
            PUNCH OUT
          </button>
          <p className={styles.note}>Not a time tracking tool. Do not show this to HR.</p>
        </section>
        <p className={styles.note}>Pin this tab. Its title counts down.</p>
      </main>
    </>
  )
}
