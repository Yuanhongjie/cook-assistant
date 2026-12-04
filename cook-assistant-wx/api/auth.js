/**
 * 认证相关接口(路径为占位,待后端定稿):
 * - 登录:调整后应只返回 token
 * - 用户信息:后端从 token 解析 id 返回资料
 *
 * 注意:登录接口走 request 封装没有问题(/auth/** 在后端白名单,无需 token,
 * buildHeader 里没 token 就不带 Authorization,不会形成依赖死结)。
 */
const { post, get } = require('./request')

/** 微信登录:code 换 token(调整后 data 应为纯 token) */
function login(code) {
  return post('/auth/login', { code }, { silent: true })
}

/** 拉取当前用户身份信息(token 由 request 封装自动携带) */
function getUserIdentityInfo() {
  return get('/user/info', null, { silent: true })
}

/** 拉取可切换身份列表(点击"身份切换"入口时调用) */
function getUserIdentityList() {
  return get('/user/identities', null, { silent: true })
}

/** 切换身份:重签 token(data 只含 token,与登录一致);失败自动 toast,无需 silent */
function switchIdentity(targetIdentityId) {
  return post('/user/identities/switch', { targetIdentityId })
}

module.exports = { login, getUserIdentityInfo, getUserIdentityList, switchIdentity }
