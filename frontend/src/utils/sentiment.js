/**
 * Sentiment Utility Functions
 * Helper functions for sentiment-related operations
 */

/**
 * Sentiment type enum (matching backend)
 */
export const SentimentType = {
    POSITIVE: 'POSITIVE',
    NEGATIVE: 'NEGATIVE',
    NEUTRAL: 'NEUTRAL'
};

/**
 * Get color for sentiment type
 */
export function getSentimentColor(sentimentType) {
    switch (sentimentType) {
        case SentimentType.POSITIVE:
            return 'var(--color-positive)';
        case SentimentType.NEGATIVE:
            return 'var(--color-negative)';
        case SentimentType.NEUTRAL:
            return 'var(--color-neutral)';
        default:
            return 'var(--color-neutral)';
    }
}

/**
 * Get background color for sentiment type
 */
export function getSentimentBgColor(sentimentType) {
    switch (sentimentType) {
        case SentimentType.POSITIVE:
            return 'var(--color-positive-bg)';
        case SentimentType.NEGATIVE:
            return 'var(--color-negative-bg)';
        case SentimentType.NEUTRAL:
            return 'var(--color-neutral-bg)';
        default:
            return 'var(--color-neutral-bg)';
    }
}

/**
 * Get emoji for sentiment type
 */
export function getSentimentEmoji(sentimentType) {
    switch (sentimentType) {
        case SentimentType.POSITIVE:
            return '😊';
        case SentimentType.NEGATIVE:
            return '😞';
        case SentimentType.NEUTRAL:
            return '😐';
        default:
            return '❓';
    }
}

/**
 * Get label for sentiment type (Russian)
 */
export function getSentimentLabel(sentimentType) {
    switch (sentimentType) {
        case SentimentType.POSITIVE:
            return 'Позитивная';
        case SentimentType.NEGATIVE:
            return 'Негативная';
        case SentimentType.NEUTRAL:
            return 'Нейтральная';
        default:
            return 'Неизвестно';
    }
}

/**
 * Format sentiment score (-1 to 1) to percentage (0-100%)
 */
export function formatSentimentScore(score) {
    if (score === null || score === undefined) return 'N/A';
    const percentage = ((score + 1) / 2) * 100;
    return `${percentage.toFixed(1)}%`;
}

/**
 * Get sentiment strength label
 */
export function getSentimentStrength(score) {
    if (score === null || score === undefined) return 'Неизвестно';

    const absScore = Math.abs(score);

    if (absScore >= 0.7) return 'Очень сильная';
    if (absScore >= 0.4) return 'Сильная';
    if (absScore >= 0.2) return 'Умеренная';
    return 'Слабая';
}

/**
 * Format time ago (Russian)
 */
export function formatTimeAgo(dateString) {
    if (!dateString) return 'Неизвестно';

    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now - date;

    const minutes = Math.floor(diffMs / 60000);
    const hours = Math.floor(diffMs / 3600000);
    const days = Math.floor(diffMs / 86400000);

    if (minutes < 1) return 'Только что';
    if (minutes < 60) return `${minutes} мин. назад`;
    if (hours < 24) return `${hours} ч. назад`;
    if (days < 7) return `${days} дн. назад`;
    if (days < 30) {
        const weeks = Math.floor(days / 7);
        return `${weeks} нед. назад`;
    }

    const months = Math.floor(days / 30);
    return `${months} мес. назад`;
}

/**
 * Truncate text to specified length
 */
export function truncateText(text, maxLength = 200) {
    if (!text || text.length <= maxLength) return text;
    return text.substring(0, maxLength - 3) + '...';
}
