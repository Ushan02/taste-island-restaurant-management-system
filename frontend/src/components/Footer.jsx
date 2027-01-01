import { Link } from 'react-router-dom';

function Footer() {
    return (
        <footer>
            <div>
                <h2>Taste Island</h2>
                <p>A World of Flavors</p>
            </div>

            <div>
                <h3>Quick Links</h3>

                <ul>
                    <li>
                        <Link to="/">Home</Link>
                    </li>

                    <li>
                        <Link to="/menu">Menu</Link>
                    </li>
                </ul>
            </div>

            <div>
                <p>
                    &copy; {new Date().getFullYear()} Taste Island.
                    All rights reserved.
                </p>
            </div>
        </footer>
    );
}

export default Footer;