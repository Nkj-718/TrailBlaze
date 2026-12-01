
import { Compass } from 'lucide-react'

function PlaceholderPage({ title, description }) {
  return (
    <section className="placeholder-page">
      <div className="placeholder-icon">
        <Compass size={25} />
      </div>

      <span className="section-eyebrow">TRAILBLAZE WORKSPACE</span>
      <h2>{title}</h2>
      <p>{description}</p>
      <span className="coming-soon">Module foundation created</span>
    </section>
  )
}

export default PlaceholderPage
