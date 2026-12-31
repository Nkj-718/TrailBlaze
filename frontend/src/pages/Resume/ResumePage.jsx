import { useCallback, useEffect, useRef, useState } from 'react'
import {
  ArrowDownToLine,
  ArrowRight,
  FileCheck2,
  FileText,
  LoaderCircle,
  RefreshCw,
  RotateCw,
  ShieldCheck,
  Star,
  Trash2,
  Upload,
  X,
} from 'lucide-react'
import api from '../../services/api'

const RESUMES_URL = '/users/me/resumes'
const MAX_FILE_SIZE = 5 * 1024 * 1024
const ACCEPTED_EXTENSIONS = ['pdf', 'doc', 'docx']

function formatFileSize(bytes) {
  if (bytes < 1024 * 1024) return `${Math.max(1, Math.round(bytes / 1024))} KB`
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
}

function formatUploadDate(value) {
  return new Date(value).toLocaleDateString('en-IN', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  })
}

function getErrorMessage(error, fallback) {
  return error.response?.data?.detail || error.response?.data?.message || fallback
}

function getParsingState(status) {
  if (status === 'PROCESSING') return 'PROCESSING'
  if (status === 'PARSED') return 'PARSED'
  if (status === 'FAILED') return 'FAILED'
  if (status === 'UPLOADED' || !status) return 'NOT_PARSED'
  return status
}

const PARSING_STATE_LABELS = {
  NOT_PARSED: 'Not parsed',
  PROCESSING: 'Preparing resume details',
  PARSED: 'Resume details ready',
  FAILED: 'Could not prepare resume details',
}

function ResumePage() {
  const fileInputRef = useRef(null)
  const [selectedFile, setSelectedFile] = useState(null)
  const [resumes, setResumes] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadFailed, setLoadFailed] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [pendingAction, setPendingAction] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [previewResume, setPreviewResume] = useState(null)
  const [previewUrl, setPreviewUrl] = useState('')
  const [previewLoading, setPreviewLoading] = useState(false)
  const [parsingIds, setParsingIds] = useState(() => new Set())
  const parsingRequestsRef = useRef(new Set())
  const automaticParseInitiatedRef = useRef(new Set())

  const refreshResumeList = useCallback(async () => {
    const response = await api.get(RESUMES_URL)
    setResumes(response.data)
    return response.data
  }, [])

  const loadResumes = useCallback(async () => {
    setLoading(true)
    setLoadFailed(false)
    try {
      await refreshResumeList()
      setError('')
    } catch (requestError) {
      setLoadFailed(true)
      setError(getErrorMessage(requestError, 'Unable to load your resumes.'))
    } finally {
      setLoading(false)
    }
  }, [refreshResumeList])

  const runParsing = useCallback(async (resumeId, checkStatusBeforeRetry = false) => {
    if (parsingRequestsRef.current.has(resumeId)) return
    parsingRequestsRef.current.add(resumeId)
    setParsingIds((current) => new Set(current).add(resumeId))

    try {
      if (checkStatusBeforeRetry) {
        let currentResume
        try {
          const currentResumes = await refreshResumeList()
          currentResume = currentResumes.find((resume) => resume.resumeId === resumeId)
        } catch {
          setError('We could not confirm the resume status. Refresh the list before retrying.')
          return
        }

        if (!currentResume) {
          setError('This resume is no longer available. Refresh your resume list.')
          return
        }

        const state = getParsingState(currentResume.status)
        if (state === 'PARSED') {
          setSuccess('Resume details are already prepared.')
          return
        }
        if (state === 'PROCESSING') {
          setSuccess('Resume processing is still underway. Your upload is safe.')
          return
        }
        if (state !== 'NOT_PARSED' && state !== 'FAILED') return
      }

      try {
        setResumes((current) => current.map((resume) => (
          resume.resumeId === resumeId ? { ...resume, status: 'PROCESSING' } : resume
        )))
        setError('')
        setSuccess('')

        const response = await api.post(
          `${RESUMES_URL}/${resumeId}/parse`,
          null,
          { timeout: 150000 }
        )
        const status = response.data?.status
        if (['UPLOADED', 'PROCESSING', 'PARSED', 'FAILED'].includes(status)) {
          setResumes((current) => current.map((resume) => (
            resume.resumeId === resumeId ? { ...resume, status } : resume
          )))
        }
        if (status === 'PARSED') setSuccess('Resume details were prepared successfully.')

        try {
          await refreshResumeList()
        } catch {
          // The parse response remains authoritative if the follow-up list refresh fails.
        }
      } catch {
        let currentState = 'PROCESSING'
        try {
          const currentResumes = await refreshResumeList()
          const current = currentResumes.find((resume) => resume.resumeId === resumeId)
          if (current) currentState = getParsingState(current.status)
        } catch {
          // Keep the state ambiguous; a retry will first check the backend list.
        }

        setError(currentState === 'PROCESSING'
          ? 'Resume processing may still be underway. Check its status before retrying.'
          : 'We could not prepare this resume yet. Your upload is safe; you can retry.')
      }
    } finally {
      parsingRequestsRef.current.delete(resumeId)
      setParsingIds((current) => {
        const next = new Set(current)
        next.delete(resumeId)
        return next
      })
    }
  }, [refreshResumeList])

  useEffect(() => {
    let active = true
    api.get(RESUMES_URL)
      .then((response) => {
        if (!active) return
        setResumes(response.data)
        setError('')
      })
      .catch((requestError) => {
        if (!active) return
        setLoadFailed(true)
        setError(getErrorMessage(requestError, 'Unable to load your resumes.'))
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => { active = false }
  }, [])

  useEffect(() => {
    if (loading || loadFailed) return

    resumes.forEach((resume) => {
      if (
        resume.fileType === 'PDF'
        && getParsingState(resume.status) === 'NOT_PARSED'
        && !automaticParseInitiatedRef.current.has(resume.resumeId)
      ) {
        automaticParseInitiatedRef.current.add(resume.resumeId)
        void runParsing(resume.resumeId)
      }
    })
  }, [loading, loadFailed, resumes, runParsing])

  useEffect(() => () => {
    if (previewUrl) URL.revokeObjectURL(previewUrl)
  }, [previewUrl])

  const clearPreview = () => {
    setPreviewResume(null)
    setPreviewUrl((current) => {
      if (current) URL.revokeObjectURL(current)
      return ''
    })
  }

  const handleFileChange = (event) => {
    const file = event.target.files?.[0]
    setError('')
    setSuccess('')
    if (!file) return

    const extension = file.name.split('.').pop()?.toLowerCase()
    if (!ACCEPTED_EXTENSIONS.includes(extension)) {
      setError('Choose a PDF, DOC or DOCX file.')
      setSelectedFile(null)
      event.target.value = ''
      return
    }
    if (file.size > MAX_FILE_SIZE) {
      setError('The file size must be 5 MB or less.')
      setSelectedFile(null)
      event.target.value = ''
      return
    }
    setSelectedFile(file)
  }

  const handleUpload = async () => {
    if (!selectedFile) {
      fileInputRef.current?.click()
      return
    }

    const data = new FormData()
    data.append('file', selectedFile)
    setUploading(true)
    setError('')
    setSuccess('')
    try {
      const response = await api.post(RESUMES_URL, data, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      const uploadedResume = response.data
      setSelectedFile(null)
      if (fileInputRef.current) fileInputRef.current.value = ''
      setResumes((current) => [
        uploadedResume,
        ...current.filter((resume) => resume.resumeId !== uploadedResume.resumeId),
      ])
      if (uploadedResume.fileType === 'PDF') {
        automaticParseInitiatedRef.current.add(uploadedResume.resumeId)
        void runParsing(uploadedResume.resumeId)
      } else {
        setSuccess('Resume uploaded successfully.')
      }
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Unable to upload this resume.'))
    } finally {
      setUploading(false)
    }
  }

  const checkParsingStatus = async (resumeId) => {
    try {
      const currentResumes = await refreshResumeList()
      const currentResume = currentResumes.find((resume) => resume.resumeId === resumeId)
      const state = getParsingState(currentResume?.status)
      if (state === 'PARSED') {
        setSuccess('Resume details are ready.')
      } else if (state === 'PROCESSING') {
        setSuccess('Resume processing is still underway. Your upload is safe.')
      } else if (state === 'FAILED') {
        setError('We could not prepare this resume yet. Your upload is safe; you can retry.')
      } else {
        setError('Resume processing has not completed. You can retry safely.')
      }
    } catch {
      setError('We could not check the resume status. Please try again shortly.')
    }
  }

  const handleMakePrimary = async (resume) => {
    setPendingAction(resume.resumeId)
    setError('')
    setSuccess('')
    try {
      await api.put(`${RESUMES_URL}/${resume.resumeId}/primary`)
      setSuccess(`${resume.title} is now your primary resume.`)
      await loadResumes()
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Unable to update the primary resume.'))
    } finally {
      setPendingAction('')
    }
  }

  const handleDelete = async (resume) => {
    if (!window.confirm(`Delete “${resume.title}” (${resume.originalFilename})?`)) return

    setPendingAction(resume.resumeId)
    setError('')
    setSuccess('')
    if (previewResume?.resumeId === resume.resumeId) clearPreview()
    try {
      await api.delete(`${RESUMES_URL}/${resume.resumeId}`)
      setSuccess('Resume deleted.')
      await loadResumes()
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Unable to delete this resume.'))
    } finally {
      setPendingAction('')
    }
  }

  const openPdfPreview = async (resume) => {
    clearPreview()
    setPreviewLoading(true)
    setError('')
    try {
      const response = await api.get(`${RESUMES_URL}/${resume.resumeId}/file`, {
        responseType: 'blob',
      })
      const url = URL.createObjectURL(new Blob([response.data], { type: 'application/pdf' }))
      setPreviewUrl(url)
      setPreviewResume(resume)
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Unable to preview this resume.'))
    } finally {
      setPreviewLoading(false)
    }
  }

  const downloadResume = async (resume) => {
    setPendingAction(resume.resumeId)
    setError('')
    try {
      const response = await api.get(`${RESUMES_URL}/${resume.resumeId}/file`, {
        responseType: 'blob',
      })
      const url = URL.createObjectURL(response.data)
      const link = document.createElement('a')
      link.href = url
      link.download = resume.originalFilename
      document.body.appendChild(link)
      link.click()
      link.remove()
      window.setTimeout(() => URL.revokeObjectURL(url), 1000)
    } catch (requestError) {
      setError(getErrorMessage(requestError, 'Unable to download this resume.'))
    } finally {
      setPendingAction('')
    }
  }

  return (
    <div className="resume-page">
      <section className="resume-intro">
        <span className="section-eyebrow">YOUR CAREER DOCUMENTS</span>
        <h2>Make your resume work for you.</h2>
        <p>Keep your career documents together and choose the resume you want to use as your primary profile document.</p>
      </section>

      {error && <div className="resume-feedback resume-feedback-error" role="alert">{error}</div>}
      {success && <div className="resume-feedback resume-feedback-success" role="status">{success}</div>}

      <section className="resume-upload-card">
        <div className="resume-card-heading">
          <div className="resume-heading-icon"><Upload size={21} /></div>
          <div>
            <h3>Upload your resume</h3>
            <p>PDF, DOC or DOCX · Maximum file size 5 MB</p>
          </div>
        </div>

        <input
          ref={fileInputRef}
          type="file"
          accept=".pdf,.doc,.docx,application/pdf,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          onChange={handleFileChange}
          hidden
        />
        {!selectedFile ? (
          <button type="button" className="resume-dropzone" onClick={() => fileInputRef.current?.click()}>
            <div className="upload-icon"><Upload size={25} /></div>
            <span className="upload-title">Choose a resume to upload</span>
            <span className="upload-description">PDF, DOC or DOCX · Maximum file size 5 MB</span>
            <span className="upload-browse">Browse files</span>
          </button>
        ) : (
          <div className="selected-resume">
            <div className="selected-file-icon"><FileText size={23} /></div>
            <div className="selected-file-details">
              <span className="selected-file-name">{selectedFile.name}</span>
              <span className="selected-file-size">{formatFileSize(selectedFile.size)}</span>
            </div>
            <button type="button" className="icon-button" onClick={() => { setSelectedFile(null); fileInputRef.current.value = '' }} aria-label="Remove selected file"><X size={18} /></button>
          </div>
        )}

        <button type="button" className="resume-primary-button" onClick={handleUpload} disabled={uploading}>
          {uploading ? <><LoaderCircle className="resume-spinner" size={17} /> Uploading…</> : <>{selectedFile ? 'Upload this resume' : 'Choose a resume'} <ArrowRight size={17} /></>}
        </button>
        <div className="resume-privacy-note"><ShieldCheck size={16} /><span>Your resume is stored securely with your account.</span></div>
      </section>

      <section className="resume-list-section">
        <div className="resume-list-heading">
          <div>
            <span className="section-eyebrow">YOUR DOCUMENTS</span>
            <h3>Uploaded resumes</h3>
          </div>
          {!loading && <span className="resume-count">{resumes.length} {resumes.length === 1 ? 'resume' : 'resumes'}</span>}
        </div>

        {loading ? (
          <div className="resume-state"><LoaderCircle className="resume-spinner" size={20} /> Loading your resumes…</div>
        ) : loadFailed ? (
          <div className="resume-empty">
            <FileText size={23} />
            <h4>Unable to load resumes</h4>
            <p>Check your connection and try again.</p>
            <button type="button" className="resume-secondary-button" onClick={loadResumes}>Try again</button>
          </div>
        ) : resumes.length === 0 ? (
          <div className="resume-empty"><FileText size={23} /><h4>No resumes uploaded yet</h4><p>Upload a PDF, DOC or DOCX file to see it here.</p></div>
        ) : (
          <div className="resume-list">
            {resumes.map((resume) => {
              const isPdf = resume.fileType === 'PDF'
              const busy = pendingAction === resume.resumeId
              const parsingState = getParsingState(resume.status)
              const parsing = parsingIds.has(resume.resumeId)
              const canRetryParsing = isPdf
                && (parsingState === 'FAILED' || parsingState === 'NOT_PARSED')
              return (
                <article className="resume-item" key={resume.resumeId}>
                  <div className="resume-item-icon"><FileText size={21} /></div>
                  <div className="resume-item-main">
                    <div className="resume-item-title-row">
                      <h4 title={resume.title}>{resume.title}</h4>
                      {resume.primary && <span className="resume-primary-badge"><Star size={13} fill="currentColor" /> Primary</span>}
                    </div>
                    <p className="resume-original-name">{resume.originalFilename}</p>
                    <p className="resume-metadata">{resume.fileType} <span>·</span> {formatFileSize(resume.fileSizeBytes)} <span>·</span> Uploaded {formatUploadDate(resume.uploadedAt)}</p>
                    {isPdf && (
                      <div className={`resume-parse-status resume-parse-status-${parsingState.toLowerCase()}`} role="status">
                        {parsing && <LoaderCircle className="resume-spinner" size={13} />}
                        <span>{PARSING_STATE_LABELS[parsingState] || 'Resume status unavailable'}</span>
                      </div>
                    )}
                    <div className="resume-item-actions">
                      {isPdf ? (
                        <button type="button" className="resume-secondary-button" onClick={() => openPdfPreview(resume)} disabled={previewLoading}>
                          {previewLoading && <LoaderCircle className="resume-spinner" size={15} />}
                          Review Your Resume <ArrowRight size={15} />
                        </button>
                      ) : (
                        <button type="button" className="resume-secondary-button" onClick={() => downloadResume(resume)} disabled={busy}>
                          {busy ? <LoaderCircle className="resume-spinner" size={15} /> : <ArrowDownToLine size={15} />}
                          Download
                        </button>
                      )}
                      {canRetryParsing && !parsing && (
                        <button
                          type="button"
                          className="resume-text-button"
                          onClick={() => { void runParsing(resume.resumeId, true) }}
                          disabled={busy}
                        >
                          <RotateCw size={14} /> Retry parsing
                        </button>
                      )}
                      {isPdf && parsingState === 'PROCESSING' && !parsing && (
                        <button
                          type="button"
                          className="resume-text-button"
                          onClick={() => { void checkParsingStatus(resume.resumeId) }}
                          disabled={busy}
                        >
                          <RefreshCw size={14} /> Check status
                        </button>
                      )}
                      {!resume.primary && <button type="button" className="resume-text-button" onClick={() => handleMakePrimary(resume)} disabled={busy}>Make primary</button>}
                      <button type="button" className="resume-icon-action" onClick={() => handleDelete(resume)} disabled={busy} aria-label={`Delete ${resume.title}`} title="Delete resume"><Trash2 size={16} /></button>
                    </div>
                  </div>
                </article>
              )
            })}
          </div>
        )}
      </section>

      {previewResume && previewUrl && (
        <section className="resume-preview-panel" aria-label={`Preview of ${previewResume.title}`}>
          <div className="resume-preview-heading">
            <div><span className="section-eyebrow">PDF PREVIEW</span><h3>{previewResume.title}</h3></div>
            <button type="button" className="resume-secondary-button" onClick={clearPreview}><X size={16} /> Close preview</button>
          </div>
          <iframe title={`Preview of ${previewResume.originalFilename}`} src={previewUrl} className="resume-preview-frame" />
        </section>
      )}

      {!previewResume && !loading && resumes.some((resume) => resume.fileType === 'PDF') && (
        <section className="resume-review-card">
          <div className="review-card-icon"><FileCheck2 size={22} /></div>
          <div className="review-card-content">
            <span className="section-eyebrow">PDF PREVIEW</span>
            <h3>Review your resume</h3>
            <p>Open a PDF resume from your list to review it here.</p>
          </div>
        </section>
      )}
    </div>
  )
}

export default ResumePage
