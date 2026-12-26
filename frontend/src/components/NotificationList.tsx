import Link from 'next/link';

export interface NotificationItem {
    id: number;
    title: string;
    message: string;
    link: string;
    seen: boolean;
    createdAt: string;
}

export default function NotificationList({ items }: { items: NotificationItem[] }) {
    return (
        <ul className="divide-y divide-border">
            {items.map((item) => (
                <li key={item.id}>
                    <Link href={item.link} className="block px-5 py-3 transition-colors hover:bg-surface-hover">
                        <p className="flex items-center gap-2 text-[13px] font-semibold text-foreground">
                            {!item.seen && <span className="h-1.5 w-1.5 shrink-0 rounded-full bg-primary" aria-label="New" />}
                            {item.title}
                        </p>
                        <p className="mt-0.5 text-[12.5px] text-muted-foreground">{item.message}</p>
                        <p className="mt-1 text-[11.5px] text-faint">
                            {new Date(item.createdAt).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' })}
                        </p>
                    </Link>
                </li>
            ))}
        </ul>
    );
}
