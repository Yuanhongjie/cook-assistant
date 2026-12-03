/**
 * 登录与用户信息(空实现占位)
 *
 * 目标流程(后端接口调整完成前,两步均为占位):
 * 1. login():wx.login 拿 code → POST /auth/login(调整后只返回 token)→ token 存 store/auth.js
 * 2. fetchUserInfo():带 token 调用户信息接口(后端从 token 解析用户 id 返回资料)→ 缓存进 store/user.js
 *
 * 本文件只管流程编排;token 缓存见 store/auth.js,用户信息缓存见 store/user.js。
 *
 * TODO(等后端定稿后补真实现):
 * - /auth/login 返回体改造:仅 token(现在是 token + 用户信息一体)
 * - 用户信息接口路径待定(暂用 GET /user/info)
 */
const { setRelogin, beginBypassQueue, endBypassQueue } = require('../api/request')
const authApi = require('../api/auth')
const authCache = require('../store/auth')
const userStore = require('../store/user')

/** 是否已有本地登录态 */
function isLoggedIn() {
  return !!authCache.getToken()
}

/**
 * 步骤 1(空实现):code 换 token
 * @returns {Promise<string>} token
 */
function login() {
  return new Promise((resolve, reject) => {
    wx.login({
      success: res => {
        if (!res.code) {
          reject(new Error('wx.login 未返回 code'))
          return
        }
        // 登录接口本身豁免全局排队:重登正是为了让队列放行,自身若被拦下会等一个
        // 由本次登录才能触发的放行,形成自锁
        beginBypassQueue()
        authApi.login(res.code)
          .then(data => {
            const token = typeof data === 'string' ? data : data && data.token
            if (!token) {
              reject(new Error('登录接口未返回 token'))
              return
            }
            authCache.setToken(token)
            resolve(token)
          })
          .catch(reject)
          .finally(endBypassQueue)
      },
      fail: reject
    })
  })
}

/**
 * 步骤 2(空实现):拉取用户信息并缓存(内存 + storage,见 store/user.js)
 * @returns {Promise<Object>} 用户信息
 */
function fetchUserInfo() {
  // 同 login:用户信息接口是重登流程的一环,豁免全局排队
  beginBypassQueue()
  return authApi.getUserInfo().then(info => {
    userStore.setUserInfo(info)
    return info
  }).finally(endBypassQueue)
}

/** 进行中的单飞登录 Promise;完成或失败后清空 */
let loginPromise = null

/**
 * 完整流程:确保已登录 + 已有用户信息,供页面启动时 await
 * @returns {Promise<{token: string, userInfo: Object}>}
 */
function ensureLoggedIn() {
  const token = authCache.getToken()
  if (token) {
    const cached = userStore.state().userInfo
    if (cached) return Promise.resolve({ token, userInfo: cached })
    // 有 token 无资料:只补步骤 2
    return fetchUserInfo().then(userInfo => ({ token, userInfo }))
  }
  // 单飞:并发调用复用同一次登录,避免多个 401 同时触发多个 wx.login + /auth/login
  if (!loginPromise) {
    loginPromise = login()
      .then(fetchUserInfo)
      .then(userInfo => ({ token: authCache.getToken(), userInfo }))
      .finally(() => { loginPromise = null })
  }
  return loginPromise
}

/** 退出/过期时清理登录态:token(auth 模块)+ 用户信息(user 模块) */
function clearSession() {
  authCache.removeToken()
  userStore.clear()
}

// 注册到 request.js:401 时清会话并重新走完整流程
setRelogin(() => {
  clearSession()
  return ensureLoggedIn().then(() => undefined)
})

module.exports = { isLoggedIn, login, fetchUserInfo, ensureLoggedIn, clearSession }
