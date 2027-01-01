import { customerPhotoUrl, hideUnavailablePhoto } from '../../utils/customerPhotos';

const branches = [
    { id: 'veyangoda', name: 'Veyangoda', code: 'BR001', photoId: 'photo-1517248135467-4c7edcad34c4' },
    { id: 'gampaha', name: 'Gampaha', code: 'BR002', photoId: 'photo-1552566626-52f8b828add9' },
    { id: 'negombo', name: 'Negombo', code: 'BR003', photoId: 'photo-1514933651103-005eec06c04b' },
];

function BranchSection() {
    return (
        <section className="branch-section">
            <header className="section-heading">
                <div>
                    <p className="eyebrow">Find us</p>
                    <h2>Your island, closer to home</h2>
                    <p>Discover our three planned restaurant locations.</p>
                </div>
            </header>

            <div className="branch-grid">
                {branches.map((branch) => (
                    <article className="branch-card" key={branch.id}>
                        <div className="branch-photo">
                            <img
                                src={customerPhotoUrl(branch.photoId)}
                                alt="Illustrative restaurant interior"
                                loading="lazy"
                                onError={hideUnavailablePhoto}
                            />
                        </div>
                        <div className="branch-info">
                            <p className="eyebrow">{branch.code}</p>
                            <h3>{branch.name}</h3>
                            <p>Address and opening hours to be confirmed.</p>
                        </div>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default BranchSection;
