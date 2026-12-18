import { Client } from '@stomp/stompjs'
import { useEffect, useState } from 'react'
import { formatTime } from '@/lib/format'
import type { LiveReading } from '@/types/live'
import type { MeterType } from '@/types/meter'
import { useCurrentUser } from './useCurrentUser'

const HOUR_MS = 60 * 60 * 1000
// about five minutes of history with the simulator's 10-second readings
const HISTORY_SIZE = 30
// a meter that has been silent this long no longer counts towards the current power
const STALE_MS = 2 * 60 * 1000

interface PowerPoint {
  time: number
  kw: number
}

/** Latest power of one meter; solar meters report what they produce. */
export interface MeterLive {
  meterId: string
  serialNumber: string
  meterType: MeterType
  // the topic the reading came from; the reading itself does not carry its site
  siteId: string
  kw: number
  measuredAt: number
}

export interface LivePower {
  // null until two readings of a meter have arrived
  powerKw: number | null
  history: number[]
  updatedAt: string | null
  connected: boolean
  // every meter that has a power figure, consumption and solar
  meters: MeterLive[]
}

// Same host and port as the page; the Vite proxy (later the gateway) forwards /ws to monitoring-service.
function brokerUrl() {
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocol}://${window.location.host}/ws`
}

/** Current power of the given sites, worked out from the readings pushed over STOMP. */
export function useLivePower(siteIds: string[]): LivePower {
  const tenantId = useCurrentUser().data?.tenantId
  const [history, setHistory] = useState<PowerPoint[]>([])
  const [connected, setConnected] = useState(false)
  const [meters, setMeters] = useState<MeterLive[]>([])

  // a new array on every render would reconnect each time; the joined text only changes when the sites do
  const siteKey = siteIds.join(',')

  useEffect(() => {
    if (!tenantId || siteKey === '') return

    // previous reading time and latest power of each meter; lives as long as this connection
    const lastReadingAt = new Map<string, number>()
    const meterPower = new Map<string, MeterLive>()
    // false once this connection is being closed: its late messages and close event must not touch the new one's state
    let active = true

    function handle(reading: LiveReading, siteId: string) {
      if (!active) return

      const time = Date.parse(reading.measuredAt)
      const previous = lastReadingAt.get(reading.meterId)
      lastReadingAt.set(reading.meterId, time)
      // a reading is energy since the last one: without the previous time there is no duration
      if (previous === undefined || time <= previous) return

      meterPower.set(reading.meterId, {
        meterId: reading.meterId,
        serialNumber: reading.serialNumber,
        meterType: reading.meterType,
        siteId,
        kw: reading.energyKwh / ((time - previous) / HOUR_MS),
        measuredAt: time,
      })
      setMeters(Array.from(meterPower.values()))

      // solar meters produce energy; the total is what is consumed
      let totalKw = 0
      for (const meter of meterPower.values()) {
        if (meter.meterType === 'ELECTRICITY' && time - meter.measuredAt <= STALE_MS) totalKw += meter.kw
      }

      setHistory((points) => {
        // all meters of one simulator tick share a time: update that point instead of adding one per meter
        const next = points.at(-1)?.time === time ? points.slice(0, -1) : points
        return [...next, { time, kw: totalKw }].slice(-HISTORY_SIZE)
      })
    }

    const client = new Client({
      brokerURL: brokerUrl(),
      // the HttpOnly cookie goes with the handshake, so no token is put in the STOMP headers
      reconnectDelay: 5000,
      onConnect: () => {
        if (!active) return
        setConnected(true)
        // one subscription per site: the server rejects wildcards and other companies' sites
        for (const siteId of siteKey.split(',')) {
          client.subscribe(`/topic/tenant/${tenantId}/site/${siteId}`, (message) =>
            handle(JSON.parse(message.body), siteId),
          )
        }
      },
      onWebSocketClose: () => {
        if (active) setConnected(false)
      },
    })
    client.activate()

    // leaving the page or changing sites closes this connection before a new one opens
    return () => {
      active = false
      // the next sites start from an empty chart instead of continuing the old one
      setHistory([])
      setMeters([])
      setConnected(false)
      void client.deactivate()
    }
  }, [tenantId, siteKey])

  const latest = history.at(-1)
  return {
    powerKw: latest ? latest.kw : null,
    history: history.map((point) => point.kw),
    updatedAt: latest ? formatTime(latest.time) : null,
    connected,
    meters,
  }
}
