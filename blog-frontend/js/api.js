// API 配置和封装
import { auth } from './auth.js';

const params = new URLSearchParams(window.location.search || '');
const apiPort = params.get('apiPort') || '18080';
const API_BASE_URL = `http://localhost:${apiPort}/api`;

// 通用请求封装
async function request(url, options = {}) {
    const config = {
        headers: auth.getAuthHeaders(),
        ...options
    };

    if (config.body instanceof FormData && config.headers && config.headers['Content-Type']) {
        delete config.headers['Content-Type'];
    }

    try {
        const response = await fetch(`${API_BASE_URL}${url}`, config);
        
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || '请求失败');
        }

        // 如果是 204 No Content，返回空对象
        if (response.status === 204) {
            return {};
        }

        const result = await response.json();
        
        // 后端返回格式: { code: 0, message: "Success", data: {...} }
        if (result && typeof result === 'object' && 'code' in result) {
            if (result.code !== 0) {
                throw new Error(result.message || '请求失败');
            }
            if ('data' in result) {
                return result.data;
            }
        }
        
        return result;
    } catch (error) {
        console.error('API Error:', error);
        throw error;
    }
}

// 用户认证 API
export const authAPI = {
    // 注册
    register(data) {
        return request('/auth/register', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    },

    // 登录
    login(data) {
        return request('/auth/login', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }
};

// 文章 API
export const articleAPI = {
    // 获取文章列表
    getList(page = 0, size = 9, tag = null) {
        const tagQuery = tag ? `&tag=${encodeURIComponent(tag)}` : '';
        return request(`/articles?page=${page}&size=${size}${tagQuery}`);
    },

    // 搜索文章
    search(keyword, page = 0, size = 9) {
        return request(`/articles/search?keyword=${encodeURIComponent(keyword)}&page=${page}&size=${size}`);
    },

    // 获取用户文章列表
    getByUser(userId, page = 0, size = 10) {
        return request(`/articles/user/${userId}?page=${page}&size=${size}`);
    },

    // 获取文章详情
    getById(id) {
        return request(`/articles/${id}`);
    },

    // 创建文章
    create(data) {
        const body = data instanceof FormData ? data : JSON.stringify(data);
        return request('/articles', {
            method: 'POST',
            body
        });
    },

    // 更新文章
    update(id, data) {
        return request(`/articles/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    // 删除文章
    delete(id) {
        return request(`/articles/${id}`, {
            method: 'DELETE'
        });
    },

    // 点赞
    like(articleId) {
        return request(`/likes/article/${articleId}`, {
            method: 'POST'
        });
    },

    // 取消点赞
    unlike(articleId) {
        return request(`/likes/article/${articleId}`, {
            method: 'DELETE'
        });
    },

    // 检查点赞状态
    async checkLikeStatus(articleId) {
        try {
            const status = await request(`/likes/article/${articleId}/status`);
            return status || { isLiked: false };
        } catch (error) {
            console.error('检查点赞状态API错误:', error);
            return { isLiked: false };
        }
    },

    // 获取我的点赞列表
    getMyLikes(page = 0, size = 10) {
        return request(`/likes/my?page=${page}&size=${size}`);
    },

    // 收藏
    favorite(articleId) {
        return request(`/favorites/article/${articleId}`, {
            method: 'POST'
        });
    },

    // 取消收藏
    unfavorite(articleId) {
        return request(`/favorites/article/${articleId}`, {
            method: 'DELETE'
        });
    },

    // 检查收藏状态
    async checkFavoriteStatus(articleId) {
        try {
            const status = await request(`/favorites/article/${articleId}/status`);
            return status || { isFavorited: false };
        } catch (error) {
            console.error('检查收藏状态API错误:', error);
            return { isFavorited: false };
        }
    }
};

// 标签 API
export const tagAPI = {
    getAll() {
        return request('/tags');
    }
};

// 评论 API
export const commentAPI = {
    // 获取评论列表
    async getList(articleId) {
        try {
            const data = await request(`/comments/article/${articleId}?page=0&size=100`);
            console.log('评论API返回数据:', data);
            if (!data) {
                console.warn('评论数据为空');
                return { content: [] };
            }
            if (Array.isArray(data)) {
                return { content: data };
            }
            if (data.content === undefined || data.content === null) {
                return { content: [] };
            }
            return data;
        } catch (error) {
            console.error('获取评论列表API错误:', error);
            return { content: [] };
        }
    },

    // 发表评论
    create(articleId, content) {
        return request(`/comments?articleId=${articleId}`, {
            method: 'POST',
            body: JSON.stringify({ content })
        });
    },

    // 删除评论
    delete(commentId) {
        return request(`/comments/${commentId}`, {
            method: 'DELETE'
        });
    },

    // 回复评论
    reply(articleId, parentId, content) {
        return request(`/comments?articleId=${articleId}`, {
            method: 'POST',
            body: JSON.stringify({ content, parentId })
        });
    },

    // 点赞评论
    like(commentId) {
        return request(`/comments/${commentId}/like`, {
            method: 'POST'
        });
    },

    // 取消评论点赞
    unlike(commentId) {
        return request(`/comments/${commentId}/like`, {
            method: 'DELETE'
        });
    }
};

// 用户 API
export const userAPI = {
    // 获取当前用户信息
    async getMe() {
        try {
            const user = await request('/users/me');
            if (!user) {
                return null;
            }
            return user;
        } catch (error) {
            console.error('获取用户信息API错误:', error);
            return null;
        }
    },

    // 获取用户信息
    async getById(userId) {
        try {
            const user = await request(`/users/${userId}`);
            if (!user) {
                return null;
            }
            return user;
        } catch (error) {
            console.error('获取用户信息API错误:', error);
            return null;
        }
    },

    // 更新用户信息
    updateMe(data) {
        return request('/users/me', {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    },

    // 上传头像
    uploadAvatar(file) {
        const formData = new FormData();
        formData.append('avatar', file);
        return request('/users/me/avatar', {
            method: 'POST',
            body: formData
        });
    },

    // 获取用户文章列表
    getMyArticles(page = 0, size = 10) {
        return request(`/users/me/articles?page=${page}&size=${size}`);
    },

    // 获取用户收藏列表
    getMyFavorites(page = 0, size = 10) {
        return request(`/favorites/my?page=${page}&size=${size}`);
    },

    // 关注用户
    follow(userId) {
        return request(`/follows/user/${userId}`, {
            method: 'POST'
        });
    },

    // 取消关注
    unfollow(userId) {
        return request(`/follows/user/${userId}`, {
            method: 'DELETE'
        });
    },

    // 检查关注状态
    checkFollowStatus(userId) {
        return request(`/follows/user/${userId}/status`);
    },

    // 获取关注列表
    getFollowing(page = 0, size = 10) {
        return request(`/follows/following?page=${page}&size=${size}`);
    },

    // 获取粉丝列表
    getFollowers(page = 0, size = 10) {
        return request(`/follows/followers?page=${page}&size=${size}`);
    },

    // 获取指定用户的关注列表
    getFollowingByUserId(userId, page = 0, size = 10) {
        return request(`/follows/user/${userId}/following?page=${page}&size=${size}`);
    },

    // 获取指定用户的粉丝列表
    getFollowersByUserId(userId, page = 0, size = 10) {
        return request(`/follows/user/${userId}/followers?page=${page}&size=${size}`);
    },

    // 获取指定用户的收藏列表
    getFavoritesByUserId(userId, page = 0, size = 10) {
        return request(`/favorites/user/${userId}?page=${page}&size=${size}`);
    },

    // 获取指定用户的点赞列表
    getLikesByUserId(userId, page = 0, size = 10) {
        return request(`/likes/user/${userId}?page=${page}&size=${size}`);
    }
};

// 通知 API
export const notificationAPI = {
    // 获取消息列表
    getNotifications(page = 0, size = 20) {
        return request(`/notifications?page=${page}&size=${size}`);
    },

    // 获取未读消息
    getUnreadNotifications() {
        return request('/notifications/unread');
    },

    // 获取未读消息数
    getUnreadCount() {
        return request('/notifications/unread-count');
    },

    // 标记为已读
    markAsRead(notificationId) {
        return request(`/notifications/${notificationId}/read`, {
            method: 'PUT'
        });
    },

    // 标记全部为已读
    markAllAsRead() {
        return request('/notifications/read-all', {
            method: 'PUT'
        });
    },

    // 发送私信
    sendPrivateMessage(receiverId, content) {
        return request('/notifications/private-message', {
            method: 'POST',
            body: JSON.stringify({ receiverId, content })
        });
    },

    // 获取私信会话列表
    getConversations() {
        return request('/notifications/conversations');
    },

    // 获取与某个用户的聊天记录
    getMessagesWithUser(otherUserId) {
        return request(`/notifications/messages/${otherUserId}`);
    }
};

export const adminAPI = {
    getArticles(page = 0, size = 20, status = 'ALL') {
        return request(`/admin/articles?page=${page}&size=${size}&status=${encodeURIComponent(status)}`);
    },

    approveArticle(articleId, remark = '') {
        return request(`/admin/articles/${articleId}/approve`, {
            method: 'PUT',
            body: JSON.stringify({ remark })
        });
    },

    takeDownArticle(articleId, reason = '') {
        return request(`/admin/articles/${articleId}/takedown`, {
            method: 'PUT',
            body: JSON.stringify({ reason })
        });
    },

    warnAuthor(articleId, message = '') {
        return request(`/admin/articles/${articleId}/warn`, {
            method: 'POST',
            body: JSON.stringify({ message })
        });
    }
};
