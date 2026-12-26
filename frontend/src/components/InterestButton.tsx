'use client';

import { useState } from 'react';
import { Check, Send } from 'lucide-react';
import type { useInterests } from '@/lib/useInterests';

interface Props {
    profileId: number;
    interests: ReturnType<typeof useInterests>;
    className?: string;
}

/** Shows where things stand with one profile, and sends or accepts an interest. */
export default function InterestButton({ profileId, interests, className = '' }: Props) {
    const [busy, setBusy] = useState(false);
    const sent = interests.sent.find((i) => i.profile.id === profileId);
    const received = interests.received.find((i) => i.profile.id === profileId);
    const connected = sent?.status === 'ACCEPTED' || received?.status === 'ACCEPTED';

    let label = 'Send interest';
    let disabled = false;
    if (connected) [label, disabled] = ['Connected', true];
    else if (received) label = 'Accept interest';
    else if (sent) [label, disabled] = [sent.status === 'DECLINED' ? 'Interest declined' : 'Interest sent', true];

    return (
        <button
            onClick={async () => {
                setBusy(true);
                await interests.send(profileId);
                setBusy(false);
            }}
            disabled={disabled || busy || interests.loading}
            className={`flex items-center justify-center gap-2 rounded-lg bg-primary px-3.5 py-2 text-[13px] font-semibold text-white transition-colors hover:bg-primary-hover disabled:cursor-default disabled:bg-surface-muted disabled:text-muted-foreground ${className}`}
        >
            {connected ? <Check className="h-4 w-4" aria-hidden /> : <Send className="h-4 w-4" aria-hidden />}
            {label}
        </button>
    );
}
