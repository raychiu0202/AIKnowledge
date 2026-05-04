import { test, expect } from '@playwright/test'

test.describe('文档功能测试', () => {
  test('登录系统', async ({ page }) => {
    console.log('开始登录测试')
    await page.goto('http://localhost:84/#/login')
    await page.waitForTimeout(3000)

    console.log('当前URL:', page.url())
    console.log('页面标题:', await page.title())

    // 验证是否在登录页面
    expect(page.url()).toContain('/login')
  })

  test('访问文档上传页面', async ({ page }) => {
    console.log('开始文档上传页面测试')

    // 先导航到首页
    await page.goto('http://localhost:84')
    await page.waitForTimeout(3000)

    console.log('首页URL:', page.url())

    // 然后导航到文档上传页面
    await page.goto('http://localhost:84/#/document/upload')
    await page.waitForTimeout(3000)

    console.log('文档上传页面URL:', page.url())
    console.log('页面标题:', await page.title())

    // 验证URL是否包含document
    expect(page.url()).toContain('document')
  })
})
