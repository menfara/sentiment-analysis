# Sentiment Analysis Dashboard - Frontend

A modern, real-time React dashboard for sentiment analysis of news articles.

## Features

- 📰 **News Feed**: Beautiful card-based news display with infinite scroll
- 🎭 **Sentiment Analysis**: Visual sentiment indicators (positive, negative, neutral)
- 📊 **Statistics Dashboard**: Daily/weekly statistics with interactive charts
- 🔍 **Real-time Search**: Debounced search with instant results
- 🔄 **Auto-refresh**: Automatic updates every 30 seconds
- 🎨 **Premium Design**: Modern glassmorphism UI with dark theme
- 📱 **Responsive**: Works perfectly on all devices

## Prerequisites

- Node.js 18+ and npm
- Backend server running on `http://localhost:8080`

## Installation

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## Project Structure

```
frontend/
├── src/
│   ├── components/       # React components
│   │   ├── NewsCard.jsx
│   │   ├── NewsList.jsx
│   │   ├── SearchBar.jsx
│   │   ├── SentimentChart.jsx
│   │   ├── StatisticsPanel.jsx
│   │   └── LoadingSpinner.jsx
│   ├── services/         # API integration
│   │   └── api.js
│   ├── hooks/            # Custom React hooks
│   │   └── usePolling.js
│   ├── utils/            # Utility functions
│   │   └── sentiment.js
│   ├── App.jsx           # Main application
│   ├── App.css           # Application styles
│   ├── index.css         # Global styles & design system
│   └── main.jsx          # Entry point
├── index.html
├── package.json
└── vite.config.js
```

## Technology Stack

- **React 18** - UI framework
- **Vite** - Build tool and dev server
- **Chart.js** - Data visualization
- **CSS3** - Styling with CSS custom properties

## Development

The development server will start on `http://localhost:5173` with:
- Hot module replacement
- Proxy to backend API at `/api`
- Fast refresh

## Building for Production

```bash
npm run build
```

This creates an optimized production build in the `dist/` directory.

## Configuration

Edit `vite.config.js` to change:
- Backend API URL (currently proxied to `http://localhost:8080`)
- Port number
- Build options

## Design System

The app uses a comprehensive design system with:
- Dark theme with gradient backgrounds
- Glassmorphism effects
- Smooth animations and transitions
- Responsive grid layouts
- Custom color palette for sentiment types

## API Integration

All API calls are handled through `src/services/api.js`. The app connects to the following endpoints:

- `GET /api/news` - Paginated news list
- `GET /api/news/search` - Search news
- `GET /api/statistics/daily` - Daily statistics
- `GET /api/statistics/weekly` - Weekly statistics
- `GET /api/statistics/system` - System statistics
- `GET /api/statistics/sentiment-distribution` - Sentiment distribution

## Contributing

1. Follow the existing code style
2. Use CSS variables from the design system
3. Ensure responsive design
4. Test on multiple browsers

## License

MIT
