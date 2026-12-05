/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        navy: {
          deep: '#0A192F',
          action: '#1E3A8A',
          hover: '#172554',
          light: '#EFF6FF',
        },
        obsidian: {
          DEFAULT: '#090D16',
          surface: '#131A29',
          border: '#1E293B',
        },
      },
    },
  },
  plugins: [],
}
