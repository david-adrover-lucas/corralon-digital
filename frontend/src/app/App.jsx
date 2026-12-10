import { RouterProvider } from 'react-router-dom'
import { AuthProvider } from './providers/AuthProvider.jsx'
import { router } from './router/router.jsx'

function App() {
  return <AuthProvider><RouterProvider router={router} /></AuthProvider>
}

export default App
