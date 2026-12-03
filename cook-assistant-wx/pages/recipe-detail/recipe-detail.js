// 菜谱详情:静态版,数据写死;onLoad 接收列表页传的 recipeId,接口接入后据此取真数据
Page({
  data: {
    cover: 'linear-gradient(135deg, #ffb347 0%, #ffcc33 100%)',
    title: '番茄炖牛腩',
    summary: '酸甜浓郁,牛腩炖到筷子一戳就烂,配米饭一绝。',
    serving: 4,
    minutes: 95,
    difficulty: '中等',
    tags: ['家常菜', '下饭菜', '炖菜'],
    ingredients: [
      { type: '主料', items: ['牛腩 500g', '番茄 3个'] },
      { type: '辅料', items: ['洋葱 半个', '姜 3片', '葱 2根'] },
      { type: '调料', items: ['生抽 2勺', '料酒 1勺', '冰糖 5颗', '盐 适量'] }
    ],
    steps: [
      { no: 1, text: '牛腩切块冷水下锅,加料酒焯水,撇去浮沫捞出。', minutes: 10 },
      { no: 2, text: '番茄去皮切块,洋葱切丝,姜切片备用。', minutes: 5 },
      { no: 3, text: '热锅少油,下洋葱姜炒香,加番茄炒出汁。', minutes: 8 },
      { no: 4, text: '下牛腩翻炒,加热水没过,大火烧开转小火炖 60 分钟。', minutes: 60 },
      { no: 5, text: '加盐和冰糖调味,大火收汁即可。', minutes: 12 }
    ]
  },

  // 接收列表页传参;接口接入后据此调 recipeDetail(recipeId) 取真数据
  onLoad(options) {
    this.recipeId = options.recipeId
  }
})
