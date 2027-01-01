import { Outlet } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';

function CustomerLayout() {
    return (
        <div className="customer-layout">
            <a className="skip-link" href="#customer-main">Skip to content</a>
            <Navbar />

            <main className="customer-main" id="customer-main" tabIndex={-1}>
                <Outlet />
            </main>

            <Footer />
        </div>
    );
}

export default CustomerLayout;
