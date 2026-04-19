// 文章列表组件
import { articleAPI, tagAPI, userAPI } from '../js/api.js';
import { auth } from '../js/auth.js';

export default {
    name: 'ArticleList',
    props: {
        initialTag: String,
        searchKeyword: String
    },
    template: `
        <div>
            <h2 style="margin-bottom: 2rem;">
                <span v-if="searchKeyword">🔍 搜索结果: "{{ searchKeyword }}"</span>
                <span v-else-if="selectedTag">📌 标签: {{ selectedTag }}</span>
                <span v-else>最新文章</span>
            </h2>
            
            <div v-if="loading" class="empty-state">
                <div class="empty-state-icon">⏳</div>
                <p>加载中...</p>
            </div>
            
            <div v-else-if="articles.length === 0" class="empty-state">
                <div class="empty-state-icon">📭</div>
                <p>暂无文章</p>
            </div>
            
            <div v-else class="article-layout">
                <div class="article-main">
                    <div class="article-grid">
                        <div 
                            v-for="article in articles" 
                            :key="article.id" 
                            class="article-card"
                            @click="$emit('select-article', article.id)"
                        >
                            <div class="article-header">
                                <div class="article-title">{{ article.title }}</div>
                                <div class="article-author" @click.stop="openAuthorProfile(article)">
                                    作者: {{ article.authorNickName || article.authorName || article.author?.nickName || article.author?.username || '未知作者' }}
                                    <span v-if="article.isFollowingAuthor" class="follow-badge">已关注</span>
                                </div>
                                <div class="article-summary">{{ article.summary }}</div>
                                <div v-if="article.tags && article.tags.length" class="tag-chip-list">
                                    <span
                                        v-for="tag in article.tags"
                                        :key="tag"
                                        class="tag-chip"
                                        @click.stop="selectTag(tag)"
                                    >
                                        {{ tag }}
                                    </span>
                                </div>
                            </div>
                            <div class="article-footer">
                                <span>{{ formatDate(article.createdAt) }}</span>
                                <div class="article-stats">
                                    <span class="article-stat-item">👁️ {{ article.viewCount }}</span>
                                    <span class="article-stat-item">❤️ {{ article.likeCount || 0 }}</span>
                                    <span class="article-stat-item">⭐ {{ article.favoriteCount || 0 }}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                    
                    <!-- 分页 -->
                    <div class="pagination" v-if="totalPages > 1">
                        <button 
                            @click="changePage(currentPage - 1)" 
                            :disabled="currentPage === 0"
                        >
                            上一页
                        </button>
                        <button 
                            v-for="page in visiblePages" 
                            :key="page"
                            @click="changePage(page)"
                            :class="{ active: page === currentPage }"
                        >
                            {{ page + 1 }}
                        </button>
                        <button 
                            @click="changePage(currentPage + 1)" 
                            :disabled="currentPage === totalPages - 1"
                        >
                            下一页
                        </button>
                    </div>
                </div>
                <aside class="tag-sidebar">
                    <div class="tag-sidebar-title">标签</div>
                    <div class="tag-chip-list">
                        <span
                            class="tag-chip"
                            :class="{ active: !selectedTag }"
                            @click="selectTag('')"
                        >
                            全部
                        </span>
                        <span
                            v-for="tag in tags"
                            :key="tag"
                            class="tag-chip"
                            :class="{ active: selectedTag === tag }"
                            @click="selectTag(tag)"
                        >
                            {{ tag }}
                        </span>
                    </div>
                </aside>
            </div>
        </div>
    `,
    data() {
        return {
            articles: [],
            tags: [],
            selectedTag: '',
            loading: true,
            currentPage: 0,
            totalPages: 0,
            pageSize: 9
        };
    },
    computed: {
        visiblePages() {
            const pages = [];
            const start = Math.max(0, this.currentPage - 2);
            const end = Math.min(this.totalPages - 1, this.currentPage + 2);
            
            for (let i = start; i <= end; i++) {
                pages.push(i);
            }
            return pages;
        }
    },
    mounted() {
        if (this.initialTag) {
            this.selectedTag = this.initialTag;
        }
        this.loadArticles();
        this.loadTags();
    },
    watch: {
        initialTag() {
            if (this.initialTag !== this.selectedTag) {
                this.selectedTag = this.initialTag || '';
                this.currentPage = 0;
                this.loadArticles();
            }
        },
        searchKeyword(newKeyword) {
            // 仅在进入搜索态时清空标签，避免点击标签后被清空
            if (newKeyword && newKeyword.trim()) {
                this.selectedTag = '';
            }
            this.currentPage = 0;
            this.loadArticles();
        }
    },
    methods: {
        openAuthorProfile(article) {
            if (article && article.authorId) {
                this.$emit('show-profile', article.authorId);
            }
        },
        async loadTags() {
            try {
                const data = await tagAPI.getAll();
                this.tags = Array.isArray(data) ? data : [];
            } catch (error) {
                this.tags = [];
            }
        },
        async loadArticles() {
            this.loading = true;
            try {
                let data;
                // 优先处理搜索
                if (this.searchKeyword && this.searchKeyword.trim()) {
                    data = await articleAPI.search(this.searchKeyword, this.currentPage, this.pageSize);
                } else if (this.selectedTag) {
                    data = await articleAPI.getList(this.currentPage, this.pageSize, this.selectedTag);
                } else {
                    data = await articleAPI.getList(this.currentPage, this.pageSize);
                }
                this.articles = data.content || [];
                await this.markFollowingAuthors();
                this.totalPages = data.totalPages || 0;
            } catch (error) {
                this.$emit('show-message', error.message, 'error');
                this.articles = [];
                this.totalPages = 0;
            } finally {
                this.loading = false;
            }
        },
        async markFollowingAuthors() {
            if (!Array.isArray(this.articles) || this.articles.length === 0) {
                return;
            }

            // 未登录时不展示关注状态
            if (!auth.isLoggedIn()) {
                this.articles = this.articles.map(article => ({
                    ...article,
                    isFollowingAuthor: false
                }));
                return;
            }

            const authorIds = [...new Set(this.articles.map(article => article.authorId).filter(Boolean))];
            const followMap = {};

            await Promise.all(authorIds.map(async (authorId) => {
                try {
                    const status = await userAPI.checkFollowStatus(authorId);
                    followMap[authorId] = !!(status && status.isFollowing);
                } catch (error) {
                    followMap[authorId] = false;
                }
            }));

            this.articles = this.articles.map(article => ({
                ...article,
                isFollowingAuthor: !!followMap[article.authorId]
            }));
        },
        selectTag(tag) {
            this.selectedTag = tag;
            this.currentPage = 0;
            this.loadArticles();
            this.$emit('show-tag', tag);
        },
        changePage(page) {
            if (page >= 0 && page < this.totalPages) {
                this.currentPage = page;
                this.loadArticles();
                window.scrollTo({ top: 0, behavior: 'smooth' });
            }
        },
        formatDate(dateString) {
            const date = new Date(dateString);
            return date.toLocaleDateString('zh-CN');
        }
    }
};
