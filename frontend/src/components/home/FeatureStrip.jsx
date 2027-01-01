const features = [
    { id: 'fresh-ingredients', symbol: '✳', name: 'Fresh ingredients', description: 'Thoughtfully selected' },
    { id: 'island-flavors', symbol: '♨', name: 'Island flavors', description: 'Authentically inspired' },
    { id: 'made-with-passion', symbol: '♡', name: 'Made with passion', description: 'Prepared with care' },
    { id: 'three-branches', symbol: '⌖', name: 'Three branches', description: 'Closer to you' },
];

function FeatureStrip() {
    return (
        <section className="feature-strip" aria-label="Restaurant features">
            <div className="customer-container feature-grid">
                {features.map((feature) => (
                    <article className="feature-item" key={feature.id}>
                        <span className="feature-symbol" aria-hidden="true">{feature.symbol}</span>
                        <div>
                            <strong>{feature.name}</strong>
                            <small>{feature.description}</small>
                        </div>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default FeatureStrip;
