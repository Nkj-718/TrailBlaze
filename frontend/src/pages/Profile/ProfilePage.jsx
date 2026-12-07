
import { useEffect, useState } from 'react'
import {
  ArrowRight,
  BriefcaseBusiness,
  Check,
  GraduationCap,
  MapPin,
  Save,
  UserRound,
} from 'lucide-react'
import api from '../../services/api'

const initialForm = {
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

function ProfilePage() {
  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [onboardingCompleted, setOnboardingCompleted] = useState(false)
  const [email, setEmail] = useState('')

  useEffect(() => {
    let active = true

    async function loadProfile() {
      try {
        const response = await api.get('/users/me/profile')
        const profile = response.data

        if (!active) return

        setForm({
          fullName: profile.fullName || '',
          currentEducation: profile.currentEducation || '',
          fieldOfStudy: profile.fieldOfStudy || '',
          yearsOfExperience:
            profile.yearsOfExperience?.toString() ?? '0',
          presentRole: profile.presentRole || '',
          targetCareerRole: profile.targetCareerRole || '',
          city: profile.city || '',
          country: profile.country || '',
          bio: profile.bio || '',
        })

        setEmail(profile.email || '')
        setOnboardingCompleted(Boolean(profile.onboardingCompleted))
      } catch (err) {
        if (!active) return

        setError(
          err.response?.data?.detail ||
          err.response?.data?.message ||
          'Unable to load your profile. Please try again.'
        )
      } finally {
        if (active) setLoading(false)
      }
    }

    loadProfile()

    return () => {
      active = false
    }
  }, [])

  function handleChange(event) {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))

    setError('')
    setSuccess('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')

    if (!form.fullName.trim() || form.fullName.trim().length < 2) {
      setError('Please enter your full name.')
      return
    }

    if (
      !form.currentEducation.trim() ||
      !form.fieldOfStudy.trim() ||
      !form.targetCareerRole.trim()
    ) {
      setError('Please complete all required profile fields.')
      return
    }

    const experience = Number(form.yearsOfExperience)

    if (
      !Number.isFinite(experience) ||
      experience < 0 ||
      !/^\d{1,3}(\.\d)?$/.test(form.yearsOfExperience)
    ) {
      setError('Enter a valid experience value, such as 0, 1.5 or 3.')
      return
    }

    setSaving(true)

    try {
      const payload = {
        ...form,
        fullName: form.fullName.trim(),
        currentEducation: form.currentEducation.trim(),
        fieldOfStudy: form.fieldOfStudy.trim(),
        yearsOfExperience: experience,
        presentRole: form.presentRole.trim() || null,
        targetCareerRole: form.targetCareerRole.trim(),
        city: form.city.trim() || null,
        country: form.country.trim() || null,
        bio: form.bio.trim() || null,
      }

      const response = await api.put('/users/me/profile', payload)
      const profile = response.data

      setOnboardingCompleted(Boolean(profile.onboardingCompleted))
      setEmail(profile.email || email)
      setSuccess('Your profile has been saved successfully.')
    } catch (err) {
      setError(
        err.response?.data?.detail ||
        err.response?.data?.message ||
        'Unable to save your profile. Please try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return (
      <section className="profile-page">
        <div className="profile-loading">Loading your profile...</div>
      </section>
    )
  }

  return (
    <section className="profile-page">
      <div className="profile-intro">
        <div>
          <span className="section-eyebrow">
            {onboardingCompleted ? 'YOUR CAREER IDENTITY' : 'GETTING STARTED'}
          </span>

          <h2>
            {onboardingCompleted
              ? 'Your professional profile'
              : 'Let’s build your career profile.'}
          </h2>

          <p>
            Tell us about your background and ambitions. TrailBlaze uses
            this information to personalize your skill analysis and career
            recommendations.
          </p>
        </div>

        <div className="profile-completion">
          <span className="profile-completion-icon">
            {onboardingCompleted ? <Check size={19} /> : <UserRound size={19} />}
          </span>
          <span>
            <strong>
              {onboardingCompleted ? 'Profile complete' : 'Profile setup'}
            </strong>
            <small>
              {onboardingCompleted
                ? 'Your onboarding information is saved'
                : 'Complete the required fields to continue'}
            </small>
          </span>
        </div>
      </div>

      <form className="profile-form" onSubmit={handleSubmit}>
        <div className="profile-section-heading">
          <span className="profile-section-icon">
            <UserRound size={19} />
          </span>
          <div>
            <h3>Personal information</h3>
            <p>Basic information about you.</p>
          </div>
        </div>

        <div className="profile-grid">
          <div className="profile-field">
            <label htmlFor="fullName">Full name <span>*</span></label>
            <input
              id="fullName"
              name="fullName"
              value={form.fullName}
              onChange={handleChange}
              placeholder="Enter your full name"
              maxLength={150}
              required
            />
          </div>

          <div className="profile-field">
            <label htmlFor="profileEmail">Email address</label>
            <input
              id="profileEmail"
              value={email}
              readOnly
              placeholder="Your registered email"
            />
            <small className="profile-field-hint">
              Your registered email cannot be changed here.
            </small>
          </div>

          <div className="profile-field">
            <label htmlFor="city">City</label>
            <input
              id="city"
              name="city"
              value={form.city}
              onChange={handleChange}
              placeholder="e.g. Jabalpur"
              maxLength={100}
            />
          </div>

          <div className="profile-field">
            <label htmlFor="country">Country</label>
            <input
              id="country"
              name="country"
              value={form.country}
              onChange={handleChange}
              placeholder="e.g. India"
              maxLength={100}
            />
          </div>
        </div>

        <div className="profile-divider" />

        <div className="profile-section-heading">
          <span className="profile-section-icon">
            <GraduationCap size={20} />
          </span>
          <div>
            <h3>Education and experience</h3>
            <p>Help us understand your current professional background.</p>
          </div>
        </div>

        <div className="profile-grid">
          <div className="profile-field">
            <label htmlFor="currentEducation">Highest/current education <span>*</span></label>
            <select
              id="currentEducation"
              name="currentEducation"
              value={form.currentEducation}
              onChange={handleChange}
              required
            >
              <option value="">Select your education</option>
              <option value="High School">High School</option>
              <option value="Diploma">Diploma</option>
              <option value="Undergraduate">Undergraduate</option>
              <option value="Graduate">Graduate</option>
              <option value="Postgraduate">Postgraduate</option>
              <option value="Doctorate">Doctorate</option>
              <option value="Other">Other</option>
            </select>
          </div>

          <div className="profile-field">
            <label htmlFor="fieldOfStudy">Field of study <span>*</span></label>
            <input
              id="fieldOfStudy"
              name="fieldOfStudy"
              value={form.fieldOfStudy}
              onChange={handleChange}
              placeholder="e.g. Computer Science"
              maxLength={150}
              required
            />
          </div>

          <div className="profile-field">
            <label htmlFor="yearsOfExperience">Years of experience <span>*</span></label>
            <input
              id="yearsOfExperience"
              name="yearsOfExperience"
              type="number"
              min="0"
              max="999.9"
              step="0.1"
              value={form.yearsOfExperience}
              onChange={handleChange}
              required
            />
          </div>

          <div className="profile-field">
            <label htmlFor="presentRole">Current role</label>
            <input
              id="presentRole"
              name="presentRole"
              value={form.presentRole}
              onChange={handleChange}
              placeholder="e.g. Student, Developer"
              maxLength={150}
            />
          </div>
        </div>

        <div className="profile-divider" />

        <div className="profile-section-heading">
          <span className="profile-section-icon">
            <BriefcaseBusiness size={19} />
          </span>
          <div>
            <h3>Career direction</h3>
            <p>Tell us where you want your career to go.</p>
          </div>
        </div>

        <div className="profile-grid">
          <div className="profile-field profile-field-full">
            <label htmlFor="targetCareerRole">Target career role <span>*</span></label>
            <input
              id="targetCareerRole"
              name="targetCareerRole"
              value={form.targetCareerRole}
              onChange={handleChange}
              placeholder="e.g. Full Stack Developer, Data Analyst"
              maxLength={150}
              required
            />
            <small className="profile-field-hint">
              You can explore and change your career direction later.
            </small>
          </div>

          <div className="profile-field profile-field-full">
            <label htmlFor="bio">Professional summary</label>
            <textarea
              id="bio"
              name="bio"
              value={form.bio}
              onChange={handleChange}
              placeholder="Briefly describe your interests, strengths and career goals..."
              maxLength={2000}
              rows={4}
            />
            <small className="profile-field-hint">
              {form.bio.length}/2000 characters
            </small>
          </div>
        </div>

        {error && (
          <div className="profile-message profile-message-error" role="alert">
            {error}
          </div>
        )}

        {success && (
          <div className="profile-message profile-message-success" role="status">
            <Check size={17} />
            {success}
          </div>
        )}

        <div className="profile-form-footer">
          <span className="profile-required-note">
            <span>*</span> Required fields
          </span>

          <button
            type="submit"
            className="profile-save-button"
            disabled={saving}
          >
            {saving ? 'Saving...' : onboardingCompleted ? 'Save changes' : 'Complete profile'}
            {saving ? null : onboardingCompleted ? <Save size={17} /> : <ArrowRight size={17} />}
          </button>
        </div>
      </form>
    </section>
  )
}

export default ProfilePage
