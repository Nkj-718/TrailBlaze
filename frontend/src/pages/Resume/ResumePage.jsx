
import { useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Upload,
  FileText,
  FileCheck2,
  ArrowRight,
  X,
  ShieldCheck,
} from 'lucide-react'

function ResumePage() {
  const fileInputRef = useRef(null)
  const navigate = useNavigate()
  const [selectedFile, setSelectedFile] = useState(null)
  const [error, setError] = useState('')

  const handleFileChange = (event) => {
    const file = event.target.files?.[0]

    if (!file) return

    const allowedTypes = [
      'application/pdf',
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    ]

    if (!allowedTypes.includes(file.type)) {
      setError('Please select a PDF or DOCX file.')
      setSelectedFile(null)
      event.target.value = ''
      return
    }

    if (file.size > 5 * 1024 * 1024) {
      setError('The file size must be 5 MB or less.')
      setSelectedFile(null)
      event.target.value = ''
      return
    }

    setError('')
    setSelectedFile(file)
  }

  const removeFile = () => {
    setSelectedFile(null)
    setError('')

    if (fileInputRef.current) {
      fileInputRef.current.value = ''
    }
  }

  const handleUpload = () => {
    if (!selectedFile) {
      fileInputRef.current?.click()
      return
    }

    // Actual upload and background parsing will be connected
    // when the backend resume-processing API is implemented.
    setError(
      'File selection is ready. Resume upload will be enabled when the backend is connected.'
    )
  }

  return (
    <div className="resume-page">
      <section className="resume-intro">
        <span className="section-eyebrow">YOUR CAREER DOCUMENTS</span>
        <h2>Make your resume work for you.</h2>
        <p>
          Upload your resume to help TrailBlaze understand your skills,
          experience and career background. Get insights and identify
          opportunities to improve.
        </p>
      </section>

      <section className="resume-upload-card">
        <div className="resume-card-heading">
          <div className="resume-heading-icon">
            <Upload size={21} />
          </div>

          <div>
            <h3>Upload your resume</h3>
            <p>Start by sharing your latest resume with TrailBlaze.</p>
          </div>
        </div>

        <input
          ref={fileInputRef}
          type="file"
          accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document"
          onChange={handleFileChange}
          hidden
        />

        {!selectedFile ? (
          <button
            type="button"
            className="resume-dropzone"
            onClick={() => fileInputRef.current?.click()}
          >
            <div className="upload-icon">
              <Upload size={25} />
            </div>
            <span className="upload-title">
              Choose a resume to upload
            </span>
            <span className="upload-description">
              PDF or DOCX · Maximum file size 5 MB
            </span>
            <span className="upload-browse">Browse files</span>
          </button>
        ) : (
          <div className="selected-resume">
            <div className="selected-file-icon">
              <FileText size={23} />
            </div>

            <div className="selected-file-details">
              <span className="selected-file-name">
                {selectedFile.name}
              </span>
              <span className="selected-file-size">
                {(selectedFile.size / (1024 * 1024)).toFixed(2)} MB
              </span>
            </div>

            <button
              type="button"
              className="icon-button"
              onClick={removeFile}
              aria-label="Remove selected file"
            >
              <X size={18} />
            </button>
          </div>
        )}

        {error && <p className="resume-error">{error}</p>}

        <button
          type="button"
          className="resume-primary-button"
          onClick={handleUpload}
        >
          {selectedFile ? 'Continue with this resume' : 'Upload Resume'}
          <ArrowRight size={17} />
        </button>

        <div className="resume-privacy-note">
          <ShieldCheck size={16} />
          <span>Your resume is used to support your career guidance.</span>
        </div>
      </section>

      <section className="resume-review-card">
        <div className="review-card-icon">
          <FileCheck2 size={22} />
        </div>

        <div className="review-card-content">
          <span className="section-eyebrow">TARGET A JOB</span>
          <h3>Review your resume</h3>
          <p>
            Have a specific job in mind? Compare your resume with its
            requirements and discover which skills and qualifications
            you may need to strengthen.
          </p>
          <button
            type="button"
            className="resume-secondary-button"
            onClick={() => navigate('/resume/review')}
          >
            Review My Resume
            <ArrowRight size={17} />
          </button>
        </div>
      </section>
    </div>
  )
}

export default ResumePage
