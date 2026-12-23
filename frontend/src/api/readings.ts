import { api } from '@/lib/api'
import type { RecentReading } from '@/types/live'

// The last 30 readings of every meter of the company, oldest first, however old they are.
export const fetchRecentReadings = () => api.get<RecentReading[]>('/api/readings/recent')
