import { StatusPill } from '@/components/common/StatusPill'
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '@/components/ui/table'
import type { MeterLive } from '@/hooks/useLivePower'
import { formatNumber, formatReadingTime } from '@/lib/format'
import { cn } from '@/lib/utils'
import { meterTypeLabels } from '@/types/meter'

// a meter this far behind the newest reading has probably stopped sending
const SILENT_MS = 2 * 60 * 1000

interface LiveMeterTableProps {
  meters: MeterLive[]
  // site id → site name, from the sites list
  siteNames: Record<string, string>
  className?: string
}

/** Latest power of every meter; meters that have gone quiet are marked. */
export function LiveMeterTable({ meters, siteNames, className }: LiveMeterTableProps) {
  if (meters.length === 0) {
    return (
      <p className={cn('py-8 text-center text-sm text-muted-foreground', className)}>
        İlk okumalar bekleniyor. Her sayacın gücü iki okumadan sonra görünür.
      </p>
    )
  }

  // compared with the newest reading instead of the clock, so the render stays pure
  const newest = Math.max(...meters.map((meter) => meter.measuredAt))
  const rows = [...meters].sort((a, b) => b.kw - a.kw)

  return (
    <Table className={className}>
      <TableHeader>
        <TableRow className="hover:bg-transparent">
          <TableHead>Sayaç</TableHead>
          <TableHead>Tesis</TableHead>
          <TableHead>Tür</TableHead>
          <TableHead className="text-right">Anlık güç (kW)</TableHead>
          <TableHead className="text-right">Son okuma</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {rows.map((meter) => {
          const silent = newest - meter.measuredAt > SILENT_MS
          return (
            <TableRow key={meter.meterId} className={cn(silent && 'opacity-60')}>
              <TableCell className="font-mono text-xs">{meter.serialNumber}</TableCell>
              <TableCell>{siteNames[meter.siteId] ?? '—'}</TableCell>
              <TableCell>
                <StatusPill status={meter.meterType === 'SOLAR' ? 'warning' : 'neutral'}>
                  {meterTypeLabels[meter.meterType]}
                </StatusPill>
              </TableCell>
              <TableCell
                className={cn('text-right font-mono tabular-nums', meter.meterType === 'SOLAR' && 'text-solar')}
              >
                {formatNumber(meter.kw, 1)}
              </TableCell>
              <TableCell className="text-right">
                {silent ? (
                  <StatusPill status="danger">Veri gelmiyor</StatusPill>
                ) : (
                  <span className="font-mono text-xs text-muted-foreground tabular-nums">{formatReadingTime(meter.measuredAt)}</span>
                )}
              </TableCell>
            </TableRow>
          )
        })}
      </TableBody>
    </Table>
  )
}
