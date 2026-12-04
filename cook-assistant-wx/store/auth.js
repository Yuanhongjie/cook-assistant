/**
 * auth 模块:登录态 token 的缓存读写
 *
 * 只负责 token 这一个持久化事实,与运行时状态无关:
 * - token 不进运行时 store:唯一消费者是 api/request.js(每次请求读一次),
 *   且永不参与渲染,放运行时 store 只会多一个同步点;
 * - 用户身份信息(userIdentityInfo)的缓存在 store/user.js,本文件不管。
 */
const TOKEN_KEY = 'token'

/** 读 token(未登录返回空串) */
function getToken() {
  return wx.getStorageSync(TOKEN_KEY) || ''
}

/** 写 token */
function setToken(token) {
  wx.setStorageSync(TOKEN_KEY, token)
}

/** 清 token */
function removeToken() {
  wx.removeStorageSync(TOKEN_KEY)
}

module.exports = { getToken, setToken, removeToken }
