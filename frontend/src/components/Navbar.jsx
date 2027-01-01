import { NavLink } from 'react-router-dom';

function Navbar() {
    return (
        <nav>
            <h2>Taste Island</h2>

            <NavLink to="/" end>Home</NavLink>

            <NavLink to="/menu">Menu</NavLink>
        </nav>
    );
}

export default Navbar;