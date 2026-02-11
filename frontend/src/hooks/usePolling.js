import { useEffect, useRef, useCallback } from 'react';

/**
 * Custom hook for polling data at regular intervals
 * @param {Function} callback - Function to call on each poll
 * @param {number} interval - Polling interval in milliseconds (default: 30000ms = 30s)
 * @param {boolean} enabled - Whether polling is enabled (default: true)
 */
export function usePolling(callback, interval = 30000, enabled = true) {
    const savedCallback = useRef();
    const intervalId = useRef();

    // Remember the latest callback
    useEffect(() => {
        savedCallback.current = callback;
    }, [callback]);

    // Set up the interval
    useEffect(() => {
        if (!enabled) {
            if (intervalId.current) {
                clearInterval(intervalId.current);
            }
            return;
        }

        function tick() {
            if (savedCallback.current) {
                savedCallback.current();
            }
        }

        // Call immediately on mount
        tick();

        // Then set up interval
        intervalId.current = setInterval(tick, interval);

        // Cleanup
        return () => {
            if (intervalId.current) {
                clearInterval(intervalId.current);
            }
        };
    }, [interval, enabled]);

    // Return manual trigger function
    const trigger = useCallback(() => {
        if (savedCallback.current) {
            savedCallback.current();
        }
    }, []);

    return trigger;
}
