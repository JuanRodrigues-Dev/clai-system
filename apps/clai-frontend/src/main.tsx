import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'  
import { AuthProvider } from './features/auth/AuthProvider'
import { ToastProvider } from './shared/feedback/ToastProvider'
import '@fontsource-variable/plus-jakarta-sans'  
import './index.css'
import { inicializarTema } from './shared/theme'
import App from './App.tsx'

inicializarTema()

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <App />
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,

)
