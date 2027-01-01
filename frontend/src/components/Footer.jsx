import { Link } from 'react-router-dom';

function Footer() {
    return (
        <footer className="customer-footer">
            <div className="customer-container">
                <div className="footer-grid">
                    <div>
                        <p className="customer-brand">
                            <span className="brand-mark" aria-hidden="true" />
                            Taste Island
                        </p>
                        <p>A World of Flavors</p>
                    </div>

                    <nav aria-labelledby="footer-links-title">
                        <h2 id="footer-links-title">Quick Links</h2>
                        <ul>
                            <li><Link to="/">Home</Link></li>
                            <li><Link to="/menu">Menu</Link></li>
                        </ul>
                    </nav>
                </div>

                <p className="footer-copyright">
                    &copy; {new Date().getFullYear()} Taste Island. All rights reserved.
                </p>
            </div>
        </footer>
    );
}

export default Footer;
