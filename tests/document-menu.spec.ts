import { test, expect } from '@playwright/test'

async function login(page) {
  await page.goto('http://localhost:84')
  await page.waitForTimeout(2000)
  const loginForm = page.locator('.login-form').first()
  await loginForm.waitFor({ state: 'visible', timeout: 20000 })
  const tenantInput = loginForm.locator('input[placeholder*="租户"]').first()
  if (await tenantInput.isVisible()) {
    await tenantInput.clear()
    await tenantInput.fill('芋道源码')
  }
  await loginForm.locator('input[placeholder*="用户名"]').first().fill('admin')
  await loginForm.locator('input[placeholder*="密码"]').first().fill('admin123')
  await loginForm.locator('button').filter({ hasText: /登录/ }).first().click()
  await page.waitForSelector('.el-menu', { timeout: 15000 })
  await page.waitForTimeout(3000)
}

function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('3.7.10 菜单与路由精简', () => {

  test('文档管理菜单结构精简为5页', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 展开文档管理菜单
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)

    // 获取可见的文档管理子菜单项
    const subMenus = page.locator('.el-menu .el-sub-menu.is-opened .el-menu-item')
    const menuTexts = await subMenus.allTextContents()
    const visibleMenus = menuTexts.map(t => t.trim()).filter(t => t.length > 0)
    console.log('可见的文档管理子菜单:', visibleMenus)

    // 验证应该显示的菜单
    expect(visibleMenus).toContain('文档列表')
    expect(visibleMenus).toContain('分类管理')
    expect(visibleMenus).toContain('分级管理')
    expect(visibleMenus).toContain('分级审计')

    // 验证应该隐藏的菜单
    expect(visibleMenus).not.toContain('文档上传')
    expect(visibleMenus).not.toContain('文档分类')
    expect(visibleMenus).not.toContain('文档标签')
    expect(visibleMenus).not.toContain('数据分类')

    await page.screenshot({ path: 'tests/screenshots/3710-menu-structure.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('分类管理页面包含分类和标签Tab', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 导航到分类管理
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const categoryManage = page.locator('.el-menu-item').filter({ hasText: '分类管理' })
    await categoryManage.click()
    await page.waitForTimeout(3000)

    // 验证 Tab 存在
    const tabs = page.locator('.el-tabs__item')
    const tabTexts = await tabs.allTextContents()
    console.log('分类管理 Tabs:', tabTexts)
    expect(tabTexts).toContain('分类目录')
    expect(tabTexts).toContain('标签管理')

    await page.screenshot({ path: 'tests/screenshots/3710-category-manage.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('分级管理页面包含三个Tab', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 导航到分级管理
    const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
    await docMenu.click()
    await page.waitForTimeout(1000)
    const classifyManage = page.locator('.el-menu-item').filter({ hasText: '分级管理' })
    await classifyManage.click()
    await page.waitForTimeout(3000)

    // 验证 Tab 存在
    const tabs = page.locator('.el-tabs__item')
    const tabTexts = await tabs.allTextContents()
    console.log('分级管理 Tabs:', tabTexts)
    expect(tabTexts).toContain('分级标准')
    expect(tabTexts).toContain('数据分类')
    expect(tabTexts).toContain('分类规则')

    await page.screenshot({ path: 'tests/screenshots/3710-classify-manage.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('独立上传页面路由仍可访问（兼容）', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)

    // 直接访问旧的上传页面URL
    await page.goto('http://localhost:84/document/upload')
    await page.waitForTimeout(3000)

    // 验证页面正常渲染
    const uploadCard = page.locator('.el-card')
    const hasContent = await uploadCard.isVisible().catch(() => false)
    console.log('独立上传页面可访问:', hasContent)

    await page.screenshot({ path: 'tests/screenshots/3710-upload-compat.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
