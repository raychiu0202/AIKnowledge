import { test, expect } from '@playwright/test'

test('知识图谱完整流程（单测试）', async ({ page, request }) => {
  test.setTimeout(180000)
  const errors: string[] = []
  page.on('pageerror', (e) => errors.push(e.message))

  const API = 'http://localhost:48080/admin-api'

  // ===== Part 1: API 验证 =====
  console.log('\n=== Part 1: API 验证 ===')
  const loginApiRes = await request.post(`${API}/system/auth/login`, {
    data: { username: 'admin', password: 'admin123' },
    headers: { 'tenant-id': '1', 'Content-Type': 'application/json' }
  })
  const token = (await loginApiRes.json())?.data?.accessToken
  const h = { 'Authorization': `Bearer ${token}`, 'tenant-id': '1', 'Content-Type': 'application/json' }

  // 统计
  const statsRes = await request.get(`${API}/graph/stats`, { headers: { ...h, 'Content-Type': undefined } })
  const stats = (await statsRes.json()).data
  console.log(`📊 ${stats.totalNodes} 节点, ${stats.totalEdges} 关系`)
  expect(stats.totalNodes).toBeGreaterThan(0)

  // ===== Part 2: 图谱创建流程 =====
  console.log('\n=== Part 2: 图谱创建 ===')
  const K = 'KG完整测试'

  // 创建节点
  for (const [type, id, name] of [
    ['DOCUMENT', 70001, `${K}-文档`],
    ['PERSON', 70001, `${K}-作者`],
    ['CATEGORY', 70001, `${K}-分类`]
  ]) {
    await request.post(`${API}/graph/node`, {
      headers: h, data: { entityType: type, entityId: id, name, properties: '{}' }
    })
  }
  // 创建关系
  await request.post(`${API}/graph/relation`, {
    headers: h,
    data: { fromEntityType: 'PERSON', fromEntityId: 70001, toEntityType: 'DOCUMENT', toEntityId: 70001, relationType: 'AUTHORED', weight: 1.0 }
  })
  await request.post(`${API}/graph/relation`, {
    headers: h,
    data: { fromEntityType: 'DOCUMENT', fromEntityId: 70001, toEntityType: 'CATEGORY', toEntityId: 70001, relationType: 'CLASSIFIED', weight: 1.0 }
  })
  console.log('✅ 3节点 + 2关系创建完成')

  // 搜索验证
  const searchRes = await request.post(`${API}/graph/search`, {
    headers: h, data: { keyword: K, limit: 10 }
  })
  const searchResults = (await searchRes.json()).data
  console.log(`🔍 搜索"${K}": ${searchResults.length} 结果`)
  expect(searchResults.length).toBeGreaterThanOrEqual(3)

  // ===== Part 3: 前端验证 =====
  console.log('\n=== Part 3: 前端验证 ===')

  // 登录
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
  await page.locator('button').filter({ hasText: /登录/ }).first().click()
  await page.waitForSelector('.el-menu', { timeout: 15000 })
  await page.waitForTimeout(5000)
  console.log('✅ 登录成功')

  // 导航到搜索页
  const docMenu = page.locator('.el-sub-menu__title').filter({ hasText: /文档管理/ })
  await docMenu.click()
  await page.waitForTimeout(2000)
  const searchMenu = page.locator('.el-menu-item').filter({ hasText: /智能搜索/ })
  await searchMenu.click()
  await page.waitForTimeout(3000)

  const searchInput = page.locator('input[placeholder*="问题"]').first()
  await searchInput.waitFor({ state: 'visible', timeout: 15000 })
  console.log('✅ 搜索页加载成功')

  // 搜索（用 Enter 提交，避免按钮被遮挡）
  await searchInput.fill(K)
  await searchInput.press('Enter')
  await page.waitForTimeout(8000)
  console.log('✅ 搜索完成')

  // 切换到图谱视图
  const graphTab = page.locator('.el-radio-button').filter({ hasText: '图谱' }).first()
  await graphTab.waitFor({ state: 'visible', timeout: 10000 })
  await graphTab.click()
  await page.waitForTimeout(5000)
  console.log('✅ 切换到图谱视图')

  await page.screenshot({ path: 'tests/screenshots/kg-full-graph-view.png', fullPage: true })

  // 验证图谱渲染
  const graphView = page.locator('.graph-view').first()
  await expect(graphView).toBeVisible({ timeout: 10000 })

  const hasCanvas = await page.locator('.graph-chart canvas').count() > 0
  const hasEmpty = await page.locator('.graph-empty').isVisible().catch(() => false)
  console.log(`Canvas: ${hasCanvas}, Empty: ${hasEmpty}`)

  // 统计栏
  const statsBar = page.locator('.stats-bar').first()
  if (await statsBar.isVisible().catch(() => false)) {
    console.log(`📊 ${await statsBar.textContent()}`)
  }

  // 类型筛选
  const tags = page.locator('.stats-tag')
  if (await tags.count() > 1) {
    await tags.first().click()
    await page.waitForTimeout(2000)
    await tags.first().click()
    await page.waitForTimeout(2000)
    console.log('✅ 类型筛选测试完成')
  }

  // 路径查询
  const selects = page.locator('.path-select')
  if (await selects.count() >= 2) {
    await selects.first().click()
    await page.waitForTimeout(1000)
    const opts = page.locator('.el-select-dropdown__item:visible')
    if (await opts.count() >= 2) {
      await opts.first().click()
      await page.waitForTimeout(800)
      await selects.last().click()
      await page.waitForTimeout(1000)
      const opts2 = page.locator('.el-select-dropdown__item:visible')
      if (await opts2.count() >= 2) {
        await opts2.nth(1).click()
        await page.waitForTimeout(800)
        const pathBtn = page.locator('button').filter({ hasText: /查询最短路径/ }).first()
        if (!(await pathBtn.isDisabled())) {
          await pathBtn.click()
          await page.waitForTimeout(3000)
          const clearBtn = page.locator('button').filter({ hasText: /清除高亮/ })
          if (await clearBtn.isVisible().catch(() => false)) {
            console.log('✅ 路径查询成功')
            await clearBtn.click()
            await page.waitForTimeout(1000)
          }
        }
      }
    }
  }

  await page.screenshot({ path: 'tests/screenshots/kg-full-final.png', fullPage: true })

  // ===== Part 4: 清理 =====
  console.log('\n=== Part 4: 清理 ===')
  for (const [type, id] of [['DOCUMENT', 70001], ['PERSON', 70001], ['CATEGORY', 70001]]) {
    await request.delete(`${API}/graph/node`, {
      headers: { ...h, 'Content-Type': undefined }, params: { entityType: type, entityId: id }
    })
  }
  console.log('✅ 清理完成')

  // 验证无 JS 错误
  expect(errors.filter(e => e !== 'error')).toHaveLength(0)
  console.log('\n🎉 知识图谱完整流程测试通过！')
})
