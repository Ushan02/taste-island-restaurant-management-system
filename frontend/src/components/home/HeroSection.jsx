import { Link } from 'react-router-dom';
import { hideUnavailablePhoto } from '../../utils/customerPhotos';

function HeroSection() {
    return (
        <section className="hero-section">
            <picture className="hero-photo">
                <source
                    media="(max-width: 800px)"
                    srcSet="https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1000&q=80"
                />
                <img
                    src="https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=1600&q=80"
                    alt=""
                    fetchPriority="high"
                    onLoad={(event) => { event.currentTarget.hidden = false; }}
                    onError={hideUnavailablePhoto}
                />
            </picture>
            <div className="customer-container">
                <div className="hero-content">
                    <p className="eyebrow">Authentic flavors of Sri Lanka</p>
                    <h1>
                        Discover the
                        <br />
                        Taste of <em>Our Island.</em>
                    </h1>
                    <p>
                        Fresh ingredients, bold island spices and unforgettable dining moments.
                        Discover a taste of Sri Lanka, made with passion.
                    </p>
                    <div className="hero-actions">
                        <Link className="primary-action" to="/menu">
                            Explore our menu
                        </Link>
                    </div>
                </div>
            </div>
        </section>
    );
}

export default HeroSection;
