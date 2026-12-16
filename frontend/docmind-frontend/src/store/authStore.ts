import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import type { UserDto } from '../types';
import { authApi } from '../services/authApi';
import { useDocumentStore } from './documentStore';
import { useConversationStore } from './conversationStore';

interface AuthState {
    user: UserDto | null;
    token: string | null;
    isLoading: boolean;
    login: (username: string, password: string) => Promise<void>;
    register: (username: string, email: string, password: string) => Promise<UserDto>;
    logout: () => void;
}

function decodeJwtSubject(token?: string | null): string | null {
    if (!token) return null;
    try {
        const payload = JSON.parse(atob(token.split('.')[1]));
        return payload.sub || payload.username || null;
    } catch {
        return null;
    }
}

export const useAuthStore = create<AuthState>()(
    persist(
        (set) => ({
            user: null,
            token: null,
            isLoading: false,

            login: async (username: string, password: string) => {
                set({ isLoading: true });
                try {
                    const response = (await authApi.login({ username, password })) as unknown as Record<string, any>;
                    const payload = response?.data ?? response;
                    const accessToken: string | null = payload?.accessToken ?? payload?.token ?? null;

                    const resolvedUser: UserDto = payload?.user ?? {
                        id: payload?.id ?? payload?.userId ?? 0,
                        username: payload?.username ?? decodeJwtSubject(accessToken) ?? username,
                        email: payload?.email ?? '',
                        role: payload?.role ?? 'USER',
                    };

                    set({
                        user: resolvedUser,
                        token: accessToken,
                        isLoading: false,
                    });
                } catch (error) {
                    set({ isLoading: false });
                    throw error;
                }
            },

            register: async (username: string, email: string, password: string) => {
                set({ isLoading: true });
                try {
                    const userDto = await authApi.register({ username, email, password });
                    set({ isLoading: false });
                    return userDto;
                } catch (error) {
                    set({ isLoading: false });
                    throw error;
                }
            },

            logout: () => {
                try {
                    const keysToRemove: string[] = [];
                    for (let i = 0; i < localStorage.length; i++) {
                        const key = localStorage.key(i);
                        if (key && (key.startsWith('docmind:') || key.startsWith('docmind-chats-') || key.startsWith('docmind-pref-'))) {
                            keysToRemove.push(key);
                        }
                    }
                    keysToRemove.forEach((k) => localStorage.removeItem(k));
                } catch (e) {
                    console.error('Error clearing localStorage on logout', e);
                }

                useDocumentStore.getState().reset();
                useConversationStore.getState().reset();

                set({ user: null, token: null, isLoading: false });
            },
        }),
        {
            name: 'docmind-auth',
            storage: createJSONStorage(() => localStorage),
            partialize: (state) => ({ user: state.user, token: state.token }),
        }
    )
);