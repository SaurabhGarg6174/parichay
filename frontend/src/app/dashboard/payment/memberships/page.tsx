'use client';

import { locale, t } from '@/lib/i18n';

import { useAuth } from '@/context/AuthContext';
import { useEffect, useState } from 'react';
import api from '@/lib/api';
import { Check, CheckCircle, X } from 'lucide-react';
import { useToast } from '@/context/ToastContext';
import Modal from '@/components/Modal';

const PLANS = {
    monthly: { amount: 500, days: 30, name: 'Monthly Flex', add: 'Add 30 days', choose: 'Choose monthly' },
    yearly: { amount: 2000, days: 365, name: 'Yearly Premium', add: 'Add 365 days', choose: 'Choose yearly' },
};
type PlanKey = keyof typeof PLANS;

const DAY_MS = 24 * 60 * 60 * 1000;
const EXPIRY_WARNING_DAYS = 7;

/** Calendar dates are held as UTC midnight, so adding days never shifts across a timezone. */
const todayUtc = () => {
    const now = new Date();
    return Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
};
const formatDate = (time: number) =>
    new Date(time).toLocaleDateString(locale(), { day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC' });

export default function MembershipsPage() {
    const { user } = useAuth();
    const { showToast } = useToast();
    const [profile, setProfile] = useState<any>(null);
    const [loading, setLoading] = useState(true);
    const [processingPlan, setProcessingPlan] = useState<string | null>(null);
    const [confirmPlan, setConfirmPlan] = useState<PlanKey | null>(null);

    useEffect(() => {
        const fetchProfile = async () => {
            try {
                const res = await api.get('/profiles/me');
                if (res.data?.success) {
                    setProfile(res.data.data);
                }
            } catch (error) {
                console.error('Failed to fetch profile', error);
            } finally {
                setLoading(false);
            }
        };

        if (user) fetchProfile();
    }, [user]);

    const handleMakePayment = async (amountInINR: number, planName: string, planKey: string) => {
        if (!profile) {
            showToast(t('Please submit your bio-data first.'), "error");
            return;
        }

        try {
            setProcessingPlan(planKey);
            showToast(t('Initiating secure payment...'), 'success');
            const { data } = await api.post('/payments', { amount: amountInINR, currency: 'INR' });
            const orderId = data.data.orderId;

            const options = {
                key: process.env.NEXT_PUBLIC_RAZORPAY_KEY_ID,
                amount: amountInINR * 100,
                currency: "INR",
                name: "Parichay",
                description: `${planName} Membership`,
                order_id: orderId,
                handler: async function (response: any) {
                    try {
                        showToast(t('Verifying payment with bank...'), 'success');
                        await api.post(`/payments/${response.razorpay_order_id}/verify`, {
                            paymentId: response.razorpay_payment_id,
                            razorpaySignature: response.razorpay_signature
                        });
                        showToast(t('Payment Successful! Welcome aboard!'), 'success');
                        window.location.href = "/dashboard/payment/memberships";
                    } catch (err: any) {
                        showToast(t(err.response?.data?.message || 'Payment verification failed'), 'error');
                        setProcessingPlan(null);
                    }
                },
                prefill: {
                    name: profile?.fullName || "",
                    email: user?.email || "",
                    contact: profile?.contactNumber || ""
                },
                modal: {
                    ondismiss: () => setProcessingPlan(null)
                },
                theme: {
                    color: "#C62828"
                }
            };

            const rzp = new (window as any).Razorpay(options);
            rzp.on('payment.failed', function (response: any) {
                showToast(t(response.error.description || 'Payment Failed'), 'error');
                setProcessingPlan(null);
            });
            rzp.open();

        } catch (err: any) {
            showToast(t(err.response?.data?.message || 'Failed to initialize payment gateway'), 'error');
            setProcessingPlan(null);
        }
    };

    if (loading) {
        return (
            <div className="flex min-h-[400px] items-center justify-center">
                <div className="h-8 w-8 animate-spin rounded-full border-2 border-border border-t-primary" />
            </div>
        );
    }

    const isActive = profile?.membershipStatus?.name === 'ACTIVE';
    const expiry: number | null = isActive && profile.membershipExpiresAt ? Date.parse(profile.membershipExpiresAt) : null;
    const expiresSoon = expiry !== null && expiry - todayUtc() <= EXPIRY_WARNING_DAYS * DAY_MS;
    // Matches the server: days bought early are added after the time already paid for.
    const newExpiry = (key: PlanKey) => formatDate(Math.max(expiry ?? 0, todayUtc()) + PLANS[key].days * DAY_MS);

    const pay = (key: PlanKey) => handleMakePayment(PLANS[key].amount, PLANS[key].name, key);
    const choosePlan = (key: PlanKey) => (isActive ? setConfirmPlan(key) : pay(key));
    const newExpiryNote = (key: PlanKey) =>
        isActive && <p className="mt-2 text-center text-xs text-faint">{t('New expiry: {date}', { date: newExpiry(key) })}</p>;

    const spinner = <div className="h-4 w-4 animate-spin rounded-full border-2 border-current border-t-transparent" />;

    return (
        <div className="pb-12">
            <header className="mb-6">
                <p className="text-xs text-faint">{t('Payments /')}{' '}<span className="font-medium text-muted-foreground">{t('Memberships')}</span></p>
                <h1 className="mt-1 text-[21px] font-semibold tracking-tight text-foreground">{t('Membership plans')}</h1>
                <p className="mt-0.5 text-[13px] text-muted-foreground">{t('Contact details and interests unlock with an active membership.')}</p>
            </header>

            {isActive && (
                <div className={`mb-5 flex items-center gap-3 rounded-[10px] border px-4 py-3 ${expiresSoon ? 'border-premium bg-premium-subtle' : 'border-success/40 bg-success-subtle'}`}>
                    <CheckCircle className={`h-4.5 w-4.5 shrink-0 ${expiresSoon ? 'text-premium' : 'text-success'}`} aria-hidden />
                    <p className="text-[13px] text-foreground">
                        <span className="font-semibold">{t(expiresSoon ? 'Your membership expires soon.' : 'Premium membership active.')}</span>{' '}{t(expiresSoon ? 'Add days below to keep your access.' : 'You have full access to all premium features and contact details.')}{expiry !== null && ' ' + t('Valid until {date}.', { date: formatDate(expiry) })}
                    </p>
                </div>
            )}

            {profile?.membershipStatus?.name === 'INACTIVE' && (
                <div className="mb-5 rounded-[10px] border border-danger/40 bg-danger-subtle px-4 py-3">
                    <p className="text-[13px] text-danger">
                        <span className="font-semibold">{t('Profile inactive.')}</span>{' '}{t('An administrator has deactivated your profile.')}</p>
                </div>
            )}

            {!profile && (
                <div className="mb-5 flex items-center gap-3 rounded-[10px] border border-info/40 bg-info-subtle px-4 py-3">
                    <p className="text-[13px] text-info">
                        <span className="font-semibold">{t('Bio-data required.')}</span>{' '}{t('Submit your bio-data before choosing a plan.')}</p>
                </div>
            )}

            <div className="grid grid-cols-1 items-stretch gap-4 md:grid-cols-3">
                {/* Basic */}
                <div className="flex flex-col rounded-xl border border-border bg-surface p-5 shadow-card">
                    <h3 className="text-[13px] font-semibold text-foreground">{t('Basic')}</h3>
                    <p className="mt-2 text-[26px] font-semibold tracking-tight text-foreground">{t('Free')}</p>
                    <p className="mt-0.5 text-[12.5px] text-muted-foreground">{t('Create a profile and browse.')}</p>
                    <ul className="mt-4 space-y-2 border-t border-border pt-4">
                        {['Create profile', 'Search matches', 'Basic profile view'].map((feature) => (
                            <li key={feature} className="flex items-start gap-2 text-[13px] text-muted-foreground">
                                <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-success" aria-hidden /> {t(feature)}
                            </li>
                        ))}
                        {['View contact details', 'Send interest'].map((feature) => (
                            <li key={feature} className="flex items-start gap-2 text-[13px] text-faint">
                                <X className="mt-0.5 h-3.5 w-3.5 shrink-0 text-border-strong" aria-hidden /> {t(feature)}
                            </li>
                        ))}
                    </ul>
                    <button
                        disabled
                        className="mt-auto w-full cursor-not-allowed rounded-lg border border-border-strong bg-surface px-4 py-2.5 text-[13px] font-semibold text-foreground opacity-50 pt-5"
                    >{t('Included with every account')}</button>
                </div>

                {/* Monthly */}
                <div className="flex flex-col rounded-xl border border-border bg-surface p-5 shadow-card">
                    <h3 className="text-[13px] font-semibold text-foreground">{t('Monthly')}</h3>
                    <p className="mt-2 text-[26px] font-semibold tracking-tight text-foreground tabular-nums">
                        ₹{PLANS.monthly.amount.toLocaleString('en-IN')} <span className="text-[12.5px] font-medium text-faint">{t('/ 30 days')}</span>
                    </p>
                    <p className="mt-0.5 text-[12.5px] text-muted-foreground">{t('Full access for 30 days.')}</p>
                    <ul className="mt-4 space-y-2 border-t border-border pt-4">
                        {['View contact details', 'Send interest'].map((feature) => (
                            <li key={feature} className="flex items-start gap-2 text-[13px] text-muted-foreground">
                                <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-success" aria-hidden /> {t(feature)}
                            </li>
                        ))}
                    </ul>
                    <div className="mt-auto pt-4">
                    <button
                        onClick={() => choosePlan('monthly')}
                        disabled={!!processingPlan || !profile}
                        className="flex w-full items-center justify-center gap-2 rounded-lg border border-border-strong bg-surface px-4 py-2.5 text-[13px] font-semibold text-foreground transition-colors hover:bg-surface-hover disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        {processingPlan === 'monthly' ? spinner : t(isActive ? PLANS.monthly.add : PLANS.monthly.choose)}
                    </button>
                    {newExpiryNote('monthly')}
                    </div>
                </div>

                {/* Yearly */}
                <div className="relative flex flex-col rounded-xl border border-premium bg-surface p-5 shadow-lifted">
                    <span className="absolute -top-2.5 left-4 rounded-full bg-premium-subtle px-2.5 py-0.5 text-[11.5px] font-semibold text-premium">{t('★ Best value · save 66%')}</span>
                    <h3 className="text-[13px] font-semibold text-foreground">{t('Yearly')}</h3>
                    <p className="mt-2 text-[26px] font-semibold tracking-tight text-foreground tabular-nums">
                        ₹{PLANS.yearly.amount.toLocaleString('en-IN')} <span className="text-[12.5px] font-medium text-faint">{t('/ 365 days')}</span>
                    </p>
                    <p className="mt-0.5 text-[12.5px] text-muted-foreground">{t('Everything in Monthly, for a full year.')}</p>
                    <ul className="mt-4 space-y-2 border-t border-border pt-4">
                        {['All monthly features', 'No renewal for a full year'].map((feature) => (
                            <li key={feature} className="flex items-start gap-2 text-[13px] text-muted-foreground">
                                <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-success" aria-hidden /> {t(feature)}
                            </li>
                        ))}
                    </ul>
                    <div className="mt-auto pt-4">
                    <button
                        onClick={() => choosePlan('yearly')}
                        disabled={!!processingPlan || !profile}
                        className="flex w-full items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-[13px] font-semibold text-white transition-colors hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-40"
                    >
                        {processingPlan === 'yearly' ? spinner : t(isActive ? PLANS.yearly.add : PLANS.yearly.choose)}
                    </button>
                    {newExpiryNote('yearly')}
                    </div>
                </div>
            </div>

            <p className="mt-4 text-xs text-faint">{t('Payments are processed securely through Razorpay. See our')}{' '}<a href="/refund" className="underline">{t('refund policy')}</a>.
            </p>

            <Modal
                isOpen={!!confirmPlan}
                onClose={() => setConfirmPlan(null)}
                title="Extend membership"
                footer={
                    <>
                        <button
                            onClick={() => setConfirmPlan(null)}
                            className="rounded-lg border border-border-strong bg-surface px-4 py-2 text-[13px] font-semibold text-foreground hover:bg-surface-hover"
                        >{t('Cancel')}</button>
                        <button
                            onClick={() => {
                                const key = confirmPlan!;
                                setConfirmPlan(null);
                                pay(key);
                            }}
                            className="rounded-lg bg-primary px-4 py-2 text-[13px] font-semibold text-white hover:bg-primary-hover"
                        >{t('Continue to payment')}</button>
                    </>
                }
            >
                {confirmPlan && (
                    <p className="text-[13px] text-foreground">
                        {expiry !== null && t('You are active until {date}.', { date: formatDate(expiry) }) + ' '}
                        {t('Paying ₹{amount} adds {days} days. New expiry: {date}.', { amount: PLANS[confirmPlan].amount, days: PLANS[confirmPlan].days, date: newExpiry(confirmPlan) })}
                    </p>
                )}
            </Modal>
        </div>
    );
}
