/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    "./src/**/*.{html,ts}",
  ],
  theme: {
    extend: {
      colors: {
        mc: {
          bg: '#0F1115',
          surface: '#161A22',
          'surface-2': '#1A1E26',
          border: '#1F232B',
          muted: '#2A3140',
          text: '#F4F5F7',
          'text-dim': '#9097A3',
          'text-faint': '#5C6370',
          accent: '#FF7A1A',
          'accent-soft': '#FF9A4D',
          'accent-bg': '#3A1F0E',
          cool: '#7B8CFF',
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
      },
      borderRadius: {
        'mc': '12px',
      }
    },
  },
  plugins: [],
}

