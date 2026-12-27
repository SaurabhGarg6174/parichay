import axios from 'axios';

export const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8081/api/v1';
export const IMAGE_BASE_URL = process.env.NEXT_PUBLIC_IMAGE_URL || 'http://localhost:8081';

const api = axios.create({
  baseURL: API_BASE_URL,
});

api.interceptors.request.use(
  (config) => {
    if (typeof window !== 'undefined') {
      const token = localStorage.getItem('token');
      if (token && config.headers) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Access tokens are short-lived by design. Instead of forcing a full re-login every time one
// expires, a single 401 triggers a silent refresh via the long-lived refresh token, and the
// original request is retried once with the new access token.
const AUTH_ROUTES_WITHOUT_REFRESH = ['/auth/login', '/auth/register', '/auth/refresh-token'];

let isRefreshing = false;
let pendingRequests: Array<(newToken: string | null) => void> = [];

// True only when the server answered and refused the credentials. No answer or a 5xx
// means the server is unavailable, which says nothing about the session.
export const isSessionRejected = (error: unknown) =>
  axios.isAxiosError(error) && [400, 401, 403].includes(error.response?.status ?? 0);

const clearSessionAndRedirect = () => {
  if (typeof window !== 'undefined') {
    localStorage.removeItem('token');
    localStorage.removeItem('refreshToken');
    window.location.href = '/login';
  }
};

// A refresh token works only once: the server treats a second use as theft and signs out every
// device. Tabs share the stored tokens, so they take turns, and a tab that waited uses the pair
// the other one just stored.
const refreshSession = async (staleToken: string): Promise<string> => {
  const refresh = async () => {
    const refreshToken = localStorage.getItem('refreshToken');
    if (refreshToken !== staleToken) {
      const token = localStorage.getItem('token');
      if (token) return token;
    }
    const { data } = await axios.post(`${API_BASE_URL}/auth/refresh-token`, { refreshToken });
    localStorage.setItem('token', data.data.token);
    localStorage.setItem('refreshToken', data.data.refreshToken);
    return data.data.token as string;
  };
  // Web Locks need HTTPS or localhost and a current browser; without them, refresh directly.
  return navigator.locks ? await navigator.locks.request('token-refresh', refresh) : await refresh();
};

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    const isUnauthorized = error.response?.status === 401;
    const isAuthRoute = AUTH_ROUTES_WITHOUT_REFRESH.some((path) => originalRequest?.url?.includes(path));

    if (!isUnauthorized || !originalRequest || isAuthRoute) {
      return Promise.reject(error);
    }

    if (originalRequest._retriedAfterRefresh) {
      clearSessionAndRedirect();
      return Promise.reject(error);
    }

    const refreshToken = typeof window !== 'undefined' ? localStorage.getItem('refreshToken') : null;
    if (!refreshToken) {
      clearSessionAndRedirect();
      return Promise.reject(error);
    }

    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        pendingRequests.push((newToken) => {
          if (!newToken) {
            reject(error);
            return;
          }
          originalRequest._retriedAfterRefresh = true;
          originalRequest.headers.Authorization = `Bearer ${newToken}`;
          resolve(api(originalRequest));
        });
      });
    }

    isRefreshing = true;
    try {
      const newToken = await refreshSession(refreshToken);

      pendingRequests.forEach((cb) => cb(newToken));
      pendingRequests = [];

      originalRequest._retriedAfterRefresh = true;
      originalRequest.headers.Authorization = `Bearer ${newToken}`;
      return api(originalRequest);
    } catch (refreshError) {
      pendingRequests.forEach((cb) => cb(null));
      pendingRequests = [];
      if (isSessionRejected(refreshError)) {
        clearSessionAndRedirect();
      }
      return Promise.reject(refreshError);
    } finally {
      isRefreshing = false;
    }
  }
);

export default api;
