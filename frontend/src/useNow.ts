import { useEffect, useState } from 'react'

/** 매초 바뀌는 현재 시각 */
export function useNow(): Date {
  const [now, setNow] = useState(() => new Date())

  useEffect(() => {
    let timer: number

    const schedule = () => {
      timer = window.setTimeout(() => {
        setNow(new Date())
        schedule()
      }, 1000 - (Date.now() % 1000))
    }

    schedule()
    return () => window.clearTimeout(timer)
  }, [])

  return now
}
