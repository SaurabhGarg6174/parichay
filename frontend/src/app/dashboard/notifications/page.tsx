'use client';

import { useEffect, useState } from 'react';
import api from '@/lib/api';
import NotificationList, { NotificationItem } from '@/components/NotificationList';
import { SEEN_EVENT } from '@/components/NotificationBell';
import { useToast } from '@/context/ToastContext';

export default function NotificationsPage() {
    const { showToast } = useToast();
    const [items, setItems] = useState<NotificationItem[] | null>(null);

    useEffect(() => {
        const load = async () => {
            try {
                const res = await api.get('/notifications');
                setItems(res.data?.data?.items || []);
                if (res.data?.data?.unread) {
                    await api.post('/notifications/seen');
                    window.dispatchEvent(new Event(SEEN_EVENT));
                }
            } catch {
                showToast('Failed to load notifications', 'error');
                setItems([]);
            }
        };
        load();
    }, [showToast]);

    return (
        <div className="space-y-5">
            <h1 className="text-[21px] font-semibold tracking-tight text-foreground">Notifications</h1>
            <div className="rounded-xl border border-border bg-surface shadow-card">
                {items === null ? (
                    <p className="px-5 py-4 text-[13px] text-muted-foreground">Loading…</p>
                ) : items.length === 0 ? (
                    <p className="px-5 py-4 text-[13px] text-muted-foreground">Nothing yet.</p>
                ) : (
                    <NotificationList items={items} />
                )}
            </div>
        </div>
    );
}
