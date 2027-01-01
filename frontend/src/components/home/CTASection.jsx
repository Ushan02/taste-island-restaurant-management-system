import { Link } from 'react-router-dom';
import { customerPhotoUrl, hideUnavailablePhoto } from '../../utils/customerPhotos';

function CTASection() {
    return (
        <section className="cta-section">
            <picture className="cta-photo">
                <source media="(max-width: 800px)" srcSet={customerPhotoUrl('photo-1517248135467-4c7edcad34c4')} />
                <img
                    src="https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=1500&q=80"
                    alt=""
                    loading="lazy"
                    onLoad={(event) => { event.currentTarget.hidden = false; }}
                    onError={hideUnavailablePhoto}
                />
            </picture>
            <h2>Your next delicious moment starts here.</h2>
            <p>Find a new favorite on our menu.</p>
            <Link className="primary-action" to="/menu">Explore menu</Link>
        </section>
    );
}

export default CTASection;
