import { Link, NavLink, useMatch } from 'react-router-dom';

function Navbar() {
    const isHome = useMatch('/');

    return (
        <header className={`customer-header${isHome ? ' customer-header-home' : ''}`}>
            <div className="customer-container customer-navbar">
                <Link className="customer-brand" to="/">
                    <span className="brand-mark" aria-hidden="true" />
                    Taste Island
                </Link>
                <nav className="customer-nav-links" aria-label="Main navigation">
                    <NavLink to="/" end>Home</NavLink>
                    <NavLink to="/menu">Menu</NavLink>
                </nav>
            </div>
        </header>
    );
}

export default Navbar;
