import { test, expect } from '@playwright/test'

test('简单的页面访问测试', async ({ page }) => {
  console.log('开始测试页面访问...')

  // 访问登录页面
  console.log('访问登录页面...')
  await page.goto('http://localhost:84/#/login')
  await page.waitForLoadState('domcontentloaded')

  // 截图登录页面
  await page.screenshot({ path: 'tests/screenshots/01-login-page.png' })
  console.log('已截取登录页面')

  // 等待一段时间让页面完全加载
  await page.waitForTimeout(3000)

  // 检查页面标题
  const title = await page.title()
  console.log('页面标题:', title)
  expect(title).toBeTruthy()

  // 检查是否有登录表单
  const usernameInput = page.locator('input[placeholder*="账号"], input[placeholder*="username"]')
  const passwordInput = page.locator('input[type="password"]')

  try {
    await expect(usernameInput).toBeVisible({ timeout: 5000 })
    console.log('用户名输入框可见')
  } catch (e) {
    console.log('用户名输入框不可见:', e)
  }

  try {
    await expect(passwordInput).toBeVisible({ timeout: 5000 })
    console.log('密码输入框可见')
  } catch (e) {
    console.log('密码输入框不可见:', e)
  }

  // 截图输入框状态
  await page.screenshot({ path: 'tests/screenshots/02-login-form.png' })
  console.log('已截取登录表单')

  // 检查页面是否有错误
  const pageContent = await page.content()
  const hasError = pageContent.includes('404') ||
                   pageContent.includes('Error') ||
                   pageContent.includes('error') ||
                   pageContent.includes('无法访问') ||
                   pageContent.includes('页面不存在')

  console.log('页面是否有错误:', hasError)
  console.log('页面内容长度:', pageContent.length)

  // 检查控制台错误
  page.on('console', msg => {
    console.log('浏览器控制台:', msg.type(), msg.text())
  })

  page.on('pageerror', error => {
    console.log('页面错误:', error)
  })

  // 检查网络请求错误
  page.on('response', response => {
    if (response.status() >= 400) {
      console.log('HTTP错误:', response.url(), response.status())
    }
  })
})

test('访问文档管理页面', async ({ page }) => {
  console.log('开始测试文档管理页面...')

  // 尝试访问文档列表页面
  console.log('访问文档列表页面...')
  await page.goto('http://localhost:84/#/document/list')
  await page.waitForLoadState('domcontentloaded')

  // 截图文档列表页面
  await page.screenshot({ path: 'tests/screenshots/03-document-list.png' })
  console.log('已截取文档列表页面')

  // 等待一段时间让页面完全加载
  await page.waitForTimeout(3000)

  // 检查当前URL
  const currentUrl = page.url()
  console.log('当前URL:', currentUrl)

  // 检查页面是否有错误
  const pageContent = await page.content()
  const hasError = pageContent.includes('404') ||
                   pageContent.includes('Error') ||
                   pageContent.includes('error')

  console.log('页面是否有错误:', hasError)

  // 检查是否有文档相关内容
  const hasDocumentContent = pageContent.includes('文档') ||
                             pageContent.includes('document')

  console.log('页面是否包含文档内容:', hasDocumentContent)
})

test('访问文档上传页面', async ({ page }) => {
  console.log('开始测试文档上传页面...')

  // 尝试访问文档上传页面
  console.log('访问文档上传页面...')
  await page.goto('http://localhost:84/#/document/upload')
  await page.waitForLoadState('domcontentloaded')

  // 截图文档上传页面
  await page.screenshot({ path: 'tests/screenshots/04-document-upload.png' })
  console.log('已截取文档上传页面')

  // 等待一段时间让页面完全加载
  await page.waitForTimeout(3000)

  // 检查当前URL
  const currentUrl = page.url()
  console.log('当前URL:', currentUrl)

  // 检查页面是否有错误
  const pageContent = await page.content()
  const hasError = pageContent.includes('404') ||
                   pageContent.includes('Error') ||
                   pageContent.includes('error')

  console.log('页面是否有错误:', hasError)

  // 检查页面是否为空
  const pageText = await page.textContent('body')
  console.log('页面文本内容长度:', pageText.length)
  console.log('页面文本内容预览:', pageText.substring(0, 100))
})
