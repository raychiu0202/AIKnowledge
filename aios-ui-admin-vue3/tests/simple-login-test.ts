import { test, expect } from '@playwright/test'

test.describe('简单登录页面检查', () => {
  test('检查登录页面和验证码状态', async ({ page, context }) => {
    console.log('🚀 开始访问登录页面...')

    // 访问登录页面
    await page.goto('http://localhost:84/login')

    console.log('📄 页面已加载')

    // 等待页面完全加载
    await page.waitForLoadState('networkidle', { timeout: 10000 })

    // 等待页面稳定
    await page.waitForTimeout(2000)

    console.log('🔍 检查页面元素...')

    // 检查页面标题
    const title = await page.title()
    console.log('页面标题:', title)
    expect(title).toContain('AIOS')

    // 检查是否有登录表单
    const hasLoginForm = await page.locator('form').isVisible({ timeout: 5000 })
    console.log('登录表单存在:', hasLoginForm)

    if (hasLoginForm) {
      console.log('✅ 登录表单可见')

      // 检查输入框
      const usernameInput = page.locator('input[type="text"]').first()
      const passwordInput = page.locator('input[type="password"]').first()
      const loginButton = page.locator('button[type="submit"]').first()

      console.log('用户名输入框:', await usernameInput.isVisible())
      console.log('密码输入框:', await passwordInput.isVisible())
      console.log('登录按钮:', await loginButton.isVisible())

      // 检查页面控制台错误
      const consoleErrors: string[] = []
      page.on('console', (msg) => {
        if (msg.type() === 'error') {
          const errorText = msg.text()
          console.error('❌ 控制台错误:', errorText)
          consoleErrors.push(errorText)
        }
      })

      // 等待收集错误信息
      await page.waitForTimeout(3000)

      // 最终截图
      await page.screenshot({ path: 'screenshots/simple-login-final.png', fullPage: true })
      console.log('📸 已保存最终状态截图')

      // 报告发现的错误
      if (consoleErrors.length > 0) {
        console.error('发现的页面错误:')
        consoleErrors.forEach((error, index) => {
          console.error(`${index + 1}. ${error}`)
        })
      } else {
        console.log('✅ 未发现明显的页面错误')
      }
    } else {
      console.log('❌ 未找到登录表单')
      // 截图当前页面状态
      await page.screenshot({ path: 'screenshots/no-login-form.png', fullPage: true })
    }
  })
})