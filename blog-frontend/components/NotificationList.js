import { notificationAPI } from '../js/api.js';
import { auth } from '../js/auth.js';

const NotificationList = {
    props: {
        unreadCount: {
            type: Number,
            default: 0
        }
    },
    data() {
        return {
            notifications: [],
            currentPage: 0,
            pageSize: 20,
            totalPages: 0,
            totalElements: 0,
            loading: false,
            typeIcon: {
                'like': '👍',
                'favorite': '⭐',
                'follow': '👤',
                'private_message': '✉️',
                'warning': '⚠️'
            },
            typeLabel: {
                'like': '已点赞了',
                'favorite': '已收藏了',
                'follow': '已关注了',
                'private_message': '给您发送了私信',
                'warning': '向您发出了警告'
            }
        };
    },
    methods: {
        loadNotifications() {
            this.loading = true;
            notificationAPI.getNotifications(this.currentPage, this.pageSize)
                .then(result => {
                    this.notifications = result.content;
                    this.totalPages = result.totalPages;
                    this.totalElements = result.totalElements;
                })
                .catch(error => {
                    this.$emit('show-message', error.message, 'error');
                })
                .finally(() => {
                    this.loading = false;
                });
        },
        markAsRead(notificationId) {
            notificationAPI.markAsRead(notificationId)
                .then(() => {
                    const notification = this.notifications.find(n => n.id === notificationId);
                    if (notification) {
                        notification.isRead = true;
                    }
                    this.$emit('notification-read');
                })
                .catch(error => {
                    this.$emit('show-message', error.message, 'error');
                });
        },
        markAllAsRead() {
            notificationAPI.markAllAsRead()
                .then(() => {
                    this.notifications.forEach(n => n.isRead = true);
                    this.$emit('notification-all-read');
                })
                .catch(error => {
                    this.$emit('show-message', error.message, 'error');
                });
        },
        handleNotificationClick(notification) {
            // 标记为已读
            if (!notification.isRead) {
                this.markAsRead(notification.id);
            }
            // 如果是点赞或收藏，跳转到文章
            if (notification.articleId) {
                this.$emit('select-article', notification.articleId);
            }
        },
        handleAvatarClick(event, userId) {
            // 阻止事件冒泡到全局通知点击事件
            event.stopPropagation();
            // 跳转到用户主页
            this.$emit('show-profile', userId);
        },
        previousPage() {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.loadNotifications();
            }
        },
        nextPage() {
            if (this.currentPage < this.totalPages - 1) {
                this.currentPage++;
                this.loadNotifications();
            }
        },
        go() {
            this.$emit('back');
        },
        formatTime(dateString) {
            const date = new Date(dateString);
            const now = new Date();
            const diff = Math.floor((now - date) / 1000);

            if (diff < 60) {
                return '刚刚';
            } else if (diff < 3600) {
                return Math.floor(diff / 60) + '分钟前';
            } else if (diff < 86400) {
                return Math.floor(diff / 3600) + '小时前';
            } else {
                return Math.floor(diff / 86400) + '天前';
            }
        }
    },
    mounted() {
        this.loadNotifications();
    },
    template: `
        <div class="notification-container">
            <div class="notification-header">
                <button class="back-btn" @click="go">←返回</button>
                <h2>消息通知</h2>
                <button v-if="totalElements > 0" class="btn btn-small" @click="markAllAsRead">
                    标记全部已读
                </button>
            </div>

            <div v-if="loading" class="loading">
                加载中...
            </div>

            <div v-else-if="notifications.length === 0" class="empty-state">
                <p>暂无消息</p>
            </div>

            <div v-else class="notifications-list">
                <div 
                    v-for="notification in notifications"
                    :key="notification.id"
                    class="notification-item"
                    :class="{ unread: !notification.isRead }"
                    @click="handleNotificationClick(notification)"
                >
                    <div class="notification-avatar" @click="handleAvatarClick($event, notification.actorId)" style="cursor: pointer;">
                        <img 
                            v-if="notification.actorAvatar"
                            :src="notification.actorAvatar" 
                            :alt="notification.actorNickName"
                        >
                        <span v-else>{{ notification.actorNickName.charAt(0) }}</span>
                    </div>
                    <div class="notification-content">
                        <div class="notification-text">
                            <span class="type-icon">{{ typeIcon[notification.type] }}</span>
                            <span class="actor-name">{{ notification.actorNickName }}</span>
                            <span class="type-label">{{ typeLabel[notification.type] || '触发了通知' }}</span>
                            <span v-if="notification.articleTitle" class="article-title">
                                您的文章《{{ notification.articleTitle }}》
                            </span>
                            <span v-else-if="(notification.type === 'private_message' || notification.type === 'warning') && notification.messageContent" class="article-title">
                                ：{{ notification.messageContent }}
                            </span>
                        </div>
                        <div class="notification-time">
                            {{ formatTime(notification.createdAt) }}
                        </div>
                    </div>
                    <div v-if="!notification.isRead" class="unread-dot"></div>
                </div>
            </div>

            <!-- 分页 -->
            <div v-if="totalPages > 1" class="pagination">
                <button 
                    @click="previousPage"
                    :disabled="currentPage === 0"
                    class="btn"
                >
                    上一页
                </button>
                <span class="page-info">
                    第 {{ currentPage + 1 }} / {{ totalPages }} 页
                </span>
                <button 
                    @click="nextPage"
                    :disabled="currentPage === totalPages - 1"
                    class="btn"
                >
                    下一页
                </button>
            </div>
        </div>
    `
};

export default NotificationList;
