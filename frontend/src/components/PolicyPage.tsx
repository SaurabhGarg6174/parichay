import { BUSINESS } from '@/lib/business';

export default function PolicyPage({ title, children }: { title: string; children: React.ReactNode }) {
    return (
        <article className="mx-auto max-w-2xl px-5 py-10 text-[14px] leading-relaxed text-muted-foreground [&_h2]:mt-7 [&_h2]:text-[15px] [&_h2]:font-semibold [&_h2]:text-foreground [&_li]:mt-1 [&_p]:mt-2 [&_ul]:mt-2 [&_ul]:list-disc [&_ul]:pl-5">
            <h1 className="text-[22px] font-semibold tracking-tight text-foreground">{title}</h1>
            <p className="text-[12.5px] text-faint">Last updated {BUSINESS.updated}</p>
            {children}
        </article>
    );
}
