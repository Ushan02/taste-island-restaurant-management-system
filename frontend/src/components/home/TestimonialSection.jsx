const testimonials = [
    {
        id: 'sample-1',
        text: 'A beautiful place to share a meal with family.',
    },
    {
        id: 'sample-2',
        text: 'The menu brings together familiar and exciting flavors.',
    },
    {
        id: 'sample-3',
        text: 'A welcoming dining experience from start to finish.',
    },
];

function TestimonialSection() {
    return (
        <section className="testimonial-section">
            <header className="testimonial-heading">
                <p className="eyebrow">Guest experience concepts</p>
                <h2>Moments made for sharing</h2>
                <p>Illustrative testimonials for the website design only.</p>
            </header>

            <div className="testimonial-grid">
                {testimonials.map((testimonial, index) => (
                    <article className="testimonial-card" key={testimonial.id}>
                        <div className="testimonial-stars" role="img" aria-label="5 out of 5 stars">★★★★★</div>
                        <blockquote>“{testimonial.text}”</blockquote>
                        <p>Sample testimonial {index + 1} • not a real review</p>
                    </article>
                ))}
            </div>
        </section>
    );
}

export default TestimonialSection;
