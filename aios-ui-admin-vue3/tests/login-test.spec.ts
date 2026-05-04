import { test, expect } from '@playwright/test'

test.describe('登录页面测试', () => {
  test('访问登录页面并检查验证码', async ({ page }) => {
    console.log('开始测试登录页面...')

    // 访问登录页面
    await page.goto('http://localhost:84')

    // 等待页面加载
    await page.waitForLoadState('networkidle', { timeout: 10000 })

    console.log('页面已加载')

    // 检查页面标题
    const title = await page.title()
    console.log('页面标题:', title)
    expect(title).toContain('AIOS管理系统')

    // 检查登录表单是否存在
    const loginForm = page.locator('.login-form')
    await expect(loginForm).toBeVisible()
    console.log('登录表单可见')

    // 检查租户输入框（如果启用了租户）
    const tenantInput = page.locator('input[placeholder*="租户"]')
    if (await tenantInput.isVisible()) {
      console.log('租户输入框可见')
      await tenantInput.fill('芋道源码')
    } else {
      console.log('租户输入框不可见（可能未启用）')
    }

    // 检查用户名输入框
    const usernameInput = page.locator('input[placeholder*="用户名"]')
    await expect(usernameInput).toBeVisible()
    await usernameInput.fill('admin')
    console.log('已输入用户名: admin')

    // 检查密码输入框
    const passwordInput = page.locator('input[type="password"]')
    await expect(passwordInput).toBeVisible()
    await passwordInput.fill('admin123')
    console.log('已输入密码: admin123')

    // 检查登录按钮
    const loginButton = page.locator('button:has-text("登录")').first()
    await expect(loginButton).toBeVisible()

    // 截图保存当前状态
    await page.screenshot({ path: 'screenshots/login-before-click.png', fullPage: true })
    console.log('已保存截图: login-before-click.png')

    // 点击登录按钮
    console.log('点击登录按钮...')
    await loginButton.click()

    // 等待一段时间，看看是否出现验证码
    await page.waitForTimeout(3000)

    // 截图保存点击后的状态
    await page.screenshot({ path: 'screenshots/login-after-click.png', fullPage: true })
    console.log('已保存截图: login-after-click.png')

    // 检查是否有验证码组件出现
    const captchaElement = page.locator('.verify-bar-area, .verify-img-panel, .verify-slide, .verify-move-block')
    const hasCaptcha = await captchaElement.isVisible({ timeout: 5000 })

    console.log('验证码元素是否存在:', hasCaptcha)

    if (hasCaptcha) {
      console.log('✅ 验证码组件已显示')
      // 截图验证码状态
      await page.screenshot({ path: 'screenshots/captcha-visible.png', fullPage: true })
    } else {
      console.log('❌ 验证码组件未显示')
    }

    // 检查页面控制台错误
    const pageErrors: string[] = []
    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        console.error('页面错误:', msg.text())
        pageErrors.push(msg.text())
      }
    })

    // 等待更长时间观察页面状态
    await page.waitForTimeout(2000)

    // 最终截图
    await page.screenshot({ path: 'screenshots/final-state.png', fullPage: true })
    console.log('已保存最终状态截图')

    // 报告发现的错误
    if (pageErrors.length > 0) {
      console.error('发现页面错误:', pageErrors)
    } else {
      console.log('未发现明显的页面错误')
    }
  })

  test('检查验证码组件详细信息', async ({ page }) => {
    console.log('开始测试验证码组件...')

    // 访问登录页面
    await page.goto('http://localhost:84')
    await page.waitForLoadState('networkidle', { timeout: 10000 })

    // 等待页面完全加载
    await page.waitForTimeout(2000)

    // 检查验证码相关元素
    const verifyComponents = {
      verifyBarArea: page.locator('.verify-bar-area'),
      verifyImgPanel: page.locator('.verify-img-panel'),
      verifyMoveBlock: page.locator('.verify-move-block'),
      verifyLeftBar: page.locator('.verify-left-bar')
    }

    console.log('检查验证码组件状态...')

    // 检查各个验证码组件
    for (const [name, locator] of Object.entries(verifyComponents)) {
      const isVisible = await locator.isVisible({ timeout: 2000 }).catch(() => false)
      console.log(`${name}: ${isVisible ? '✅ 可见' : '❌ 不可见'}`)
    }

    // 截图验证码区域
    const verifyArea = page.locator('.verify-bar-area, .verify-img-panel')
    if (await verifyArea.isVisible()) {
      await verifyArea.screenshot({ path: 'screenshots/verify-area.png' })
      console.log('已保存验证码区域截图')
    }

    // 检查页面错误
    const errors: string[] = []
    page.on('console', msg => {
      if (msg.type() === 'error') {
        errors.push(msg.text())
        console.error('页面错误:', msg.text())
      }
    })

    // 等待收集错误信息
    await page.waitForTimeout(3000)

    if (errors.length > 0) {
      console.error('发现的页面错误:', errors)
    } else {
      console.log('✅ 页面未发现错误')
    }
  })
})