import { test, expect } from '@playwright/test'

// ========== 配置 ==========
const BASE_URL = 'http://localhost:84'
const ZHIPU_API_KEY = process.env.ZHIPU_API_KEY || 'YOUR_ZHIPU_API_KEY_HERE'
const ANTHROPIC_BASE_URL = 'https://open.bigmodel.cn/api/anthropic'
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

/**
 * 删除表格中匹配指定文本的行
 */
async function deleteTableRows(page: any, filterText: RegExp) {
  const rows = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: filterText })
  const count = await rows.count()
  console.log(`找到 ${count} 条匹配记录`)
  for (let i = count - 1; i >= 0; i--) {
    const deleteBtn = rows.nth(i).locator('button').filter({ hasText: /删除/ }).first()
    if (await deleteBtn.isVisible()) {
      await deleteBtn.click()
      await page.waitForTimeout(800)
      const confirmBtn = page.locator('.el-message-box').locator('button').filter({ hasText: /确定|确认/ }).first()
      if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await confirmBtn.click()
        await page.waitForTimeout(2000)
        console.log(`  已删除第 ${i + 1} 条记录`)
      }
    }
  }
}

// ========== 测试：智谱GLM-5.1 通过 Anthropic 兼容接口完整配置演示 ==========

test.describe('智谱GLM-5.1 完整配置演示（删除旧配置 → 新增Anthropic兼容密钥 → 新增模型 → GLM-5.1对话验证）', () => {

  test('步骤1：删除已有的 GLM/智谱 相关模型', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    await screenshot(page, '01-before-delete-model-list')
    console.log('截图: 删除前的模型列表')

    await deleteTableRows(page, /GLM|智谱|glm|Anthropic兼容/i)

    await screenshot(page, '02-after-delete-model-list')
    console.log('截图: 删除模型后的列表')
  })

  test('步骤2：删除已有的 GLM/智谱/Anthropic兼容 相关密钥', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    await screenshot(page, '03-before-delete-apikey-list')
    console.log('截图: 删除前的API密钥列表')

    await deleteTableRows(page, /智谱|ZhiPu|GLM|Anthropic兼容/i)

    await screenshot(page, '04-after-delete-apikey-list')
    console.log('截图: 删除密钥后的列表')
  })

  test('步骤3：新增 API 密钥（Anthropic 平台 + 智谱 Anthropic 兼容接口）', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'API 密钥管理')

    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })
    await screenshot(page, '05-apikey-new-form-empty')
    console.log('截图: 新增API密钥空表单')

    // 1. 选择平台 → Anthropic
    const platformSelect = dialog.locator('.el-form-item').filter({ hasText: '所属平台' }).locator('.el-select').first()
    await platformSelect.click()
    await page.waitForTimeout(800)
    const anthropicOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /Anthropic/ }).first()
    await expect(anthropicOption).toBeVisible({ timeout: 5000 })
    await anthropicOption.click()
    await page.waitForTimeout(500)
    console.log('  已选择平台: Anthropic')

    // 2. 填写名称
    const nameInput = dialog.locator('.el-form-item').filter({ hasText: '名称' }).locator('input').first()
    await nameInput.fill('智谱GLM-5.1 (Anthropic兼容)')
    console.log('  已填写名称')

    // 3. 填写密钥
    const keyInput = dialog.locator('.el-form-item').filter({ hasText: '密钥' }).locator('input').first()
    await keyInput.fill(ZHIPU_API_KEY)
    console.log('  已填写API密钥')

    // 4. 填写自定义 API URL
    const urlFormItem = dialog.locator('.el-form-item').filter({ hasText: /自定义|API地址|url/i }).first()
    const urlInput = urlFormItem.locator('input').first()
    if (await urlInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await urlInput.clear()
      await urlInput.fill(ANTHROPIC_BASE_URL)
      console.log('  已填写自定义API地址: ' + ANTHROPIC_BASE_URL)
    }

    // 5. 选择状态为开启
    const enableRadio = dialog.locator('.el-radio').filter({ hasText: /开启/ }).first()
    if (await enableRadio.isVisible()) {
      await enableRadio.click()
    }

    await screenshot(page, '06-apikey-new-form-filled')
    console.log('截图: 填写完成的API密钥表单')

    // 6. 提交
    await dialog.locator('button').filter({ hasText: /确 定/ }).first().click()
    await page.waitForTimeout(3000)

    await screenshot(page, '07-apikey-created-list')
    console.log('截图: 新增密钥后的列表')

    // 验证
    const newKey = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /Anthropic兼容/ }).first()
    await expect(newKey).toBeVisible({ timeout: 10000 })
    console.log('  API密钥创建成功')
  })

  test('步骤4：新增 GLM-5.1 模型（Anthropic 平台）', async ({ page }) => {
    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 模型管理')

    await page.locator('button').filter({ hasText: /新增/ }).first().click()
    await page.waitForTimeout(1500)

    const dialog = page.locator('.el-dialog').first()
    await expect(dialog).toBeVisible({ timeout: 5000 })
    await screenshot(page, '08-model-new-form-empty')
    console.log('截图: 新增模型空表单')

    // 1. 选择所属平台 → Anthropic
    const platformSelect = dialog.locator('.el-form-item').filter({ hasText: '所属平台' }).locator('.el-select').first()
    await platformSelect.click()
    await page.waitForTimeout(800)
    const anthropicOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /Anthropic/ }).first()
    await expect(anthropicOption).toBeVisible({ timeout: 5000 })
    await anthropicOption.click()
    await page.waitForTimeout(500)
    console.log('  已选择平台: Anthropic')

    // 2. 选择模型类型 → 聊天
    const typeSelect = dialog.locator('.el-form-item').filter({ hasText: '模型类型' }).locator('.el-select').first()
    await typeSelect.click()
    await page.waitForTimeout(800)
    const chatOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /聊天|对话/ }).first()
    await expect(chatOption).toBeVisible({ timeout: 5000 })
    await chatOption.click()
    await page.waitForTimeout(500)
    console.log('  已选择模型类型: 聊天')

    // 3. 选择 API 秘钥
    const keySelect = dialog.locator('.el-form-item').filter({ hasText: 'API 秘钥' }).locator('.el-select').first()
    await keySelect.click()
    await page.waitForTimeout(800)
    const keyOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /Anthropic兼容/ }).first()
    await expect(keyOption).toBeVisible({ timeout: 5000 })
    await keyOption.click()
    await page.waitForTimeout(500)
    console.log('  已选择API秘钥')

    // 4. 填写模型名字
    const nameInput = dialog.locator('.el-form-item').filter({ hasText: '模型名字' }).locator('input').first()
    await nameInput.fill('智谱GLM-5.1')
    console.log('  已填写模型名字: 智谱GLM-5.1')

    // 5. 填写模型标识
    const modelInput = dialog.locator('.el-form-item').filter({ hasText: '模型标识' }).locator('input').first()
    await modelInput.fill('GLM-5.1')
    console.log('  已填写模型标识: GLM-5.1')

    // 6. 设置排序
    const sortInput = dialog.locator('.el-form-item').filter({ hasText: '模型排序' }).locator('input').first()
    await sortInput.clear()
    await sortInput.fill('1')
    console.log('  已设置排序: 1')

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
      console.log('  已设置温度参数: 0.7')
    }

    // 9. 设置回复Token数
    const maxTokensInput = dialog.locator('.el-form-item').filter({ hasText: /回复.*Token/ }).locator('input').first()
    if (await maxTokensInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await maxTokensInput.clear()
      await maxTokensInput.fill('4096')
      console.log('  已设置回复Token数: 4096')
    }

    // 10. 设置上下文数量
    const maxCtxInput = dialog.locator('.el-form-item').filter({ hasText: '上下文数量' }).locator('input').first()
    if (await maxCtxInput.isVisible({ timeout: 2000 }).catch(() => false)) {
      await maxCtxInput.clear()
      await maxCtxInput.fill('10')
      console.log('  已设置上下文数量: 10')
    }

    await screenshot(page, '09-model-new-form-filled')
    console.log('截图: 填写完成的模型表单')

    // 11. 提交
    await dialog.locator('button').filter({ hasText: /确 定/ }).first().click()
    await page.waitForTimeout(3000)

    await screenshot(page, '10-model-created-list')
    console.log('截图: 新增模型后的列表')

    const newModel = page.locator('.el-table__body-wrapper').locator('tr').filter({ hasText: /GLM-5/i }).first()
    await expect(newModel).toBeVisible({ timeout: 10000 })
    console.log('  模型创建成功')
  })

  test('步骤5：使用 GLM-5.1 模型发起对话验证', async ({ page }) => {
    test.setTimeout(120000)

    await login(page)
    await navigateTo(page, 'AI 大模型', 'AI 对话')

    await page.waitForTimeout(3000)
    await screenshot(page, '11-chat-page-loaded')
    console.log('截图: AI对话页面加载完成')

    // 新建对话
    const newConvBtn = page.locator('button').filter({ hasText: /新建对话/ }).first()
    if (await newConvBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
      await newConvBtn.click()
      await page.waitForTimeout(2000)
      console.log('  已点击新建对话')
    }

    // 打开对话设置弹窗，切换到 GLM-5.1 模型
    const modelBtn = page.locator('button').filter({ hasText: /Llama|GLM|模型|setting/i }).first()
    if (await modelBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
      await modelBtn.click()
      await page.waitForTimeout(1500)

      const updateDialog = page.locator('.el-dialog').first()
      if (await updateDialog.isVisible({ timeout: 5000 }).catch(() => false)) {
        // 点击模型选择下拉框
        const modelSelect = updateDialog.locator('.el-select').first()
        await modelSelect.click()
        await page.waitForTimeout(800)

        // 选择 GLM-5.1 模型
        const glmOption = page.locator('.el-select-dropdown__item:visible').filter({ hasText: /GLM-5/i }).first()
        if (await glmOption.isVisible({ timeout: 5000 }).catch(() => false)) {
          await glmOption.click()
          await page.waitForTimeout(500)
          console.log('  已选择模型: GLM-5.1')
        } else {
          // 遍历找 GLM
          const allOptions = page.locator('.el-select-dropdown__item:visible')
          const optCount = await allOptions.count()
          for (let i = 0; i < optCount; i++) {
            const text = await allOptions.nth(i).textContent()
            if (text && text.includes('GLM')) {
              await allOptions.nth(i).click()
              console.log(`  已选择模型: ${text}`)
              break
            }
          }
        }

        // 填写必要参数
        const tempInput = updateDialog.locator('.el-form-item').filter({ hasText: '温度参数' }).locator('input').first()
        if (await tempInput.isVisible({ timeout: 2000 }).catch(() => false)) {
          await tempInput.clear()
          await tempInput.fill('0.7')
        }
        const maxTokensInput = updateDialog.locator('.el-form-item').filter({ hasText: /回复.*Token/ }).locator('input').first()
        if (await maxTokensInput.isVisible({ timeout: 2000 }).catch(() => false)) {
          await maxTokensInput.clear()
          await maxTokensInput.fill('4096')
        }
        const maxCtxInput = updateDialog.locator('.el-form-item').filter({ hasText: '上下文数量' }).locator('input').first()
        if (await maxCtxInput.isVisible({ timeout: 2000 }).catch(() => false)) {
          await maxCtxInput.clear()
          await maxCtxInput.fill('10')
        }

        // 确认保存
        const confirmBtn = updateDialog.locator('button').filter({ hasText: /确 定/ }).first()
        if (await confirmBtn.isVisible({ timeout: 2000 }).catch(() => false)) {
          await confirmBtn.click()
          await page.waitForTimeout(2000)
          console.log('  已保存对话设置')
        }
      }
    }

    await screenshot(page, '12-chat-model-selected')
    console.log('截图: 选择GLM-5.1模型后的对话页面')

    // 输入消息
    const textarea = page.locator('textarea[placeholder*="问我任何问题"]').first()
    if (await textarea.isVisible({ timeout: 5000 }).catch(() => false)) {
      await textarea.fill('你好，请用一句话介绍你自己，并说明你是什么模型。')
      await page.waitForTimeout(500)
      await screenshot(page, '13-chat-message-typed')
      console.log('截图: 输入消息后的对话页面')

      // 点击发送
      const sendBtn = page.locator('button').filter({ hasText: /^发送$/ }).first()
      if (await sendBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await sendBtn.click()
        console.log('  已点击发送按钮')
      } else {
        await textarea.press('Enter')
        console.log('  已按 Enter 发送')
      }

      console.log('  等待GLM-5.1回复...')

      // 等待回复
      try {
        const stopBtn = page.locator('button').filter({ hasText: /停止/ }).first()
        if (await stopBtn.isVisible({ timeout: 5000 }).catch(() => false)) {
          console.log('  GLM-5.1 正在回复中...')
          await stopBtn.waitFor({ state: 'hidden', timeout: 90000 })
          console.log('  GLM-5.1 回复完成')
        }
      } catch (e) {
        console.log('  等待回复超时')
      }

      await page.waitForTimeout(1000)
      await screenshot(page, '14-chat-response-received')
      console.log('截图: GLM-5.1回复后的对话页面')
    }

    await screenshot(page, '15-final-state')
    console.log('截图: 最终状态')
    console.log('\n智谱GLM-5.1 通过 Anthropic 兼容接口完整配置演示完成！')
  })
})
