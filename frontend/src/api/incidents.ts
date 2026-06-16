export type Attachment = {
  id: number
  file_name: string
  mime_type: string
  size: number
  uploaded_by?: string
  uploaded_at?: string
}

export type Incident = {
  id: number
  title?: string
  status?: string
  properties?: any
  attachments?: Attachment[]
}

const BASE = '/service/incidents'

async function handleRes(res: Response) {
  if (res.ok) return res
  const body = await res.json().catch(() => null)
  const err: any = new Error((body && body.message) || `Request failed: ${res.status}`)
  err.status = res.status
  err.body = body
  throw err
}

export async function getIncidents(): Promise<Incident[]> {
  const res = await fetch(BASE, { credentials: 'include' })
  await handleRes(res)
  return res.json()
}

export async function getIncident(id: number): Promise<Incident> {
  const res = await fetch(`${BASE}/${id}`, { credentials: 'include' })
  await handleRes(res)
  return res.json()
}

export async function createIncident(payload: Partial<Incident>, files?: File[]): Promise<Incident> {
  if (files && files.length) {
    const fd = new FormData()
    fd.append('incident', JSON.stringify(payload))
    files.forEach((f) => fd.append('attachments', f))
    const res = await fetch(BASE, { method: 'POST', body: fd, credentials: 'include' })
    await handleRes(res)
    return res.json()
  }

  const res = await fetch(BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
    credentials: 'include',
  })
  await handleRes(res)
  return res.json()
}

export async function uploadAttachment(incidentId: number, file: File): Promise<Attachment> {
  const fd = new FormData()
  fd.append('file', file)
  const res = await fetch(`${BASE}/${incidentId}/attachments`, { method: 'POST', body: fd, credentials: 'include' })
  await handleRes(res)
  return res.json()
}

export async function downloadAttachment(incidentId: number, attachmentId: number): Promise<{ blob: Blob; fileName?: string; contentType?: string }> {
  const res = await fetch(`${BASE}/${incidentId}/attachments/${attachmentId}`, { credentials: 'include' })
  await handleRes(res)
  const contentDisposition = res.headers.get('content-disposition') || ''
  let fileName: string | undefined
  const match = /filename\*?=UTF-8''([^;\n]+)/i.exec(contentDisposition) || /filename="?([^";]+)"?/i.exec(contentDisposition)
  if (match && match[1]) fileName = decodeURIComponent(match[1])
  const blob = await res.blob()
  return { blob, fileName, contentType: res.headers.get('content-type') || undefined }
}

export async function deleteAttachment(incidentId: number, attachmentId: number): Promise<void> {
  const res = await fetch(`${BASE}/${incidentId}/attachments/${attachmentId}`, { method: 'DELETE', credentials: 'include' })
  await handleRes(res)
  return
}

export async function updateIncident(id: number, payload: Partial<Incident>): Promise<Incident> {
  const res = await fetch(`${BASE}/${id}`, { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload), credentials: 'include' })
  await handleRes(res)
  return res.json()
}
