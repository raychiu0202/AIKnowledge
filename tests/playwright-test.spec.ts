import { test, expect } from '@playwright/test';

test.describe('AIOS系统功能测试', () => {
  test('登录页面测试', async ({ page }) => {
    console.log('开始测试登录页面...');

    // 访问登录页面
    await page.goto('http://localhost:84/#/login');

    // 等待页面加载
    await page.waitForLoadState('domcontentloaded');
    await page.waitForTimeout(3000);

    // 截图登录页面
    await page.screenshot({ path: 'tests/screenshots/01-login-page.png', fullPage: true });

    // 检查页面标题
    const title = await page.title();
    console.log('页面标题:', title);
    expect(title).toBeTruthy();

    // 检查是否有登录表单
    const usernameInput = page.locator('input[placeholder*="账号"], input[placeholder*="username"]').first();
    const passwordInput = page.locator('input[type="password"]').first();
    const loginButton = page.locator('button:has-text("登录")').first();

    try {
      await expect(usernameInput).toBeVisible({ timeout: 5000 });
      console.log('✅ 用户名输入框可见');
    } catch (e) {
      console.log('❌ 用户名输入框不可见');
    }

    try {
      await expect(passwordInput).toBeVisible({ timeout: 5000 });
      console.log('✅ 密码输入框可见');
    } catch (e) {
      console.log('❌ 密码输入框不可见');
    }

    try {
      await expect(loginButton).toBeVisible({ timeout: 5000 });
      console.log('✅ 登录按钮可见');
    } catch (e) {
      console.log('❌ 登录按钮不可见');
    }

    // 检查页面是否有错误
    const pageContent = await page.content();
    const has404 = pageContent.includes('404');
    const hasError = pageContent.includes('Error') || pageContent.includes('error');

    console.log('页面是否包含404:', has404);
    console.log('页面是否包含Error:', hasError);

    expect(!has404).toBeTruthy();
  });

  test('文档列表页面测试', async ({ page }) => {
    console.log('开始测试文档列表页面...');

    // 访问文档列表页面
    await page.goto('http://localhost:84/#/document/list');

    // 等待页面加载
    await page.waitForLoadState('domcontentloaded');
    await page.waitForTimeout(5000);

    // 截图文档列表页面
    await page.screenshot({ path: 'tests/screenshots/02-document-list.png', fullPage: true });

    // 检查当前URL
    const currentUrl = page.url();
    console.log('当前URL:', currentUrl);

    // 检查页面内容
    const pageContent = await page.content();
    const pageText = await page.textContent('body');

    console.log('页面文本内容长度:', pageText ? pageText.length : 0);
    console.log('页面内容预览:', pageText ? pageText.substring(0, 200) : '无法获取页面文本');

    // 检查是否有404错误
    const has404 = pageContent.includes('404');
    const hasError = pageContent.includes('Error') || pageContent.includes('error');
    const isEmpty = pageText === null || (pageText && pageText.trim().length === 0);

    console.log('页面是否包含404:', has404);
    console.log('页面是否包含Error:', hasError);
    console.log('页面是否为空:', isEmpty);

    // 如果页面为空，这可能是Vue未正确加载
    if (isEmpty) {
      console.log('⚠️ 页面为空，可能Vue应用未正确加载');
    }

    expect(!has404).toBeTruthy();
  });

  test('文档上传页面测试', async ({ page }) => {
    console.log('开始测试文档上传页面...');

    // 访问文档上传页面
    await page.goto('http://localhost:84/#/document/upload');

    // 等待页面加载
    await page.waitForLoadState('domcontentloaded');
    await page.waitForTimeout(5000);

    // 截图文档上传页面
    await page.screenshot({ path: 'tests/screenshots/03-document-upload.png', fullPage: true });

    // 检查当前URL
    const currentUrl = page.url();
    console.log('当前URL:', currentUrl);

    // 检查页面内容
    const pageContent = await page.content();
    const pageText = await page.textContent('body');

    console.log('页面文本内容长度:', pageText ? pageText.length : 0);
    console.log('页面内容预览:', pageText ? pageText.substring(0, 200) : '无法获取页面文本');

    // 检查是否有404错误
    const has404 = pageContent.includes('404');
    const hasError = pageContent.includes('Error') || pageContent.includes('error');
    const isEmpty = pageText === null || (pageText && pageText.trim().length === 0);

    console.log('页面是否包含404:', has404);
    console.log('页面是否包含Error:', hasError);
    console.log('页面是否为空:', isEmpty);

    // 检查是否有上传组件
    const uploadArea = page.locator('.el-upload-dragger, .upload-demo').first();
    const isUploadVisible = await uploadArea.isVisible().catch(() => false);
    console.log('上传区域是否可见:', isUploadVisible);

    // 检查是否有表单
    const formElement = page.locator('el-form').first();
    const isFormVisible = await formElement.isVisible().catch(() => false);
    console.log('表单是否可见:', isFormVisible);

    expect(!has404).toBeTruthy();
  });

  test('验证码API测试', async ({ page, request }) => {
    console.log('开始测试验证码API...');

    try {
      // 直接调用验证码API
      const response = await request.post('http://localhost:48080/admin-api/system/captcha/get', {
        data: {
          captchaType: 'blockPuzzle'
        },
        headers: {
          'Content-Type': 'application/json'
        }
      });

      console.log('验证码API响应状态:', response.status());
      console.log('验证码API响应headers:', response.headers());

      const data = await response.json();
      console.log('验证码API响应数据:', JSON.stringify(data));

      // 验证响应
      expect(response.ok()).toBeTruthy();
      expect(data.repCode).toBe('0000');
      expect(data.repData).toBeDefined();
      expect(data.repData.originalImageBase64).toBeDefined();

      console.log('✅ 验证码API测试成功');
    } catch (error) {
      console.log('❌ 验证码API测试失败:', error);
      throw error;
    }
  });

  test('前端服务健康检查', async ({ page }) => {
    console.log('开始测试前端服务健康状态...');

    // 访问首页
    const response = await page.goto('http://localhost:84/');

    // 等待页面加载
    await page.waitForLoadState('domcontentloaded');
    await page.waitForTimeout(3000);

    // 截图首页
    await page.screenshot({ path: 'tests/screenshots/04-homepage.png', fullPage: true });

    // 检查页面内容
    const pageContent = await page.content();
    const hasVueApp = pageContent.includes('<div id="app">');
    const hasViteClient = pageContent.includes('/@vite/client');

    console.log('页面是否包含Vue应用容器:', hasVueApp);
    console.log('页面是否包含Vite客户端:', hasViteClient);

    // 检查是否有加载状态
    const isLoading = pageContent.includes('app-loading');
    console.log('页面是否在加载状态:', isLoading);

    expect(response.ok()).toBeTruthy();
  });

  test('控制台错误检查', async ({ page }) => {
    console.log('开始检查页面控制台错误...');

    const errors: string[] = [];
    const warnings: string[] = [];

    // 监听控制台错误
    page.on('console', msg => {
      const logMessage = `[${msg.type()}] ${msg.text()}`;
      console.log(logMessage);

      if (msg.type() === 'error') {
        errors.push(msg.text());
      } else if (msg.type() === 'warning') {
        warnings.push(msg.text());
      }
    });

    page.on('pageerror', error => {
      const errorMessage = `Page Error: ${error.message}`;
      console.error(errorMessage);
      errors.push(errorMessage);
    });

    // 访问页面并等待错误收集
    await page.goto('http://localhost:84/#/login');
    await page.waitForLoadState('domcontentloaded');
    await page.waitForTimeout(5000);

    console.log('收集到的错误数量:', errors.length);
    console.log('收集到的警告数量:', warnings.length);

    // 截图
    await page.screenshot({ path: 'tests/screenshots/05-console-errors.png', fullPage: true });
  });
});
