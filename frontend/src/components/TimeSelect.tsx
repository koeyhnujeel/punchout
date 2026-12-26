import type { ComponentProps } from 'react'
import { TIME_OPTIONS, formatTime } from '../shift.ts'

type Props = Omit<ComponentProps<'select'>, 'value' | 'onChange' | 'children'> & {
  value: number
  /** 출근과 퇴근은 같을 수 없어서 고르지 못하게 막는 시각 */
  unavailable: number
  onChange: (value: number) => void
}

export default function TimeSelect({ value, unavailable, onChange, ...selectProps }: Props) {
  return (
    <select
      {...selectProps}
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
