// 用户个人主页组件
import { userAPI, articleAPI, notificationAPI } from '../js/api.js';
import { auth } from '../js/auth.js';

export default {
    name: 'UserProfile',
    template: `
        <div>
            <button class="btn btn-primary" @click="$emit('back')" style="margin-bottom: 1rem;">
                ← 返回列表
            </button>
            
            <!-- 个人信息卡片 -->
            <div style="background: white; padding: 2rem; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); margin-bottom: 2rem;">
                <div style="display: flex; align-items: center; gap: 2rem; margin-bottom: 2rem;">
                    <!-- 头像 -->
                    <div v-if="user.avatar">
                        <img 
                            :src="user.avatar" 
                            class="user-avatar"
                            @error="handleImageError"
                        >
                    </div>
                    <div v-else class="user-avatar-placeholder">
                        👤
                    </div>
                    
                    <!-- 用户信息 -->
                    <div style="flex: 1;">
                        <h2 style="margin-bottom: 0.5rem;">{{ user.nickName || user.username }}</h2>
                        <p style="color: #999; margin-bottom: 0.5rem;">@{{ user.username }}</p>
                        <p style="color: #666;">{{ user.bio || '这个人很懒，还没有填写个人简介' }}</p>
                    </div>
                    
                    <div style="display: flex; gap: 0.5rem;">
                        <button v-if="!isOwner && currentUserId" class="btn btn-success" @click="handleOpenPrivateMessage">私信</button>
                        <button v-if="isOwner" class="btn btn-primary" @click="showEditModal">编辑资料</button>
                    </div>
                </div>
                
                <!-- 统计信息 -->
                <div style="display: flex; gap: 2rem; padding-top: 1rem; border-top: 1px solid #f0f0f0;">
                    <div :style="statStyle" @click="switchTab('articles')">
                        <div style="font-size: 1.5rem; font-weight: bold; color: #667eea;">
                            {{ stats.articleCount }}
                        </div>
                        <div style="color: #999; font-size: 0.9rem;">文章</div>
                    </div>
                    <div :style="statStyle" @click="switchTab('followers')">
                        <div style="font-size: 1.5rem; font-weight: bold; color: #667eea;">
                            {{ stats.followerCount }}
                        </div>
                        <div style="color: #999; font-size: 0.9rem;">粉丝</div>
                    </div>
                    <div :style="statStyle" @click="switchTab('following')">
                        <div style="font-size: 1.5rem; font-weight: bold; color: #667eea;">
                            {{ stats.followingCount }}
                        </div>
                        <div style="color: #999; font-size: 0.9rem;">关注</div>
                    </div>
                </div>
            </div>
            
            <!-- 标签页 -->
            <div style="background: white; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); overflow: hidden;">
                <div style="display: flex; border-bottom: 2px solid #f0f0f0; overflow-x: auto;">
                    <button 
                        class="profile-tab"
                        :class="{ active: activeTab === 'articles' }"
                        @click="switchTab('articles')"
                    >
                        我的文章
                    </button>
                    <button 
                        class="profile-tab"
                        :class="{ active: activeTab === 'favorites' }"
                        @click="switchTab('favorites')"
                    >
                        收藏列表
                    </button>
                    <button 
                        class="profile-tab"
                        :class="{ active: activeTab === 'likes' }"
                        @click="switchTab('likes')"
                    >
                        点赞列表
                    </button>
                    <button 
                        class="profile-tab"
                        :class="{ active: activeTab === 'followers' }"
                        @click="switchTab('followers')"
                    >
                        粉丝列表
                    </button>
                    <button 
                        class="profile-tab"
                        :class="{ active: activeTab === 'following' }"
                        @click="switchTab('following')"
                    >
                        关注列表
                    </button>
                </div>
                
                <!-- 内容区域 -->
                <div style="padding: 2rem;">
                    <div v-if="tabLoading" class="empty-state">
                        <div class="empty-state-icon">⏳</div>
                        <p>加载中...</p>
                    </div>
                    
                    <div v-else-if="tabContent.length === 0" class="empty-state">
                        <div class="empty-state-icon">📭</div>
                        <p>暂无内容</p>
                    </div>
                    
                    <div v-else>
                        <!-- 文章列表 -->
                        <div v-if="activeTab === 'articles' || activeTab === 'favorites' || activeTab === 'likes'">
                            <div 
                                v-for="article in tabContent" 
                                :key="article.id"
                                class="article-card"
                                style="margin-bottom: 1rem; cursor: pointer;"
                                @click="$emit('select-article', article.id)"
                            >
                                <div class="article-header">
                                    <div class="article-title">{{ article.title }}</div>
                                    <div class="article-summary">{{ article.summary }}</div>
                                </div>
                                <div class="article-footer">
                                    <span>{{ formatDate(article.createdAt) }}</span>
                                    <span class="article-view-count">浏览 {{ article.viewCount }}</span>
                                </div>
                            </div>
                        </div>
                        
                        <!-- 关注列表 -->
                        <div v-else-if="activeTab === 'following' || activeTab === 'followers'">
                            <div 
                                v-for="follow in tabContent" 
                                :key="follow.userId"
                                style="padding: 1rem; border-bottom: 1px solid #f0f0f0; display: flex; align-items: center; justify-content: space-between;"
                            >
                                <div style="display: flex; align-items: center; gap: 1rem;">
                                    <div v-if="follow.avatar" style="width: 50px; height: 50px; cursor: pointer;" @click="openUserProfile(follow.userId)">
                                        <img 
                                            :src="follow.avatar" 
                                            style="width: 100%; height: 100%; border-radius: 50%; object-fit: cover;"
                                        >
                                    </div>
                                    <div v-else class="user-avatar-placeholder" style="width: 50px; height: 50px; font-size: 1.5rem; cursor: pointer;" @click="openUserProfile(follow.userId)">
                                        👤
                                    </div>
                                    <div style="cursor: pointer;" @click="openUserProfile(follow.userId)">
                                        <div style="font-weight: bold;">{{ follow.nickName || follow.username }}</div>
                                        <div style="color: #999; font-size: 0.9rem;">@{{ follow.username }}</div>
                                    </div>
                                </div>
                                <button 
                                    v-if="isOwner && activeTab === 'following'"
                                    class="btn btn-danger btn-small"
                                    @click="unfollowUser(follow.userId)"
                                >
                                    取消关注
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            
            <!-- 编辑资料模态框 -->
            <div v-if="showEdit" class="modal active" @click.self="showEdit = false">
                <div class="modal-content">
                    <div class="modal-close" @click="showEdit = false">&times;</div>
                    <div class="modal-header">编辑个人资料</div>
                    
                    <div class="form-group">
                        <label>昵称</label>
                        <input v-model="editForm.nickName" type="text" placeholder="请输入昵称">
                    </div>
                    <div class="form-group">
                        <label>邮箱</label>
                        <input v-model="editForm.email" type="email" placeholder="请输入邮箱">
                    </div>
                    <div class="form-group">
                        <label>头像</label>
                        <input type="file" accept="image/*" @change="handleAvatarUpload">
                        <div v-if="editForm.avatar" style="margin-top: 0.8rem;">
                            <img :src="editForm.avatar" class="user-avatar">
                        </div>
                    </div>
                    <div class="form-group">
                        <label>个人简介</label>
                        <textarea 
                            v-model="editForm.bio" 
                            placeholder="请输入个人简介"
                            style="min-height: 100px;"
                        ></textarea>
                    </div>
                    
                    <button 
                        class="btn btn-primary" 
                        style="width: 100%;"
                        @click="saveProfile"
                        :disabled="saving"
                    >
                        {{ saving ? '保存中...' : '保存' }}
                    </button>
                </div>
            </div>

            <!-- 私信模态框 -->
            <div v-if="showPrivateMessageModal" class="modal active" @click.self="closePrivateMessageModal">
                <div class="modal-content">
                    <div class="modal-close" @click="closePrivateMessageModal">&times;</div>
                    <div class="modal-header">发送私信</div>

                    <div class="form-group" style="margin-top: 0.5rem;">
                        <label>发送给</label>
                        <input :value="user.nickName || user.username" type="text" disabled>
                    </div>

                    <div class="form-group">
                        <label>消息内容</label>
                        <textarea
                            v-model="privateMessageContent"
                            placeholder="请输入私信内容..."
                            maxlength="1000"
                            style="min-height: 120px;"
                        ></textarea>
                        <div style="text-align: right; color: #999; font-size: 0.85rem; margin-top: 0.35rem;">
                            {{ privateMessageContent.length }}/1000
                        </div>
                    </div>

                    <button
                        class="btn btn-success"
                        style="width: 100%;"
                        @click="submitPrivateMessage"
                        :disabled="sendingPrivateMessage"
                    >
                        {{ sendingPrivateMessage ? '发送中...' : '发送私信' }}
                    </button>
                </div>
            </div>
        </div>
    `,
    props: {
        userId: Number
    },
    data() {
        return {
            user: {},
            stats: {
                articleCount: 0,
                followerCount: 0,
                followingCount: 0
            },
            currentUserId: null,
            profileUserId: null,
            activeTab: 'articles',
            tabContent: [],
            tabLoading: false,
            showEdit: false,
            showPrivateMessageModal: false,
            privateMessageContent: '',
            sendingPrivateMessage: false,
            editForm: {
                nickName: '',
                email: '',
                avatar: '',
                bio: ''
            },
            saving: false
        };
    },
    computed: {
        isOwner() {
            return !!(this.currentUserId && this.profileUserId && this.currentUserId === this.profileUserId);
        },
        statStyle() {
            return {
                textAlign: 'center',
                cursor: 'pointer'
            };
        }
    },
    watch: {
        userId() {
            this.activeTab = 'articles';
            this.tabContent = [];
            this.loadProfile();
            this.loadTabContent();
        }
    },
    async mounted() {
        await this.loadProfile();
        this.loadTabContent();
    },
    methods: {
        async loadProfile() {
            try {
                const [me, data] = await Promise.all([
                    userAPI.getMe(),
                    this.userId ? userAPI.getById(this.userId) : userAPI.getMe()
                ]);

                this.currentUserId = me ? (me.userId || me.id) : null;
                this.user = data || {};
                this.profileUserId = this.user.userId || this.user.id || null;

                if (this.profileUserId) {
                    const [followStats, articlesData] = await Promise.all([
                        userAPI.checkFollowStatus(this.profileUserId),
                        articleAPI.getByUser(this.profileUserId, 0, 1)
                    ]);
                    this.stats = {
                        articleCount: articlesData.totalElements || 0,
                        followerCount: followStats.followerCount || 0,
                        followingCount: followStats.followingCount || 0
                    };
                }
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async loadTabContent() {
            this.tabLoading = true;
            try {
                if (!this.profileUserId) {
                    this.tabContent = [];
                    return;
                }

                if (this.activeTab === 'articles') {
                    const data = await articleAPI.getByUser(this.profileUserId);
                    this.tabContent = data.content || [];
                } else if (this.activeTab === 'favorites') {
                    const data = this.isOwner
                        ? await userAPI.getMyFavorites()
                        : await userAPI.getFavoritesByUserId(this.profileUserId);
                    this.tabContent = data.content || [];
                } else if (this.activeTab === 'likes') {
                    const data = this.isOwner
                        ? await articleAPI.getMyLikes()
                        : await userAPI.getLikesByUserId(this.profileUserId);
                    this.tabContent = data.content || [];
                } else if (this.activeTab === 'following') {
                    const data = this.isOwner
                        ? await userAPI.getFollowing()
                        : await userAPI.getFollowingByUserId(this.profileUserId);
                    this.tabContent = data.content || [];
                } else if (this.activeTab === 'followers') {
                    const data = this.isOwner
                        ? await userAPI.getFollowers()
                        : await userAPI.getFollowersByUserId(this.profileUserId);
                    this.tabContent = data.content || [];
                }
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            } finally {
                this.tabLoading = false;
            }
        },
        switchTab(tab) {
            this.activeTab = tab;
            this.loadTabContent();
        },
        showEditModal() {
            this.editForm = {
                nickName: this.user.nickName || '',
                email: this.user.email || '',
                avatar: this.user.avatar || '',
                bio: this.user.bio || ''
            };
            this.showEdit = true;
        },
        async handleAvatarUpload(event) {
            const file = event.target.files && event.target.files[0];
            if (!file) {
                return;
            }
            try {
                const result = await userAPI.uploadAvatar(file);
                if (result && result.avatar) {
                    this.editForm.avatar = result.avatar;
                }
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async saveProfile() {
            this.saving = true;
            try {
                await userAPI.updateMe(this.editForm);
                this.$emit('show-message', '资料更新成功！', 'success');
                this.showEdit = false;
                this.loadProfile();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            } finally {
                this.saving = false;
            }
        },
        async unfollowUser(userId) {
            if (!confirm('确定要取消关注吗？')) return;
            
            try {
                await userAPI.unfollow(userId);
                this.$emit('show-message', '取消关注成功', 'success');
                this.loadTabContent();
                this.loadProfile();
                    // 触发未读消息检查
                    this.$emit('check-notifications');
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        handleOpenPrivateMessage() {
            if (!this.profileUserId || !this.currentUserId || this.profileUserId === this.currentUserId) {
                this.$emit('show-message', '无法给自己发送私信', 'error');
                return;
            }
            this.$emit('open-private-message', this.profileUserId);
        },
        closePrivateMessageModal() {
            this.showPrivateMessageModal = false;
            this.sendingPrivateMessage = false;
        },
        async submitPrivateMessage() {
            const message = this.privateMessageContent.trim();
            if (!message) {
                this.$emit('show-message', '私信内容不能为空', 'error');
                return;
            }

            this.sendingPrivateMessage = true;
            try {
                if (notificationAPI && typeof notificationAPI.sendPrivateMessage === 'function') {
                    await notificationAPI.sendPrivateMessage(this.profileUserId, message);
                } else {
                    // 兼容旧缓存场景：若模块未刷新，直接调接口避免函数不存在
                    const params = new URLSearchParams(window.location.search || '');
                    const apiPort = params.get('apiPort') || '18080';
                    const response = await fetch(`http://localhost:${apiPort}/api/notifications/private-message`, {
                        method: 'POST',
                        headers: {
                            ...auth.getAuthHeaders(),
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({ receiverId: this.profileUserId, content: message })
                    });
                    const result = await response.json();
                    if (!response.ok || (result && typeof result === 'object' && result.code !== 0)) {
                        throw new Error((result && result.message) || '发送私信失败');
                    }
                }

                this.$emit('show-message', '私信发送成功', 'success');
                this.closePrivateMessageModal();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            } finally {
                this.sendingPrivateMessage = false;
            }
        },
        openUserProfile(userId) {
            this.$emit('show-profile', userId);
        },
        handleImageError(event) {
            event.target.style.display = 'none';
            event.target.parentElement.innerHTML = '<div class="user-avatar-placeholder">👤</div>';
        },
        formatDate(dateString) {
            const date = new Date(dateString);
            return date.toLocaleDateString('zh-CN');
        }
    }
};
