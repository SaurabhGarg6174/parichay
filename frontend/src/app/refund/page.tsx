import type { Metadata } from 'next';
import PolicyPage from '@/components/PolicyPage';
import { BUSINESS } from '@/lib/business';

export const metadata: Metadata = { title: 'Refunds and cancellation - Parichay' };

export default function RefundPage() {
    return (
        <PolicyPage title="Refunds and cancellation">
            <h2>Membership fees</h2>
            <p>Membership is a digital service that starts as soon as payment succeeds. Fees are not refunded once membership is active, including if you stop using it or find a match early.</p>
            <h2>When we do refund</h2>
            <ul>
                <li>You were charged more than once for the same membership.</li>
                <li>Money was taken but your membership was not activated, and we cannot activate it.</li>
            </ul>
            <p>Approved refunds go back to the original payment method, usually within 5 to 7 working days.</p>
            <h2>Cancellation</h2>
            <p>Memberships do not renew automatically, so there is nothing to cancel. Yours simply ends on its expiry date.</p>
            <h2>How to ask</h2>
            <p>Write to <a href={`mailto:${BUSINESS.email}`} className="text-primary">{BUSINESS.email}</a> or call +91 {BUSINESS.phone} within 7 days of the charge, with your registered email and payment reference.</p>
        </PolicyPage>
    );
}
