import { DEFAULT_SHIFT, TIME_OPTIONS, formatTime, type Shift } from '../shift.ts'
import styles from './ShiftPicker.module.css'

type Props = {
  shift: Shift
  onChange: (shift: Shift) => void
}

const timeZoneName = new Intl.DateTimeFormat('en-US', { timeZoneName: 'shortGeneric' })
  .formatToParts()
  .find((part) => part.type === 'timeZoneName')?.value

export default function ShiftPicker({ shift, onChange }: Props) {
  const isDefault = shift.start === DEFAULT_SHIFT.start && shift.end === DEFAULT_SHIFT.end

  return (
    <div className={styles.picker}>
      <p className={styles.shift}>
        your shift:
        <TimeSelect
          label="Your start time"
          value={shift.start}
          unavailable={shift.end}
          onChange={(start) => onChange({ ...shift, start })}
        />
        to
        <TimeSelect
          label="Your clock-out time"
          value={shift.end}
          unavailable={shift.start}
          onChange={(end) => onChange({ ...shift, end })}
        />
        {timeZoneName}
      </p>
      {isDefault && <p className={styles.hint}>Not 9 to 5 for you? Tap a time.</p>}
    </div>
  )
}

type TimeSelectProps = {
  label: string
  value: number
  /** 출근과 퇴근은 같을 수 없어서 고르지 못하게 막는 시각 */
  unavailable: number
  onChange: (value: number) => void
}

function TimeSelect({ label, value, unavailable, onChange }: TimeSelectProps) {
  return (
    <select
      className={styles.select}
      aria-label={label}
      value={value}
      onChange={(event) => onChange(Number(event.target.value))}
    >
      {TIME_OPTIONS.map((minutes) => (
        <option key={minutes} value={minutes} disabled={minutes === unavailable}>
          {formatTime(minutes)}
        </option>
      ))}
    </select>
  )
}
