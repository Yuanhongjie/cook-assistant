// 首页:已发布菜谱瀑布流,数据源 POST /recipe/page 分页加载(上拉翻页 + 下拉刷新)
const { pageRecipe } = require('../../api/recipe')
const { dictData } = require('../../api/dict')
const { flattenDictTree } = require('../../utils/dictUtils')

const PAGE_SIZE = 10

// 封面图未加载/加载失败时的渐变占位,按卡片序号轮换
const COVER_GRADIENTS = [
  'linear-gradient(135deg, #ffb347 0%, #ffcc33 100%)',
  'linear-gradient(135deg, #a8e063 0%, #56ab2f 100%)',
  'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  'linear-gradient(135deg, #f6d365 0%, #fda085 100%)',
  'linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%)'
]

Page({
  data: {
    left: [],
    right: [],
    total: 0,
    loading: false,
    finished: false,
    loadError: false,
    empty: false
  },

  // 页内私有状态(不参与渲染):页码 / 难度字典映射 / 已装载卡片数(左右列交替用)
  pageNum: 1,
  difficultyMap: {},
  cardCount: 0,

  onLoad() {
    // 先取难度字典(卡片角标需要 id→名称),再拉第一页;字典失败不影响列表本身
    this.loadDict()
      .then(() => this.reload())
      .catch(() => this.setData({ loadError: true, empty: true }))
  },

  /** 难度字典整树拉平成 id→名称映射 */
  loadDict() {
    return dictData({ type: 'difficulty' }).then((tree) => {
      this.difficultyMap = flattenDictTree(tree)
    })
  },

  /** 下拉刷新:回到第一页 */
  onPullDownRefresh() {
    this.reload().finally(() => wx.stopPullDownRefresh())
  },

  /** 上拉加载下一页 */
  onReachBottom() {
    if (this.data.loading || this.data.finished) return
    this.loadPage()
  },

  /** 空态/失败态的重新加载入口 */
  onRetryTap() {
    if (this.data.loading) return
    this.setData({ loadError: false, empty: false })
    this.loadDict()
      .then(() => this.reload())
      .catch(() => this.setData({ loadError: true }))
  },

  /** 重置后取第一页(首次进入 / 下拉刷新 / 重试) */
  reload() {
    this.pageNum = 1
    this.cardCount = 0
    this.setData({ left: [], right: [], total: 0, finished: false })
    return this.loadPage()
  },

  /** 请求一页并追加到瀑布流(失败已被 request 层 toast,这里只收敛视图状态) */
  loadPage() {
    this.setData({ loading: true })
    return pageRecipe({ pageNum: this.pageNum, pageSize: PAGE_SIZE })
      .then((page) => {
        const cards = (page.list || []).map((it, i) => this.toCard(it, this.cardCount + i))
        const left = this.data.left
        const right = this.data.right
        // 左右列交替分配,保持两列卡片数接近
        cards.forEach((card, i) => {
          const col = (this.cardCount + i) % 2 === 0 ? left : right
          col.push(card)
        })
        this.cardCount += cards.length
        this.pageNum += 1
        const loaded = left.length + right.length
        const finished = loaded >= page.total || cards.length < PAGE_SIZE
        this.setData({
          left,
          right,
          total: page.total,
          loading: false,
          finished,
          empty: loaded === 0
        })
      })
      .catch(() => {
        this.setData({ loading: false, loadError: this.cardCount === 0, empty: this.cardCount === 0 })
      })
  },

  /**
   * 接口出参 → 卡片视图模型
   * 封面只持文件 id,加载交给 home-cover 组件;首屏无真实图片时用渐变占位
   */
  toCard(it, index) {
    return {
      recipeId: it.recipeId,
      coverFileId: it.coverFileId,
      coverStyle: COVER_GRADIENTS[index % COVER_GRADIENTS.length],
      title: it.title,
      summary: it.summary,
      author: it.authorNickname,
      minutes: it.totalMinutes,
      difficulty: this.difficultyMap[it.difficultyId] || ''
    }
  },

  // 点卡片进详情(navigateTo 压栈,左上角自带返回)
  goDetail(e) {
    wx.navigateTo({
      url: '/pages/recipe-detail/recipe-detail?recipeId=' + e.currentTarget.dataset.id
    })
  }
})
