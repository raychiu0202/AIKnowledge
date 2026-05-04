import { test, expect } from '@playwright/test'

test.describe('实际登录测试', () => {
  test('执行登录操作', async ({ page }) => {
    console.log('🚀 开始实际登录测试...')

    // 访问登录页面
    await page.goto('http://localhost:84/login')

    // 等待页面加载
    await page.waitForLoadState('networkidle', { timeout: 10000 })
    await page.waitForTimeout(2000)

    console.log('📄 页面已加载:', page.url())

    // 填写登录信息
    const tenantInput = page.locator('input[placeholder*="租户"]')
    const usernameInput = page.locator('input[placeholder*="用户名"]')
    const passwordInput = page.locator('input[type="password"]')

    console.log('📝 填写登录信息...')

    // 清空并填写租户
    await tenantInput.fill('')
    await tenantInput.fill('芋道源码')
    console.log('✅ 租户: 芋道源码')

    // 清空并填写用户名
    await usernameInput.fill('')
    await usernameInput.fill('admin')
    console.log('✅ 用户名: admin')

    // 清空并填写密码
    await passwordInput.fill('')
    await passwordInput.fill('admin123')
    console.log('✅ 密码: admin123')

    // 截图登录前状态
    await page.screenshot({ path: 'screenshots/before-login.png', fullPage: true })
    console.log('📸 已保存登录前截图')

    // 查找并点击登录按钮
    const loginButton = page.locator('button:has-text("登录")').first()
    console.log('🖱️ 点击登录按钮...')
    await loginButton.click()

    // 等待登录响应
    console.log('⏳ 等待登录响应...')

    // 监听控制台消息
    const consoleMessages: string[] = []
    page.on('console', (msg) => {
      const text = msg.text()
      consoleMessages.push(`[${msg.type()}] ${text}`)
      if (msg.type() === 'error') {
        console.error('❌ 页面错误:', text)
      } else if (msg.type() === 'warn') {
        console.warn('⚠️ 页面警告:', text)
      }
    })

    // 等待页面变化 - 登录成功后会跳转到首页
    await page.waitForTimeout(5000)

    // 检查当前URL
    const currentUrl = page.url()
    console.log('📍 当前URL:', currentUrl)

    // 截图登录后状态
    await page.screenshot({ path: 'screenshots/after-login.png', fullPage: true })
    console.log('📸 已保存登录后截图')

    // 检查是否登录成功
    if (currentUrl.includes('/index') || currentUrl.includes('/dashboard')) {
      console.log('✅ 登录成功！已跳转到首页/仪表板')

      // 检查页面内容
      const pageTitle = await page.title()
      console.log('📋 页面标题:', pageTitle)
    } else if (currentUrl.includes('/login')) {
      console.log('❌ 登录失败，仍在登录页面')

      // 查找错误消息
      const errorElements = page.locator('.el-message--error, .error-message, .login-error')
      if (await errorElements.first().isVisible({ timeout: 1000 }).catch(() => false)) {
        const errorText = await errorElements.first().textContent()
        console.log('🚨 错误消息:', errorText)
      }
    } else {
      console.log('⚠️ 未知状态，当前URL:', currentUrl)
    }

    // 报告控制台消息
    console.log('\n📊 控制台消息汇总:')
    consoleMessages.slice(-10).forEach(msg => console.log(msg))
  })
})