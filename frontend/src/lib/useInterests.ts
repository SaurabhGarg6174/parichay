'use client';

import { useCallback, useEffect, useState } from 'react';
import api from '@/lib/api';
import { useToast } from '@/context/ToastContext';

export type InterestStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED';

export interface InterestItem {
    id: number;
    status: InterestStatus;
    createdAt: string;
    profile: {
        id: number;
        fullName: string;
        familyCity?: string;
        photoUrl?: string | null;
        contactNumber: string;
    };
}

export function useInterests() {
    const { showToast } = useToast();
    const [received, setReceived] = useState<InterestItem[]>([]);
    const [sent, setSent] = useState<InterestItem[]>([]);
    const [loading, setLoading] = useState(true);

    const reload = useCallback(async () => {
        try {
            const res = await api.get('/profiles/interests');
            setReceived(res.data?.data?.received || []);
            setSent(res.data?.data?.sent || []);
        } catch {
            showToast('Failed to load interests', 'error');
        } finally {
            setLoading(false);
        }
    }, [showToast]);

    useEffect(() => {
        reload();
    }, [reload]);

    const run = async (request: () => Promise<unknown>) => {
        try {
            await request();
            await reload();
            return true;
        } catch (error: any) {
            showToast(error.response?.data?.message || 'Something went wrong', 'error');
            return false;
        }
    };

    const send = (profileId: number) => run(() => api.post(`/profiles/${profileId}/interest`));

    const respond = (interestId: number, status: InterestStatus) =>
        run(() => api.patch(`/profiles/interests/${interestId}`, { status }));

    return { received, sent, loading, send, respond };
}
