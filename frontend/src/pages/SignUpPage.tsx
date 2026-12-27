import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import TimeSelect from '../components/TimeSelect.tsx'
import { useSession } from '../session.ts'
import { loadShift, saveShift } from '../shift.ts'
import { signup, type SignupResult } from '../signup.ts'
import { CITIES, INDUSTRIES, timeZoneOptions, type Option } from '../signupOptions.ts'
import styles from './SignUpPage.module.css'

const PREFER_NOT_TO_SAY = 'prefer_not_to_say'

const browserTimeZone = Intl.DateTimeFormat().resolvedOptions().timeZone

export default function SignUpPage() {
  const navigate = useNavigate()
  const { reloadSession } = useSession()
  const [shift, setShift] = useState(loadShift)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<Exclude<SignupResult, 'completed'> | null>(null)

  useEffect(() => {
    document.title = 'Sign up · Punchout'
  }, [])

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    setSubmitting(true)
    setError(null)

    const result = await signup({
      shift,
      timeZone: String(data.get('timeZone')),
      industry: answerOf(data, 'industry'),
      city: answerOf(data, 'city'),
    })

    if (result === 'completed') {
      saveShift(shift)
      // 메인 화면이 게스트 모습으로 먼저 보이지 않게, 회원 정보를 받은 뒤에 옮긴다.
      await reloadSession()
      navigate('/', { replace: true })
      return
    }
    setError(result)
    setSubmitting(false)
  }

  return (
    <main className={styles.main}>
      <form className={styles.card} onSubmit={submit}>
        <h1 className={styles.heading}>One last form before freedom</h1>
        <p className={styles.description}>Check your shift and you're in.</p>

        <div className={styles.times}>
          <label className={styles.field}>
            Start
            <TimeSelect
              value={shift.start}
              unavailable={shift.end}
              onChange={(start) => setShift({ ...shift, start })}
            />
          </label>
          <label className={styles.field}>
            Clock out
            <TimeSelect
              value={shift.end}
              unavailable={shift.start}
              onChange={(end) => setShift({ ...shift, end })}
            />
          </label>
        </div>

        <label className={styles.field}>
          Time zone
          <select name="timeZone" defaultValue={browserTimeZone}>
            <Options options={timeZoneOptions(browserTimeZone)} />
          </select>
        </label>

        <OptionalQuestion
          name="industry"
          label="Industry"
          hint="Your employer's industry, not your job title."
          options={INDUSTRIES}
        />
        <OptionalQuestion
          name="city"
          label="City"
          hint="Not listed? Pick Other."
          options={CITIES}
        />

        {error && (
          <p role="alert" className={styles.error}>
            <SignupError error={error} />
          </p>
        )}

        <button type="submit" className={styles.submit} disabled={submitting}>
          {submitting ? 'Signing up…' : 'Finish sign-up'}
        </button>
      </form>
    </main>
  )
}

function SignupError({ error }: { error: Exclude<SignupResult, 'completed'> }) {
  switch (error) {
    case 'expired':
      return (
        <>
          Your sign-up expired. <Link to="/signin">Sign in again</Link>
        </>
      )
    case 'alreadySignedUp':
      return (
        <>
          You're already signed up. <Link to="/signin">Sign in</Link>
        </>
      )
    case 'failed':
      return 'Something went wrong. Please try again.'
  }
}

type OptionalQuestionProps = {
  name: string
  label: string
  hint: string
  options: Option[]
}

/** 답하지 않을 수는 있지만, 그것도 직접 골라야 한다. */
function OptionalQuestion({ name, label, hint, options }: OptionalQuestionProps) {
  return (
    <label className={styles.field}>
      {label}
      <select name={name} defaultValue="" required>
        <option value="" disabled>
          Select one
        </option>
        <option value={PREFER_NOT_TO_SAY}>Prefer not to say</option>
        <Options options={options} />
      </select>
      <span className={styles.hint}>{hint}</span>
    </label>
  )
}

function Options({ options }: { options: Option[] }) {
  return options.map(({ value, label }) => (
    <option key={value} value={value}>
      {label}
    </option>
  ))
}

function answerOf(data: FormData, name: string): string | null {
  const answer = String(data.get(name))
  return answer === PREFER_NOT_TO_SAY ? null : answer
}
