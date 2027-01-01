import { Link } from 'react-router-dom';
import { customerPhotoUrl, hideUnavailablePhoto, kottuPhoto } from '../../utils/customerPhotos';

const categories = [
    { id: 'rice-curry', name: 'Rice & Curry', photo: customerPhotoUrl('photo-1603894584373-5ac82b2ae398'), alt: 'Illustrative bowl of curry' },
    { id: 'fried-rice', name: 'Fried Rice', photo: customerPhotoUrl('photo-1603133872878-684f208fb84b'), alt: 'Illustrative plate of fried rice' },
    { id: 'kottu', name: 'Kottu', photo: kottuPhoto, alt: 'Illustrative chicken kottu served with curry sauce' },
    { id: 'noodles', name: 'Noodles', photo: customerPhotoUrl('photo-1612929633738-8fe44f7ec841'), alt: 'Illustrative plate of noodles' },
    { id: 'burgers', name: 'Burgers', photo: customerPhotoUrl('photo-1568901346375-23c9450c58cd'), alt: 'Illustrative burger with lettuce and cheese' },
    { id: 'seafood', name: 'Seafood', photo: customerPhotoUrl('photo-1559737558-2f5a35f4523b'), alt: 'Illustrative plate of prawns' },
    { id: 'beverages', name: 'Beverages', photo: customerPhotoUrl('photo-1544145945-f90425340c7e'), alt: 'Illustrative citrus drinks' },
    { id: 'desserts', name: 'Desserts', photo: customerPhotoUrl('photo-1563805042-7684c019e1cb'), alt: 'Illustrative chocolate dessert in a glass' },
];

function MenuCategories() {
    return (
        <section className="menu-categories-section">
            <header className="section-heading">
                <div>
                    <p className="eyebrow">Find your favorite</p>
                    <h2>Explore our menu</h2>
                    <p>From comforting island classics to contemporary favorites.</p>
                </div>
                <Link className="outline-action" to="/menu">View full menu</Link>
            </header>

            <div className="category-grid">
                {categories.map((category) => (
                    <article className="category-card" key={category.id}>
                        <Link to="/menu" aria-labelledby={`category-${category.id}`}>
                            <img
                                src={category.photo}
                                alt={category.alt}
                                loading="lazy"
                                onError={hideUnavailablePhoto}
                            />
                            <h3 id={`category-${category.id}`}>
                                {category.name}<span aria-hidden="true">↗</span>
                            </h3>
                        </Link>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default MenuCategories;
