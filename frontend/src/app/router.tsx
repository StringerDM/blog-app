import { createBrowserRouter } from 'react-router-dom'
import App from '../App'
import Login from '../pages/Login'
import Feed from '../pages/Feed'


export const router = createBrowserRouter([
    {
        path: '/',
        element: <App />,
        children: [
            { index: true, element: <Login /> },
            { path: 'feed', element: <Feed /> },
            { path: 'login', element: <Login /> },
        ],
    },
])
