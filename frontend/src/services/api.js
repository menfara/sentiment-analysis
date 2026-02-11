/**
 * API Service Layer
 * Handles all HTTP requests to the backend API
 */

const API_BASE_URL = '/api';

/**
 * Generic fetch wrapper with error handling
 */
async function fetchAPI(endpoint, options = {}) {
    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers,
            },
            ...options,
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        return await response.json();
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

/**
 * Get paginated news list
 */
export async function getNews(page = 0, size = 12, sort = 'publishedAt,desc') {
    return fetchAPI(`/news?page=${page}&size=${size}&sort=${sort}`);
}

/**
 * Get news by ID
 */
export async function getNewsById(id) {
    return fetchAPI(`/news/${id}`);
}

/**
 * Search news by keyword
 */
export async function searchNews(keyword) {
    if (!keyword || keyword.trim() === '') {
        return [];
    }
    return fetchAPI(`/news/search?keyword=${encodeURIComponent(keyword)}`);
}

/**
 * Get latest N news articles
 */
export async function getLatestNews(limit = 10) {
    return fetchAPI(`/news/latest?limit=${limit}`);
}

/**
 * Get total news count
 */
export async function getNewsCount() {
    return fetchAPI('/news/count');
}

/**
 * Manually fetch news from external API
 */
export async function fetchNewsFromAPI(keyword = null, category = null, source = null, limit = 10) {
    const params = new URLSearchParams();
    if (keyword) params.append('keyword', keyword);
    if (category) params.append('category', category);
    if (source) params.append('source', source);
    params.append('limit', limit);

    return fetchAPI(`/news/fetch?${params}`, { method: 'POST' });
}

/**
 * Get daily statistics
 */
export async function getDailyStatistics() {
    return fetchAPI('/statistics/daily');
}

/**
 * Get weekly statistics
 */
export async function getWeeklyStatistics() {
    return fetchAPI('/statistics/weekly');
}

/**
 * Get monthly statistics
 */
export async function getMonthlyStatistics() {
    return fetchAPI('/statistics/monthly');
}

/**
 * Get sentiment distribution (percentage)
 */
export async function getSentimentDistribution() {
    return fetchAPI('/statistics/sentiment-distribution');
}

/**
 * Get source distribution
 */
export async function getSourceDistribution() {
    return fetchAPI('/statistics/sources');
}

/**
 * Get top sources
 */
export async function getTopSources(limit = 10) {
    return fetchAPI(`/statistics/top-sources?limit=${limit}`);
}

/**
 * Get system statistics
 */
export async function getSystemStatistics() {
    return fetchAPI('/statistics/system');
}

/**
 * Get analysis coverage percentage
 */
export async function getAnalysisCoverage() {
    return fetchAPI('/statistics/coverage');
}
