import type { Metadata } from 'next';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export const metadata: Metadata = { title: 'Contact us - Parichay' };

export default function ContactPage() {
    return (
        <PolicyPage title="Contact us">
            <p>Write or call for help with your profile, membership, payments, reports or deleting your account.</p>
            <h2>Phone</h2>
            <p><a href={`tel:+91${BUSINESS.phone}`} className="font-semibold text-primary">+91 {BUSINESS.phone}</a></p>
            <h2>Email</h2>
            <p><a href={`mailto:${BUSINESS.email}`} className="font-semibold text-primary">{BUSINESS.email}</a></p>
            <h2>Address</h2>
            <p>{BUSINESS.address}</p>
            <h2>Run by</h2>
            <p>{BUSINESS.owner}</p>
        </PolicyPage>
    );
}
