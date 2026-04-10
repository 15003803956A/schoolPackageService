export const DATE_TIME_INPUT_FORMAT = 'YYYY-MM-DDTHH:mm:ss'

function pad(value: number) {
  return value.toString().padStart(2, '0')
}

export function toLocalDateTimeValue(value: string | Date) {
  const date = value instanceof Date ? value : new Date(value)

  if (Number.isNaN(date.getTime())) {
    return ''
  }

  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export function formatDateTime(value: string) {
  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return value
  }

  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(date)
}

export function getDeadlineHint(value: string) {
  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return '截止时间待确认'
  }

  const diff = date.getTime() - Date.now()

  if (diff <= 0) {
    return '已超出截止时间'
  }

  const hours = Math.ceil(diff / 3_600_000)

  if (hours <= 24) {
    return `剩余 ${hours} 小时`
  }

  const days = Math.ceil(hours / 24)
  return `剩余 ${days} 天`
}

export function formatReward(value: number) {
  return `¥ ${value.toFixed(0)}`
}
