import { Link } from 'react-router-dom';
import { customerPhotoUrl, hideUnavailablePhoto } from '../../utils/customerPhotos';

const offerImage = customerPhotoUrl('photo-1547592180-85f173990554');

function OfferBanner() {
    return (
        <section className="offer-banner-section">
            <div className="offer-banner">
                <div className="offer-content">
                    <p className="eyebrow">Something to share</p>
                    <h2>More flavor.<br />More moments.</h2>
                    <p>
                        Explore illustrative meal combinations and seasonal offers for
                        your next island-inspired feast.
                    </p>
                    <Link className="light-action" to="/menu">Discover menu options</Link>
                </div>
                <div className="offer-photo">
                    <img
                        src={offerImage}
                        alt="Illustrative island-inspired food spread"
                        loading="lazy"
                        onError={hideUnavailablePhoto}
                    />
                </div>
            </div>
        </section>
    );
}

export default OfferBanner;
