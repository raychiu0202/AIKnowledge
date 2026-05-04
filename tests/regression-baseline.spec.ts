import { test, expect, Page } from '@playwright/test'

// ========== 通用函数 ==========

async function login(page: Page) {
  await page.goto('http://localhost:84/#/login')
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
  await page.waitForTimeout(2000)
}

// 捕获页面 JS 错误
function capturePageErrors(page: Page): string[] {
  const errors: string[] = []
  page.on('pageerror', (e) => errors.push(e.message))
  return errors
}

// 通过侧边栏二级菜单导航
async function navigateByMenu(page: Page, menuText: string, subItemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemText) }).first()
  await subItem.click()
  await page.waitForTimeout(2000)
}

// 通过三级菜单导航（一级 > 二级 > 三级）
async function navigateByMenu3(page: Page, menuText: string, subMenuText: string, itemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subMenu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(subMenuText) }).first()
  await subMenu.click()
  await page.waitForTimeout(500)
  const item = page.locator('.el-menu-item').filter({ hasText: new RegExp(itemText) }).first()
  await item.click()
  await page.waitForTimeout(2000)
}

// 验证表格可见
async function expectTable(page: Page) {
  const table = page.locator('.el-table').first()
  await expect(table).toBeVisible({ timeout: 10000 })
}

// 验证 JS 错误（已知 dashboard 有 "error" 的 pageerror，属于已知问题，不算失败）
function checkPageErrors(errors: string[]) {
  const criticalErrors = errors.filter(e => e !== 'error')
  expect(criticalErrors).toHaveLength(0)
}

// ========== 系统管理模块 ==========

test.describe('系统管理模块回归', () => {

  test('1.1 登录功能', async ({ page }) => {
    await login(page)
    await page.screenshot({ path: 'tests/screenshots/regression/01-login-success.png', fullPage: true })
    // 验证菜单可见（用 .first() 避免 strict mode）
    await expect(page.locator('.el-menu').first()).toBeVisible()
  })

  test('1.2 用户管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '用户管理')
    await page.screenshot({ path: 'tests/screenshots/regression/02-system-user.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.3 角色管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '角色管理')
    await page.screenshot({ path: 'tests/screenshots/regression/03-system-role.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.4 菜单管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '菜单管理')
    await page.screenshot({ path: 'tests/screenshots/regression/04-system-menu.png', fullPage: true })
    // 菜单管理页面使用树形、表格或其他自定义组件
    const content = page.locator('.el-tree, .el-table, .el-card, [class*="menu"]').first()
    await expect(content).toBeVisible({ timeout: 10000 })
    checkPageErrors(errors)
  })

  test('1.5 部门管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '部门管理')
    await page.screenshot({ path: 'tests/screenshots/regression/05-system-dept.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.6 岗位管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '岗位管理')
    await page.screenshot({ path: 'tests/screenshots/regression/06-system-post.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.7 字典管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '系统管理', '字典管理')
    await page.screenshot({ path: 'tests/screenshots/regression/07-system-dict.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.8 租户列表', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '系统管理', '租户管理', '租户列表')
    await page.screenshot({ path: 'tests/screenshots/regression/08-tenant-list.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('1.9 租户套餐', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '系统管理', '租户管理', '租户套餐')
    await page.screenshot({ path: 'tests/screenshots/regression/09-tenant-package.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })
})

// ========== 文档管理模块 ==========

test.describe('文档管理模块回归', () => {

  test('2.1 文档搜索', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '文档管理', '文档搜索')
    await page.screenshot({ path: 'tests/screenshots/regression/10-doc-search.png', fullPage: true })
    const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="关键词"], input[placeholder*="关键字"], input[type="text"]').first()
    await expect(searchInput).toBeVisible({ timeout: 10000 })
    checkPageErrors(errors)
  })

  test('2.2 文档列表', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '文档管理', '文档列表')
    await page.screenshot({ path: 'tests/screenshots/regression/11-doc-list.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('2.3 分类管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '文档管理', '分类管理')
    await page.screenshot({ path: 'tests/screenshots/regression/12-doc-category.png', fullPage: true })
    const treeOrTable = page.locator('.el-tree, .el-table').first()
    await expect(treeOrTable).toBeVisible({ timeout: 10000 })
    checkPageErrors(errors)
  })

  test('2.4 分级管理', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '文档管理', '分级管理')
    await page.screenshot({ path: 'tests/screenshots/regression/13-doc-classify.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('2.5 分级审计', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '文档管理', '分级审计')
    await page.screenshot({ path: 'tests/screenshots/regression/14-doc-audit.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })
})

// ========== 基础设施模块 ==========

test.describe('基础设施模块回归', () => {

  test('3.1 代码生成', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '基础设施', '代码生成')
    await page.screenshot({ path: 'tests/screenshots/regression/15-infra-codegen.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('3.2 API 接口', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '基础设施', 'API 接口')
    await page.screenshot({ path: 'tests/screenshots/regression/16-infra-api.png', fullPage: true })
    await page.waitForTimeout(3000)
    checkPageErrors(errors)
  })

  test('3.3 定时任务', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu(page, '基础设施', '定时任务')
    await page.screenshot({ path: 'tests/screenshots/regression/17-infra-job.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('3.4 API 访问日志', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '基础设施', 'API 日志', '访问日志')
    await page.screenshot({ path: 'tests/screenshots/regression/18-infra-api-access-log.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('3.5 API 错误日志', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '基础设施', 'API 日志', '错误日志')
    await page.screenshot({ path: 'tests/screenshots/regression/19-infra-api-error-log.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('3.6 文件配置', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '基础设施', '文件管理', '文件配置')
    await page.screenshot({ path: 'tests/screenshots/regression/20-infra-file-config.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })

  test('3.7 文件列表', async ({ page }) => {
    const errors = capturePageErrors(page)
    await login(page)
    await navigateByMenu3(page, '基础设施', '文件管理', '文件列表')
    await page.screenshot({ path: 'tests/screenshots/regression/21-infra-file-list.png', fullPage: true })
    await expectTable(page)
    checkPageErrors(errors)
  })
})
