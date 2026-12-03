// 我的:静态版,数据写死,无交互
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

  // 点菜谱行进详情(与首页卡片同一跳转方式)
  goDetail(e) {
    wx.navigateTo({
      url: '/pages/recipe-detail/recipe-detail?recipeId=' + e.currentTarget.dataset.id
    })
  }
})
