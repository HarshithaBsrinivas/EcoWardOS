/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        forest: {
          50: '#f1f8f4',
          100: '#def0e6',
          200: '#bee0cd',
          300: '#92c8ab',
          400: '#61ab84',
          500: '#3e8f66',
          600: '#2d7350',
          700: '#265c42',
          800: '#1b4332',
          900: '#153628',
          950: '#0b1d15',
        },
        earth: {
          50: '#faf8f5',
          100: '#f4ede4',
          200: '#e8dcce',
          300: '#d7c4b0',
          400: '#c2a58e',
          500: '#ab8970',
          600: '#957159',
          700: '#7a5a46',
          800: '#644a3b',
          900: '#533e33',
        },
        moss: {
          50: '#f7f9f0',
          100: '#ecf2db',
          200: '#dbe7bc',
          300: '#c4d794',
          400: '#a9c268',
          500: '#8ba645',
          600: '#6d8434',
          700: '#53652b',
          800: '#445126',
          900: '#3a4423',
        },
      },
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', 'Inter', 'system-ui', '-apple-system', 'sans-serif'],
        display: ['Fraunces', 'Georgia', 'serif'],
        mono: ['"JetBrains Mono"', 'Fira Code', 'monospace'],
      },
      boxShadow: {
        'subtle': '0 1px 3px 0 rgba(0, 0, 0, 0.04), 0 1px 2px 0 rgba(0, 0, 0, 0.02)',
        'elevated': '0 4px 20px -2px rgba(27, 67, 50, 0.06), 0 2px 6px -1px rgba(0, 0, 0, 0.03)',
        'floating': '0 12px 32px -4px rgba(27, 67, 50, 0.12), 0 4px 12px -2px rgba(0, 0, 0, 0.04)',
      },
    },
  },
  plugins: [],
}
