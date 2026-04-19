// 认证工具类
// 默认使用 sessionStorage，实现“每个浏览器窗口独立登录态”。
// 如需共享登录态，可在 URL 添加 ?authScope=shared，切换为 localStorage。
const AUTH_TOKEN_KEY = 'token';
const AUTH_SCOPE_PARAM = 'authScope';
const AUTH_SCOPE_SHARED = 'shared';

function getStorage() {
    const params = new URLSearchParams(window.location.search || '');
    const scope = params.get(AUTH_SCOPE_PARAM);
    return scope === AUTH_SCOPE_SHARED ? localStorage : sessionStorage;
}

export const auth = {
    // 保存token
    setToken(token) {
        getStorage().setItem(AUTH_TOKEN_KEY, token);
    },

    // 获取token
    getToken() {
        return getStorage().getItem(AUTH_TOKEN_KEY);
    },

    // 删除token
    removeToken() {
        getStorage().removeItem(AUTH_TOKEN_KEY);
    },

    // 检查是否已登录
    isLoggedIn() {
        return !!this.getToken();
    },

    // 获取请求头
    getAuthHeaders() {
        const token = this.getToken();
        return token ? {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
        } : {
            'Content-Type': 'application/json'
        };
    }
};
