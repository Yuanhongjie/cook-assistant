/**
 * user 模块:用户信息(内存态 + 本地缓存)
 *
 * 双层各存一份是合理的:内存 store 给页面订阅渲染,storage 负责冷启动播种。
 * token 不在这里:登录态 token 的读写见 store/auth.js。
 */
const USER_INFO_KEY = 'userInfo'

/** 读缓存的用户信息(未缓存返回 null) */
function getUserInfoCache() {
  return wx.getStorageSync(USER_INFO_KEY) || null
}

module.exports = {
  name: 'user',
  state() {
    return {
      userInfo: getUserInfoCache()
    }
  },

  /** 用户信息更新(登录后拉取、或资料编辑):缓存 + 内存同步 */
  setUserInfo(userInfo) {
    const store = require('./index')
    wx.setStorageSync(USER_INFO_KEY, userInfo)
    store.set('user', { userInfo })
  },

  /** 清用户信息(退出登录时调用,token 由 store/auth.js 清) */
  clear() {
    const store = require('./index')
    wx.removeStorageSync(USER_INFO_KEY)
    store.set('user', { userInfo: null })
  }
}
