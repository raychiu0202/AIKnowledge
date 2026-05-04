import { test, expect, Page } from '@playwright/test'

test.describe('登录功能测试', () => {
  let page: Page

  test.beforeEach(async ({ browser }) => {
    page = await browser.newPage()
  })

  test.afterEach(async () => {
    await page.close()
  })

  test('应该能够打开登录页面', async () => {
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    // 检查页面标题
    const title = await page.title()
    expect(title).toContain('登录')

    // 截图
    await page.screenshot({ path: 'tests/screenshots/login-page.png' })
  })

  test('应该能够看到用户名和密码输入框', async () => {
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    // 检查用户名输入框
    const usernameInput = page.locator('input[placeholder*="账号"]')
    await expect(usernameInput).toBeVisible()

    // 检查密码输入框
    const passwordInput = page.locator('input[type="password"]')
    await expect(passwordInput).toBeVisible()

    // 截图
    await page.screenshot({ path: 'tests/screenshots/login-form.png' })
  })

  test('应该能够点击登录按钮', async () => {
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    // 填写用户名
    await page.locator('input[placeholder*="账号"]').fill('admin')

    // 填写密码
    await page.locator('input[type="password"]').fill('admin123')

    // 截图
    await page.screenshot({ path: 'tests/screenshots/login-filled.png' })

    // 点击登录按钮
    const loginButton = page.locator('button:has-text("登录")').first()
    await loginButton.click()

    // 等待验证码弹出或登录完成
    await page.waitForTimeout(3000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/after-login-click.png' })
  })

  test('应该能够处理验证码弹出', async () => {
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    // 填写用户名
    await page.locator('input[placeholder*="账号"]').fill('admin')

    // 填写密码
    await page.locator('input[type="password"]').fill('admin123')

    // 点击登录按钮
    const loginButton = page.locator('button:has-text("登录")').first()
    await loginButton.click()

    // 等待可能的验证码弹出
    await page.waitForTimeout(5000)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/captcha-popup.png' })

    // 检查页面URL
    const currentUrl = page.url()
    console.log('当前URL:', currentUrl)

    // 如果有验证码，尝试找到它
    const captchaDialog = page.locator('.verify-img-panel, .verify-bar-area')
    const isCaptchaVisible = await captchaDialog.isVisible().catch(() => false)
    console.log('验证码对话框是否可见:', isCaptchaVisible)
  })

  test('应该能够成功登录', async () => {
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    // 填写用户名
    await page.locator('input[placeholder*="账号"]').fill('admin')

    // 填写密码
    await page.locator('input[type="password"]').fill('admin123')

    // 截图
    await page.screenshot({ path: 'tests/screenshots/before-final-login.png' })

    // 点击登录按钮
    const loginButton = page.locator('button:has-text("登录")').first()
    await loginButton.click()

    // 等待页面跳转（最长等待10秒）
    try {
      await page.waitForURL('**/', { timeout: 10000 })
    } catch (error) {
      console.log('登录可能失败或需要验证码')
      // 截图当前状态
      await page.screenshot({ path: 'tests/screenshots/login-timeout.png' })
      throw error
    }

    // 截图登录后状态
    await page.screenshot({ path: 'tests/screenshots/after-login.png' })

    // 检查是否跳转到首页
    const currentUrl = page.url()
    expect(currentUrl).toContain('localhost:84')
    expect(currentUrl).not.toContain('login')
  })
})

test.describe('文档管理功能测试', () => {
  let page: Page

  test.beforeEach(async ({ browser }) => {
    page = await browser.newPage()
  })

  test.afterEach(async () => {
    await page.close()
  })

  test('应该能够访问文档列表页面', async () => {
    // 先登录
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    await page.locator('input[placeholder*="账号"]').fill('admin')
    await page.locator('input[type="password"]').fill('admin123')

    const loginButton = page.locator('button:has-text("登录")').first()
    await loginButton.click()

    // 等待登录完成或验证码
    await page.waitForTimeout(5000)

    // 尝试直接访问文档列表
    await page.goto('http://localhost:84/#/document/list')
    await page.waitForLoadState('networkidle')

    // 截图
    await page.screenshot({ path: 'tests/screenshots/document-list-page.png' })

    // 检查页面是否加载
    const currentUrl = page.url()
    console.log('文档列表页面URL:', currentUrl)
    expect(currentUrl).toContain('document/list')
  })

  test('应该能够访问文档上传页面', async () => {
    // 尝试直接访问文档上传
    await page.goto('http://localhost:84/#/document/upload')
    await page.waitForLoadState('networkidle')

    // 截图
    await page.screenshot({ path: 'tests/screenshots/document-upload-page.png' })

    // 检查页面是否加载
    const currentUrl = page.url()
    console.log('文档上传页面URL:', currentUrl)
    expect(currentUrl).toContain('document/upload')

    // 检查是否有上传表单元素
    const uploadArea = page.locator('.el-upload-dragger, .upload-demo')
    const isUploadVisible = await uploadArea.isVisible().catch(() => false)
    console.log('上传区域是否可见:', isUploadVisible)

    // 检查页面内容
    const pageContent = await page.content()
    console.log('页面内容长度:', pageContent.length)

    // 检查是否有错误信息
    const hasError = pageContent.includes('错误') || pageContent.includes('Error') || pageContent.includes('404')
    console.log('页面是否包含错误:', hasError)
  })

  test('应该能够看到文档管理菜单', async () => {
    // 先登录
    await page.goto('http://localhost:84/#/login')
    await page.waitForLoadState('networkidle')

    await page.locator('input[placeholder*="账号"]').fill('admin')
    await page.locator('input[type="password"]').fill('admin123')

    const loginButton = page.locator('button:has-text("登录")').first()
    await loginButton.click()

    // 等待可能的验证码
    await page.waitForTimeout(5000)

    // 尝试等待页面跳转
    await page.waitForTimeout(3000)

    // 检查侧边栏菜单
    const menuItems = page.locator('.el-menu-item, .sidebar-menu-item')
    const menuCount = await menuItems.count()
    console.log('菜单项数量:', menuCount)

    // 截图
    await page.screenshot({ path: 'tests/screenshots/menu-items.png' })

    // 查找文档相关菜单
    const documentMenu = page.locator('text=/文档/i')
    const hasDocumentMenu = await documentMenu.count() > 0
    console.log('是否有文档菜单:', hasDocumentMenu)

    // 截图完整菜单
    await page.screenshot({ path: 'tests/screenshots/full-menu.png' })
  })
})
