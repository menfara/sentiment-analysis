import { useState, useCallback, useEffect } from 'react';
import SearchBar from './components/SearchBar';
import NewsList from './components/NewsList';
import SentimentChart from './components/SentimentChart';
import StatisticsPanel from './components/StatisticsPanel';
import LoadingSpinner from './components/LoadingSpinner';
import { usePolling } from './hooks/usePolling';
import * as api from './services/api';
import './App.css';

function App() {
    // News state
    const [news, setNews] = useState([]);
    const [newsLoading, setNewsLoading] = useState(true);
    const [newsError, setNewsError] = useState(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [hasMore, setHasMore] = useState(true);
    const [searchQuery, setSearchQuery] = useState('');

    // Statistics state
    const [dailyStats, setDailyStats] = useState(null);
    const [weeklyStats, setWeeklyStats] = useState(null);
    const [systemStats, setSystemStats] = useState(null);
    const [sentimentDistribution, setSentimentDistribution] = useState(null);
    const [statsLoading, setStatsLoading] = useState(true);

    // Real-time update state
    const [lastUpdate, setLastUpdate] = useState(new Date());
    const [isPollingEnabled, setIsPollingEnabled] = useState(true);

    // Load news
    const loadNews = useCallback(async (page = 0, append = false) => {
        try {
            setNewsLoading(true);
            setNewsError(null);

            let result;
            if (searchQuery) {
                result = await api.searchNews(searchQuery);
                setNews(result);
                setHasMore(false);
            } else {
                result = await api.getNews(page, 12, 'publishedAt,desc');
                if (append) {
                    setNews(prev => [...prev, ...result.content]);
                } else {
                    setNews(result.content);
                }
                setHasMore(!result.last);
                setCurrentPage(page);
            }
        } catch (error) {
            console.error('Error loading news:', error);
            setNewsError('Не удалось загрузить новости. Проверьте подключение к серверу.');
        } finally {
            setNewsLoading(false);
        }
    }, [searchQuery]);

    // Load statistics
    const loadStatistics = useCallback(async () => {
        try {
            setStatsLoading(true);
            const [daily, weekly, system, distribution] = await Promise.all([
                api.getDailyStatistics(),
                api.getWeeklyStatistics(),
                api.getSystemStatistics(),
                api.getSentimentDistribution(),
            ]);

            setDailyStats(daily);
            setWeeklyStats(weekly);
            setSystemStats(system);
            setSentimentDistribution(distribution);
        } catch (error) {
            console.error('Error loading statistics:', error);
        } finally {
            setStatsLoading(false);
        }
    }, []);

    // Refresh all data
    const refreshData = useCallback(() => {
        loadNews(0, false);
        loadStatistics();
        setLastUpdate(new Date());
    }, [loadNews, loadStatistics]);

    // Initial load
    useEffect(() => {
        refreshData();
    }, []);

    // Search effect
    useEffect(() => {
        setCurrentPage(0);
        loadNews(0, false);
    }, [searchQuery]);

    // Set up polling for real-time updates
    usePolling(refreshData, 30000, isPollingEnabled);

    // Load more handler
    const handleLoadMore = () => {
        if (!newsLoading && hasMore) {
            loadNews(currentPage + 1, true);
        }
    };

    // Search handler
    const handleSearch = useCallback((query) => {
        setSearchQuery(query);
    }, []);

    return (
        <div className="app">
            {/* Header */}
            <header className="app-header">
                <div className="container">
                    <div className="header-content">
                        <div className="header-left">
                            <h1>📰 Sentiment Analysis Dashboard</h1>
                            <p className="header-subtitle">
                                Анализ тональности новостей в реальном времени
                            </p>
                        </div>
                        <div className="header-right">
                            <button
                                className="refresh-btn"
                                onClick={refreshData}
                                disabled={newsLoading || statsLoading}
                            >
                                <svg
                                    width="20"
                                    height="20"
                                    viewBox="0 0 20 20"
                                    fill="none"
                                    className={newsLoading || statsLoading ? 'animate-spin' : ''}
                                >
                                    <path
                                        d="M4 2v6h6M16 18v-6h-6"
                                        stroke="currentColor"
                                        strokeWidth="2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                    <path
                                        d="M18 10a8 8 0 01-11.31 7.31L4 15M2 10a8 8 0 0111.31-7.31L16 5"
                                        stroke="currentColor"
                                        strokeWidth="2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                </svg>
                                Обновить
                            </button>
                            <div className="last-update">
                                Обновлено: {lastUpdate.toLocaleTimeString('ru-RU')}
                            </div>
                        </div>
                    </div>
                </div>
            </header>

            {/* Main Content */}
            <main className="app-main">
                <div className="container">
                    {/* Statistics Section */}
                    <section className="statistics-section">
                        <div className="statistics-grid">
                            <div className="statistics-left">
                                <StatisticsPanel
                                    dailyStats={dailyStats}
                                    weeklyStats={weeklyStats}
                                    systemStats={systemStats}
                                    loading={statsLoading}
                                />
                            </div>
                            <div className="statistics-right">
                                <SentimentChart
                                    distribution={sentimentDistribution}
                                    type="doughnut"
                                />
                            </div>
                        </div>
                    </section>

                    {/* News Section */}
                    <section className="news-section">
                        <div className="section-header">
                            <h2>🔥 Последние новости</h2>
                        </div>

                        <SearchBar onSearch={handleSearch} />

                        <NewsList
                            news={news}
                            loading={newsLoading}
                            error={newsError}
                            onLoadMore={handleLoadMore}
                            hasMore={hasMore}
                            currentPage={currentPage}
                        />
                    </section>
                </div>
            </main>

            {/* Footer */}
            <footer className="app-footer">
                <div className="container">
                    <p>
                        © 2025 Sentiment Analysis Dashboard |
                        Автоматическое обновление каждые 30 секунд
                    </p>
                </div>
            </footer>
        </div>
    );
}

export default App;
