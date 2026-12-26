'use client';

import { useState } from 'react';
import Link from 'next/link';
import { Phone, User as UserIcon } from 'lucide-react';
import { IMAGE_BASE_URL } from '@/lib/api';
import { InterestItem, useInterests } from '@/lib/useInterests';

const BADGE = {
    PENDING: 'bg-warning-subtle text-warning',
    ACCEPTED: 'bg-success-subtle text-success',
    DECLINED: 'bg-surface-muted text-muted-foreground',
};

export default function InterestsPage() {
    const { received, sent, loading, respond, isResponding } = useInterests();
    const [tab, setTab] = useState<'received' | 'sent'>('received');
    const items: InterestItem[] = tab === 'received' ? received : sent;
    const waiting = received.filter((i) => i.status === 'PENDING').length;

    return (
        <div className="space-y-5">
            <header>
                <h1 className="text-[21px] font-semibold tracking-tight text-foreground">Interests</h1>
                <p className="mt-0.5 text-[13px] text-muted-foreground">Interests you have received and sent.</p>
            </header>

            <div className="flex w-fit items-center gap-0.5 rounded-lg border border-border bg-surface-muted p-0.5">
                {([['received', `Received${waiting ? ` (${waiting} new)` : ''}`], ['sent', `Sent (${sent.length})`]] as const).map(([key, label]) => (
                    <button
                        key={key}
                        onClick={() => setTab(key)}
                        className={`rounded-md px-3.5 py-1.5 text-[13px] font-semibold transition-colors ${tab === key ? 'bg-surface text-foreground shadow-card' : 'text-muted-foreground hover:text-foreground'}`}
                    >
                        {label}
                    </button>
                ))}
            </div>

            {loading ? (
                <p className="text-[13px] text-muted-foreground">Loading…</p>
            ) : items.length === 0 ? (
                <div className="rounded-xl border border-border bg-surface px-6 py-12 text-center shadow-card">
                    <p className="text-[13px] text-muted-foreground">
                        {tab === 'received' ? 'No interests received yet.' : 'You have not sent any interest yet.'}
                    </p>
                    <Link href="/dashboard/matches" className="mt-3 inline-block text-[13px] font-semibold text-primary hover:underline">
                        Browse matches
                    </Link>
                </div>
            ) : (
                <ul className="divide-y divide-border rounded-xl border border-border bg-surface shadow-card">
                    {items.map((item) => (
                        <li key={item.id} className="flex flex-wrap items-center gap-3 px-5 py-4">
                            <span className="flex h-12 w-12 shrink-0 items-center justify-center overflow-hidden rounded-[10px] border border-border bg-surface-muted">
                                {item.profile.photoUrl ? (
                                    <img src={`${IMAGE_BASE_URL}${item.profile.photoUrl}`} alt="" className="h-full w-full object-cover" />
                                ) : (
                                    <UserIcon className="h-5 w-5 text-faint" aria-hidden />
                                )}
                            </span>
                            <div className="min-w-0 flex-1 basis-44 break-words">
                                <Link href={`/dashboard/matches/${item.profile.id}`} className="text-[14px] font-semibold text-foreground hover:text-primary">
                                    {item.profile.fullName}
                                </Link>
                                <p className="text-[12.5px] text-muted-foreground">
                                    {[item.profile.familyCity, new Date(item.createdAt).toLocaleDateString('en-IN')].filter(Boolean).join(' · ')}
                                </p>
                            </div>
                            {item.status === 'ACCEPTED' && /^\d+$/.test(item.profile.contactNumber) && (
                                <a href={`tel:${item.profile.contactNumber}`} className="flex items-center gap-2 text-[13px] font-semibold text-success">
                                    <Phone className="h-4 w-4" aria-hidden /> {item.profile.contactNumber}
                                </a>
                            )}
                            {tab === 'received' && item.status === 'PENDING' ? (
                                <div className="flex gap-2">
                                    <button
                                        onClick={() => respond(item.id, 'ACCEPTED')}
                                        disabled={isResponding(item.id)}
                                        className="rounded-lg bg-primary px-3.5 py-2 text-[13px] font-semibold text-white hover:bg-primary-hover"
                                    >
                                        Accept
                                    </button>
                                    <button
                                        onClick={() => respond(item.id, 'DECLINED')}
                                        disabled={isResponding(item.id)}
                                        className="rounded-lg border border-border-strong px-3.5 py-2 text-[13px] font-semibold text-foreground hover:bg-surface-hover"
                                    >
                                        Decline
                                    </button>
                                </div>
                            ) : (
                                <span className={`rounded-full px-2.5 py-0.5 text-[11.5px] font-semibold ${BADGE[item.status]}`}>
                                    {item.status.charAt(0) + item.status.slice(1).toLowerCase()}
                                </span>
                            )}
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}
