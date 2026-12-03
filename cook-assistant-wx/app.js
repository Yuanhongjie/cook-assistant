// app.js
const { ensureLoggedIn } = require('./service/login')

App({
  // 启动静默登录:code 换 token → 拉用户信息 → 写入 store(接口为占位,详见 service/login.js)
  onLaunch() {
    ensureLoggedIn().catch(() => {
      // 静默失败不打扰用户;后续接口 401 由 request.js 重登重放兜底
    })
  }
})
