import { notificationAPI, userAPI } from '../js/api.js';
import { auth } from '../js/auth.js';

const PrivateMessages = {
    props: {
        openUserId: {
            type: Number,
            default: null
        }
    },
    data() {
        return {
            conversations: [],
            selectedUserId: null,
            selectedConversation: null,
            messages: [],
            newMessage: '',
            loading: false,
            sending: false,
            currentUser: null,
            pollingInterval: null
        };
    },
    computed: {
        sortedMessages() {
            return [...this.messages].sort((a, b) => new Date(a.createdAt) - new Date(b.createdAt));
        }
    },
    watch: {
        openUserId(newUserId) {
            if (newUserId) {
                this.openConversationByUserId(newUserId);
            }
        }
    },
    async mounted() {
        this.currentUser = await userAPI.getMe();
        this.init();
        this.startPolling();
    },
    beforeUnmount() {
        this.stopPolling();
    },
    methods: {
        async init() {
            await this.loadConversations();
            if (this.openUserId) {
                await this.openConversationByUserId(this.openUserId);
            }
        },
        async openConversationByUserId(userId) {
            const conversation = this.conversations.find(c => c.otherUserId === userId);
            if (conversation) {
                await this.selectConversation(conversation);
                return;
            }
            await this.createNewConversation(userId);
        },
        async createNewConversation(userId) {
            try {
                const user = await userAPI.getById(userId);
                if (!user) {
                    return;
                }
                const conversation = {
                    otherUserId: user.id || user.userId,
                    otherUserNickName: user.nickName || user.username,
                    otherUserAvatar: user.avatar,
                    lastMessage: '',
                    lastMessageTime: new Date().toISOString(),
                    unreadCount: 0
                };
                this.conversations.unshift(conversation);
                await this.selectConversation(conversation);
            } catch (error) {
                this.$emit('show-message', error.message || '加载会话失败', 'error');
            }
        },
        async loadConversations() {
            try {
                this.loading = true;
                this.conversations = await notificationAPI.getConversations();
                if (this.selectedUserId) {
                    await this.loadMessages(this.selectedUserId);
                }
            } catch (error) {
                this.$emit('show-message', error.message || '加载会话列表失败', 'error');
            } finally {
                this.loading = false;
            }
        },
        async selectConversation(conversation) {
            this.selectedConversation = conversation;
            this.selectedUserId = conversation.otherUserId;
            await this.loadMessages(conversation.otherUserId);
            conversation.unreadCount = 0;
        },
        async loadMessages(otherUserId) {
            try {
                this.messages = await notificationAPI.getMessagesWithUser(otherUserId);
                this.$nextTick(() => this.scrollToBottom());

                const currentUserId = this.currentUser ? (this.currentUser.userId || this.currentUser.id) : null;
                const unreadMessages = this.messages.filter(m => !m.isRead && m.userId === currentUserId);
                for (const message of unreadMessages) {
                    await notificationAPI.markAsRead(message.id);
                }
                if (unreadMessages.length) {
                    this.$emit('notification-read');
                }
            } catch (error) {
                this.$emit('show-message', error.message || '加载聊天记录失败', 'error');
            }
        },
        async sendMessage() {
            const text = this.newMessage.trim();
            if (!text || !this.selectedUserId) {
                return;
            }
            if (text.length > 1000) {
                this.$emit('show-message', '消息内容不能超过1000个字符', 'error');
                return;
            }

            try {
                this.sending = true;
                await notificationAPI.sendPrivateMessage(this.selectedUserId, text);
                this.newMessage = '';
                await this.loadMessages(this.selectedUserId);
                await this.loadConversations();
            } catch (error) {
                this.$emit('show-message', error.message || '发送失败', 'error');
            } finally {
                this.sending = false;
            }
        },
        handleAvatarClick(userId) {
            this.$emit('show-profile', userId);
        },
        handleKeyPress(event) {
            if ((event.ctrlKey || event.metaKey) && event.key === 'Enter') {
                this.sendMessage();
            }
        },
        scrollToBottom() {
            const el = this.$refs.messagesContainer;
            if (el) {
                el.scrollTop = el.scrollHeight;
            }
        },
        formatTime(dateStr) {
            const date = new Date(dateStr);
            const now = new Date();
            const diff = now - date;
            if (diff < 60000) return '刚刚';
            if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
            if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;
            if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`;
            return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' });
        },
        formatDateTime(dateStr) {
            const date = new Date(dateStr);
            const today = new Date();
            if (date.toDateString() === today.toDateString()) {
                return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
            }
            return `${date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })} ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`;
        },
        startPolling() {
            this.pollingInterval = setInterval(() => {
                this.loadConversations();
            }, 5000);
        },
        stopPolling() {
            if (this.pollingInterval) {
                clearInterval(this.pollingInterval);
                this.pollingInterval = null;
            }
        }
    },
    template: `
        <div class="private-messages">
            <div class="conversations-panel">
                <div class="panel-header"><h3>私信</h3></div>
                <div v-if="loading && conversations.length === 0" class="loading">加载中...</div>
                <div v-else-if="conversations.length === 0" class="empty-state"><p>暂无私信</p></div>
                <div v-else class="conversations-list">
                    <div
                        v-for="conv in conversations"
                        :key="conv.otherUserId"
                        class="conversation-item"
                        :class="{ active: selectedUserId === conv.otherUserId }"
                        @click="selectConversation(conv)"
                    >
                        <img :src="conv.otherUserAvatar || '/images/default-avatar.png'" class="conversation-avatar">
                        <div class="conversation-info">
                            <div class="conversation-header">
                                <span class="conversation-name">{{ conv.otherUserNickName }}</span>
                                <span class="conversation-time">{{ formatTime(conv.lastMessageTime) }}</span>
                            </div>
                            <div class="conversation-preview">
                                <span class="preview-text">{{ conv.lastMessage }}</span>
                                <span v-if="conv.unreadCount > 0" class="unread-badge">{{ conv.unreadCount }}</span>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="chat-panel">
                <div v-if="!selectedConversation" class="empty-chat">请选择一个会话开始聊天</div>
                <template v-else>
                    <div class="chat-header">
                        <div class="chat-user-info" @click="handleAvatarClick(selectedConversation.otherUserId)">
                            <img :src="selectedConversation.otherUserAvatar || '/images/default-avatar.png'" class="chat-avatar">
                            <span class="chat-name">{{ selectedConversation.otherUserNickName }}</span>
                        </div>
                    </div>

                    <div class="messages-container" ref="messagesContainer">
                        <div
                            v-for="message in sortedMessages"
                            :key="message.id"
                            class="message-item"
                            :class="{ 'message-sent': message.actorId === (currentUser && (currentUser.userId || currentUser.id)), 'message-received': message.actorId !== (currentUser && (currentUser.userId || currentUser.id)) }"
                        >
                            <div class="message-content">
                                <div class="message-text">{{ message.messageContent }}</div>
                                <div class="message-time">{{ formatDateTime(message.createdAt) }}</div>
                            </div>
                        </div>
                    </div>

                    <div class="input-area">
                        <textarea
                            v-model="newMessage"
                            placeholder="输入消息... (Ctrl+Enter 发送)"
                            rows="3"
                            :disabled="sending"
                            @keydown="handleKeyPress"
                        ></textarea>
                        <div class="input-footer">
                            <span class="char-count">{{ newMessage.length }}/1000</span>
                            <button class="btn btn-primary" :disabled="!newMessage.trim() || sending" @click="sendMessage">
                                {{ sending ? '发送中...' : '发送' }}
                            </button>
                        </div>
                    </div>
                </template>
            </div>
        </div>
    `
};

export default PrivateMessages;
