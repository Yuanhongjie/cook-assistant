/**
 * user 模块:用户身份信息(内存态 + 本地缓存)
 *
 * 双层各存一份是合理的:内存 store 给页面订阅渲染,storage 负责冷启动播种。
 * 内容为 GET /user/info 响应(当前激活身份 + 权限点),不含 token:
 * 登录态 token 的读写见 store/auth.js。
 */
const USER_IDENTITY_INFO_KEY = 'userIdentityInfo'

/** 读缓存的用户身份信息(未缓存返回 null) */
function getUserIdentityInfoCache() {
  return wx.getStorageSync(USER_IDENTITY_INFO_KEY) || null
}

module.exports = {
  name: 'user',
  state() {
    return {
      userIdentityInfo: getUserIdentityInfoCache()
    }
  },

  /** 用户身份信息更新(登录后拉取、或资料编辑):缓存 + 内存同步 */
  setUserIdentityInfo(userIdentityInfo) {
    const store = require('./index')
    wx.setStorageSync(USER_IDENTITY_INFO_KEY, userIdentityInfo)
    store.set('user', { userIdentityInfo })
  },

  /** 清用户身份信息(退出登录时调用,token 由 store/auth.js 清) */
  clear() {
    const store = require('./index')
    wx.removeStorageSync(USER_IDENTITY_INFO_KEY)
    store.set('user', { userIdentityInfo: null })
  }
}
