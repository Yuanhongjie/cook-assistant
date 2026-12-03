/**
 * 统一请求封装(设计要点见文件头注释)
 *
 * 后端约定(docs/01-项目落地约定.md):HTTP 恒 200,返回体 {code, message, data}。
 * - code === 0:成功,resolve data(调用方拿到的直接就是业务数据)
 * - code === 401:登录态失效,自动重新登录后重放原请求一次;再 401 则静默失败(不弹提示)
 * - 其他 code:reject {code, message},默认 toast 提示(可传 silent 关闭)
 *
 * 本模块不依赖登录流程:service/login.js 在模块加载时调用 setRelogin() 注册重登函数
 * (401 → 重登 → 重放原请求一次);未注册时 401 按普通业务失败处理。
 */
const { getBaseUrl } = require('../config/env')
const TIMEOUT = 10000

const authCache = require('../store/auth')

// 由 auth.js 注册的重登函数;未注册时 401 直接按普通失败处理
let reloginFn = null

/**
 * 注册 401 时的重登函数(应用启动时由 auth.js 调用一次)
 * @param {() => Promise<void>} fn 重登成功 resolve,失败 reject
 */
function setRelogin(fn) {
  reloginFn = fn
}

/**
 * 发起请求
 * @param {Object} opts
 * @param {string} opts.url 路径,如 /recipe/page(不以 / 开头会自动补)
 * @param {string} [opts.method=GET]
 * @param {Object} [opts.data] 请求参数(GET 拼查询串,POST 放 body,与 wx.request 一致)
 * @param {boolean} [opts.silent=false] true 时业务错误不自动 toast,由调用方处理
 * @param {boolean} [opts._retried] 内部标记:是否已因 401 重放过一次
 * @returns {Promise<any>} resolve 业务数据(返回体的 data 字段)
 */
function request(opts) {
  const { url, method = 'GET', data, silent = false, _retried = false } = opts

  return new Promise((resolve, reject) => {
    wx.request({
      url: getBaseUrl() + (url.startsWith('/') ? url : '/' + url),
      method,
      data,
      timeout: TIMEOUT,
      header: buildHeader(),
      success(res) {
        handleBusinessResponse(res, opts, resolve, reject)
      },
      fail() {
        // 网络层失败(断网、超时、域名不通)
        if (!silent) toast('网络异常,请稍后重试')
        reject(new Error('network error'))
      }
    })
  })
}

/** 组装请求头:带 token(storage 读写统一走 store/auth.js) */
function buildHeader() {
  const header = { 'content-type': 'application/json' }
  const token = authCache.getToken()
  if (token) header['Authorization'] = 'Bearer ' + token
  return header
}

/** 处理 HTTP 200 的返回体:按 code 分流 */
function handleBusinessResponse(res, opts, resolve, reject) {
  const body = res.data || {}
  const { silent = false, _retried = false } = opts

  if (body.code === 0) {
    resolve(body.data)
    return
  }

  // 登录态失效:重登一次并重放;重放请求即使再 401 也走普通失败,不会死循环。
  // 重登失败保持静默(console.warn),不弹「登录已过期」:开发期微信登录未打通(secret 未配),
  // 公开接口已放行,游客可正常浏览,无需打扰
  if (body.code === 401 && reloginFn && !_retried) {
    reloginFn()
      .then(() => resolve(request({ ...opts, _retried: true })))
      .catch(() => {
        console.warn('[request] 重新登录失败:', body.message || 'unauthorized')
        reject(Object.assign(new Error(body.message || 'unauthorized'), { code: 401 }))
      })
    return
  }

  if (!silent) toast(body.message || '请求失败')
  reject(Object.assign(new Error(body.message || 'request failed'), { code: body.code }))
}

function toast(title) {
  wx.showToast({ title, icon: 'none' })
}

// 常用方法快捷封装
const get = (url, data, opts = {}) => request({ ...opts, url, method: 'GET', data })
const post = (url, data, opts = {}) => request({ ...opts, url, method: 'POST', data })
const put = (url, data, opts = {}) => request({ ...opts, url, method: 'PUT', data })
const del = (url, data, opts = {}) => request({ ...opts, url, method: 'DELETE', data })

module.exports = { request, setRelogin, get, post, put, del }
