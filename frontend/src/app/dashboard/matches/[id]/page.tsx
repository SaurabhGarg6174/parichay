'use client';

import { t } from '@/lib/i18n';

import { useEffect, useState } from 'react';
import api, { IMAGE_BASE_URL } from '@/lib/api';
import { useParams, useRouter } from 'next/navigation';
import { useAuth } from '@/context/AuthContext';
import { ArrowLeft, Lock, Phone, User as UserIcon, ShieldCheck, AlertCircle, FileDown, Camera } from 'lucide-react';
import { useToast } from '@/context/ToastContext';
import Link from 'next/link';
import InterestButton from '@/components/InterestButton';
import ReportBlock from '@/components/ReportBlock';
import { useInterests } from '@/lib/useInterests';
import { usePending } from '@/lib/usePending';

const SectionCard = ({ title, children }: { title: string; children: React.ReactNode }) => (
    <section className="rounded-xl border border-border bg-surface shadow-card">
        <div className="border-b border-border px-5 py-3.5">
            <h3 className="text-sm font-semibold text-foreground">{t(title)}</h3>
        </div>
        <div className="px-5 py-1.5">{children}</div>
    </section>
);

export default function MatchDetailPage() {
    const params = useParams();
    const router = useRouter();
    const { user } = useAuth();
    const { showToast } = useToast();
    const [profile, setProfile] = useState<any>(null);
    const [loading, setLoading] = useState(true);
    const interests = useInterests();
    const pending = usePending();

    useEffect(() => {
        const fetchProfile = async () => {
            try {
                const res = await api.get(`/profiles/${params.id}`);
                if (res.data?.data) {
                    setProfile(res.data.data);
                }
            } catch (error) {
                console.error("Failed to fetch profile", error);
            } finally {
                setLoading(false);
            }
        };
        fetchProfile();
    }, [params.id]);

    if (loading) {
        return (
            <div className="flex min-h-[400px] items-center justify-center">
                <div className="h-8 w-8 animate-spin rounded-full border-2 border-border border-t-primary" />
            </div>
        );
    }

    if (!profile) {
        return (
            <div className="mx-auto mt-12 max-w-md rounded-xl border border-border bg-surface px-6 py-12 text-center shadow-card">
                <span className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-surface-muted">
                    <UserIcon className="h-6 w-6 text-faint" aria-hidden />
                </span>
                <h2 className="mt-4 text-[15px] font-semibold text-foreground">{t('Profile not found')}</h2>
                <p className="mt-1 text-[13px] text-muted-foreground">{t('This profile might be inactive, private, or no longer exists.')}</p>
                <button
                    onClick={() => router.back()}
                    className="mt-5 rounded-lg border border-border-strong bg-surface px-4 py-2 text-[13px] font-semibold text-foreground transition-colors hover:bg-surface-hover"
                >{t('Go back')}</button>
            </div>
        );
    }

    const isLocked = (val: string | undefined | null) => val === "Unlock to view";

    const KV = ({ label, value, wide = false }: { label: string; value: any; wide?: boolean }) => (
        <div className={`border-b border-border py-2.5 last:border-b-0 ${wide ? 'sm:col-span-2' : ''}`}>
            <p className="text-[11.5px] text-faint">{label}</p>
            {isLocked(value) ? (
                <span className="mt-1 inline-flex items-center gap-1 rounded-full bg-warning-subtle px-2 py-0.5 text-[11px] font-semibold text-warning">
                    <Lock className="h-3 w-3" aria-hidden />{' '}{t('Members only')}</span>
            ) : (
                <p className="mt-0.5 text-[13.5px] font-medium text-foreground">
                    {(typeof value === 'string' ? t(value) : value) || <span className="font-normal text-faint">{t('Not specified')}</span>}
                </p>
            )}
        </div>
    );

    const address = isLocked(profile.familyAddress)
        ? profile.familyAddress
        : [profile.familyAddress, profile.familyCity, profile.familyState].filter(Boolean).join(', ');

    return (
        <div className="mx-auto max-w-5xl space-y-4 pb-12">
            <button
                onClick={() => router.back()}
                className="flex items-center gap-2 text-[13px] font-semibold text-muted-foreground transition-colors hover:text-foreground"
            >
                <ArrowLeft className="h-4 w-4" aria-hidden />{' '}{t('Back to matches')}</button>

            {/* Identity card */}
            <div className="rounded-xl border border-border bg-surface p-5 shadow-card">
                <div className="flex flex-col gap-5 sm:flex-row">
                    <div className="relative h-32 w-32 shrink-0 overflow-hidden rounded-xl border border-border bg-surface-muted">
                        {profile.photoUrl ? (
                            <img
                                src={`${IMAGE_BASE_URL}${profile.photoUrl}`}
                                alt={profile.fullName}
                                className={`h-full w-full object-cover ${!profile.isPhotoAccessible ? 'scale-125 opacity-30 blur-lg' : ''}`}
                            />
                        ) : (
                            <div className="flex h-full w-full items-center justify-center">
                                <UserIcon className="h-10 w-10 text-faint" aria-hidden />
                            </div>
                        )}
                        {!profile.isPhotoAccessible && (
                            <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 p-2 text-center">
                                <Camera className="h-4 w-4 text-muted-foreground" aria-hidden />
                                <button
                                    onClick={(e) => {
                                        e.stopPropagation();
                                        pending.run('photo', async () => {
                                            try {
                                                await api.post(`/profiles/${profile.id}/photo-requests`);
                                                showToast(t('Photo access requested!'), 'success');
                                            } catch (e) {
                                                showToast(t('Failed to request access'), 'error');
                                            }
                                        });
                                    }}
                                    disabled={pending.isPending('photo')}
                                    className="rounded-lg bg-primary px-2.5 py-1.5 text-[11px] font-semibold text-white transition-colors hover:bg-primary-hover"
                                >{t('Request photo')}</button>
                            </div>
                        )}
                    </div>

                    <div className="min-w-0 flex-1">
                        <div className="flex flex-wrap items-center gap-2">
                            <h1 className="text-[19px] font-semibold tracking-tight text-foreground">{profile.fullName}</h1>
                            {profile.verified && (
                                <span className="flex items-center gap-1 rounded-full bg-success-subtle px-2.5 py-0.5 text-[11.5px] font-semibold text-success">
                                    <ShieldCheck className="h-3 w-3" aria-hidden />{' '}{t('Verified')}</span>
                            )}
                        </div>
                        <p className="mt-1 text-[13px] text-muted-foreground">
                            {[
                                profile.formattedHeight || (profile.height ? `${profile.height} cm` : null),
                                t(profile.maritalStatus || 'Unmarried'),
                                t(profile.isManglik === 'YES' ? 'Manglik' : 'Non-Manglik'),
                                profile.familyCity,
                            ].filter(Boolean).join(' · ')}
                        </p>

                        <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-border pt-4">
                            {isLocked(profile.contactNumber) ? (
                                <Link
                                    href="/dashboard/payment/memberships"
                                    className="flex items-center gap-2 rounded-lg bg-primary px-3.5 py-2 text-[13px] font-semibold text-white transition-colors hover:bg-primary-hover"
                                >
                                    <Lock className="h-4 w-4" aria-hidden />{' '}{t('Unlock contact details')}</Link>
                            ) : (
                                <span className="flex items-center gap-2 rounded-lg bg-success-subtle px-3.5 py-2 text-[13.5px] font-semibold text-success tabular-nums">
                                    <Phone className="h-4 w-4" aria-hidden /> {profile.contactNumber}
                                </span>
                            )}

                            {!isLocked(profile.contactNumber) && (
                                <InterestButton profileId={profile.id} interests={interests} />
                            )}

                            {user?.id === profile?.user?.id && (
                                <button
                                    disabled={pending.isPending('pdf')}
                                    onClick={() => pending.run('pdf', async () => {
                                        try {
                                            const res = await api.get(`/profiles/${profile.id}/pdf`, { responseType: 'blob' });
                                            const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
                                            const link = document.createElement('a'); link.href = url;
                                            link.setAttribute('download', `Biodata_${profile.fullName.replace(/\s+/g, '_')}.pdf`);
                                            document.body.appendChild(link); link.click(); document.body.removeChild(link);
                                            window.URL.revokeObjectURL(url);
                                        } catch (e) {
                                            showToast(t('Download failed'), 'error');
                                        }
                                    })}
                                    className="flex items-center gap-2 rounded-lg border border-border-strong bg-surface px-3.5 py-2 text-[13px] font-semibold text-foreground transition-colors hover:bg-surface-hover"
                                >
                                    <FileDown className="h-4 w-4 text-muted-foreground" aria-hidden />{' '}{t('Download PDF')}</button>
                            )}
                        </div>
                    </div>
                </div>

                {/* Same-gotra notice */}
                {profile.sameGotra && (
                    <div className="mt-4 flex items-start gap-3 rounded-[10px] border border-warning/40 bg-warning-subtle px-4 py-3">
                        <AlertCircle className="mt-0.5 h-4 w-4 shrink-0 text-warning" aria-hidden />
                        <div>
                            <p className="text-[13px] font-semibold text-foreground">{t('Same gotra:')}{' '}{t(profile.gotra)}</p>
                            <p className="mt-0.5 text-[12.5px] text-muted-foreground">{t('Both families share the same gotra. Please verify with your family elders before proceeding.')}</p>
                        </div>
                    </div>
                )}
            </div>

            {user?.id !== profile?.user?.id && <ReportBlock profileId={profile.id} name={profile.fullName} />}

            {/* Details */}
            <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
                <div className="space-y-4">
                    <SectionCard title={t('Personal details')}>
                        <div className="grid grid-cols-1 gap-x-8 sm:grid-cols-2">
                            <KV label={t('Date of birth')} value={profile.dob} />
                            <KV label={t('Gotra')} value={profile.gotra} />
                            <KV label={t('Birth place')} value={profile.birthPlace} />
                            <KV label={t('Birth time')} value={profile.birthTime} />
                            <KV label={t('Complexion')} value={profile.complexion} />
                        </div>
                    </SectionCard>

                    <SectionCard title={t('Physical attributes')}>
                        <div className="grid grid-cols-1 gap-x-8 sm:grid-cols-2">
                            <KV label={t('Wears spectacles')} value={profile.wearsSpectacles ? 'Yes' : 'No'} />
                            <KV label={t('Manglik status')} value={profile.isManglik} />
                        </div>
                    </SectionCard>
                </div>

                <div className="space-y-4">
                    <SectionCard title={t('Education & career')}>
                        <div className="grid grid-cols-1 gap-x-8 sm:grid-cols-2">
                            <KV label={t('Education')} value={profile.education} />
                            <KV label={t('Occupation')} value={profile.occupation} />
                            <KV label={t('Monthly income')} value={profile.monthlyIncome ? `₹${profile.monthlyIncome.toLocaleString()}` : null} wide />
                        </div>
                    </SectionCard>

                    <SectionCard title={t('Family details')}>
                        <div className="grid grid-cols-1 gap-x-8 sm:grid-cols-2">
                            <KV label={t('Father\'s name')} value={profile.fatherName} />
                            <KV label={t('Father\'s occupation')} value={profile.fatherOccupation} />
                            <KV label={t('Mother\'s name')} value={profile.motherName} />
                            <KV label={t('Mother\'s occupation')} value={profile.motherOccupation} />
                            <KV label={t('Brothers (married / unmarried)')} value={`${profile.brothersMarried || 0} / ${profile.brothersUnmarried || 0}`} />
                            <KV label={t('Sisters (married / unmarried)')} value={`${profile.sistersMarried || 0} / ${profile.sistersUnmarried || 0}`} />
                            <KV label={t('Family address')} value={address} wide />
                        </div>
                    </SectionCard>
                </div>
            </div>
        </div>
    );
}
