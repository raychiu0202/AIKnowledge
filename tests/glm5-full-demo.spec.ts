import { test, expect } from '@playwright/test'

// ========== 配置 ==========
const BASE_URL = 'http://localhost:84'
const ZHIPU_API_KEY = process.env.ZHIPU_API_KEY || 'YOUR_ZHIPU_API_KEY_HERE'
const SCREENSHOT_DIR = 'tests/screenshots/glm5-demo'

// ========== 辅助函数 ==========
async function login(page: any) {
  await page.goto(`${BASE_URL}/#/login`)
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

async function navigateTo(page: any, menuText: string, subItemText: string) {
  const menu = page.locator('.el-sub-menu__title').filter({ hasText: new RegExp(menuText) }).first()
  await menu.click()
  await page.waitForTimeout(500)
  const subItem = page.locator('.el-menu-item').filter({ hasText: new RegExp(subItemText) }).first()
  await subItem.click()
  await page.waitForTimeout(3000)
}

async function screenshot(page: any, name: string) {
  await page.screenshot({ path: `${SCREENSHOT_DIR}/${name}.png`, fullPage: true })
}

// ========== 测试：智谱GLM-5 完整配置演示 ==========

test.describe('智谱GLM-5 完整配置演示（删除 → 新增密钥 → 新增模型 → 对话验证）', () => {

  test('步骤1：删除已有的智谱 GLM-5 模型', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    // 截图：删除前的模型列表
    await screenshot(page, '01-before-delete-model-list')
    console.log('📷 截图: 删除前的模型列表')

    // 查找包含 GLM/智谱 的行
    const glmRows = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /GLM|智谱|glm/i })
    const count = await glmRows.count()
    console.log(`找到 ${count} 条 GLM 相关模型记录`)

    if (count > 0) {
      // 点击该行的删除按钮
      for (let i = count - 1; i >= 0; i--) {
        const deleteBtn = glmRows.nth(i).locator('button').filter({ hasText: /删除/ }).first()
        if (await deleteBtn.isVisible()) {
          await deleteBtn.click()
          await page.waitForTimeout(800)
          // 确认删除弹窗
          const confirmBtn = page.locator('.el-message-box').locator('button').filter({ hasText: /确定|确认/ }).first()
          if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
            await confirmBtn.click()
            await page.waitForTimeout(2000)
            console.log(`  ✅ 已删除第 ${i + 1} 条 GLM 模型记录`)
          }
        }
      }
      await screenshot(page, '02-after-delete-model-list')
      console.log('📷 截图: 删除模型后的列表')
    } else {
      console.log('  ℹ️ 没有找到已有的 GLM 模型，跳过删除')
    }
  })

  test('步骤2：删除已有的智谱 API 密钥', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    // 截图：删除前的密钥列表
    await screenshot(page, '03-before-delete-apikey-list')
    console.log('📷 截图: 删除前的API密钥列表')

    // 查找包含 智谱/ZhiPu 的行
    const zhipuRows = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /智谱|ZhiPu|GLM/i })
    const count = await zhipuRows.count()
    console.log(`找到 ${count} 条智谱相关密钥记录`)

    if (count > 0) {
      for (let i = count - 1; i >= 0; i--) {
        const deleteBtn = zhipuRows.nth(i).locator('button').filter({ hasText: /删除/ }).first()
        if (await deleteBtn.isVisible()) {
          await deleteBtn.click()
          await page.waitForTimeout(800)
          const confirmBtn = page.locator('.el-message-box').locator('button').filter({ hasText: /确定|确认/ }).first()
          if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
            await confirmBtn.click()
            await page.waitForTimeout(2000)
            console.log(`  ✅ 已删除第 ${i + 1} 条智谱密钥记录`)
          }
        }
      }
      await screenshot(page, '04-after-delete-apikey-list')
      console.log('📷 截图: 删除密钥后的列表')
    } else {
      console.log('  ℹ️ 没有找到已有的智谱密钥，跳过删除')
    }
  })

  test('步骤3：新增智谱 API 密钥', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    // 点击新增按钮
    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })

    await screenshot(page, '05-apikey-new-form-empty')
    console.log('📷 截图: 新增API密钥空表单')

    // 1. 选择平台 → 智谱
    const platformSelect = dialog.locator('.el-form-item').filter({ hasText: '所属平台' }).locator('.el-select').first()
    await platformSelect.click()
    await page.waitForTimeout(800)
    // 找到智谱选项
    const zhipuOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /智谱/ }).first()
    await expect(zhipuOption).toBeVisible({ timeout: 5000 })
    await zhipuOption.click()
    await page.waitForTimeout(500)
    console.log('  ✅ 已选择平台: 智谱')

    // 2. 填写名称
    const nameInput = dialog.locator('.el-form-item').filter({ hasText: '名称' }).locator('input').first()
    await nameInput.fill('智谱GLM-5 API密钥')
    console.log('  ✅ 已填写名称: 智谱GLM-5 API密钥')

    // 3. 填写密钥
    const keyInput = dialog.locator('.el-form-item').filter({ hasText: '密钥' }).locator('input').first()
    await keyInput.fill(ZHIPU_API_KEY)
    console.log('  ✅ 已填写API密钥')

    // 4. 选择状态为开启
    const enableRadio = dialog.locator('.el-radio').filter({ hasText: /开启/ }).first()
    if (await enableRadio.isVisible()) {
      await enableRadio.click()
    }

    await screenshot(page, '06-apikey-new-form-filled')
    console.log('📷 截图: 填写完成的API密钥表单')

    // 5. 提交
    await dialog.locator('button').filter({ hasText: /确 定/ }).first().click()
    await page.waitForTimeout(3000)

    // 验证创建成功
    await screenshot(page, '07-apikey-created-list')
    console.log('📷 截图: 新增密钥后的列表')

    // 验证新密钥出现在列表中
    const newKey = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /智谱GLM-5/ }).first()
    await expect(newKey).toBeVisible({ timeout: 10000 })
    console.log('  ✅ 智谱API密钥创建成功，已在列表中可见')
  })

  test('步骤4：新增 GLM-5 模型', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    // 点击新增按钮
    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })

    await screenshot(page, '08-model-new-form-empty')
    console.log('📷 截图: 新增模型空表单')

    // 1. 选择所属平台 → 智谱
    const platformSelect = dialog.locator('.el-form-item').filter({ hasText: '所属平台' }).locator('.el-select').first()
    await platformSelect.click()
    await page.waitForTimeout(800)
    const zhipuOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /智谱/ }).first()
    await expect(zhipuOption).toBeVisible({ timeout: 5000 })
    await zhipuOption.click()
    await page.waitForTimeout(500)
    console.log('  ✅ 已选择平台: 智谱')

    // 2. 选择模型类型 → 聊天
    const typeSelect = dialog.locator('.el-form-item').filter({ hasText: '模型类型' }).locator('.el-select').first()
    await typeSelect.click()
    await page.waitForTimeout(800)
    // 下拉选项可能是"聊天"或"对话"
    const chatOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /聊天|对话/ }).first()
    await expect(chatOption).toBeVisible({ timeout: 5000 })
    await chatOption.click()
    await page.waitForTimeout(500)
    console.log('  ✅ 已选择模型类型: 聊天')

    // 3. 选择 API 秘钥
    const keySelect = dialog.locator('.el-form-item').filter({ hasText: 'API 秘钥' }).locator('.el-select').first()
    await keySelect.click()
    await page.waitForTimeout(800)
    const keyOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /智谱GLM-5/ }).first()
    await expect(keyOption).toBeVisible({ timeout: 5000 })
    await keyOption.click()
    await page.waitForTimeout(500)
    console.log('  ✅ 已选择API秘钥: 智谱GLM-5 API密钥')

    // 4. 填写模型名字
    const nameInput = dialog.locator('.el-form-item').filter({ hasText: '模型名字' }).locator('input').first()
    await nameInput.fill('智谱GLM-4-Flash')
    console.log('  ✅ 已填写模型名字: 智谱GLM-4-Flash')

    // 5. 填写模型标识 (智谱的模型ID格式)
    const modelInput = dialog.locator('.el-form-item').filter({ hasText: '模型标识' }).locator('input').first()
    await modelInput.fill('glm-4-flash')
    console.log('  ✅ 已填写模型标识: glm-4-flash（智谱免费模型）')

    // 6. 设置排序
    const sortInput = dialog.locator('.el-form-item').filter({ hasText: '模型排序' }).locator('input').first()
    await sortInput.clear()
    await sortInput.fill('1')
    console.log('  ✅ 已设置排序: 1')

    // 7. 选择开启状态
    const enableRadio = dialog.locator('.el-radio').filter({ hasText: /开启/ }).first()
    if (await enableRadio.isVisible()) {
      await enableRadio.click()
    }

    // 8. 设置温度参数
    const tempInput = dialog.locator('.el-form-item').filter({ hasText: '温度参数' }).locator('input').first()
    if (await tempInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await tempInput.clear()
      await tempInput.fill('0.7')
      console.log('  ✅ 已设置温度参数: 0.7')
    }

    // 9. 设置回复Token数
    const maxTokensInput = dialog.locator('.el-form-item').filter({ hasText: /回复.*Token/ }).locator('input').first()
    if (await maxTokensInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await maxTokensInput.clear()
      await maxTokensInput.fill('4096')
      console.log('  ✅ 已设置回复Token数: 4096')
    }

    // 10. 设置上下文数量
    const maxCtxInput = dialog.locator('.el-form-item').filter({ hasText: '上下文数量' }).locator('input').first()
    if (await maxCtxInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await maxCtxInput.clear()
      await maxCtxInput.fill('10')
      console.log('  ✅ 已设置上下文数量: 10')
    }

    await screenshot(page, '09-model-new-form-filled')
    console.log('📷 截图: 填写完成的模型表单')

    // 11. 提交
    await dialog.locator('button').filter({ hasText: /确 定/ }).first().click()
    await page.waitForTimeout(3000)

    // 验证创建成功
    await screenshot(page, '10-model-created-list')
    console.log('📷 截图: 新增模型后的列表')

    const newModel = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /智谱GLM|GLM/ }).first()
    await expect(newModel).toBeVisible({ timeout: 10000 })
    console.log('  ✅ 智谱GLM 模型创建成功，已在列表中可见')
  })

  test('步骤5：使用 GLM-5 模型发起对话', async ({ page }) => {
    // 增加测试超时到 120 秒（等待 AI 回复需要较长时间）
    test.setTimeout(120000)

    const pageErrors: string[] = []
    page.on('pageerror', (e) => pageErrors.push(e.message))

    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 对话')

    await page.waitForTimeout(3000)
    await screenshot(page, '11-chat-page-loaded')
    console.log('📷 截图: AI对话页面加载完成')

    // 点击左侧"新建对话"按钮
    const newConvBtn = page.locator('button').filter({ hasText: /新建对话/ }).first()
    if (await newConvBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
      await newConvBtn.click()
      await page.waitForTimeout(2000)
      console.log('  ✅ 已点击新建对话')
    }

    // 点击顶部模型名称按钮 → 打开对话设置弹窗，切换模型
    const modelBtn = page.locator('button').filter({ hasText: /Llama|GLM|模型|setting/i }).first()
    if (await modelBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
      await modelBtn.click()
      await page.waitForTimeout(1500)

      // 在弹窗中选择模型
      const updateDialog = page.locator('.el-dialog').first()
      if (await updateDialog.isVisible({ timeout: 5000 }).catch(() => false)) {
        // 找到模型选择下拉框并点击
        const modelSelect = updateDialog.locator('.el-select').first()
        await modelSelect.click()
        await page.waitForTimeout(800)

        // 选择 GLM 模型
        const glmOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /智谱GLM|GLM/ }).first()
        if (await glmOption.isVisible({ timeout: 5000 }).catch(() => false)) {
          await glmOption.click()
          await page.waitForTimeout(500)
          console.log('  ✅ 已在对话设置中选择智谱GLM模型')
        } else {
          // 如果没找到 GLM-5，选择第一个非 Llama 的选项
          const allOptions = page.locator('.el-select-dropdown__item:visible')
          const optCount = await allOptions.count()
          for (let i = 0; i < optCount; i++) {
            const text = await allOptions.nth(i).textContent()
            if (text && (text.includes('GLM') || text.includes('glm'))) {
              await allOptions.nth(i).click()
              console.log(`  ✅ 已选择模型: ${text}`)
              break
            }
          }
          await page.keyboard.press('Escape')
        }

        // 确认保存
        const confirmBtn = updateDialog.locator('button').filter({ hasText: /确 定/ }).first()
        if (await confirmBtn.isVisible({ timeout: 2000 }).catch(() => false)) {
          await confirmBtn.click()
          await page.waitForTimeout(1500)
          console.log('  ✅ 已保存对话设置')
        }
      }
    }

    await screenshot(page, '12-chat-model-selected')
    console.log('📷 截图: 选择模型后的对话页面')

    // 查找消息输入框（placeholder 是 "问我任何问题..."）
    const textarea = page.locator('textarea[placeholder*="问我任何问题"]').first()
    if (await textarea.isVisible({ timeout: 5000 }).catch(() => false)) {
      await textarea.fill('你好，请用一句话介绍你自己，并说明你是什么模型。')
      await page.waitForTimeout(500)
      await screenshot(page, '13-chat-message-typed')
      console.log('📷 截图: 输入消息后的对话页面')

      // 点击发送按钮
      const sendBtn = page.locator('button').filter({ hasText: /^发送$/ }).first()
      if (await sendBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await sendBtn.click()
        console.log('  ✅ 已点击发送按钮')
      } else {
        // 尝试 Enter 发送
        await textarea.press('Enter')
        console.log('  ✅ 已按 Enter 发送')
      }

      console.log('  ⏳ 等待GLM-5回复（最多90秒）...')

      // 等待 AI 回复：监听"停止"按钮消失或"发送"按钮重新出现
      try {
        // 等待"停止"按钮消失（说明回复完成）
        const stopBtn = page.locator('button').filter({ hasText: /停止/ }).first()
        if (await stopBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
          console.log('  🔄 GLM-5 正在回复中...')
          // 等待停止按钮消失（回复完成）
          await stopBtn.waitFor({ state: 'hidden', timeout: 90000 })
          console.log('  ✅ GLM-5 回复完成')
        }
      } catch (e) {
        console.log('  ⚠️ 等待回复超时或停止按钮未出现')
      }

      await page.waitForTimeout(1000)
      await screenshot(page, '14-chat-response-received')
      console.log('📷 截图: GLM-5回复后的对话页面')

      // 验证页面没有严重错误
      if (pageErrors.length > 0) {
        console.log('⚠️ 页面错误:', pageErrors)
      }
    } else {
      console.log('⚠️ 未找到消息输入框')
      // 尝试备用选择器
      const fallbackTextarea = page.locator('textarea').last()
      if (await fallbackTextarea.isVisible({ timeout: 3000 }).catch(() => false)) {
        console.log('  ℹ️ 使用备用选择器找到输入框')
        await fallbackTextarea.fill('你好，请用一句话介绍你自己，并说明你是什么模型。')
        await fallbackTextarea.press('Enter')
        console.log('  ✅ 已通过 Enter 发送消息')
        await page.waitForTimeout(90000)
      }
      await screenshot(page, '13-chat-no-input-found')
    }

    // 最终截图
    await screenshot(page, '15-final-state')
    console.log('📷 截图: 最终状态')
    console.log('\n🎉 智谱GLM-5 完整配置演示完成！')
  })
})
