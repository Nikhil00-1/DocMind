import api from './api';
import type { ApiResponse, Conversation, ConversationMessage } from '../types';

interface BackendMessageDto {
  id?: string | number;
  messageType?: 'USER' | 'ASSISTANT' | 'SYSTEM' | 'TOOL';
  role?: 'user' | 'assistant';
  content: string;
  createdAt?: string;
  timestamp?: string;
}

export const conversationApi = {
  // Fetch all conversations for the logged-in user
  list: async (_userId?: string): Promise<Conversation[]> => {
    const { data } = await api.get<ApiResponse<Conversation[]>>('/conversations');
    if (data && Array.isArray(data.data)) {
      return data.data;
    }
    return Array.isArray(data) ? (data as unknown as Conversation[]) : [];
  },

  // Fetch all messages for a specific conversation
  getMessages: async (_userId: string, conversationId: string): Promise<ConversationMessage[]> => {
    const { data } = await api.get<ApiResponse<BackendMessageDto[]>>(
        `/conversations/${conversationId}/messages`
    );

    const rawList: BackendMessageDto[] =
        data && Array.isArray(data.data)
            ? data.data
            : Array.isArray(data)
                ? (data as unknown as BackendMessageDto[])
                : [];

    return rawList.map((m, idx) => {
      const resolvedMessageType: 'USER' | 'ASSISTANT' | 'SYSTEM' =
          m.messageType === 'USER' || m.messageType === 'ASSISTANT' || m.messageType === 'SYSTEM'
              ? m.messageType
              : m.role === 'user'
                  ? 'USER'
                  : 'ASSISTANT';

      const resolvedRole: 'user' | 'assistant' =
          m.role ?? (resolvedMessageType === 'USER' ? 'user' : 'assistant');

      const resolvedDate =
          m.createdAt || m.timestamp || new Date().toISOString();

      return {
        id: m.id != null ? String(m.id) : `${conversationId}-${idx}`,
        role: resolvedRole,
        messageType: resolvedMessageType,
        content: m.content,
        createdAt: resolvedDate,
        timestamp: resolvedDate,
      };
    });
  },

  // No-op: RagService + Spring AI ChatMemory already persist conversations in PostgreSQL
  saveConversation: async (_userId: string, _conversation: Conversation): Promise<void> => {
    return Promise.resolve();
  },

  // No-op: RagService + Spring AI ChatMemory already persist messages in PostgreSQL
  saveMessages: async (
      _userId: string,
      _conversationId: string,
      _messages: ConversationMessage[]
  ): Promise<void> => {
    return Promise.resolve();
  },

  // Rename conversation title in backend and return updated object
  renameConversation: async (conversationId: string, title: string): Promise<Conversation | undefined> => {
    const { data } = await api.patch<ApiResponse<Conversation>>(
        `/conversations/${conversationId}`,
        { title }
    );
    return data?.data;
  },

  // Delete conversation (and its messages) in backend
  remove: async (_userId: string, conversationId: string): Promise<void> => {
    await api.delete<ApiResponse<void>>(`/conversations/${conversationId}`);
  },

  // No-op: data lives in backend PostgreSQL DB
  clearUserData: (_userId?: string | number): void => {},
};