/**
 * 文件接口(对应后端文件模块):文件端点寻址与元信息查询
 */
const { get } = require('./request')
const { getBaseUrl } = require('../config/env')

/**
 * 文件下载地址:图片等二进制内容的直链,可直接作 <image> src
 * (download 是二进制端点,不套统一返回体,不走 request 层,只做寻址)
 * @param {number} fileId 文件 id
 * @returns {string} 完整下载 URL
 */
function fileDownloadUrl(fileId) {
  return `${getBaseUrl()}/file/${fileId}/download`
}

/**
 * 取文件元信息:图片含宽高(像素),用于组件在下载前确定展示比例
 * 静默模式:取不到元信息时组件按占位比例降级,不打扰用户
 * @param {number} fileId 文件 id
 * @returns {Promise<{fileId: number, width: number|null, height: number|null}>}
 */
function fileInfo(fileId) {
  return get(`/file/${fileId}/info`, null, { silent: true })
}

module.exports = { fileDownloadUrl, fileInfo }
