import { Link } from 'react-router-dom';
import { customerPhotoUrl, hideUnavailablePhoto, kottuPhoto } from '../../utils/customerPhotos';

const dishes = [
    {
        id: 1,
        name: 'Island Chicken Kottu',
        category: 'Kottu',
        description: 'Chopped roti tossed with chicken, vegetables and island spices.',
        price: 950,
        photo: kottuPhoto,
        alt: 'Illustrative chicken kottu served with curry sauce',
        tag: 'Signature',
    },
    {
        id: 2,
        name: 'Seafood Fried Rice',
        category: 'Fried Rice',
        description: 'Fragrant rice with seafood, fresh vegetables and house seasoning.',
        price: 1250,
        photo: customerPhotoUrl('photo-1603133872878-684f208fb84b'),
        alt: 'Illustrative plate of fried rice',
        tag: 'Popular',
    },
    {
        id: 3,
        name: 'Traditional Rice & Curry',
        category: 'Rice & Curry',
        description: 'A comforting plate of rice and curries inspired by Sri Lankan home cooking.',
        price: 890,
        photo: customerPhotoUrl('photo-1603894584373-5ac82b2ae398'),
        alt: 'Illustrative bowl of curry',
        tag: 'Island classic',
    },
];

function SignatureDishes() {
    return (
        <section className="signature-dishes-section">
            <header className="section-heading">
                <div>
                    <p className="eyebrow">Made for every craving</p>
                    <h2>Our signature flavors</h2>
                    <p>Discover a few of our favorite dishes.</p>
                </div>
                <Link className="outline-action" to="/menu">Explore all dishes</Link>
            </header>

            <div className="dish-grid">
                {dishes.map((dish) => (
                    <article className="dish-card" key={dish.id}>
                        <div className="dish-photo">
                            {dish.tag && <span className="dish-tag">{dish.tag}</span>}
                            <img
                                src={dish.photo}
                                alt={dish.alt}
                                loading="lazy"
                                onError={hideUnavailablePhoto}
                            />
                        </div>
                        <div className="dish-info">
                            <p className="dish-category">{dish.category}</p>
                            <h3>{dish.name}</h3>
                            <p>{dish.description}</p>
                            <p className="dish-price">Rs. {dish.price.toLocaleString('en-LK')}</p>
                        </div>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default SignatureDishes;
