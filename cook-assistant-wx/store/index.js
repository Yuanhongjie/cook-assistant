/**
 * 轻量全局状态:store 核心(类比 Vuex/Pinia,手动挡)
 *
 * 无响应式系统,模型是:模块化 state + get/set + 订阅通知。
 * - 模块在 store/ 下按文件拆分(如 user.js、recipe.js),启动时统一注册;
 * - store.set('user', patch) 更新 state 并通知该模块的订阅者(页面在回调里自己 setData);
 * - set 不做深合并,patch 的键直接覆盖到模块 state 上。
 *
 * 用法(页面示例,路径以 pages/home/ 为例):
 *   const store = require('../../store')
 *   store.get('user').userIdentityInfo               // 读
 *   const off = store.subscribe('user', state => {}) // 订阅,返回取消函数
 * 写状态不直接 store.set:调模块 action(如 require('../../store/user').setUserIdentityInfo(info)),
 * 由 action 内部完成派生计算与 storage 同步(见 docs/04-小程序开发规范.md 第 4 节)。
 */
const modules = {
  user: require('./user')
}

const state = {}
const listeners = {} // moduleName -> Set<fn>

// 初始化各模块 state
Object.keys(modules).forEach(name => {
  state[name] = modules[name].state()
  listeners[name] = new Set()
})

/** 读模块状态(返回引用,只读约定:改引用不会触发通知) */
function get(moduleName) {
  assertModule(moduleName)
  return state[moduleName]
}

/** 更新模块状态(浅合并 patch)并通知订阅者 */
function set(moduleName, patch) {
  assertModule(moduleName)
  Object.assign(state[moduleName], patch)
  listeners[moduleName].forEach(fn => {
    try { fn(state[moduleName]) } catch (e) {
      // 单个订阅者报错不阻断其他订阅者
      console.error('[store] 订阅回调执行失败:', e)
    }
  })
}

/** 订阅模块变更,返回取消订阅函数 */
function subscribe(moduleName, fn) {
  assertModule(moduleName)
  listeners[moduleName].add(fn)
  return () => listeners[moduleName].delete(fn)
}

function assertModule(moduleName) {
  if (!(moduleName in state)) {
    throw new Error('[store] 未注册的模块: ' + moduleName)
  }
}

module.exports = { get, set, subscribe }
