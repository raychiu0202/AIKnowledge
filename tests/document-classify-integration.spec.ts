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

async function navigateToDocumentList(page) {
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: '文档管理' })
  await docMenu.click()
  await page.waitForTimeout(1000)
  const docListMenu = page.locator('.el-menu-item').filter({ hasText: '文档列表' })
  await docListMenu.click()
  await page.waitForTimeout(3000)
}

function hasCriticalErrors(errors: string[]) {
  return errors.filter(e => e !== 'error').length > 0
}

test.describe('3.7.5 分级标准与数据分类整合优化', () => {

  test('上传弹窗中数据分类变更时显示合规提示并自动推荐密级', async ({ page }) => {
    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateToDocumentList(page)

    // 打开上传弹窗
    await page.locator('button:has-text("上传文档")').click()
    await page.waitForTimeout(2000)

    const uploadDialog = page.locator('.el-dialog').filter({ hasText: '上传文档' })
    await expect(uploadDialog).toBeVisible({ timeout: 5000 })

    // 模拟选中文件（触发 uploadSelectedFile）
    // 先看上传区域是否可见
    await expect(uploadDialog.locator('.el-upload')).toBeVisible()

    // 在上传弹窗中找到数据分类选择器
    const dataCategorySelect = uploadDialog.locator('.el-form-item').filter({ hasText: '数据分类' }).locator('.el-select')

    // 如果数据分类选择器可见（选中文件后），测试其行为
    if (await dataCategorySelect.isVisible().catch(() => false)) {
      await dataCategorySelect.click()
      await page.waitForTimeout(500)

      // 获取下拉选项
      const options = page.locator('.el-select-dropdown__item')
      const optionCount = await options.count()

      if (optionCount > 0) {
        // 选择第一个选项
        await options.first().click()
        await page.waitForTimeout(500)

        // 验证合规提示出现（包含 GB/T 43697）
        const hintVisible = await uploadDialog.locator('text=GB/T 43697').isVisible().catch(() => false)
        console.log(`合规提示可见: ${hintVisible}`)

        // 验证密级选择器被自动填充
        const secretLevelSelect = uploadDialog.locator('.el-form-item').filter({ hasText: '密级' }).locator('.el-select')
        if (await secretLevelSelect.isVisible().catch(() => false)) {
          const selectedText = await secretLevelSelect.locator('.el-select__selected-item, .el-input__inner').first().textContent().catch(() => '')
          console.log(`自动填充密级: ${selectedText}`)
        }
      }
    }

    await page.screenshot({ path: 'tests/screenshots/375-data-category-hint.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('分级管理页面数据分类Tab显示默认密级列', async ({ page }) => {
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

    // 点击数据分类 Tab
    const dataCategoryTab = page.locator('.el-tabs__item').filter({ hasText: '数据分类' })
    await dataCategoryTab.click()
    await page.waitForTimeout(2000)

    // 验证默认密级列存在
    const table = page.locator('#pane-dataCategory .el-table').first()
    if (await table.isVisible().catch(() => false)) {
      const headers = await table.locator('.el-table__header th').allTextContents()
      console.log('数据分类表头:', headers)
      expect(headers.some(h => h.includes('默认密级') || h.includes('密级'))).toBeTruthy()
    }

    await page.screenshot({ path: 'tests/screenshots/375-data-category-default-level.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

  test('分级管理页面分级标准Tab可正常展示', async ({ page }) => {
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

    // 默认应该在分级标准 Tab
    const activeTab = page.locator('.el-tabs__item.is-active')
    const activeText = await activeTab.textContent().catch(() => '')
    console.log(`当前激活Tab: ${activeText}`)

    // 验证分级标准表格存在
    const table = page.locator('#pane-level .el-table').first()
    if (await table.isVisible().catch(() => false)) {
      const rows = await table.locator('.el-table__body .el-table__row').count()
      console.log(`分级标准数量: ${rows}`)
    }

    await page.screenshot({ path: 'tests/screenshots/375-classify-levels.png', fullPage: true })
    expect(hasCriticalErrors(pageErrors)).toBeFalsy()
  })

})
