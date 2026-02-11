import { useState } from 'react';
import './StatisticsPanel.css';

export default function StatisticsPanel({
    dailyStats,
    weeklyStats,
    systemStats,
    loading
}) {
    const [period, setPeriod] = useState('daily');

    const currentStats = period === 'daily' ? dailyStats : weeklyStats;

    if (loading) {
        return (
            <div className="statistics-panel">
                <div className="statistics-loading">
                    <div className="spinner-small"></div>
                    <p>Загрузка статистики...</p>
                </div>
            </div>
        );
    }

    if (!currentStats && !systemStats) {
        return null;
    }

    return (
        <div className="statistics-panel">
            <div className="statistics-header">
                <h2>📊 Статистика</h2>
                <div className="period-toggle">
                    <button
                        className={`period-btn ${period === 'daily' ? 'active' : ''}`}
                        onClick={() => setPeriod('daily')}
                    >
                        День
                    </button>
                    <button
                        className={`period-btn ${period === 'weekly' ? 'active' : ''}`}
                        onClick={() => setPeriod('weekly')}
                    >
                        Неделя
                    </button>
                </div>
            </div>

            {systemStats && (
                <div className="system-stats-grid">
                    <div className="stat-card">
                        <div className="stat-icon">📰</div>
                        <div className="stat-content">
                            <div className="stat-value">{systemStats.totalNews || 0}</div>
                            <div className="stat-label">Всего новостей</div>
                        </div>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon">✅</div>
                        <div className="stat-content">
                            <div className="stat-value">{systemStats.analyzedNews || 0}</div>
                            <div className="stat-label">Проанализировано</div>
                        </div>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon">📈</div>
                        <div className="stat-content">
                            <div className="stat-value">
                                {systemStats.totalNews > 0
                                    ? ((systemStats.analyzedNews / systemStats.totalNews) * 100).toFixed(1)
                                    : 0}%
                            </div>
                            <div className="stat-label">Покрытие</div>
                        </div>
                    </div>

                    <div className="stat-card">
                        <div className="stat-icon">🎯</div>
                        <div className="stat-content">
                            <div className="stat-value">
                                {systemStats.averageScore !== null && systemStats.averageScore !== undefined
                                    ? systemStats.averageScore.toFixed(3)
                                    : 'N/A'}
                            </div>
                            <div className="stat-label">Средний Score</div>
                        </div>
                    </div>
                </div>
            )}

            {currentStats && (
                <div className="period-stats">
                    <div className="period-header">
                        <h3>{period === 'daily' ? '📅 За последние 24 часа' : '📅 За последние 7 дней'}</h3>
                    </div>

                    <div className="sentiment-distribution">
                        <div className="sentiment-item positive">
                            <div className="sentiment-bar">
                                <div
                                    className="sentiment-bar-fill"
                                    style={{
                                        width: `${currentStats.positive_percentage || 0}%`,
                                        background: 'var(--color-positive)'
                                    }}
                                />
                            </div>
                            <div className="sentiment-details">
                                <span className="sentiment-name">😊 Позитивные</span>
                                <span className="sentiment-count">
                                    {currentStats.positive_count || 0} ({(currentStats.positive_percentage || 0).toFixed(1)}%)
                                </span>
                            </div>
                        </div>

                        <div className="sentiment-item negative">
                            <div className="sentiment-bar">
                                <div
                                    className="sentiment-bar-fill"
                                    style={{
                                        width: `${currentStats.negative_percentage || 0}%`,
                                        background: 'var(--color-negative)'
                                    }}
                                />
                            </div>
                            <div className="sentiment-details">
                                <span className="sentiment-name">😞 Негативные</span>
                                <span className="sentiment-count">
                                    {currentStats.negative_count || 0} ({(currentStats.negative_percentage || 0).toFixed(1)}%)
                                </span>
                            </div>
                        </div>

                        <div className="sentiment-item neutral">
                            <div className="sentiment-bar">
                                <div
                                    className="sentiment-bar-fill"
                                    style={{
                                        width: `${currentStats.neutral_percentage || 0}%`,
                                        background: 'var(--color-neutral)'
                                    }}
                                />
                            </div>
                            <div className="sentiment-details">
                                <span className="sentiment-name">😐 Нейтральные</span>
                                <span className="sentiment-count">
                                    {currentStats.neutral_count || 0} ({(currentStats.neutral_percentage || 0).toFixed(1)}%)
                                </span>
                            </div>
                        </div>
                    </div>

                    <div className="overall-mood">
                        <div className="mood-label">Общий настрой:</div>
                        <div className={`mood-value ${currentStats.overall_mood?.toLowerCase() || 'нейтральный'}`}>
                            {currentStats.overall_mood || 'Неопределенный'}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
