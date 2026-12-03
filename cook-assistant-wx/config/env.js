/**
 * 环境配置:按小程序版本(开发版/体验版/正式版)自动切换 baseUrl
 *
 * envVersion 取值( wx.getAccountInfoSync().miniProgram.envVersion ):
 * - develop:开发版(开发者工具/真机预览)
 * - trial:  体验版
 * - release:正式版
 *
 * 真机调试注意:develop 环境用局域网 IP 或 localhost + 开发者工具勾选
 * 「不校验合法域名」;体验版/正式版必须是 https + 已备案域名,
 * 且配置到小程序后台 request 合法域名里。
 */
const BASE_URL_MAP = {
  develop: 'http://localhost:8080',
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
