import { Link, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from './app/AuthProvider'


export default function App() {
    const navigate = useNavigate()
    const { user, loading, logout } = useAuth()

    const handleLogout = async () => {
        await logout()
        navigate('/login')
    }

    if (loading) {
        return (
            <div className="mx-auto max-w-5xl p-6">
                <p>Checking session...</p>
            </div>
        )
    }

    return (
        <div className="mx-auto max-w-5xl p-6">
            <header className="flex items-center justify-between py-4">
                <Link to="/" className="text-2xl font-bold">Blog App</Link>
                <nav className="flex gap-4">
                    <Link to="/feed">Feed</Link>
                    {user ? (
                        <div className="flex items-center gap-3">
                            <span className="text-sm text-gray-600">{user.username}</span>
                            <button className="border rounded-md px-3 py-1" onClick={handleLogout}>
                                Logout
                            </button>
                        </div>
                    ) : (
                        <Link to="/login">Login</Link>
                    )}
                </nav>
            </header>
            <main>
                <Outlet />
            </main>
        </div>
    )
}
