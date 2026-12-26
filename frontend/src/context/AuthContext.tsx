'use client';

import React, { createContext, useContext, useEffect, useState } from 'react';
import api, { isSessionRejected } from '../lib/api';
import { usePathname, useRouter } from 'next/navigation';

interface User {
    id: number;
    email: string;
    roles: string[];
    profile?: any;
}

interface AuthContextType {
    user: User | null;
    loading: boolean;
    login: (token: string, user: User, refreshToken?: string) => void;
    logout: () => void;
}

// Pages that are only for signed-in users.
const PROTECTED_PATHS = ['/dashboard', '/admin'];

const AuthContext = createContext<AuthContextType>({
    user: null,
    loading: true,
    login: () => { },
    logout: () => { },
});

export const AuthProvider = ({ children }: { children: React.ReactNode }) => {
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);
    const router = useRouter();
    const pathname = usePathname();
    const isProtected = PROTECTED_PATHS.some((path) => pathname === path || pathname.startsWith(`${path}/`));

    // Without a session, a protected page sends you to the login page.
    useEffect(() => {
        if (!loading && isProtected && !localStorage.getItem('token')) {
            router.replace('/login');
        }
    }, [loading, isProtected, pathname, router]);

    // Notice an ended session without waiting for a click.
    useEffect(() => {
        // Coming back to the tab: if the session has ended, the API interceptor redirects.
        const checkSession = () => {
            if (document.visibilityState === 'visible' && localStorage.getItem('token')) {
                api.get('/auth/me').catch(() => { });
            }
        };
        // Signed out in another tab.
        const followOtherTab = (event: StorageEvent) => {
            if ((event.key === 'token' || event.key === null) && !localStorage.getItem('token') && isProtected) {
                window.location.href = '/login';
            }
        };
        document.addEventListener('visibilitychange', checkSession);
        window.addEventListener('storage', followOtherTab);
        return () => {
            document.removeEventListener('visibilitychange', checkSession);
            window.removeEventListener('storage', followOtherTab);
        };
    }, [isProtected]);

    useEffect(() => {
        const fetchUser = async () => {
            const token = localStorage.getItem('token');
            if (!token) {
                setLoading(false);
                return;
            }
            // A sleeping or restarting server is not a logout: keep the tokens and try again
            // for about six minutes, which covers a slow cold start.
            for (let attempt = 0; attempt < 72; attempt++) {
                try {
                    const response = await api.get('/auth/me', { timeout: 10000 });
                    if (response.data?.success) {
                        setUser(response.data.data);
                    }
                    break;
                } catch (error) {
                    console.error('Failed to fetch user', error);
                    if (isSessionRejected(error)) {
                        localStorage.removeItem('token');
                        localStorage.removeItem('refreshToken');
                        break;
                    }
                    await new Promise((resolve) => setTimeout(resolve, 5000));
                }
            }
            setLoading(false);
        };
        fetchUser();
    }, []);

    const login = (token: string, userData: User, refreshToken?: string) => {
        localStorage.setItem('token', token);
        if (refreshToken) {
            localStorage.setItem('refreshToken', refreshToken);
        }
        setUser(userData);
    };

    const logout = () => {
        const refreshToken = localStorage.getItem('refreshToken');
        // Best-effort revoke on the server; the local session is cleared regardless of the outcome.
        if (refreshToken) {
            api.post('/auth/logout', { refreshToken }).catch(() => { });
        }
        localStorage.removeItem('token');
        localStorage.removeItem('refreshToken');
        setUser(null);
        window.location.href = '/login';
    };

    return (
        <AuthContext.Provider value={{ user, loading, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => useContext(AuthContext);
