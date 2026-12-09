import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { landingApi } from '../../api/landing'
import { eventsApi } from '../../api/events'
import { errorMessage } from '../../api/client'
import { Alert, Button, PageLoader } from '../../components/ui'
import LandingRenderer from '../../components/landing/LandingRenderer'

/**
 * Full-page preview of the landing page before publishing. Renders the exact same
 * LandingRenderer the public page will use, so "what you see is what visitors get".
 */
export default function LandingPreview() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [landing, setLanding] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([eventsApi.get(id), landingApi.get(id)])
      .then(([ev, lp]) => {
        setEvent(ev)
        setLanding(lp)
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) return <PageLoader />
  if (error) return <Alert type="error">{error}</Alert>

  return (
    <div className="-mx-4 sm:-mx-6 -my-8">
      {/* Preview toolbar */}
      <div className="sticky top-16 z-20 bg-amber-50 border-y border-amber-200 px-4 py-2 flex items-center justify-between">
        <span className="text-sm text-amber-800 font-medium">Preview — this is how your public page will look</span>
        <Link to={`/events/${id}/landing`}>
          <Button size="sm" variant="secondary">← Back to editor</Button>
        </Link>
      </div>
      <LandingRenderer landing={landing} event={event} />
    </div>
  )
}
