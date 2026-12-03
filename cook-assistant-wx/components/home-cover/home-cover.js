/**
 * 首页封面组件:业务页面只持有文件 id,URL 拼装收敛在本组件内。
 * 两段式加载:先调文件元信息接口按真实宽高确定卡片比例(占位即真实比例,无跳变),
 * 再走 GET /file/{id}/download 下载图片填充空位;元信息不可得(未登录 / 网络失败 /
 * 非图片)时保持占位比例直接下载,由 bind:load 按真实宽高兜底修正。
 * 自适应规则(产品约定):卡片宽度固定为列宽(约手机屏宽一半),高度按原图
 * 高/宽比自适应,但钳制在 [MIN_RATIO, MAX_RATIO](即横拍 4:3 ~ 竖拍 3:4,
 * 一般手机拍照比例范围)内:区间内按原图比例展示,超出区间钳到端点。
 * 图片 mode 固定 aspectFill:等比放大填满容器、溢出部分居中裁剪——
 * 区间内的图无裁剪,区间外的极端图裁边不变形。
 * 占位:未取得宽高前按区间上限(竖拍 3:4)撑高,切换 fileId 时重置。
 * 定位:当前仅首页瀑布流使用,尚不构成通用图片组件;后续页面(如详情)复用时,
 * 再评估泛化命名与能力。
 * 注意:两个文件端点当前需登录,免登录策略随鉴权模块完善后生效,届时组件无需改动。
 */
const { fileInfo, fileDownloadUrl } = require('../../api/file')
const { clampRatio, toPercent } = require('../../utils/numberUtils')

// 容器高/宽比下限:对应横拍 4:3(padding-top 75%)
const MIN_RATIO = 3 / 4
// 容器高/宽比上限:对应竖拍 3:4(padding-top 133.33%)
const MAX_RATIO = 4 / 3
// 占位比例(未取得真实宽高前):取区间上限,即竖拍 3:4(产品拍板)
const PLACEHOLDER_RATIO = MAX_RATIO

Component({
  properties: {
    fileId: { type: null, value: null },
    mode: { type: String, value: 'aspectFill' }
  },
  data: {
    src: '',
    ratioPercent: toPercent(PLACEHOLDER_RATIO)
  },
  observers: {
    fileId(val) {
      // 记录当前 fileId 供异步回调比对:快速切换时丢弃过期响应,避免旧图旧比例串位
      this._fileId = val
      this.setData({ src: '', ratioPercent: toPercent(PLACEHOLDER_RATIO) })
      if (!val) return
      fileInfo(val)
        .then((info) => {
          if (val !== this._fileId) return
          const patch = { src: fileDownloadUrl(val) }
          const { width, height } = info || {}
          if (width > 0 && height > 0) {
            patch.ratioPercent = toPercent(clampRatio(height, width, MIN_RATIO, MAX_RATIO))
          }
          this.setData(patch)
        })
        .catch(() => {
          if (val !== this._fileId) return
          this.setData({ src: fileDownloadUrl(val) })
        })
    }
  },
  methods: {
    /**
     * 图片加载完成:按原图高/宽比修正容器比例(bind:load 的 detail 携带原图 width/height);
     * 作为元信息缺失时的兜底路径,比例超出 [MIN_RATIO, MAX_RATIO] 时钳到端点
     */
    onLoadEvent(e) {
      const { width, height } = e.detail || {}
      if (width > 0 && height > 0) {
        this.setData({ ratioPercent: toPercent(clampRatio(height, width, MIN_RATIO, MAX_RATIO)) })
      }
      this.triggerEvent('load')
    },
    onErrorEvent(e) {
      this.triggerEvent('error', e.detail)
    }
  }
})
