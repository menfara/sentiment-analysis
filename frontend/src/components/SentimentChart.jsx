import { useEffect, useRef } from 'react';
import { Chart as ChartJS, ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement } from 'chart.js';
import { Doughnut, Bar } from 'react-chartjs-2';
import './SentimentChart.css';

ChartJS.register(ArcElement, Tooltip, Legend, CategoryScale, LinearScale, BarElement);

export default function SentimentChart({ distribution, type = 'doughnut' }) {
    if (!distribution) {
        return (
            <div className="sentiment-chart-container">
                <p className="chart-no-data">Данные отсутствуют</p>
            </div>
        );
    }

    const positiveCount = distribution.POSITIVE || 0;
    const negativeCount = distribution.NEGATIVE || 0;
    const neutralCount = distribution.NEUTRAL || 0;

    const total = positiveCount + negativeCount + neutralCount;

    if (total === 0) {
        return (
            <div className="sentiment-chart-container">
                <p className="chart-no-data">Нет проанализированных новостей</p>
            </div>
        );
    }

    const data = {
        labels: ['Позитивные', 'Негативные', 'Нейтральные'],
        datasets: [
            {
                label: 'Распределение тональности',
                data: [positiveCount, negativeCount, neutralCount],
                backgroundColor: [
                    'rgba(16, 185, 129, 0.8)',
                    'rgba(239, 68, 68, 0.8)',
                    'rgba(107, 114, 128, 0.8)',
                ],
                borderColor: [
                    'rgba(16, 185, 129, 1)',
                    'rgba(239, 68, 68, 1)',
                    'rgba(107, 114, 128, 1)',
                ],
                borderWidth: 2,
            },
        ],
    };

    const options = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'bottom',
                labels: {
                    color: '#cbd5e1',
                    font: {
                        family: 'Inter, sans-serif',
                        size: 12,
                    },
                    padding: 15,
                    usePointStyle: true,
                },
            },
            tooltip: {
                backgroundColor: 'rgba(30, 41, 59, 0.9)',
                titleColor: '#f1f5f9',
                bodyColor: '#cbd5e1',
                borderColor: 'rgba(148, 163, 184, 0.2)',
                borderWidth: 1,
                padding: 12,
                displayColors: true,
                callbacks: {
                    label: function (context) {
                        const label = context.label || '';
                        const value = context.parsed || 0;
                        const percentage = ((value / total) * 100).toFixed(1);
                        return `${label}: ${value} (${percentage}%)`;
                    }
                }
            },
        },
    };

    return (
        <div className="sentiment-chart-container">
            <div className="chart-wrapper">
                {type === 'doughnut' ? (
                    <Doughnut data={data} options={options} />
                ) : (
                    <Bar data={data} options={options} />
                )}
            </div>

            <div className="chart-legend-custom">
                <div className="legend-item">
                    <div className="legend-color positive"></div>
                    <div className="legend-info">
                        <span className="legend-label">Позитивные</span>
                        <span className="legend-value">{positiveCount} ({((positiveCount / total) * 100).toFixed(1)}%)</span>
                    </div>
                </div>
                <div className="legend-item">
                    <div className="legend-color negative"></div>
                    <div className="legend-info">
                        <span className="legend-label">Негативные</span>
                        <span className="legend-value">{negativeCount} ({((negativeCount / total) * 100).toFixed(1)}%)</span>
                    </div>
                </div>
                <div className="legend-item">
                    <div className="legend-color neutral"></div>
                    <div className="legend-info">
                        <span className="legend-label">Нейтральные</span>
                        <span className="legend-value">{neutralCount} ({((neutralCount / total) * 100).toFixed(1)}%)</span>
                    </div>
                </div>
            </div>
        </div>
    );
}
