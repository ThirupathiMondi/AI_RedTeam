import { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import * as Dialog from '@radix-ui/react-dialog'
import './style.css'

const checks = [
  ['Overall health', '/q/health', 'Combined status of the backend health checks.'],
  ['Liveness', '/q/health/live', 'Whether the backend process is responding.'],
  ['Readiness', '/q/health/ready', 'Whether the backend is ready to serve requests.'],
] as const
type Status = 'Up' | 'Down' | 'Unknown'

function isObject(value: unknown): value is Record<string, unknown> {
  return value !== null && typeof value === 'object' && !Array.isArray(value)
}

function isHealthCheck(value: unknown): value is { name: string; status: 'UP' | 'DOWN' } {
  return isObject(value) && typeof value.name === 'string'
    && (value.status === 'UP' || value.status === 'DOWN')
    && (!('data' in value) || isObject(value.data))
}

async function readHealth(path: typeof checks[number][1], signal: AbortSignal): Promise<Status> {
  try {
    const response = await fetch(path, {
      signal, redirect: 'error', credentials: 'omit', cache: 'no-store', mode: 'same-origin',
    })
    const mediaType = response.headers.get('content-type')?.split(';', 1)[0].trim().toLowerCase()
    if (mediaType !== 'application/json') return 'Unknown'
    const body: unknown = await response.json()
    if (!isObject(body) || !Array.isArray(body.checks) || !body.checks.every(isHealthCheck)) return 'Unknown'
    const hasFailure = body.checks.some(check => check.status === 'DOWN')
    if (response.status === 200 && body.status === 'UP' && !hasFailure) return 'Up'
    if (response.status === 503 && body.status === 'DOWN' && hasFailure) return 'Down'
  } catch {
    // Never display untrusted exception or response text.
  }
  return 'Unknown'
}

function App() {
  const [refresh, setRefresh] = useState(0)
  const [snapshot, setSnapshot] = useState<{ states: Status[]; time: Date }>()
  useEffect(() => {
    const controller = new AbortController()
    const signal = AbortSignal.any([controller.signal, AbortSignal.timeout(5000)])
    Promise.all(checks.map(([, path]) => readHealth(path, signal))).then(states => {
      if (!controller.signal.aborted) setSnapshot({ states, time: new Date() })
    })
    return () => controller.abort()
  }, [refresh])

  const summary = !snapshot ? 'Checking backend…'
    : snapshot.states.includes('Down') ? 'Service interruption'
    : snapshot.states.includes('Unknown') ? 'Health unconfirmed' : 'Backend operational'
  const tone = !snapshot ? 'pending' : snapshot.states.includes('Down') ? 'down'
    : snapshot.states.includes('Unknown') ? 'unknown' : 'up'
  return <>
    <header><div className="wrap bar">
      <svg width="32" height="34" viewBox="0 0 32 34" aria-hidden="true">
        <path d="M16 1 30 6v9q0 11-14 18Q2 26 2 15V6Z" fill="#126159" />
        <path d="m8 18 5-7 4 10 4-6h4" fill="none" stroke="#a9f4d2" strokeWidth="2.5" />
      </svg>
      <strong>AI RedTeam</strong><span className="local">Local workspace</span>
    </div></header>
    <main className="wrap">
      <div className="heading">
        <h1>Backend health</h1>
        <button disabled={!snapshot} onClick={() => { setSnapshot(undefined); setRefresh(r => r + 1) }}>
          <svg width="17" height="17" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
            <path d="M17 8a7 7 0 1 0 0 5M17 3v5h-5" />
          </svg>Refresh
        </button>
      </div>
      <section className={'summary ' + tone} aria-live="polite">
        <div><h2>{summary}</h2>
          <p>{snapshot ? 'Last checked at ' + snapshot.time.toLocaleTimeString() : 'Waiting for local health responses'}</p>
        </div>
        <svg width="154" height="66" viewBox="0 0 154 66" aria-hidden="true">
          <path d="M0 33h39l9-14 13 40L80 5l14 41 9-13h51" fill="none" stroke="currentColor" strokeWidth="3" strokeLinejoin="round" />
        </svg>
      </section>
      <section className="panel" aria-label="Endpoint results">
        <div className="heading"><h2>Health checks</h2>
          <Dialog.Root>
            <Dialog.Trigger className="link">What’s included?</Dialog.Trigger>
            <Dialog.Portal>
              <Dialog.Overlay className="overlay" />
              <Dialog.Content className="dialog">
                <Dialog.Title>About these checks</Dialog.Title>
                <Dialog.Description>Each refresh reads three endpoints on this backend. An unknown result means a response was missing or invalid. Database migrations and worker isolation require separate verification.</Dialog.Description>
                <Dialog.Close>Close</Dialog.Close>
              </Dialog.Content>
            </Dialog.Portal>
          </Dialog.Root>
        </div>
        {checks.map(([label, path, description], index) => {
          const value = snapshot?.states[index] ?? 'Checking'
          return <div className="row" key={path}>
            <div><strong>{label}</strong><p>{description}</p></div>
            <code>{path}</code><span className={'badge ' + value.toLowerCase()}>{value}</span>
          </div>
        })}
      </section>
      <footer>Local backend only · Results reflect the last refresh.</footer>
    </main>
  </>
}

createRoot(document.getElementById('root')!).render(<App />)
