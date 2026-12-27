'use client';

import { t } from '@/lib/i18n';
import Link from 'next/link';

const LINKS = [
    ['/contact', 'Contact us'],
    ['/terms', 'Terms'],
    ['/privacy', 'Privacy'],
    ['/refund', 'Refunds'],
];

export default function Footer() {
    return (
        <footer className="flex flex-wrap items-center justify-center gap-x-5 gap-y-2 border-t border-border bg-surface px-4 py-4 text-[12.5px] text-muted-foreground">
            {LINKS.map(([href, label]) => (
                <Link key={href} href={href} className="hover:text-primary">{t(label)}</Link>
            ))}
        </footer>
    );
}
