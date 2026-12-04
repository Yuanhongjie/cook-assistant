// 我的:昵称取激活身份(store/user 缓存,登录编排拉到后自动同步),其余数据仍为静态占位
const store = require('../../store/index')

/** 静态菜单项 */
const BASE_MENU = [
  { id: 1, icon: '📖', name: '我的菜谱' },
  { id: 2, icon: '🛒', name: '采购清单' },
  { id: 3, icon: '⚙️', name: '设置' }
]

/** 多身份用户额外显示的"身份切换"入口,插在"设置"前(入口显隐由 /user/info 的 isMultiIdentity 决定) */
const IDENTITY_SWITCH_MENU = { id: 4, icon: '🎭', name: '身份切换' }

Page({
  data: {
    nickname: '掌勺的',
    stats: [
      { label: '收藏', value: 12 },
      { label: '点单间', value: 2 },
      { label: '我的菜谱', value: 5 }
    ],
    myRecipes: [
      { id: 1, title: '番茄炖牛腩', status: '已发布', time: '2026-12-01' },
      { id: 2, title: '麻婆豆腐', status: '已发布', time: '2026-11-28' },
      { id: 3, title: '杨枝甘露', status: '草稿', time: '2026-11-25' }
    ],
    menu: BASE_MENU
  },

  // 页内私有状态(不参与渲染):是否已按多身份插入切换入口
  multiIdentity: false,

  onLoad() {
    // 冷启动时身份信息可能已从 storage 播种进 store;还没拉到则靠订阅兜底
    this.applyIdentityInfo(store.get('user').userIdentityInfo)
    this.offIdentityInfo = store.subscribe('user', state => this.applyIdentityInfo(state.userIdentityInfo))
  },

  onUnload() {
    if (this.offIdentityInfo) this.offIdentityInfo()
  },

  /** 应用身份信息:昵称取当前激活身份(GET /user/info,拍平结构);多身份用户在菜单插入"身份切换";无缓存时保持占位 */
  applyIdentityInfo(info) {
    if (!info) return
    const patch = {}
    if (info.nickname) patch.nickname = info.nickname
    const multi = !!info.isMultiIdentity
    if (multi !== this.multiIdentity) {
      this.multiIdentity = multi
      patch.menu = multi
        ? [BASE_MENU[0], BASE_MENU[1], IDENTITY_SWITCH_MENU, BASE_MENU[2]]
        : BASE_MENU
    }
    this.setData(patch)
  },

  // 点菜谱行进详情(与首页卡片同一跳转方式)
  goDetail(e) {
    wx.navigateTo({
      url: '/pages/recipe-detail/recipe-detail?recipeId=' + e.currentTarget.dataset.id
    })
  }
})
