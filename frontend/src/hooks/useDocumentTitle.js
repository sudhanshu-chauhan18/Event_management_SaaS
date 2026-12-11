import { useEffect } from 'react'

const BASE = 'EventPlatform'

/**
 * Sets the browser tab title for a page and restores the base title on unmount.
 * Pass a falsy value (e.g. while loading) to keep the current title unchanged.
 */
export default function useDocumentTitle(title) {
  useEffect(() => {
    if (!title) return
    const previous = document.title
    document.title = `${title} · ${BASE}`
    return () => { document.title = previous }
  }, [title])
}
