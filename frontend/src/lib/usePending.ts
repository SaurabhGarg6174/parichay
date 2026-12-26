'use client';

import { useCallback, useRef, useState } from 'react';

/**
 * Stops an action being started again while it is still running, and says which ones are.
 * The ref blocks a second click at once; the state is what disables the button.
 */
export function usePending() {
    const running = useRef(new Set<string>());
    const [pending, setPending] = useState<ReadonlySet<string>>(new Set());

    const run = useCallback(async (key: string, task: () => Promise<unknown>) => {
        if (running.current.has(key)) return;
        running.current.add(key);
        setPending(new Set(running.current));
        try {
            await task();
        } finally {
            running.current.delete(key);
            setPending(new Set(running.current));
        }
    }, []);

    const isPending = (key: string) => pending.has(key);

    return { run, isPending };
}
