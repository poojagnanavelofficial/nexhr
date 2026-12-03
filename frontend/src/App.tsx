import { Navigate, Route, Routes } from 'react-router-dom'

function SetupScreen() {
  return <main className="min-h-screen bg-slate-50 flex items-center justify-center p-6">
    <section className="w-full max-w-xl rounded-2xl border border-slate-200 bg-white p-8 shadow-card">
      <div className="mb-6 flex items-center gap-3">
        <div className="grid h-11 w-11 place-items-center rounded-xl bg-violet-600 text-lg font-bold text-white">N</div>
        <div><h1 className="text-xl font-bold tracking-tight text-slate-900">NEXHR</h1><p className="text-xs text-slate-500">Enterprise People Platform</p></div>
      </div>
      <p className="mb-2 text-sm font-semibold uppercase tracking-wider text-violet-600">Phase 1 · Foundation</p>
      <h2 className="mb-3 text-3xl font-bold text-slate-900">Your people platform starts here.</h2>
      <p className="leading-7 text-slate-600">The application foundation is configured. Authentication and operational screens will be introduced in their implementation phases and connected to the Spring Boot API.</p>
      <div className="mt-7 rounded-xl bg-slate-50 p-4 text-sm text-slate-600">
        <p className="font-semibold text-slate-800">Development services</p>
        <p className="mt-2">Frontend: Vite · localhost:5173</p>
        <p>Backend: Spring Boot · localhost:8080</p>
        <p>API documentation: /swagger-ui.html</p>
      </div>
    </section>
  </main>
}

export default function App() {
  return <Routes><Route path="/" element={<SetupScreen />} /><Route path="*" element={<Navigate to="/" replace />} /></Routes>
}
