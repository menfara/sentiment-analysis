import { useState } from 'react';
import NewsCard from './NewsCard';
import LoadingSpinner from './LoadingSpinner';
import './NewsList.css';

export default function NewsList({ news, loading, error, onLoadMore, hasMore, currentPage }) {
    if (loading && news.length === 0) {
        return <LoadingSpinner size="large" message="Загрузка новостей..." />;
    }

    if (error) {
        return (
            <div className="news-list-error">
                <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                    <path
                        d="M12 9v2m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
                        stroke="currentColor"
                        strokeWidth="2"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                    />
                </svg>
                <h3>Ошибка загрузки</h3>
                <p>{error}</p>
            </div>
        );
    }

    if (news.length === 0) {
        return (
            <div className="news-list-empty">
                <svg width="64" height="64" viewBox="0 0 24 24" fill="none">
                    <path
                        d="M19 11H5m14 0a2 2 0 012 2v6a2 2 0 01-2 2H5a2 2 0 01-2-2v-6a2 2 0 012-2m14 0V9a2 2 0 00-2-2M5 11V9a2 2 0 012-2m0 0V5a2 2 0 012-2h6a2 2 0 012 2v2M7 7h10"
                        stroke="currentColor"
                        strokeWidth="2"
                        strokeLinecap="round"
                        strokeLinejoin="round"
                    />
                </svg>
                <h3>Новости не найдены</h3>
                <p>Попробуйте изменить поисковый запрос или проверьте позже</p>
            </div>
        );
    }

    return (
        <div className="news-list-container">
            <div className="news-grid">
                {news.map((item, index) => (
                    <NewsCard key={item.id || index} news={item} />
                ))}
            </div>

            {hasMore && (
                <div className="news-list-footer">
                    <button
                        className="btn btn-primary"
                        onClick={onLoadMore}
                        disabled={loading}
                    >
                        {loading ? (
                            <>
                                <div className="spinner-small"></div>
                                Загрузка...
                            </>
                        ) : (
                            <>
                                Загрузить еще
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
                                    <path
                                        d="M10 5v10m-5-5l5 5 5-5"
                                        stroke="currentColor"
                                        strokeWidth="2"
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                    />
                                </svg>
                            </>
                        )}
                    </button>
                    <p className="page-indicator">Страница {currentPage + 1}</p>
                </div>
            )}
        </div>
    );
}
