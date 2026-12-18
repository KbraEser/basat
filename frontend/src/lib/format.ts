// Turkish number formats for the dashboard: 1.240, 7.380, 0,474
export const formatNumber = (value: number, fractionDigits = 0) =>
  value.toLocaleString('tr-TR', { minimumFractionDigits: fractionDigits, maximumFractionDigits: fractionDigits })


// Clock time in Türkiye, e.g. "23:17:01"; live readings are labelled with it.
const timeFormat = new Intl.DateTimeFormat('tr-TR', {
  timeZone: 'Europe/Istanbul',
  hour: '2-digit',
  minute: '2-digit',
  second: '2-digit',
})
export const formatTime = (time: number) => timeFormat.format(time)

// First letters of the first two words, e.g. "Ayşe Yılmaz" → "AY"; shown where there is no photo.
export const initials = (fullName: string) =>
  fullName
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toLocaleUpperCase('tr-TR'))
    .join('')
