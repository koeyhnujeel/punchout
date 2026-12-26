import { useEffect, useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router'
import Header from '../components/Header.tsx'
import ShiftPicker from '../components/ShiftPicker.tsx'
import { useSession } from '../session.ts'
import {
  DEFAULT_SHIFT,
  formatDuration,
  loadSavedShift,
  saveShift,
  secondsUntilFreedom,
  type Shift,
} from '../shift.ts'
import { useNow } from '../useNow.ts'
import styles from './MainPage.module.css'

export default function MainPage() {
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const { session } = useSession()
  const isMember = session.status === 'member'

  // 회원이 고친 시각을 서버에 저장하는 API가 생기기 전까지는, 이 브라우저에서 고친 값을 먼저 쓴다.
  const [savedShift, setSavedShift] = useState(loadSavedShift)
  const shift = savedShift ?? (isMember ? session.shift : DEFAULT_SHIFT)
  const secondsLeft = secondsUntilFreedom(useNow(), shift)
  const isFree = secondsLeft === 0

  const title = isFree ? 'GO HOME. You are free.' : `${formatDuration(secondsLeft)} until freedom`
  useEffect(() => {
    document.title = title
  }, [title])

  const changeShift = (next: Shift) => {
    setSavedShift(next)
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
          <button type="button" className={styles.punchOut} onClick={punchOut} disabled={isMember}>
            PUNCH OUT
          </button>
          {/* 회원 퇴근 API가 생기면 지운다. */}
          {isMember && <p className={styles.note}>Punching out is coming soon.</p>}
          <p className={styles.note}>Not a time tracking tool. Do not show this to HR.</p>
        </section>
        <p className={styles.note}>Pin this tab. Its title counts down.</p>
      </main>
    </>
  )
}
