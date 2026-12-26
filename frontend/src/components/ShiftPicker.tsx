import { DEFAULT_SHIFT, type Shift } from '../shift.ts'
import styles from './ShiftPicker.module.css'
import TimeSelect from './TimeSelect.tsx'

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
          className={styles.select}
          aria-label="Your start time"
          value={shift.start}
          unavailable={shift.end}
          onChange={(start) => onChange({ ...shift, start })}
        />
        to
        <TimeSelect
          className={styles.select}
          aria-label="Your clock-out time"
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
