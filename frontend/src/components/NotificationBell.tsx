'use client';

import { t } from '@/lib/i18n';

import { useCallback, useEffect, useState } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Bell } from 'lucide-react';
import api from '@/lib/api';
import { CHANGED_EVENT } from '@/components/NotificationList';

/** Fired by the notifications page once everything has been marked as read. */
export const SEEN_EVENT = 'notifications-seen';

export default function NotificationBell() {
    const pathname = usePathname();
    const [unread, setUnread] = useState(0);

    const refresh = useCallback(() => {
        api.get('/notifications').then((res) => setUnread(res.data?.data?.unread || 0)).catch(() => {});
    }, []);

    // Checked on each page change, on return to the tab, and once a minute.
    useEffect(() => {
        refresh();
    }, [pathname, refresh]);

    useEffect(() => {
        const clear = () => setUnread(0);
        const onVisible = () => document.visibilityState === 'visible' && refresh();
        const timer = setInterval(onVisible, 60_000);
        window.addEventListener(SEEN_EVENT, clear);
        window.addEventListener(CHANGED_EVENT, refresh);
        document.addEventListener('visibilitychange', onVisible);
        return () => {
            clearInterval(timer);
            window.removeEventListener(SEEN_EVENT, clear);
            window.removeEventListener(CHANGED_EVENT, refresh);
            document.removeEventListener('visibilitychange', onVisible);
        };
    }, [refresh]);

    return (
        <Link
            href="/dashboard/notifications"
            className="relative flex h-8 w-8 items-center justify-center rounded-lg text-muted-foreground transition-colors hover:bg-surface-muted hover:text-foreground"
            aria-label={unread ? `Notifications, ${unread} unread` : t('Notifications')}
        >
            <Bell className="h-4 w-4" aria-hidden />
            {unread > 0 && (
                <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-primary px-1 text-[10px] font-semibold text-white">
                    {unread > 9 ? '9+' : unread}
                </span>
            )}
        </Link>
    );
}
