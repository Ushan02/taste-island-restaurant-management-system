import { customerPhotoUrl, hideUnavailablePhoto } from '../../utils/customerPhotos';

const images = [
    {
        id: 'dining-space',
        src: customerPhotoUrl('photo-1552566626-52f8b828add9'),
        alt: 'Illustrative dining space',
    },
    {
        id: 'kitchen',
        src: customerPhotoUrl('photo-1556911220-bff31c812dba'),
        alt: 'Illustrative kitchen',
    },
    {
        id: 'meal',
        src: customerPhotoUrl('photo-1603894584373-5ac82b2ae398'),
        alt: 'Illustrative bowl of curry',
    },
];

function ExperienceSection() {
    return (
        <section className="experience-section">
            <header className="section-heading">
                <div>
                    <p className="eyebrow">Behind every bite</p>
                    <h2>The Taste Island experience</h2>
                    <p>A warm space, thoughtful preparation and flavors worth sharing.</p>
                </div>
            </header>

            <div className="experience-gallery">
                {images.map((image) => (
                    <div className="experience-photo" key={image.id}>
                        <img
                            src={image.src}
                            alt={image.alt}
                            loading="lazy"
                            onError={hideUnavailablePhoto}
                        />
                    </div>
                ))}
            </div>
        </section>
    );
}

export default ExperienceSection;
