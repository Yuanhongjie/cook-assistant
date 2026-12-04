// 我的:昵称取激活身份(store/user 缓存,登录编排拉到后自动同步),其余数据仍为静态占位
const store = require('../../store/index')
const authApi = require('../../api/auth')
const authCache = require('../../store/auth')
const loginService = require('../../service/login')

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

  // 菜单点击分发:静态项暂无交互,身份切换项拉列表弹选择面板
  onMenuTap(e) {
    if (Number(e.currentTarget.dataset.id) !== IDENTITY_SWITCH_MENU.id) return
    this.goIdentitySwitch()
  },

  /** 身份切换:拉取身份列表弹面板选择,选中后调切换接口换 token */
  goIdentitySwitch() {
    authApi.getUserIdentityList().then(data => {
      // showActionSheet 最多 6 项,身份数量超过时后续需换成独立页面
      wx.showActionSheet({
        itemList: data.identities.map(it => it.nickname),
        success: res => {
          const picked = data.identities[res.tapIndex]
          if (picked.identityId === data.activeIdentityId) {
            wx.showToast({ title: '当前已在使用该身份', icon: 'none' })
            return
          }
          this.switchIdentity(picked)
        }
      })
    }).catch(() => {})
  },

  /**
   * 切换身份闭环:调切换接口拿新 token → 覆盖缓存 → 复用登录步骤 2 重拉身份信息
   * (新昵称与权限点随 store 订阅自动刷新页面;切换失败由请求封装自动 toast)
   */
  switchIdentity(picked) {
    authApi.switchIdentity(picked.identityId).then(data => {
      authCache.setToken(data.token)
      return loginService.fetchUserIdentityInfo()
    }).then(() => {
      wx.showToast({ title: '已切换到「' + picked.nickname + '」', icon: 'none' })
    }).catch(() => {})
  },

  // 点菜谱行进详情(与首页卡片同一跳转方式)
  goDetail(e) {
    wx.navigateTo({
      url: '/pages/recipe-detail/recipe-detail?recipeId=' + e.currentTarget.dataset.id
    })
  }
})
