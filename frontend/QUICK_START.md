# 🚀 Quick Start Guide - React Dashboard

## Step 1: Install Node.js

> **IMPORTANT**: Node.js is required to run the React application. Currently not detected on your system.

Download and install Node.js LTS from: https://nodejs.org/

Choose the **LTS (Long Term Support)** version for Windows.

## Step 2: Install Dependencies

Open PowerShell in the frontend directory and run:

```powershell
cd c:\Users\fmyrz\IdeaProjects\sentiment-analysis\frontend
npm install
```

This will download and install all required packages (~200 MB).

## Step 3: Start Backend Server

In a separate terminal, start your Spring Boot backend:

```powershell
cd c:\Users\fmyrz\IdeaProjects\sentiment-analysis
./gradlew bootRun
```

Wait until you see: `Started SentimentAnalysisApplication`

## Step 4: Start Frontend Dev Server

Back in the frontend terminal:

```powershell
npm run dev
```

You should see:

```
VITE v5.x.x  ready in XXX ms

➜  Local:   http://localhost:5173/
➜  Network: use --host to expose
```

## Step 5: Open in Browser

Navigate to: **http://localhost:5173**

You should see the beautiful sentiment analysis dashboard! 🎉

---

## 🎯 What to Expect

### Dashboard Features

1. **Statistics Panel** (top left)
   - Toggle between daily/weekly stats
   - See total news count
   - View analyzed news count
   - Check coverage percentage

2. **Sentiment Chart** (top right)
   - Interactive doughnut chart
   - Color-coded distribution
   - Hover for details

3. **Search Bar**
   - Type to search news
   - Auto-debounced (500ms)
   - Clear button

4. **News Feed**
   - Beautiful card layout
   - Sentiment badges with emojis
   - Image thumbnails
   - "Read more" links
   - Load more pagination

5. **Real-time Updates**
   - Auto-refresh every 30 seconds
   - Manual refresh button
   - Last update timestamp

---

## 🔧 Troubleshooting

### "Cannot find module 'vite'"
Run: `npm install`

### "Port 5173 already in use"
Kill the process or change port in `vite.config.js`

### "Failed to fetch"
Ensure backend is running on `http://localhost:8080`

### No news showing
1. Check backend is running
2. Fetch some news via: `POST http://localhost:8080/api/news/fetch`
3. Refresh the dashboard

---

## 📦 Building for Production

```powershell
npm run build
```

Output will be in `dist/` folder. Deploy to any static hosting service!

---

## 🎨 Customization

### Change Backend URL
Edit `vite.config.js`:

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://YOUR_BACKEND_URL',
      changeOrigin: true,
    }
  }
}
```

### Change Polling Interval
Edit `App.jsx`:

```javascript
usePolling(refreshData, 60000, isPollingEnabled); // 60 seconds
```

### Modify Colors
Edit `index.css` CSS custom properties:

```css
:root {
  --color-primary-500: #YOUR_COLOR;
  --color-positive: #YOUR_COLOR;
  /* etc */
}
```

---

## 📚 Learn More

- [React Documentation](https://react.dev/)
- [Vite Documentation](https://vitejs.dev/)
- [Chart.js Documentation](https://www.chartjs.org/)

---

## ✨ Enjoy your beautiful sentiment analysis dashboard!
