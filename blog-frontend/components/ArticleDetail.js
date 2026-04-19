// 文章详情组件
import { articleAPI, commentAPI, userAPI } from '../js/api.js';
import { auth } from '../js/auth.js';

export default {
    name: 'ArticleDetail',
    template: `
        <div>
            <button class="btn btn-primary" @click="$emit('back')" style="margin-bottom: 1rem;">
                ← 返回列表
            </button>
            
            <div v-if="loading" class="empty-state">
                <div class="empty-state-icon">⏳</div>
                <p>加载中...</p>
            </div>
            
            <div v-else>
                <!-- 文章内容 -->
                <div class="article-detail">
                    <div class="article-detail-header">
                        <h1 class="article-detail-title">{{ article.title }}</h1>
                        <div class="article-detail-meta">
                            <span class="article-author" @click="openAuthorProfile">
                                <span v-if="article.authorAvatar" class="author-avatar">
                                    <img :src="article.authorAvatar" alt="作者头像">
                                </span>
                                <span class="author-name">作者: {{ article.authorNickName || article.authorName }}</span>
                            </span>
                            <span>发布于: {{ formatDate(article.createdAt) }}</span>
                            <span>浏览: {{ article.viewCount }}</span>
                        </div>
                        <div v-if="article.tags && article.tags.length" class="tag-chip-list">
                            <span
                                v-for="tag in article.tags"
                                :key="tag"
                                class="tag-chip"
                                @click="openTag(tag)"
                            >
                                {{ tag }}
                            </span>
                        </div>
                    </div>
                    <div v-if="article.imageUrls && article.imageUrls.length" class="article-image-grid">
                        <img
                            v-for="(url, index) in article.imageUrls"
                            :key="index"
                            :src="url"
                            class="article-image"
                            alt="文章图片"
                        >
                    </div>
                    <div class="article-detail-content">{{ article.content }}</div>
                    
                    <!-- 文章操作按钮 -->
                    <div v-if="isCurrentUserAuthor" class="article-detail-actions">
                        <button class="btn btn-danger" @click="deleteArticle">删除文章</button>
                    </div>
                </div>
                
                <!-- 互动按钮 -->
                <div class="article-actions-bar" v-if="auth.isLoggedIn()">
                    <button 
                        class="btn btn-primary action-btn" 
                        @click="toggleLike"
                    >
                        <span>{{ isLiked ? '👍' : '👍' }}</span>
                        <span>{{ isLiked ? '已点赞' : '点赞' }}</span>
                        <span class="action-count">{{ likeCount }}</span>
                    </button>
                    
                    <button 
                        class="btn btn-success action-btn" 
                        @click="toggleFavorite"
                    >
                        <span>{{ isFavorited ? '⭐' : '⭐' }}</span>
                        <span>{{ isFavorited ? '已收藏' : '收藏' }}</span>
                        <span class="action-count">{{ favoriteCount }}</span>
                    </button>
                    
                    <button 
                        v-if="!isCurrentUserAuthor"
                        class="btn action-btn" 
                        style="background: #ff6b6b; color: white;"
                        @click="toggleFollow"
                    >
                        <span>{{ isFollowing ? '已关注' : '关注作者' }}</span>
                    </button>
                </div>
                
                <!-- 评论区 -->
                <div style="margin-top: 3rem; padding-top: 2rem; border-top: 1px solid #f0f0f0;">
                    <h3>评论 ({{ comments.length }})</h3>
                    
                    <!-- 发表评论 -->
                    <div v-if="auth.isLoggedIn()" style="margin: 2rem 0;">
                        <div class="form-group">
                            <textarea 
                                v-model="newCommentContent"
                                placeholder="请输入评论内容..." 
                                style="min-height: 100px;"
                            ></textarea>
                        </div>
                        <button class="btn btn-success" @click="postComment">发表评论</button>
                    </div>
                    <div v-else style="text-align: center; padding: 2rem; color: #999;">
                        请先登录后再发表评论
                    </div>
                    
                    <!-- 评论列表 -->
                    <div v-if="comments.length === 0" style="text-align: center; padding: 2rem; color: #999;">
                        暂无评论
                    </div>
                    <div v-else>
                        <div 
                            v-for="comment in commentTree" 
                            :key="comment.id"
                            class="comment-item"
                        >
                            <div class="comment-author">
                                {{ comment.authorNickName || comment.authorName }}
                            </div>
                            <div class="comment-time">{{ formatDate(comment.createdAt) }}</div>
                            <div class="comment-content">{{ comment.content }}</div>
                            <div class="comment-actions">
                                <button
                                    v-if="auth.isLoggedIn()"
                                    class="btn btn-small"
                                    style="background: #edf2ff; color: #4c51bf;"
                                    @click="startReply(comment)"
                                >
                                    回复
                                </button>
                                <button
                                    v-if="auth.isLoggedIn()"
                                    class="btn btn-small"
                                    style="background: #ffe3e3; color: #c53030;"
                                    @click="toggleCommentLike(comment)"
                                >
                                    {{ comment.isLiked ? '已赞' : '点赞' }} {{ comment.likeCount || 0 }}
                                </button>
                                <button 
                                    v-if="comment.authorId === currentUserId" 
                                    class="btn btn-danger btn-small" 
                                    @click="deleteComment(comment.id)"
                                >
                                    删除
                                </button>
                            </div>
                            <div v-if="replyingTo && replyingTo.id === comment.id" class="comment-reply-box">
                                <textarea
                                    v-model="replyContent"
                                    placeholder="回复内容..."
                                    style="min-height: 80px;"
                                ></textarea>
                                <div class="comment-reply-actions">
                                    <button class="btn btn-success btn-small" @click="submitReply(comment)">发送</button>
                                    <button class="btn btn-small" @click="cancelReply">取消</button>
                                </div>
                            </div>

                            <div v-if="comment.children && comment.children.length" class="comment-children">
                                <div
                                    v-for="child in comment.children"
                                    :key="child.id"
                                    class="comment-item comment-child"
                                >
                                    <div class="comment-author">
                                        {{ child.authorNickName || child.authorName }}
                                        <span v-if="child.parentId" class="comment-reply-to">
                                            回复 {{ child.replyToAuthorNickName || child.replyToAuthorName }}
                                        </span>
                                    </div>
                                    <div class="comment-time">{{ formatDate(child.createdAt) }}</div>
                                    <div class="comment-content">{{ child.content }}</div>
                                    <div class="comment-actions">
                                        <button
                                            v-if="auth.isLoggedIn()"
                                            class="btn btn-small"
                                            style="background: #edf2ff; color: #4c51bf;"
                                            @click="startReply(child)"
                                        >
                                            回复
                                        </button>
                                        <button
                                            v-if="auth.isLoggedIn()"
                                            class="btn btn-small"
                                            style="background: #ffe3e3; color: #c53030;"
                                            @click="toggleCommentLike(child)"
                                        >
                                            {{ child.isLiked ? '已赞' : '点赞' }} {{ child.likeCount || 0 }}
                                        </button>
                                        <button 
                                            v-if="child.authorId === currentUserId" 
                                            class="btn btn-danger btn-small" 
                                            @click="deleteComment(child.id)"
                                        >
                                            删除
                                        </button>
                                    </div>
                                    <div v-if="replyingTo && replyingTo.id === child.id" class="comment-reply-box">
                                        <textarea
                                            v-model="replyContent"
                                            placeholder="回复内容..."
                                            style="min-height: 80px;"
                                        ></textarea>
                                        <div class="comment-reply-actions">
                                            <button class="btn btn-success btn-small" @click="submitReply(child)">发送</button>
                                            <button class="btn btn-small" @click="cancelReply">取消</button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    `,
    props: {
        articleId: Number
    },
    data() {
        return {
            auth,
            article: {},
            comments: [],
            loading: true,
            newCommentContent: '',
            isLiked: false,
            isFavorited: false,
            isFollowing: false,
            currentUserId: null,
            likeCount: 0,
            favoriteCount: 0,
            replyingTo: null,
            replyContent: '',
            commentTree: []
        };
    },
    watch: {
        articleId: {
            immediate: true,
            handler() {
                this.refreshArticleState();
            }
        }
    },
    computed: {
        isCurrentUserAuthor() {
            return this.currentUserId && this.article.authorId === this.currentUserId;
        }
    },
    methods: {
        async refreshArticleState() {
            if (!this.articleId) return;

            await this.loadArticle();
            await this.loadComments();

            if (auth.isLoggedIn()) {
                await Promise.all([
                    this.loadInteractions(),
                    this.loadCurrentUser()
                ]);
            } else {
                this.isLiked = false;
                this.isFavorited = false;
                this.isFollowing = false;
                this.currentUserId = null;
            }
        },
        async loadArticle() {
            this.loading = true;
            try {
                this.article = await articleAPI.getById(this.articleId);
                this.article.imageUrls = this.article.imageUrls || [];
                this.likeCount = this.article.likeCount || 0;
                this.favoriteCount = this.article.favoriteCount || 0;
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            } finally {
                this.loading = false;
            }
        },
        async loadComments() {
            try {
                const data = await commentAPI.getList(this.articleId);
                console.log('loadComments收到数据:', data);
                if (data && typeof data === 'object' && Array.isArray(data.content)) {
                    this.comments = data.content.map(comment => ({
                        ...comment,
                        likeCount: comment.likeCount || 0,
                        isLiked: !!comment.isLiked
                    }));
                    console.log('评论加载成功，共', this.comments.length, '条');
                } else if (Array.isArray(data)) {
                    console.warn('数据为顶层数组，重新封装');
                    this.comments = data;
                } else {
                    console.warn('数据格式异常:', data);
                    this.comments = [];
                }
                this.commentTree = this.buildCommentTree(this.comments);
            } catch (error) {
                console.error('加载评论失败:', error);
                this.comments = [];
                this.commentTree = [];
            }
        },
        buildCommentTree(comments) {
            const map = new Map();
            const roots = [];

            comments.forEach(comment => {
                map.set(comment.id, { ...comment, children: [] });
            });

            comments.forEach(comment => {
                const node = map.get(comment.id);
                if (!comment.parentId) {
                    roots.push(node);
                    return;
                }

                let parent = map.get(comment.parentId);
                while (parent && parent.parentId) {
                    parent = map.get(parent.parentId);
                }

                if (parent) {
                    parent.children.push(node);
                } else {
                    roots.push(node);
                }
            });

            return roots;
        },
        async loadInteractions() {
            if (!this.article || !this.article.authorId) {
                this.isLiked = false;
                this.isFavorited = false;
                this.isFollowing = false;
                return;
            }

            try {
                const [likeStatus, favoriteStatus, followStatus] = await Promise.all([
                    articleAPI.checkLikeStatus(this.articleId),
                    articleAPI.checkFavoriteStatus(this.articleId),
                    userAPI.checkFollowStatus(this.article.authorId)
                ]);
                this.isLiked = likeStatus && likeStatus.isLiked ? true : false;
                this.isFavorited = favoriteStatus && favoriteStatus.isFavorited ? true : false;
                this.isFollowing = followStatus && followStatus.isFollowing ? true : false;
            } catch (error) {
                console.error('加载互动状态失败:', error);
                this.isLiked = false;
                this.isFavorited = false;
                this.isFollowing = false;
            }
        },
        async loadCurrentUser() {
            try {
                const user = await userAPI.getMe();
                if (user && typeof user === 'object') {
                    this.currentUserId = user.userId || user.id;
                } else {
                    this.currentUserId = null;
                }
            } catch (error) {
                console.error('加载用户信息失败:', error);
                this.currentUserId = null;
            }
        },
        async toggleLike() {
            try {
                if (this.isLiked) {
                    await articleAPI.unlike(this.articleId);
                    this.isLiked = false;
                    this.likeCount = Math.max(0, this.likeCount - 1);
                    this.$emit('show-message', '取消点赞成功', 'success');
                } else {
                    await articleAPI.like(this.articleId);
                    this.isLiked = true;
                    this.likeCount += 1;
                    this.$emit('show-message', '点赞成功', 'success');
                }
                    // 触发未读消息检查（当前用户点赞后，可能收到了其他用户的互动通知）
                    this.$emit('check-notifications');
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async toggleFavorite() {
            try {
                if (this.isFavorited) {
                    await articleAPI.unfavorite(this.articleId);
                    this.isFavorited = false;
                    this.favoriteCount = Math.max(0, this.favoriteCount - 1);
                    this.$emit('show-message', '取消收藏成功', 'success');
                } else {
                    await articleAPI.favorite(this.articleId);
                    this.isFavorited = true;
                    this.favoriteCount += 1;
                    this.$emit('show-message', '收藏成功', 'success');
                }
                    // 触发未读消息检查
                    this.$emit('check-notifications');
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async toggleFollow() {
            if (!this.article.authorId) return;
            
            try {
                const status = await userAPI.checkFollowStatus(this.article.authorId);
                this.isFollowing = status && status.isFollowing ? true : false;

                if (this.isFollowing) {
                    await userAPI.unfollow(this.article.authorId);
                    this.isFollowing = false;
                    this.$emit('show-message', '取消关注成功', 'success');
                } else {
                    await userAPI.follow(this.article.authorId);
                    this.isFollowing = true;
                    this.$emit('show-message', '关注成功', 'success');
                }
                    // 触发未读消息检查
                    this.$emit('check-notifications');
            } catch (error) {
                if (error && error.message && error.message.includes('已经关注')) {
                    this.isFollowing = true;
                    this.$emit('show-message', '已关注，点击可取消关注', 'info');
                    return;
                }
                this.$emit('show-message', error.message, 'error');
            }
        },
        async postComment() {
            if (!this.newCommentContent.trim()) {
                this.$emit('show-message', '请输入评论内容', 'error');
                return;
            }
            
            try {
                await commentAPI.create(this.articleId, this.newCommentContent);
                this.newCommentContent = '';
                this.$emit('show-message', '评论发表成功', 'success');
                this.loadComments();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        startReply(comment) {
            this.replyingTo = comment;
            this.replyContent = '';
        },
        cancelReply() {
            this.replyingTo = null;
            this.replyContent = '';
        },
        async submitReply(comment) {
            if (!this.replyContent.trim()) {
                this.$emit('show-message', '请输入回复内容', 'error');
                return;
            }

            try {
                await commentAPI.reply(this.articleId, comment.id, this.replyContent);
                this.replyContent = '';
                this.replyingTo = null;
                this.$emit('show-message', '回复成功', 'success');
                this.loadComments();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async toggleCommentLike(comment) {
            try {
                if (comment.isLiked) {
                    await commentAPI.unlike(comment.id);
                    comment.isLiked = false;
                    comment.likeCount = Math.max(0, (comment.likeCount || 0) - 1);
                } else {
                    await commentAPI.like(comment.id);
                    comment.isLiked = true;
                    comment.likeCount = (comment.likeCount || 0) + 1;
                }
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async deleteComment(commentId) {
            if (!confirm('确定要删除这条评论吗?')) return;
            
            try {
                await commentAPI.delete(commentId);
                this.$emit('show-message', '评论删除成功', 'success');
                this.loadComments();
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        async deleteArticle() {
            if (!confirm('确定要删除这篇文章吗？此操作不可恢复！')) return;
            
            try {
                await articleAPI.delete(this.articleId);
                this.$emit('show-message', '文章删除成功', 'success');
                this.$emit('back');
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
            }
        },
        formatDate(dateString) {
            const date = new Date(dateString);
            return date.toLocaleString('zh-CN');
        },
        openAuthorProfile() {
            if (this.article && this.article.authorId) {
                this.$emit('show-profile', this.article.authorId);
            }
        },
        openTag(tag) {
            if (tag) {
                this.$emit('show-tag', tag);
            }
        }
    }
};
