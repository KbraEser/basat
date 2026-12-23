import { Client } from '@stomp/stompjs'
import { useEffect, useState } from 'react'
import { fetchRecentReadings } from '@/api/readings'
import { formatReadingTime } from '@/lib/format'
import type { LiveReading } from '@/types/live'
import type { MeterType } from '@/types/meter'
import { useCurrentUser } from './useCurrentUser'

const HOUR_MS = 60 * 60 * 1000
// about five minutes of history with the simulator's 10-second readings
const HISTORY_SIZE = 30
// a meter that has been silent this long no longer counts towards the current power,
// and the time between two readings this far apart was an outage, not a measuring interval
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
  // false while the figures are the last known ones, not yet confirmed by a new reading
  live: boolean
  // every meter that has a power figure, consumption and solar
  meters: MeterLive[]
}

// Same host and port as the page; the Vite proxy (later the gateway) forwards /ws to monitoring-service.
function brokerUrl() {
  const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocol}://${window.location.host}/ws`
}

/** Power of the given sites: the last known figures first, then updated by the readings pushed over STOMP. */
export function useLivePower(siteIds: string[]): LivePower {
  const tenantId = useCurrentUser().data?.tenantId
  const [history, setHistory] = useState<PowerPoint[]>([])
  const [connected, setConnected] = useState(false)
  const [live, setLive] = useState(false)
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
    let points: PowerPoint[] = []
    let silenceTimer: number | undefined

    // Works a reading into the figures; returns whether they changed.
    function add(reading: LiveReading, siteId: string): boolean {
      const time = Date.parse(reading.measuredAt)
      const previous = lastReadingAt.get(reading.meterId)
      // already counted: the stored readings are fetched again on every reconnect
      if (previous !== undefined && time <= previous) return false
      lastReadingAt.set(reading.meterId, time)
      // a reading is energy since the last one: without the previous time there is no duration
      if (previous === undefined || time - previous > STALE_MS) return false

      meterPower.set(reading.meterId, {
        meterId: reading.meterId,
        serialNumber: reading.serialNumber,
        meterType: reading.meterType,
        siteId,
        kw: reading.energyKwh / ((time - previous) / HOUR_MS),
        measuredAt: time,
      })

      // solar meters produce energy; the total is what is consumed
      const consumers = Array.from(meterPower.values()).filter((meter) => meter.meterType === 'ELECTRICITY')
      const current = consumers.filter((meter) => time - meter.measuredAt <= STALE_MS)
      // after an outage a solar meter may report first; the total would briefly drop to zero
      if (consumers.length > 0 && current.length === 0) return false
      const totalKw = current.reduce((total, meter) => total + meter.kw, 0)

      const last = points.at(-1)
      if (last && time - last.time > STALE_MS) {
        // the line must not join the figures from before and after an outage
        points = []
      } else if (last?.time === time) {
        // all meters of one simulator tick share a time: update that point instead of adding one per meter
        points = points.slice(0, -1)
      }
      points = [...points, { time, kw: totalKw }].slice(-HISTORY_SIZE)
      return true
    }

    function show() {
      setMeters(Array.from(meterPower.values()))
      setHistory(points)
    }

    async function loadRecent() {
      try {
        const recent = await fetchRecentReadings()
        if (!active) return
        const sites = siteKey.split(',')
        for (const reading of recent) {
          if (sites.includes(reading.siteId)) add(reading, reading.siteId)
        }
        show()
      } catch {
        // without the last known figures the page still works, it just starts empty
      }
    }

    function handle(reading: LiveReading, siteId: string) {
      if (!active || !add(reading, siteId)) return
      show()
      setLive(true)
      window.clearTimeout(silenceTimer)
      silenceTimer = window.setTimeout(() => setLive(false), STALE_MS)
    }

    const client = new Client({
      brokerURL: brokerUrl(),
      // the HttpOnly cookie goes with the handshake, so no token is put in the STOMP headers
      reconnectDelay: 5000,
      // this request also renews an expired session, which the WebSocket handshake cannot do itself
      beforeConnect: loadRecent,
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
        if (!active) return
        setConnected(false)
        setLive(false)
      },
    })
    client.activate()

    // leaving the page or changing sites closes this connection before a new one opens
    return () => {
      active = false
      window.clearTimeout(silenceTimer)
      // the next sites start from an empty chart instead of continuing the old one
      setHistory([])
      setMeters([])
      setConnected(false)
      setLive(false)
      void client.deactivate()
    }
  }, [tenantId, siteKey])

  const latest = history.at(-1)
  return {
    powerKw: latest ? latest.kw : null,
    history: history.map((point) => point.kw),
    updatedAt: latest ? formatReadingTime(latest.time) : null,
    connected,
    live,
    meters,
  }
}
