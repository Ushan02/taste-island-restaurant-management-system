import { customerPhotoUrl, hideUnavailablePhoto } from '../../utils/customerPhotos';

const storyImage = customerPhotoUrl('photo-1517248135467-4c7edcad34c4');

function StorySection() {
    return (
        <section className="story-section">
            <div className="story-image">
                <img
                    src={storyImage}
                    alt="Illustrative restaurant interior"
                    loading="lazy"
                    onError={hideUnavailablePhoto}
                />
            </div>
            <div className="story-content">
                <p className="eyebrow">Our story</p>
                <h2>Rooted in tradition.<br />Inspired by taste.</h2>
                <p>
                    At Taste Island, we celebrate the richness of Sri Lankan food culture
                    through a modern dining concept. From familiar classics to exciting
                    new combinations, every meal is an opportunity to share something memorable.
                </p>
                <p>Three locations. One passion for good food.</p>
            </div>
        </section>
    );
}

export default StorySection;
