/**
 * 环境配置:按小程序版本(开发版/体验版/正式版)自动切换 baseUrl
 *
 * envVersion 取值( wx.getAccountInfoSync().miniProgram.envVersion ):
 * - develop:开发版(开发者工具/真机预览)
 * - trial:  体验版
 * - release:正式版
 *
 * 本机覆盖:真机调试的后端地址每人不同(本机局域网 IP),不入版本库——
 * 从 env.local.example.js 复制一份 env.local.js 到本目录后修改即可;
 * 未配置时 develop 回退 localhost(仅开发者工具可用)。
 *
 * 真机调试注意:手机与电脑需同一 Wi-Fi,开发者工具需勾选
 * 「不校验合法域名」;体验版/正式版必须是 https + 已备案域名,
 * 且配置到小程序后台 request 合法域名里。
 */
// env.local.js 不入库但不可缺位(require 不存在模块在构建期报错),新人从模板复制
const localEnv = require('./env.local.js')

const BASE_URL_MAP = {
  develop: (localEnv && localEnv.developBaseUrl) || 'http://localhost:8080',
  trial: 'https://dev-api.example.com',   // TODO 体验版后端域名(待部署后填写)
  release: 'https://api.example.com'      // TODO 正式版后端域名(待部署后填写)
}

/** 当前环境 baseUrl(取不到 envVersion 时按 develop 处理,保底可开发) */
function getBaseUrl() {
  let envVersion = 'develop'
  try {
    const info = wx.getAccountInfoSync()
    envVersion = (info && info.miniProgram && info.miniProgram.envVersion) || 'develop'
  } catch (e) {
    // 旧基础库无此 API,按开发环境处理
  }
  return BASE_URL_MAP[envVersion] || BASE_URL_MAP.develop
}

module.exports = { getBaseUrl, BASE_URL_MAP }
