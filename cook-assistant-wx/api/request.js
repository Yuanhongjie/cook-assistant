/**
 * 统一请求封装(设计要点见文件头注释)
 *
 * 后端约定(docs/01-项目落地约定.md):HTTP 恒 200,返回体 {code, message, data}。
 * - code === 0:成功,resolve data(调用方拿到的直接就是业务数据)
 * - code === 401:登录态失效 → 全局重登一次(单飞),期间后续请求一律排队等待:
 *   - 重登成功:队列请求按新 token 放行,触发 401 的请求重放一次
 *   - 重登失败:队列放出原样重发一次(公开接口正常拿到数据;需登录接口再 401
 *     因 _retried 标记不再触发新一轮重登),触发者静默拒绝;
 *   - 失败提示每轮恰好一次(粒度是重登轮次,不是单个请求),受 LOGIN_FAIL_TOAST 开关控制
 *   - 放行/重放/队列重发的请求都带 _retried 标记:再 401 走静默失败,不会死循环;
 *   - 重登结束后新发起的请求再遇 401,照常进入新一轮重登(自愈;防连环靠单飞合流与提示限频)
 * - 其他 code:reject {code, message},默认 toast 提示(可传 silent 关闭)
 *
 * 本模块不依赖登录流程:service/login.js 在模块加载时调用 setRelogin() 注册重登函数
 * (401 → 重登 → 放行队列);未注册时 401 按普通业务失败处理。
 * 登录流程自身的请求(/auth/login、/user/info)通过 beginBypassQueue/endBypassQueue
 * 豁免排队:它们若被队列拦下,将等待一个由本次登录才能触发的放行,形成自锁。
 */
const { getBaseUrl } = require('../config/env')
const TIMEOUT = 10000

const authCache = require('../store/auth')

/** 登录失败提示开关:开发期微信登录未打通(secret 未配)、游客可浏览,保持 false 不打扰;打通后改 true */
const LOGIN_FAIL_TOAST = false

// 由 login.js 注册的重登函数;未注册时 401 直接按普通失败处理
let reloginFn = null

// 401 全局重登状态:reloginPromise 非空 = 重登进行中,期间请求一律入队
// (登录流程自身豁免,bypassDepth > 0 时放行);队列元素 { opts, resolve, reject }
let reloginPromise = null
const pendingQueue = []
let bypassDepth = 0

/**
 * 注册 401 时的重登函数(应用启动时由 login.js 调用一次)
 * @param {() => Promise<void>} fn 重登成功 resolve,失败 reject
 */
function setRelogin(fn) {
  reloginFn = fn
}

/** 登录流程发起自身请求前调用:豁免全局排队(计数式,支持嵌套) */
function beginBypassQueue() {
  bypassDepth++
}

/** 登录流程自身请求结束(成功或失败)后调用 */
function endBypassQueue() {
  bypassDepth = Math.max(0, bypassDepth - 1)
}

/**
 * 发起请求;重登进行中则入队,等登录返回后统一放行
 * @param {Object} opts
 * @param {string} opts.url 路径,如 /recipe/page(不以 / 开头会自动补)
 * @param {string} [opts.method=GET]
 * @param {Object} [opts.data] 请求参数(GET 拼查询串,POST 放 body,与 wx.request 一致)
 * @param {boolean} [opts.silent=false] true 时业务错误不自动 toast,由调用方处理
 * @param {boolean} [opts._retried] 内部标记:是否已因 401 放行过,防止反复重登死循环
 * @returns {Promise<any>} resolve 业务数据(返回体的 data 字段)
 */
function request(opts) {
  if (reloginPromise && !bypassDepth) {
    return enqueue(opts)
  }
  return doRequest(opts)
}

/** 请求入队:挂起,直至本次重登结束被 flushQueue 放行 */
function enqueue(opts) {
  return new Promise((resolve, reject) => {
    pendingQueue.push({ opts, resolve, reject })
  })
}

/**
 * 重登结束:必须先把排队标志清空再放行,否则队列请求放行时会被再次拦下而自锁。
 * 成功与失败统一「放出重发」:成败只影响 header 里 token 新旧,逻辑同构——
 * 公开接口不受登录失败影响照常拿到数据;需登录接口失败场景下再 401,
 * 因 _retried 标记走静默拒绝、不触发新一轮重登。
 */
function flushQueue() {
  const queue = pendingQueue.splice(0)
  for (const { opts, resolve } of queue) {
    resolve(doRequest({ ...opts, _retried: true }))
  }
}

/** 实际发请求(绕过排队检查;队列放行与登录流程豁免路径使用) */
function doRequest(opts) {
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

  // 登录态失效且可重登:全局重登一次(单飞)。期间并发 401 与新请求都入队等待
  if (body.code === 401 && reloginFn && !_retried) {
    if (reloginPromise) {
      // 别的请求已触发重登:本请求入队,等同一轮放行
      resolve(enqueue(opts))
      return
    }
    reloginPromise = reloginFn()
      .then(() => {
        reloginPromise = null
        flushQueue()
      })
      .catch(() => {
        reloginPromise = null
        // 失败提示挂在重登轮次上:每轮恰好一次,不随请求重放放大。
        // 不设时间冷却:重登结束后新请求遇 401 照常发起新一轮(自愈优先),
        // 防连环靠单飞合流(无定时器,新一轮仅由新的用户操作触发)
        if (LOGIN_FAIL_TOAST) toast('登录失败,请稍后重试')
        flushQueue()
      })
    // 触发本轮重登的请求:成功则按新 token 重放一次,失败则静默拒绝(不提示,提示在轮次上)
    reloginPromise
      .then(() => resolve(doRequest({ ...opts, _retried: true })))
      .catch(() => {
        console.warn('[request] 重新登录失败:', body.message || 'unauthorized')
        reject(Object.assign(new Error(body.message || 'unauthorized'), { code: 401 }))
      })
    return
  }

  // 401 兜底静默(放行/重放/重发后仍 401、reloginFn 未注册):
  // 保持游客可浏览基调,不弹「登录已过期」,由调用方按游客态降级
  if (body.code === 401) {
    reject(Object.assign(new Error(body.message || 'unauthorized'), { code: 401 }))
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

module.exports = { request, setRelogin, beginBypassQueue, endBypassQueue, get, post, put, del }
