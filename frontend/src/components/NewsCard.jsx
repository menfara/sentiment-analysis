import {
    getSentimentEmoji,
    getSentimentLabel,
    getSentimentColor,
    getSentimentStrength,
    formatTimeAgo,
    truncateText
} from '../utils/sentiment';
import './NewsCard.css';

export default function NewsCard({ news }) {
    const hasSentiment = news.sentiment !== null && news.sentiment !== undefined;
    const sentimentType = hasSentiment ? news.sentiment.sentiment_type : null;
    const sentimentScore = hasSentiment ? news.sentiment.score : null;

    return (
        <article className="news-card animate-fadeIn">
            {news.image_url && (
                <div className="news-card-image-wrapper">
                    <img
                        src={news.image_url}
                        alt={news.title}
                        className="news-card-image"
                        onError={(e) => { e.target.style.display = 'none'; }}
                    />
                    <div className="news-card-image-overlay"></div>
                </div>
            )}

            <div className="news-card-content">
                <div className="news-card-header">
                    <div className="news-card-meta">
                        <span className="news-source">{news.source || 'Unknown'}</span>
                        <span className="news-separator">•</span>
                        <span className="news-time">{formatTimeAgo(news.published_at)}</span>
                    </div>

                    {hasSentiment && (
                        <div className={`sentiment-badge badge-${sentimentType.toLowerCase()}`}>
                            <span className="sentiment-emoji">{getSentimentEmoji(sentimentType)}</span>
                            <span className="sentiment-label">{getSentimentLabel(sentimentType)}</span>
                        </div>
                    )}
                </div>

                <h3 className="news-card-title">{news.title}</h3>

                {news.description && (
                    <p className="news-card-description">
                        {truncateText(news.description, 150)}
                    </p>
                )}

                {hasSentiment && (
                    <div className="sentiment-details">
                        <div className="sentiment-score-bar">
                            <div
                                className="sentiment-score-fill"
                                style={{
                                    width: `${((sentimentScore + 1) / 2) * 100}%`,
                                    background: getSentimentColor(sentimentType)
                                }}
                            />
                        </div>
                        <div className="sentiment-info">
                            <span className="sentiment-strength">{getSentimentStrength(sentimentScore)}</span>
                            <span className="sentiment-score">Score: {sentimentScore.toFixed(3)}</span>
                        </div>
                    </div>
                )}

                <div className="news-card-footer">
                    <a
                        href={news.url}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="btn btn-primary btn-small"
                    >
                        Читать далее
                        <svg width="16" height="16" viewBox="0 0 16 16" fill="none">
                            <path
                                d="M6 12l4-4-4-4"
                                stroke="currentColor"
                                strokeWidth="2"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                            />
                        </svg>
                    </a>

                    {!hasSentiment && (
                        <span className="no-sentiment-label">
                            <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
                                <path d="M8 15A7 7 0 1 1 8 1a7 7 0 0 1 0 14zm0 1A8 8 0 1 0 8 0a8 8 0 0 0 0 16z" />
                                <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z" />
                            </svg>
                            Анализ ожидается
                        </span>
                    )}
                </div>
            </div>
        </article>
    );
}
