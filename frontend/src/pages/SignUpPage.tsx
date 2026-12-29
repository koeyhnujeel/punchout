import { useEffect, useRef, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import TimeSelect from '../components/TimeSelect.tsx'
import { NICKNAME_PATTERN, suggestNickname } from '../nickname.ts'
import { useSession } from '../session.ts'
import { loadShift, saveShift } from '../shift.ts'
import { signup, type SignupResult } from '../signup.ts'
import { CITIES, INDUSTRIES, timeZoneOptions, type Option } from '../signupOptions.ts'
import styles from './SignUpPage.module.css'

const PREFER_NOT_TO_SAY = 'prefer_not_to_say'

const NICKNAME_RULE = 'Use 3 to 24 letters, numbers, underscores, or periods.'

/** 앞뒤 공백은 보낼 때 지우므로 오류로 보지 않는다. */
const NICKNAME_INPUT_PATTERN = `\\s*${NICKNAME_PATTERN}\\s*`

const browserTimeZone = Intl.DateTimeFormat().resolvedOptions().timeZone

export default function SignUpPage() {
  const navigate = useNavigate()
  const { reloadSession } = useSession()
  const nicknameInput = useRef<HTMLInputElement>(null)
  const [nickname, setNickname] = useState('')
  const [suggestion, setSuggestion] = useState<Suggestion>({ status: 'loading' })
  const [shift, setShift] = useState(loadShift)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<Exclude<SignupResult, 'completed'> | null>(null)

  useEffect(() => {
    document.title = 'Sign up · Punchout'
  }, [])

  useEffect(() => {
    let ignore = false
    void suggestNickname().then((suggested) => {
      if (ignore) return
      setSuggestion(toSuggestion(suggested))
      // 기다리는 동안 직접 입력했으면 덮어쓰지 않는다.
      if (suggested) setNickname((current) => current || suggested)
    })
    return () => {
      ignore = true
    }
  }, [])

  const nicknameTaken = error === 'nicknameTaken'

  const changeNickname = (next: string) => {
    setNickname(next)
    if (nicknameTaken) setError(null)
  }

  const shuffleNickname = async () => {
    setSuggestion({ status: 'loading' })
    const suggested = await suggestNickname()
    setSuggestion(toSuggestion(suggested))
    if (suggested) changeNickname(suggested)
  }

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const trimmedNickname = nickname.trim()
    setNickname(trimmedNickname)
    setSubmitting(true)
    setError(null)

    const result = await signup({
      nickname: trimmedNickname,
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
    if (result === 'nicknameTaken') nicknameInput.current?.focus()
  }

  return (
    <main className={styles.main}>
      <form className={styles.card} onSubmit={submit}>
        <h1 className={styles.heading}>One last form before freedom</h1>
        <p className={styles.description}>Pick a name, check your shift, and you're in.</p>

        <div className={styles.field}>
          <label htmlFor="nickname">Nickname</label>
          <div className={styles.nickname}>
            <input
              ref={nicknameInput}
              id="nickname"
              value={nickname}
              onChange={(event) => changeNickname(event.target.value)}
              required
              pattern={NICKNAME_INPUT_PATTERN}
              title={NICKNAME_RULE}
              readOnly={submitting}
              autoComplete="off"
              autoCapitalize="none"
              spellCheck={false}
              aria-invalid={nicknameTaken}
              aria-describedby={nicknameTaken ? 'nickname-error nickname-hint' : 'nickname-hint'}
            />
            <button
              type="button"
              aria-label="Shuffle nickname"
              disabled={submitting || suggestion.status === 'loading'}
              onClick={shuffleNickname}
            >
              Shuffle
            </button>
          </div>
          {nicknameTaken && (
            <p role="alert" id="nickname-error" className={styles.fieldError}>
              That nickname is taken. Try another one.
            </p>
          )}
          {suggestion.status === 'failed' && (
            <p role="alert" className={styles.fieldError}>
              We couldn't suggest a nickname. Type your own.
            </p>
          )}
          <span role="status" className={styles.visuallyHidden}>
            {suggestion.status === 'ready' && suggestion.nickname === nickname && nickname}
          </span>
          <span id="nickname-hint" className={styles.hint}>
            Everyone can see this. {NICKNAME_RULE}
          </span>
        </div>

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

        {error && !nicknameTaken && (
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

type Suggestion =
  | { status: 'loading' }
  | { status: 'ready'; nickname: string }
  | { status: 'failed' }

function toSuggestion(nickname: string | null): Suggestion {
  return nickname ? { status: 'ready', nickname } : { status: 'failed' }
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
    default:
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
