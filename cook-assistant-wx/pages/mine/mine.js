// 我的:昵称取激活身份(store/user 缓存,登录编排拉到后自动同步),其余数据仍为静态占位
const store = require('../../store/index')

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
    menu: [
      { id: 1, icon: '📖', name: '我的菜谱' },
      { id: 2, icon: '🛒', name: '采购清单' },
      { id: 3, icon: '⚙️', name: '设置' }
    ]
  },

  onLoad() {
    // 冷启动时 userInfo 可能已从 storage 播种进 store;还没拉到则靠订阅兜底
    this.applyUserInfo(store.get('user').userInfo)
    this.offUserInfo = store.subscribe('user', state => this.applyUserInfo(state.userInfo))
  },

  onUnload() {
    if (this.offUserInfo) this.offUserInfo()
  },

  /** 应用用户信息:昵称取激活身份;无缓存(未登录/静默失败)时保持占位 */
  applyUserInfo(userInfo) {
    const nickname = userInfo && userInfo.activeIdentity && userInfo.activeIdentity.nickname
    if (nickname) this.setData({ nickname })
  },

  // 点菜谱行进详情(与首页卡片同一跳转方式)
  goDetail(e) {
    wx.navigateTo({
      url: '/pages/recipe-detail/recipe-detail?recipeId=' + e.currentTarget.dataset.id
    })
  }
})
