// Vue 应用主入口
import { authAPI } from './api.js';
import { auth } from './auth.js';
import Header from '../components/Header.js';
import Modal from '../components/Modal.js';
import ArticleList from '../components/ArticleList.js';
import ArticleDetail from '../components/ArticleDetail.js';
import ArticleForm from '../components/ArticleForm.js';
import UserProfile from '../components/UserProfile.js';
import NotificationList from '../components/NotificationList.js';
import PrivateMessages from '../components/PrivateMessages.js';
import AdminPanel from '../components/AdminPanel.js';

const { createApp } = Vue;

const app = createApp({
    components: {
        'app-header': Header,
        'app-modal': Modal,
        'article-list': ArticleList,
        'article-detail': ArticleDetail,
        'article-form': ArticleForm,
        'user-profile': UserProfile,
        'notification-list': NotificationList,
        'private-messages': PrivateMessages,
        'admin-panel': AdminPanel
    },
    data() {
        return {
            currentView: 'home', // home, article, profile, notifications, privateMessages, search
            selectedArticleId: null,
            selectedUserId: null,
            selectedTag: '',
            searchKeyword: '',
            privateMessageUserId: null,
            isAdmin: false,

            // 模态框状态
            showLoginModal: false,
            showRegisterModal: false,
            showPublishModal: false,

            // 表单数据
            loginForm: {
                username: '',
                password: ''
            },
            registerForm: {
                username: '',
                password: '',
                email: '',
                nickName: ''
            },

            // 消息提示
            message: {
                text: '',
                type: '' // success, error
            },

            // 未读通知数
            unreadNotificationCount: 0
        };
    },
    mounted() {
        // 初始化时检查登录状态
        this.updateHeaderLoginStatus();
        this.refreshCurrentUserRole();
    },
    methods: {
        // 导航方法
        navigateToHome() {
            this.currentView = 'home';
            this.selectedArticleId = null;
            this.selectedUserId = null;
            this.selectedTag = '';
            this.privateMessageUserId = null;
        },
        navigateToArticle(articleId) {
            this.currentView = 'article';
            this.selectedArticleId = articleId;
        },
        navigateToProfile() {
            if (!auth.isLoggedIn()) {
                this.showMessage('请先登录', 'error');
                this.showLoginModal = true;
                return;
            }
            this.currentView = 'profile';
            this.selectedUserId = null;
        },
        navigateToUserProfile(userId) {
            this.currentView = 'profile';
            this.selectedUserId = userId;
        },
        navigateToTag(tag) {
            this.currentView = 'home';
            this.selectedArticleId = null;
            this.selectedUserId = null;
            this.selectedTag = tag || '';
            this.searchKeyword = '';
        },
        navigateToNotifications() {
            if (!auth.isLoggedIn()) {
                this.showMessage('请先登录', 'error');
                this.showLoginModal = true;
                return;
            }
            this.currentView = 'notifications';
        },
        navigateToPrivateMessages() {
            if (!auth.isLoggedIn()) {
                this.showMessage('请先登录', 'error');
                this.showLoginModal = true;
                return;
            }
            this.privateMessageUserId = null;
            this.currentView = 'privateMessages';
        },
        navigateToAdmin() {
            if (!auth.isLoggedIn()) {
                this.showMessage('请先登录', 'error');
                this.showLoginModal = true;
                return;
            }
            if (!this.isAdmin) {
                this.showMessage('无管理员权限', 'error');
                return;
            }
            this.currentView = 'admin';
        },
        openPrivateMessageWith(userId) {
            if (!auth.isLoggedIn()) {
                this.showMessage('请先登录', 'error');
                this.showLoginModal = true;
                return;
            }
            this.privateMessageUserId = userId;
            this.currentView = 'privateMessages';
        },
        handleSearch(keyword) {
            this.currentView = 'home';
            this.selectedArticleId = null;
            this.selectedUserId = null;
            this.selectedTag = '';
            this.searchKeyword = keyword;
        },

        // 登录
        async handleLogin() {
            if (!this.loginForm.username || !this.loginForm.password) {
                this.showMessage('请填写用户名和密码', 'error');
                return;
            }

            try {
                const response = await authAPI.login(this.loginForm);
                auth.setToken(response.token);
                this.isAdmin = response.role === 'ADMIN';
                this.showMessage('登录成功！', 'success');
                this.showLoginModal = false;
                this.loginForm = { username: '', password: '' };
                this.updateHeaderLoginStatus();
                this.refreshCurrentUserRole();
            } catch (error) {
                this.showMessage(error.message, 'error');
            }
        },

        // 注册
        async handleRegister() {
            const { username, password, email, nickName } = this.registerForm;

            if (!username || !password || !email || !nickName) {
                this.showMessage('请填写所有字段', 'error');
                return;
            }

            try {
                await authAPI.register(this.registerForm);
                this.showMessage('注册成功！请登录', 'success');
                this.showRegisterModal = false;
                this.registerForm = { username: '', password: '', email: '', nickName: '' };
                this.showLoginModal = true;
            } catch (error) {
                this.showMessage(error.message, 'error');
            }
        },

        // 退出登录
        handleLogout() {
            auth.removeToken();
            this.isAdmin = false;
            this.showMessage('已退出登录', 'success');
            this.updateHeaderLoginStatus();
            this.navigateToHome();
        },

        async refreshCurrentUserRole() {
            if (!auth.isLoggedIn()) {
                this.isAdmin = false;
                return;
            }
            try {
                const { userAPI } = await import('./api.js');
                const me = await userAPI.getMe();
                this.isAdmin = !!me && me.role === 'ADMIN';
            } catch (_error) {
                this.isAdmin = false;
            }
        },

        // 发布文章成功
        handlePublishSuccess() {
            this.showPublishModal = false;
            this.navigateToHome();
            if (this.$refs.articleList) {
                this.$refs.articleList.loadArticles();
                this.$refs.articleList.loadTags();
            }
            if (this.$refs.header) {
                this.$refs.header.checkUnreadNotifications();
            }
        },

        // 更新 Header 登录状态
        updateHeaderLoginStatus() {
            if (this.$refs.header) {
                this.$refs.header.updateLoginStatus();
            }
        },

        // 处理通知读取事件
        handleNotificationRead() {
            if (this.$refs.header) {
                this.$refs.header.decrementUnreadCount();
            }
        },

        // 处理全部已读事件
        handleNotificationAllRead() {
            if (this.$refs.header) {
                this.$refs.header.checkUnreadNotifications();
            }
        },

        // 主动检查未读消息（响应用户交互）
        handleCheckNotifications() {
            if (this.$refs.header) {
                this.$refs.header.checkUnreadNotifications();
            }
        },

        // 消息提示
        showMessage(text, type = 'success') {
            this.message = { text, type };
            setTimeout(() => {
                this.message = { text: '', type: '' };
            }, 3000);
        }
    },
    template: `
        <div>
            <app-header
                ref="header"
                :is-admin="isAdmin"
                @navigate="navigateToHome"
                @show-login="showLoginModal = true"
                @show-register="showRegisterModal = true"
                @show-profile="navigateToProfile"
                @show-publish="showPublishModal = true"
                @show-notifications="navigateToNotifications"
                @show-private-messages="navigateToPrivateMessages"
                @show-admin="navigateToAdmin"
                @logout="handleLogout"
                @search="handleSearch"
            />

            <div class="container">
                <div v-if="message.text" :class="['message', message.type]">
                    {{ message.text }}
                </div>

                <article-list
                    v-if="currentView === 'home'"
                    ref="articleList"
                    :initial-tag="selectedTag"
                    :search-keyword="searchKeyword"
                    @select-article="navigateToArticle"
                    @show-profile="navigateToUserProfile"
                    @show-tag="navigateToTag"
                    @show-message="showMessage"
                />

                <article-detail
                    v-else-if="currentView === 'article'"
                    :article-id="selectedArticleId"
                    @back="navigateToHome"
                    @show-message="showMessage"
                    @show-profile="navigateToUserProfile"
                    @show-tag="navigateToTag"
                    @check-notifications="handleCheckNotifications"
                />

                <user-profile
                    v-else-if="currentView === 'profile'"
                    :user-id="selectedUserId"
                    @open-private-message="openPrivateMessageWith"
                    @back="navigateToHome"
                    @select-article="navigateToArticle"
                    @show-message="showMessage"
                    @show-profile="navigateToUserProfile"
                    @check-notifications="handleCheckNotifications"
                />

                <notification-list
                    v-else-if="currentView === 'notifications'"
                    :unread-count="unreadNotificationCount"
                    @select-article="navigateToArticle"
                    @show-profile="navigateToUserProfile"
                    @show-message="showMessage"
                    @back="navigateToHome"
                    @notification-read="handleNotificationRead"
                    @notification-all-read="handleNotificationAllRead"
                />

                <private-messages
                    v-else-if="currentView === 'privateMessages'"
                    :open-user-id="privateMessageUserId"
                    @show-profile="navigateToUserProfile"
                    @show-message="showMessage"
                    @notification-read="handleNotificationRead"
                />

                <admin-panel
                    v-else-if="currentView === 'admin'"
                    @show-message="showMessage"
                />

                <app-modal v-model="showLoginModal" title="登录">
                    <div class="form-group">
                        <label>用户名</label>
                        <input
                            v-model="loginForm.username"
                            type="text"
                            placeholder="请输入用户名"
                            @keyup.enter="handleLogin"
                        >
                    </div>
                    <div class="form-group">
                        <label>密码</label>
                        <input
                            v-model="loginForm.password"
                            type="password"
                            placeholder="请输入密码"
                            @keyup.enter="handleLogin"
                        >
                    </div>
                    <button class="btn btn-primary" style="width: 100%;" @click="handleLogin">
                        登录
                    </button>
                </app-modal>

                <app-modal v-model="showRegisterModal" title="注册账户">
                    <div class="form-group">
                        <label>用户名</label>
                        <input v-model="registerForm.username" type="text" placeholder="请输入用户名">
                    </div>
                    <div class="form-group">
                        <label>邮箱</label>
                        <input v-model="registerForm.email" type="email" placeholder="请输入邮箱">
                    </div>
                    <div class="form-group">
                        <label>密码</label>
                        <input v-model="registerForm.password" type="password" placeholder="请输入密码">
                    </div>
                    <div class="form-group">
                        <label>昵称</label>
                        <input v-model="registerForm.nickName" type="text" placeholder="请输入昵称">
                    </div>
                    <button class="btn btn-success" style="width: 100%;" @click="handleRegister">
                        注册
                    </button>
                </app-modal>

                <app-modal v-model="showPublishModal" title="发布新文章">
                    <article-form
                        @show-message="showMessage"
                        @success="handlePublishSuccess"
                    />
                </app-modal>
            </div>
        </div>
    `
});

app.mount('#app');
