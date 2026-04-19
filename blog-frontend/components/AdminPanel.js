import { adminAPI } from '../js/api.js';

const AdminPanel = {
    data() {
        return {
            loading: false,
            articles: [],
            statusFilter: 'ALL',
            currentPage: 0,
            pageSize: 20,
            totalPages: 0,
            totalElements: 0
        };
    },
    mounted() {
        this.loadArticles();
    },
    methods: {
        async loadArticles() {
            this.loading = true;
            try {
                const result = await adminAPI.getArticles(this.currentPage, this.pageSize, this.statusFilter);
                this.articles = result.content || [];
                this.totalPages = result.totalPages || 0;
                this.totalElements = result.totalElements || 0;
            } catch (error) {
                this.$emit('show-message', error.message || '加载文章失败', 'error');
            } finally {
                this.loading = false;
            }
        },
        async restoreArticle(article) {
            const remark = prompt('请输入恢复原因（可选）:', '恢复发布') || '';
            try {
                await adminAPI.approveArticle(article.id, remark);
                this.$emit('show-message', '文章已恢复发布', 'success');
                this.loadArticles();
            } catch (error) {
                this.$emit('show-message', error.message || '恢复失败', 'error');
            }
        },
        async markAsUnqualified(article) {
            const reason = prompt('请输入不合格原因（文章将被限制访问）:', article.moderationRemark || '内容不符合社区规范') || '';
            if (!reason.trim()) {
                this.$emit('show-message', '不合格原因不能为空', 'error');
                return;
            }
            try {
                await adminAPI.takeDownArticle(article.id, reason.trim());
                this.$emit('show-message', '文章已标记为不合格，访问受限', 'success');
                this.loadArticles();
            } catch (error) {
                this.$emit('show-message', error.message || '操作失败', 'error');
            }
        },
        async warnAuthor(article) {
            const message = prompt('请输入警告内容:', '请注意社区规范，避免发布违规内容') || '';
            if (!message.trim()) {
                this.$emit('show-message', '警告内容不能为空', 'error');
                return;
            }
            try {
                await adminAPI.warnAuthor(article.id, message.trim());
                this.$emit('show-message', '警告已发送给作者', 'success');
            } catch (error) {
                this.$emit('show-message', error.message || '发送警告失败', 'error');
            }
        },
        previousPage() {
            if (this.currentPage > 0) {
                this.currentPage--;
                this.loadArticles();
            }
        },
        nextPage() {
            if (this.currentPage < this.totalPages - 1) {
                this.currentPage++;
                this.loadArticles();
            }
        },
        formatDate(dateString) {
            if (!dateString) return '-';
            return new Date(dateString).toLocaleString('zh-CN');
        },
        handleFilterChange() {
            this.currentPage = 0;
            this.loadArticles();
        },
        getStatusText(status) {
            if (!status) return '正常';
            const statusMap = {
                'TAKEN_DOWN': '访问受限'
            };
            return statusMap[status] || status;
        }
    },
    template: `
        <div>
            <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:1rem;">
                <h2>管理后台</h2>
                <div style="display:flex; gap:0.5rem; align-items:center;">
                    <select v-model="statusFilter" @change="handleFilterChange" class="search-input" style="color:#333; background:#fff; border-color:#ddd; max-width:180px;">
                        <option value="ALL">全部文章</option>
                        <option value="TAKEN_DOWN">访问受限</option>
                    </select>
                    <button class="btn btn-primary" @click="loadArticles">刷新</button>
                </div>
            </div>

            <div v-if="loading" class="loading">加载中...</div>
            <div v-else-if="articles.length === 0" class="empty-state">暂无文章</div>

            <div v-else>
                <div
                    v-for="article in articles"
                    :key="article.id"
                    class="article-card"
                    style="margin-bottom:1rem;"
                >
                    <div class="article-header">
                        <div class="article-title">
                            {{ article.title }}
                            <span style="margin-left:0.5rem; padding:2px 8px; border-radius:4px; font-size:12px; background:#e0e0e0; color:#666;">
                                {{ getStatusText(article.status) }}
                            </span>
                        </div>
                        <div class="article-summary">作者：{{ article.authorNickName || article.authorName }}</div>
                    </div>
                    <div class="article-footer" style="display:block;">
                        <div style="margin-bottom:0.5rem; color:#666;">
                            发布时间：{{ formatDate(article.createdAt) }}
                            <span v-if="article.moderationRemark" style="margin-left:1rem; color:#f56c6c;">
                                备注：{{ article.moderationRemark }}
                            </span>
                        </div>
                        <div style="display:flex; gap:0.5rem; flex-wrap:wrap;">
                            <button v-if="article.status === 'TAKEN_DOWN'" class="btn btn-success" @click="restoreArticle(article)">恢复发布</button>
                            <button v-if="!article.status || article.status !== 'TAKEN_DOWN'" class="btn btn-danger" @click="markAsUnqualified(article)">标记不合格</button>
                            <button class="btn btn-warning" @click="warnAuthor(article)">警告作者</button>
                        </div>
                    </div>
                </div>

                <div class="pagination" v-if="totalPages > 1">
                    <button class="btn btn-primary" :disabled="currentPage === 0" @click="previousPage">上一页</button>
                    <span class="page-info">第 {{ currentPage + 1 }} / {{ totalPages }} 页（共 {{ totalElements }} 条）</span>
                    <button class="btn btn-primary" :disabled="currentPage >= totalPages - 1" @click="nextPage">下一页</button>
                </div>
            </div>
        </div>
    `
};

export default AdminPanel;
