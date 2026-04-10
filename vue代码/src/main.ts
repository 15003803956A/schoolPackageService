import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus, { ElMessage } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { useUserStore } from './stores/userStore'
import { STORAGE_KEYS } from './utils/storage'
import './style.css'

async function bootstrap() {
  const app = createApp(App)
  const pinia = createPinia()

  app.use(pinia)

  const userStore = useUserStore(pinia)
  await userStore.restoreSession()

  app.use(router)
  app.use(ElementPlus, { locale: zhCn })

  await router.isReady()
  app.mount('#app')

  window.addEventListener('storage', async (event) => {
    if (event.key !== STORAGE_KEYS.activeSessions) {
      return
    }

    if (!userStore.isAuthenticated || !userStore.hasSessionConflict()) {
      return
    }

    userStore.logoutLocal()

    ElMessage.warning('同一账号已在其他页面登录，当前页面已退出')

    if (router.currentRoute.value.name !== 'login') {
      await router.replace({
        name: 'login',
        query: {
          redirect: router.currentRoute.value.fullPath,
        },
      })
    }
  })

  window.addEventListener('pagehide', () => {
    userStore.releaseSessionOnPageLeave()
  })
}

void bootstrap()
