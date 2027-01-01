import { Routes, Route } from 'react-router-dom';
import CustomerLayout from '../layouts/CustomerLayout';
import Home from '../pages/Home';
import Menu from '../pages/Menu';

function AppRoutes() {
    return (
        <Routes>
            <Route path="/" element={<CustomerLayout />}>
                <Route index element={<Home />} />
                <Route path="menu" element={<Menu />} />
            </Route>
        </Routes>
    );
}

export default AppRoutes;