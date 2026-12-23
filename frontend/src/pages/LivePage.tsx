import { Building2 } from 'lucide-react'
import { LivePowerCard } from '@/components/common/LivePowerCard'
import { PageHeader } from '@/components/common/PageHeader'
import { SectionLabel } from '@/components/common/SectionLabel'
import { StatCard } from '@/components/common/StatCard'
import { LiveMeterTable } from '@/components/live/LiveMeterTable'
import { Skeleton } from '@/components/ui/skeleton'
import { useLivePower, type MeterLive } from '@/hooks/useLivePower'
import { useSites } from '@/hooks/useSites'
import { formatNumber } from '@/lib/format'

// Adds up one site's meters: consumption and solar separately, like the rest of the dashboard.
function siteTotals(meters: MeterLive[], siteId: string) {
  const own = meters.filter((meter) => meter.siteId === siteId)
  const sum = (type: MeterLive['meterType']) =>
    own.filter((meter) => meter.meterType === type).reduce((total, meter) => total + meter.kw, 0)
  return { count: own.length, consumptionKw: sum('ELECTRICITY'), solarKw: sum('SOLAR') }
}

export function LivePage() {
  const sites = useSites()
  const live = useLivePower(sites.data?.map((site) => site.id) ?? [])
  const siteNames = Object.fromEntries((sites.data ?? []).map((site) => [site.id, site.name]))

  return (
    <div className="flex flex-col gap-6 p-6">
      <PageHeader title="Canlı tüketim" description="Sayaçlardan gelen anlık güç; her okuma kaydedildiği anda ekrana gelir." />

      <LivePowerCard {...live} scope="Tüm tesisler" />

      <SectionLabel>Tesisler</SectionLabel>
      {sites.data ? (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {sites.data.map((site) => {
            const totals = siteTotals(live.meters, site.id)
            return (
              <StatCard
                key={site.id}
                icon={Building2}
                tone="consumption"
                title={site.name}
                value={totals.count === 0 ? '—' : formatNumber(totals.consumptionKw, 1)}
                unit="kW"
                caption={totals.count === 0 ? 'Okuma bekleniyor' : live.live ? 'Şu anki tüketim' : 'Son bilinen tüketim'}
                stats={[
                  { label: 'GES üretimi', value: totals.solarKw > 0 ? `${formatNumber(totals.solarKw, 1)} kW` : '—' },
                  { label: 'Canlı sayaç', value: live.live ? totals.count : 0 },
                ]}
              />
            )
          })}
        </div>
      ) : (
        <Skeleton className="h-40 w-full" />
      )}

      <SectionLabel>Sayaçlar</SectionLabel>
      <section className="glass-card rounded-xl p-5">
        <LiveMeterTable meters={live.meters} siteNames={siteNames} />
      </section>
    </div>
  )
}
