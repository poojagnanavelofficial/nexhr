/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: { extend: { colors: { navy: '#111c35', violet: '#7564f5', electric: '#3b82f6' }, boxShadow: { card: '0 8px 28px rgba(22, 34, 58, .06)' } } },
  plugins: []
}
