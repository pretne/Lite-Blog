// 头部导航组件
import { auth } from '../js/auth.js';
import { notificationAPI } from '../js/api.js';

export default {
    name: 'Header',
    props: {
        isAdmin: {
            type: Boolean,
            default: false
        }
    },
    template: `
        <header>
            <h1 @click="$emit('navigate', 'home')" style="cursor: pointer;">📝 个人博客</h1>
            <div class="search-box">
                <input 
                    type="text" 
                    v-model="searchKeyword" 
                    @keyup.enter="handleSearch"
                    placeholder="搜索文章..." 
                    class="search-input"
                />
                <button @click="handleSearch" class="btn btn-primary search-btn">🔍 搜索</button>
            </div>
            <div class="auth-buttons">
                <template v-if="!isLoggedIn">
                    <button class="btn btn-primary" @click="$emit('show-login')">登录</button>
                    <button class="btn btn-success" @click="$emit('show-register')">注册</button>
                </template>
                <template v-else>
                    <button class="btn btn-primary" @click="$emit('show-notifications')" style="position: relative;">
                        消息
                        <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
                    </button>
                    <button class="btn btn-primary" @click="$emit('show-private-messages')">私信</button>
                    <button v-if="isAdmin" class="btn btn-warning" @click="$emit('show-admin')">管理后台</button>
                    <button class="btn btn-primary" @click="$emit('show-profile')">个人主页</button>
                    <button class="btn btn-primary" @click="$emit('show-publish')">发布文章</button>
                    <button class="btn btn-danger" @click="handleLogout">退出登录</button>
                </template>
            </div>
        </header>
    `,
    data() {
        return {
            isLoggedIn: auth.isLoggedIn(),
            unreadCount: 0,
            unreadCheckInterval: null,
            searchKeyword: ''
        };
    },
    methods: {
        handleLogout() {
            auth.removeToken();
            this.isLoggedIn = false;
            this.$emit('logout');
        },
        updateLoginStatus() {
            this.isLoggedIn = auth.isLoggedIn();
            if (this.isLoggedIn) {
                this.checkUnreadNotifications();
                    // 每5秒检查一次未读通知数，实现接近实时的消息推送
                this.unreadCheckInterval = setInterval(() => {
                    this.checkUnreadNotifications();
                    }, 5000);
            } else {
                if (this.unreadCheckInterval) {
                    clearInterval(this.unreadCheckInterval);
                }
                this.unreadCount = 0;
            }
        },
        checkUnreadNotifications() {
            if (!auth.isLoggedIn()) return;
            
            notificationAPI.getUnreadCount()
                .then(count => {
                    this.unreadCount = count;
                })
                .catch(error => {
                    console.error('检查未读通知数失败:', error);
                });
        },
        resetUnreadCount() {
            this.unreadCount = 0;
        },
        decrementUnreadCount() {
            if (this.unreadCount > 0) {
                this.unreadCount--;
            }
        },
        handleSearch() {
            const keyword = this.searchKeyword.trim();
            if (keyword) {
                this.$emit('search', keyword);
            }
        }
    },
    mounted() {
        if (this.isLoggedIn) {
            this.checkUnreadNotifications();
                // 每5秒检查一次未读通知数
            this.unreadCheckInterval = setInterval(() => {
                this.checkUnreadNotifications();
                }, 5000);
            
                // 页面获得焦点时立即检查未读消息（用户从其他窗口切回来时）
                this.focusHandler = () => {
                    if (this.isLoggedIn) {
                        this.checkUnreadNotifications();
                    }
                };
                window.addEventListener('focus', this.focusHandler);
        }
    },
    beforeUnmount() {
        if (this.unreadCheckInterval) {
            clearInterval(this.unreadCheckInterval);
        }
            if (this.focusHandler) {
                window.removeEventListener('focus', this.focusHandler);
            }
    }
};
