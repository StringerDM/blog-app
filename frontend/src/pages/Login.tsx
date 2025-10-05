import { FormEvent, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../app/AuthProvider'
import { ApiError } from '../shared/api'

export default function Login() {
    const navigate = useNavigate()
    const { user, login, register } = useAuth()
    const [mode, setMode] = useState<'login' | 'register'>('login')
    const [identifier, setIdentifier] = useState('')
    const [username, setUsername] = useState('')
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState<string | null>(null)
    const [submitting, setSubmitting] = useState(false)

    useEffect(() => {
        if (user) {
            navigate('/feed', { replace: true })
        }
    }, [user, navigate])

    const onSubmit = async (event: FormEvent) => {
        event.preventDefault()
        setError(null)
        setSubmitting(true)
        try {
            if (mode === 'login') {
                await login(identifier.trim(), password)
            } else {
                await register({
                    username: username.trim(),
                    email: email.trim(),
                    password,
                })
            }
            navigate('/feed')
        } catch (err) {
            if (err instanceof ApiError) {
                if (err.body?.errors) {
                    const firstError = Object.values(err.body.errors)[0]
                    setError(firstError || err.message)
                } else {
                    setError(err.message)
                }
            } else {
                setError('Unexpected error')
            }
        } finally {
            setSubmitting(false)
        }
    }

    const toggleMode = () => {
        setMode(prev => (prev === 'login' ? 'register' : 'login'))
        setError(null)
    }

    return (
        <div className="max-w-sm mx-auto">
            <h1 className="text-xl font-semibold mb-4">
                {mode === 'login' ? 'Sign in' : 'Create account'}
            </h1>
            <form onSubmit={onSubmit} className="space-y-3">
                {mode === 'login' ? (
                    <>
                        <input
                            className="w-full border rounded-md p-2"
                            placeholder="Email or username"
                            value={identifier}
                            onChange={e => setIdentifier(e.target.value)}
                            disabled={submitting}
                        />
                    </>
                ) : (
                    <>
                        <input
                            className="w-full border rounded-md p-2"
                            placeholder="Username"
                            value={username}
                            onChange={e => setUsername(e.target.value)}
                            disabled={submitting}
                        />
                        <input
                            className="w-full border rounded-md p-2"
                            placeholder="Email"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            disabled={submitting}
                        />
                    </>
                )}
                <input
                    className="w-full border rounded-md p-2"
                    placeholder="Password"
                    type="password"
                    value={password}
                    onChange={e => setPassword(e.target.value)}
                    disabled={submitting}
                />
                {error && <p className="text-red-500 text-sm">{error}</p>}
                <button className="border rounded-md px-4 py-2 w-full" type="submit" disabled={submitting}>
                    {submitting ? 'Please wait...' : mode === 'login' ? 'Sign in' : 'Register'}
                </button>
            </form>
            <button className="text-sm text-blue-600 mt-3" onClick={toggleMode} disabled={submitting}>
                {mode === 'login' ? 'Need an account? Register' : 'Already registered? Sign in'}
            </button>
        </div>
    )
}
