
import { useCallback, useEffect, useState } from 'react'
import {
  ArrowUpRight,
  BriefcaseBusiness,
  Check,
  Code2,
  ExternalLink,
  GraduationCap,
  MapPin,
  Pencil,
  Plus,
  Save,
  Trash2,
  UserRound,
  X,
} from 'lucide-react'
import api from '../../services/api'

const PROFILE_URL = '/users/me/profile'

const EMPTY_PROFILE = {
  fullName: '',
  currentEducation: '',
  fieldOfStudy: '',
  yearsOfExperience: '0',
  presentRole: '',
  targetCareerRole: '',
  city: '',
  country: '',
  bio: '',
}

const EMPTY_EDUCATION = {
  institution: '',
  qualification: '',
  fieldOfStudy: '',
  startDate: '',
  endDate: '',
  currentlyStudying: false,
  grade: '',
  description: '',
}

const EMPTY_EXPERIENCE = {
  organization: '',
  role: '',
  employmentType: '',
  location: '',
  startDate: '',
  endDate: '',
  currentlyWorking: false,
  description: '',
}

const EMPTY_PROJECT = {
  title: '',
  description: '',
  role: '',
  startDate: '',
  endDate: '',
  links: [],
}

const EMPTY_SOCIAL = {
  platform: 'GITHUB',
  profileUrl: '',
}

const SOCIAL_PLATFORMS = [
  'GITHUB',
  'LINKEDIN',
  'LEETCODE',
  'HACKERRANK',
  'CODEFORCES',
  'PORTFOLIO',
  'OTHER',
]

function toMonthInputValue(date) {
  if (!date) return ''
  return String(date).slice(0, 7)
}

function toApiDate(month) {
  if (!month) return null

  // Convert YYYY-MM into YYYY-MM-01 for backend storage.
  return /^\d{4}-\d{2}$/.test(month)
    ? `${month}-01`
    : null
}

function formatDate(date) {
  if (!date) return ''

  return new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
    month: 'short',
    year: 'numeric',
  })
}

function dateRange(start, end, current) {
  const first = formatDate(start)
  const last = current ? 'Present' : formatDate(end)

  if (!first) return last
  return `${first} — ${last || 'Present'}`
}

function formatPlatform(platform) {
  const names = {
    GITHUB: 'GitHub',
    LINKEDIN: 'LinkedIn',
    LEETCODE: 'LeetCode',
    HACKERRANK: 'HackerRank',
    CODEFORCES: 'Codeforces',
    PORTFOLIO: 'Portfolio',
    OTHER: 'Other',
  }

  return names[platform] || platform
}

function SectionHeading({ icon: Icon, title, description, onAdd }) {
  return (
    <div className="career-section-heading">
      <div className="career-section-heading-main">
        <span className="career-section-icon">
          <Icon size={19} />
        </span>

        <div>
          <h3>{title}</h3>
          <p>{description}</p>
        </div>
      </div>

      {onAdd && (
        <button className="career-add-button" onClick={onAdd}>
          <Plus size={16} />
          Add
        </button>
      )}
    </div>
  )
}

function EmptyState({ message, action, onAdd }) {
  return (
    <div className="career-empty">
      <p>{message}</p>
      {onAdd && (
        <button className="career-empty-action" onClick={onAdd}>
          <Plus size={15} />
          {action}
        </button>
      )}
    </div>
  )
}

function EditorField({
  label,
  name,
  value,
  onChange,
  type = 'text',
  placeholder,
  required = false,
  options,
  disabled = false,
}) {
  return (
    <div className="career-editor-field">
      <label htmlFor={`editor-${name}`}>
        {label}{required && <span> *</span>}
      </label>

      {options ? (
        <select
          id={`editor-${name}`}
          name={name}
          value={value ?? ''}
          onChange={onChange}
          required={required}
          disabled={disabled}
        >
          <option value="">Select {label.toLowerCase()}</option>
          {options.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
      ) : type === 'textarea' ? (
        <textarea
          id={`editor-${name}`}
          name={name}
          value={value ?? ''}
          onChange={onChange}
          placeholder={placeholder}
          required={required}
          rows={4}
          disabled={disabled}
        />
      ) : (
        <input
          id={`editor-${name}`}
          name={name}
          type={type}
          value={value ?? ''}
          onChange={onChange}
          placeholder={placeholder}
          required={required}
          disabled={disabled}
        />
      )}
    </div>
  )
}

function ProfilePage() {
  const [profile, setProfile] = useState(EMPTY_PROFILE)
  const [email, setEmail] = useState('')
  const [onboardingCompleted, setOnboardingCompleted] = useState(false)

  const [education, setEducation] = useState([])
  const [experience, setExperience] = useState([])
  const [projects, setProjects] = useState([])
  const [socialLinks, setSocialLinks] = useState([])

  const [loading, setLoading] = useState(true)
  const [sectionLoading, setSectionLoading] = useState({})
  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [editor, setEditor] = useState(null)
  const [editorData, setEditorData] = useState({})
  const [editorError, setEditorError] = useState('')

  const loadData = useCallback(async () => {
    setLoading(true)
    setError('')

    const requests = await Promise.allSettled([
      api.get(PROFILE_URL),
      api.get('/users/me/education'),
      api.get('/users/me/experience'),
      api.get('/users/me/projects'),
      api.get('/users/me/social-links'),
    ])

    const [profileResult, educationResult, experienceResult, projectsResult, socialResult] = requests

    if (profileResult.status === 'fulfilled') {
      const data = profileResult.value.data

      setProfile({
        fullName: data.fullName || '',
        currentEducation: data.currentEducation || '',
        fieldOfStudy: data.fieldOfStudy || '',
        yearsOfExperience: data.yearsOfExperience?.toString() ?? '0',
        presentRole: data.presentRole || '',
        targetCareerRole: data.targetCareerRole || '',
        city: data.city || '',
        country: data.country || '',
        bio: data.bio || '',
      })

      setEmail(data.email || '')
      setOnboardingCompleted(Boolean(data.onboardingCompleted))
    } else {
      setError(
        profileResult.reason?.response?.data?.message ||
        'Unable to load your basic profile.'
      )
    }

    if (educationResult.status === 'fulfilled') {
      setEducation(educationResult.value.data || [])
    }

    if (experienceResult.status === 'fulfilled') {
      setExperience(experienceResult.value.data || [])
    }

    if (projectsResult.status === 'fulfilled') {
      setProjects(projectsResult.value.data || [])
    }

    if (socialResult.status === 'fulfilled') {
      setSocialLinks(socialResult.value.data || [])
    }

    const failedSections = requests
      .map((result, index) => result.status === 'rejected' ? index : null)
      .filter((index) => index !== null)

    if (failedSections.length > 0 && profileResult.status === 'fulfilled') {
      setError('Some profile sections could not be loaded. Refresh the page to try again.')
    }

    setLoading(false)
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  function openEditor(type, record = null) {
    const defaults = {
      profile: profile,
      education: EMPTY_EDUCATION,
      experience: EMPTY_EXPERIENCE,
      project: EMPTY_PROJECT,
      social: EMPTY_SOCIAL,
    }

    setEditor({ type, id: record?.educationId || record?.experienceId || record?.projectId || record?.socialLinkId || null })
    const initialData = record
      ? { ...record }
      : { ...defaults[type] }

    if (['education', 'experience', 'project'].includes(type)) {
      initialData.startDate = toMonthInputValue(initialData.startDate)
      initialData.endDate = toMonthInputValue(initialData.endDate)
    }

    if (
      (type === 'education' && initialData.currentlyStudying) ||
      (type === 'experience' && initialData.currentlyWorking)
    ) {
      initialData.endDate = ''
    }

    setEditorData(initialData)
    setEditorError('')
    setSuccess('')
  }

  function closeEditor() {
    if (saving) return
    setEditor(null)
    setEditorData({})
    setEditorError('')
  }

  function handleEditorChange(event) {
    const { name, value, type, checked } = event.target
    
    setEditorData((previous) => {
      const updated = {
        ...previous,
        [name]: type === 'checkbox' ? checked : value,
      }
    
      if (
        type === 'checkbox' &&
        checked &&
        ['currentlyStudying', 'currentlyWorking'].includes(name)
      ) {
        updated.endDate = ''
      }
    
      return updated
    })
  }

  function handleLinkChange(index, name, value) {
    setEditorData((previous) => ({
      ...previous,
      links: previous.links.map((link, i) =>
        i === index ? { ...link, [name]: value } : link
      ),
    }))
  }

  function addProjectLink() {
    setEditorData((previous) => ({
      ...previous,
      links: [
        ...(previous.links || []),
        { linkType: 'GITHUB', label: '', url: '' },
      ],
    }))
  }

  function removeProjectLink(index) {
    setEditorData((previous) => ({
      ...previous,
      links: previous.links.filter((_, i) => i !== index),
    }))
  }

  async function saveProfile() {
    const years = Number(editorData.yearsOfExperience)

    if (
      !editorData.fullName?.trim() ||
      !editorData.currentEducation?.trim() ||
      !editorData.fieldOfStudy?.trim() ||
      !editorData.targetCareerRole?.trim()
    ) {
      throw new Error('Complete all required profile fields.')
    }

    if (!Number.isFinite(years) || years < 0 || years > 999.9) {
      throw new Error('Enter a valid number of years of experience.')
    }

    const payload = {
      ...editorData,
      fullName: editorData.fullName.trim(),
      currentEducation: editorData.currentEducation.trim(),
      fieldOfStudy: editorData.fieldOfStudy.trim(),
      yearsOfExperience: years,
      presentRole: editorData.presentRole?.trim() || null,
      targetCareerRole: editorData.targetCareerRole.trim(),
      city: editorData.city?.trim() || null,
      country: editorData.country?.trim() || null,
      bio: editorData.bio?.trim() || null,
    }

    const response = await api.put(PROFILE_URL, payload)
    const data = response.data

    setProfile({
      fullName: data.fullName || '',
      currentEducation: data.currentEducation || '',
      fieldOfStudy: data.fieldOfStudy || '',
      yearsOfExperience: data.yearsOfExperience?.toString() ?? '0',
      presentRole: data.presentRole || '',
      targetCareerRole: data.targetCareerRole || '',
      city: data.city || '',
      country: data.country || '',
      bio: data.bio || '',
    })

    setEmail(data.email || email)
    setOnboardingCompleted(Boolean(data.onboardingCompleted))
  }

  async function saveRecord() {
    const type = editor.type
    const id = editor.id
    const data = { ...editorData }

    if (type === 'profile') {
      await saveProfile()
      return
    }

    const config = {
      education: {
        url: '/users/me/education',
        key: 'educationId',
        setter: setEducation,
      },
      experience: {
        url: '/users/me/experience',
        key: 'experienceId',
        setter: setExperience,
      },
      project: {
        url: '/users/me/projects',
        key: 'projectId',
        setter: setProjects,
      },
      social: {
        url: '/users/me/social-links',
        key: 'socialLinkId',
        setter: setSocialLinks,
      },
    }[type]

    if (!config) return

    if (type === 'education' && !data.institution?.trim()) {
      throw new Error('Institution is required.')
    }

    if (type === 'experience' && !data.organization?.trim()) {
      throw new Error('Organization is required.')
    }

    if (type === 'project' && !data.title?.trim()) {
      throw new Error('Project title is required.')
    }

    if (type === 'social' && !data.profileUrl?.trim()) {
      throw new Error('Profile URL is required.')
    }

    const payload = { ...data }

    if (['education', 'experience', 'project'].includes(type)) {
      const isOngoing =
        (type === 'education' && data.currentlyStudying) ||
        (type === 'experience' && data.currentlyWorking)
    
      payload.startDate = toApiDate(data.startDate)
      payload.endDate = isOngoing
        ? null
        : toApiDate(data.endDate)
    }

    let response

    if (id) {
      response = await api.put(`${config.url}/${id}`, payload)
    } else {
      response = await api.post(config.url, payload)
    }

    const saved = response.data

    config.setter((previous) => {
      if (id) {
        return previous.map((item) =>
          item[config.key] === id ? saved : item
        )
      }

      return [saved, ...previous]
    })
  }

  async function handleSave(event) {
    event.preventDefault()
    setSaving(true)
    setEditorError('')
    setError('')
    setSuccess('')

    try {
      await saveRecord()
      setSuccess('Changes saved successfully.')
      setEditor(null)
      setEditorData({})
    } catch (err) {
      setEditorError(
        err.message && !err.response
          ? err.message
          : err.response?.data?.detail ||
            err.response?.data?.message ||
            'Unable to save your changes.'
      )
    } finally {
      setSaving(false)
    }
  }

  async function handleDelete(type, record) {
    const configs = {
      education: {
        url: '/users/me/education',
        id: record.educationId,
        setter: setEducation,
      },
      experience: {
        url: '/users/me/experience',
        id: record.experienceId,
        setter: setExperience,
      },
      project: {
        url: '/users/me/projects',
        id: record.projectId,
        setter: setProjects,
      },
      social: {
        url: '/users/me/social-links',
        id: record.socialLinkId,
        setter: setSocialLinks,
      },
    }

    const config = configs[type]
    if (!config?.id) return

    if (!window.confirm('Are you sure you want to delete this record?')) {
      return
    }

    try {
      await api.delete(`${config.url}/${config.id}`)
      config.setter((previous) =>
        previous.filter((item) => {
          const key = {
            education: 'educationId',
            experience: 'experienceId',
            project: 'projectId',
            social: 'socialLinkId',
          }[type]

          return item[key] !== config.id
        })
      )
      setSuccess('Record deleted successfully.')
      setError('')
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to delete this record.'
      )
    }
  }

  function renderEditor() {
    if (!editor) return null

    const type = editor.type
    const isEditing = Boolean(editor.id)

    const titles = {
      profile: 'Personal and career information',
      education: 'Education',
      experience: 'Work experience',
      project: 'Project',
      social: 'Social profile',
    }

    return (
      <div className="career-editor-overlay">
        <form className="career-editor" onSubmit={handleSave}>
          <div className="career-editor-header">
            <div>
              <span className="section-eyebrow">
                {isEditing ? 'EDIT RECORD' : 'ADD RECORD'}
              </span>
              <h3>{titles[type]}</h3>
            </div>

            <button
              type="button"
              className="career-icon-button"
              onClick={closeEditor}
              aria-label="Close editor"
            >
              <X size={19} />
            </button>
          </div>

          <div className="career-editor-body">
            {type === 'profile' && (
              <>
                <div className="career-editor-grid">
                  <EditorField label="Full name" name="fullName" value={editorData.fullName} onChange={handleEditorChange} required />
                  <EditorField label="Email address" name="email" value={email} disabled />
                  <EditorField label="City" name="city" value={editorData.city} onChange={handleEditorChange} />
                  <EditorField label="Country" name="country" value={editorData.country} onChange={handleEditorChange} />
                  <EditorField
                    label="Current education"
                    name="currentEducation"
                    value={editorData.currentEducation}
                    onChange={handleEditorChange}
                    required
                    options={[
                      'High School', 'Diploma', 'Undergraduate', 'Graduate',
                      'Postgraduate', 'Doctorate', 'Other',
                    ].map((value) => ({ value, label: value }))}
                  />
                  <EditorField label="Field of study" name="fieldOfStudy" value={editorData.fieldOfStudy} onChange={handleEditorChange} required />
                  <EditorField label="Years of experience" name="yearsOfExperience" type="number" value={editorData.yearsOfExperience} onChange={handleEditorChange} required />
                  <EditorField label="Current role" name="presentRole" value={editorData.presentRole} onChange={handleEditorChange} />
                  <EditorField label="Target career role" name="targetCareerRole" value={editorData.targetCareerRole} onChange={handleEditorChange} required />
                </div>
                <EditorField label="Professional summary" name="bio" type="textarea" value={editorData.bio} onChange={handleEditorChange} />
              </>
            )}

            {type === 'education' && (
              <>
                <div className="career-editor-grid">
                  <EditorField
                    label="Institution"
                    name="institution"
                    value={editorData.institution}
                    onChange={handleEditorChange}
                    required
                  />
            
                  <EditorField
                    label="Qualification"
                    name="qualification"
                    value={editorData.qualification}
                    onChange={handleEditorChange}
                    required
                  />
            
                  <EditorField
                    label="Field of study"
                    name="fieldOfStudy"
                    value={editorData.fieldOfStudy}
                    onChange={handleEditorChange}
                  />
            
                  <EditorField
                    label="Grade / CGPA"
                    name="grade"
                    value={editorData.grade}
                    onChange={handleEditorChange}
                  />
            
                  <EditorField
                    label="Start date (MM/YYYY)"
                    name="startDate"
                    type="month"
                    value={editorData.startDate}
                    onChange={handleEditorChange}
                  />
            
                  {!editorData.currentlyStudying && (
                    <EditorField
                      label="End date (MM/YYYY)"
                      name="endDate"
                      type="month"
                      value={editorData.endDate}
                      onChange={handleEditorChange}
                    />
                  )}
                </div>
                
                <label className="career-checkbox">
                  <input
                    type="checkbox"
                    name="currentlyStudying"
                    checked={Boolean(editorData.currentlyStudying)}
                    onChange={handleEditorChange}
                  />
                  I am currently studying here
                </label>
                
                <EditorField
                  label="Description"
                  name="description"
                  type="textarea"
                  value={editorData.description}
                  onChange={handleEditorChange}
                />
              </>
            )}

            {type === 'experience' && (
              <>
                <div className="career-editor-grid">
                  <EditorField
                    label="Organization"
                    name="organization"
                    value={editorData.organization}
                    onChange={handleEditorChange}
                    required
                  />
            
                  <EditorField
                    label="Role"
                    name="role"
                    value={editorData.role}
                    onChange={handleEditorChange}
                    required
                  />
            
                  <EditorField
                    label="Employment type"
                    name="employmentType"
                    value={editorData.employmentType}
                    onChange={handleEditorChange}
                    options={[
                      'FULL_TIME',
                      'PART_TIME',
                      'INTERNSHIP',
                      'CONTRACT',
                      'FREELANCE',
                      'OTHER',
                    ].map((value) => ({
                      value,
                      label: value.replace('_', ' '),
                    }))}
                  />
            
                  <EditorField
                    label="Location"
                    name="location"
                    value={editorData.location}
                    onChange={handleEditorChange}
                  />
            
                  <EditorField
                    label="Start date (MM/YYYY)"
                    name="startDate"
                    type="month"
                    value={editorData.startDate}
                    onChange={handleEditorChange}
                  />
            
                  {!editorData.currentlyWorking && (
                    <EditorField
                      label="End date (MM/YYYY)"
                      name="endDate"
                      type="month"
                      value={editorData.endDate}
                      onChange={handleEditorChange}
                    />
                  )}
                </div>
                
                <label className="career-checkbox">
                  <input
                    type="checkbox"
                    name="currentlyWorking"
                    checked={Boolean(editorData.currentlyWorking)}
                    onChange={handleEditorChange}
                  />
                  I currently work here
                </label>
                
                <EditorField
                  label="Description"
                  name="description"
                  type="textarea"
                  value={editorData.description}
                  onChange={handleEditorChange}
                />
              </>
            )}

            {type === 'project' && (
              <>
                <div className="career-editor-grid">
                  <EditorField
                    label="Project title"
                    name="title"
                    value={editorData.title}
                    onChange={handleEditorChange}
                    required
                  />

                  <EditorField
                    label="Your role"
                    name="role"
                    value={editorData.role}
                    onChange={handleEditorChange}
                  />

                  <EditorField
                    label="Start date (MM/YYYY)"
                    name="startDate"
                    type="month"
                    value={editorData.startDate}
                    onChange={handleEditorChange}
                  />

                  <EditorField
                    label="End date (MM/YYYY)"
                    name="endDate"
                    type="month"
                    value={editorData.endDate}
                    onChange={handleEditorChange}
                  />
                </div>

                <EditorField
                  label="Project description"
                  name="description"
                  type="textarea"
                  value={editorData.description}
                  onChange={handleEditorChange}
                />

                <div className="career-links-editor">
                  <div className="career-links-editor-heading">
                    <strong>Project links</strong>

                    <button
                      type="button"
                      className="career-text-button"
                      onClick={addProjectLink}
                    >
                      <Plus size={14} /> Add link
                    </button>
                  </div>

                  {(editorData.links || []).map((link, index) => (
                    <div className="career-project-link-row" key={index}>
                      <select
                        value={link.linkType || 'GITHUB'}
                        onChange={(event) =>
                          handleLinkChange(index, 'linkType', event.target.value)
                        }
                      >
                        <option value="GITHUB">GitHub</option>
                        <option value="LIVE_DEMO">Live Demo</option>
                        <option value="DOCUMENTATION">Documentation</option>
                        <option value="OTHER">Other</option>
                      </select>
                      
                      <input
                        value={link.label || ''}
                        onChange={(event) =>
                          handleLinkChange(index, 'label', event.target.value)
                        }
                        placeholder="Link label"
                      />

                      <input
                        value={link.url || ''}
                        onChange={(event) =>
                          handleLinkChange(index, 'url', event.target.value)
                        }
                        placeholder="https://..."
                        type="url"
                      />

                      <button
                        type="button"
                        className="career-icon-button danger"
                        onClick={() => removeProjectLink(index)}
                        aria-label="Remove project link"
                      >
                        <Trash2 size={16} />
                      </button>
                    </div>
                  ))}
                </div>
              </>
            )}

            {type === 'social' && (
              <div className="career-editor-grid">
                <EditorField
                  label="Platform"
                  name="platform"
                  value={editorData.platform}
                  onChange={handleEditorChange}
                  required
                  options={SOCIAL_PLATFORMS.map((value) => ({
                    value,
                    label: formatPlatform(value),
                  }))}
                />
                <EditorField label="Profile URL" name="profileUrl" type="url" value={editorData.profileUrl} onChange={handleEditorChange} placeholder="https://..." required />
              </div>
            )}

            {editorError && (
              <div className="profile-message profile-message-error" role="alert">
                {editorError}
              </div>
            )}
          </div>

          <div className="career-editor-footer">
            <button type="button" className="career-cancel-button" onClick={closeEditor} disabled={saving}>
              Cancel
            </button>
            <button type="submit" className="profile-save-button" disabled={saving}>
              {saving ? 'Saving...' : 'Save changes'}
              {!saving && <Save size={16} />}
            </button>
          </div>
        </form>
      </div>
    )
  }

  if (loading) {
    return (
      <section className="profile-page">
        <div className="profile-loading">Loading your career profile...</div>
      </section>
    )
  }

  return (
    <section className="profile-page career-profile-page">
      <div className="career-profile-intro">
        <div>
          <span className="section-eyebrow">YOUR CAREER IDENTITY</span>
          <h2>Career profile</h2>
          <p>
            Your professional journey, experience and projects in one place.
            Keep your profile updated as your skills and ambitions grow.
          </p>
        </div>

        <button className="career-edit-profile-button" onClick={() => openEditor('profile')}>
          <Pencil size={16} />
          Edit profile
        </button>
      </div>

      {error && (
        <div className="profile-message profile-message-error" role="alert">
          {error}
          <button type="button" onClick={loadData}>Retry</button>
        </div>
      )}

      {success && (
        <div className="profile-message profile-message-success" role="status">
          <Check size={16} />
          {success}
        </div>
      )}

      <div className="career-identity-card">
        <div className="career-avatar">
          <UserRound size={29} />
        </div>

        <div className="career-identity-content">
          <div className="career-identity-name-row">
            <h2>{profile.fullName || 'Your name'}</h2>
            {onboardingCompleted && <span className="career-complete-tag"><Check size={13} /> Profile complete</span>}
          </div>

          <p className="career-identity-role">
            {profile.presentRole || profile.currentEducation || 'Add your current role'}
          </p>

          <div className="career-identity-meta">
            {email && <span>{email}</span>}
            {(profile.city || profile.country) && (
              <span><MapPin size={14} /> {[profile.city, profile.country].filter(Boolean).join(', ')}</span>
            )}
          </div>

          {profile.bio && <p className="career-identity-bio">{profile.bio}</p>}
        </div>

        <div className="career-target">
          <span>CAREER GOAL</span>
          <strong>{profile.targetCareerRole || 'Not specified'}</strong>
        </div>
      </div>

      <div className="career-summary-grid">
        <div className="career-summary-card">
          <span>EDUCATION</span>
          <strong>{education.length}</strong>
          <small>Academic records</small>
        </div>
        <div className="career-summary-card">
          <span>EXPERIENCE</span>
          <strong>{experience.length}</strong>
          <small>Work records</small>
        </div>
        <div className="career-summary-card">
          <span>PROJECTS</span>
          <strong>{projects.length}</strong>
          <small>Portfolio projects</small>
        </div>
        <div className="career-summary-card">
          <span>EXPERIENCE YEARS</span>
          <strong>{profile.yearsOfExperience || '0'}</strong>
          <small>Years reported</small>
        </div>
      </div>

      <div className="career-profile-section">
        <SectionHeading
          icon={GraduationCap}
          title="Education"
          description="Your academic background and qualifications."
          onAdd={() => openEditor('education')}
        />

        {education.length === 0 ? (
          <EmptyState message="No education records added yet." action="Add education" onAdd={() => openEditor('education')} />
        ) : (
          <div className="career-record-list">
            {education.map((item) => (
              <article className="career-record" key={item.educationId}>
                <div className="career-record-icon"><GraduationCap size={19} /></div>
                <div className="career-record-content">
                  <h4>{item.qualification}</h4>
                  <strong>{item.institution}</strong>
                  <p>{item.fieldOfStudy}</p>
                  <small>{dateRange(item.startDate, item.endDate, item.currentlyStudying)}</small>
                  {item.grade && <span className="career-record-detail">Grade: {item.grade}</span>}
                  {item.description && <p className="career-record-description">{item.description}</p>}
                </div>
                <div className="career-record-actions">
                  <button className="career-icon-button" onClick={() => openEditor('education', item)} aria-label="Edit education"><Pencil size={16} /></button>
                  <button className="career-icon-button danger" onClick={() => handleDelete('education', item)} aria-label="Delete education"><Trash2 size={16} /></button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      <div className="career-profile-section">
        <SectionHeading
          icon={BriefcaseBusiness}
          title="Experience"
          description="Your employment, internships and professional experience."
          onAdd={() => openEditor('experience')}
        />

        {experience.length === 0 ? (
          <EmptyState message="No experience records added yet." action="Add experience" onAdd={() => openEditor('experience')} />
        ) : (
          <div className="career-record-list">
            {experience.map((item) => (
              <article className="career-record" key={item.experienceId}>
                <div className="career-record-icon"><BriefcaseBusiness size={19} /></div>
                <div className="career-record-content">
                  <h4>{item.role}</h4>
                  <strong>{item.organization}</strong>
                  <p>{[item.employmentType, item.location].filter(Boolean).join(' · ')}</p>
                  <small>{dateRange(item.startDate, item.endDate, item.currentlyWorking)}</small>
                  {item.description && <p className="career-record-description">{item.description}</p>}
                </div>
                <div className="career-record-actions">
                  <button className="career-icon-button" onClick={() => openEditor('experience', item)} aria-label="Edit experience"><Pencil size={16} /></button>
                  <button className="career-icon-button danger" onClick={() => handleDelete('experience', item)} aria-label="Delete experience"><Trash2 size={16} /></button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      <div className="career-profile-section">
        <SectionHeading
          icon={Code2}
          title="Projects"
          description="Showcase the work you've built and the technologies you've explored."
          onAdd={() => openEditor('project')}
        />

        {projects.length === 0 ? (
          <EmptyState message="No projects added yet." action="Add project" onAdd={() => openEditor('project')} />
        ) : (
          <div className="career-project-grid">
            {projects.map((item) => (
              <article className="career-project-card" key={item.projectId}>
                <div className="career-project-card-top">
                  <span className="career-project-icon"><Code2 size={19} /></span>
                  <div className="career-record-actions">
                    <button className="career-icon-button" onClick={() => openEditor('project', item)} aria-label="Edit project"><Pencil size={16} /></button>
                    <button className="career-icon-button danger" onClick={() => handleDelete('project', item)} aria-label="Delete project"><Trash2 size={16} /></button>
                  </div>
                </div>
                <h4>{item.title}</h4>
                {item.role && <span className="career-project-role">{item.role}</span>}
                <p>{item.description || 'No description provided.'}</p>
                {(item.startDate || item.endDate) && (
                  <small className="career-project-date">{dateRange(item.startDate, item.endDate, false)}</small>
                )}
                {item.links?.length > 0 && (
                  <div className="career-project-links">
                    {item.links.map((link) => (
                      <a key={link.projectLinkId || link.url} href={link.url} target="_blank" rel="noreferrer">
                        {link.linkType === 'GITHUB' ? <Code2 size={14} /> : <ExternalLink size={14} />}
                        {link.label || link.linkType}
                        <ArrowUpRight size={13} />
                      </a>
                    ))}
                  </div>
                )}
              </article>
            ))}
          </div>
        )}
      </div>

      <div className="career-profile-section">
        <SectionHeading
          icon={ExternalLink}
          title="Social profiles"
          description="Connect your professional and coding profiles."
          onAdd={() => openEditor('social')}
        />

        {socialLinks.length === 0 ? (
          <EmptyState message="No external profiles linked yet." action="Add profile link" onAdd={() => openEditor('social')} />
        ) : (
          <div className="career-social-grid">
            {socialLinks.map((item) => (
              <article className="career-social-card" key={item.socialLinkId}>
                <div className="career-social-icon">
                  {item.platform === 'GITHUB' ? <Code2 size={19} /> : item.platform === 'LINKEDIN' ? <BriefcaseBusiness size={19} /> : <ExternalLink size={19} />}
                </div>
                <div className="career-social-content">
                  <strong>{formatPlatform(item.platform)}</strong>
                  <a href={item.profileUrl} target="_blank" rel="noreferrer">
                    Visit profile <ArrowUpRight size={13} />
                  </a>
                </div>
                <div className="career-record-actions">
                  <button className="career-icon-button" onClick={() => openEditor('social', item)} aria-label="Edit social link"><Pencil size={16} /></button>
                  <button className="career-icon-button danger" onClick={() => handleDelete('social', item)} aria-label="Delete social link"><Trash2 size={16} /></button>
                </div>
              </article>
            ))}
          </div>
        )}
      </div>

      {renderEditor()}
    </section>
  )
}

export default ProfilePage
