'use client';

import { locale, t } from '@/lib/i18n';
import { BUSINESS } from '@/lib/business';

export default function PolicyPage({ title, children }: { title: string; children: React.ReactNode }) {
    return (
        <article className="mx-auto max-w-2xl px-5 py-10 text-[14px] leading-relaxed text-muted-foreground [&_h2]:mt-7 [&_h2]:text-[15px] [&_h2]:font-semibold [&_h2]:text-foreground [&_li]:mt-1 [&_p]:mt-2 [&_ul]:mt-2 [&_ul]:list-disc [&_ul]:pl-5">
            <h1 className="text-[22px] font-semibold tracking-tight text-foreground">{title}</h1>
            <p className="text-[12.5px] text-faint">{t('Last updated')}{' '}{BUSINESS.updated}</p>
            {/* The Hindi text is a translation for convenience. */}
            {locale() === 'hi-IN' && <p>किसी भी अंतर की स्थिति में अंग्रेज़ी पाठ मान्य होगा।</p>}
            {children}
        </article>
    );
}
