import { test, expect } from '@playwright/test';

test.describe('AIOS系统基础测试', () => {
  test('前端服务检查', async ({ page }) => {
    console.log('测试前端服务状态...');

    try {
      // 访问首页
      await page.goto('http://localhost:84/');
      await page.waitForLoadState('domcontentloaded');
      await page.waitForTimeout(3000);

      // 截图
      await page.screenshot({ path: 'tests/screenshots/01-frontend-home.png' });

      // 检查页面内容
      const content = await page.content();
      console.log('页面内容长度:', content.length);

      // 检查是否加载正常
      const hasVueApp = content.includes('<div id="app">');
      const isLoading = content.includes('app-loading');
      const hasVite = content.includes('VITE v5');

      console.log('是否有Vue应用容器:', hasVueApp);
      console.log('是否在加载状态:', isLoading);
      console.log('是否有Vite标识:', hasVite);

      expect(content.length).toBeGreaterThan(100);
    } catch (error) {
      console.error('前端服务测试失败:', error);
      throw error;
    }
  });

  test('登录页面检查', async ({ page }) => {
    console.log('测试登录页面...');

    try {
      // 访问登录页面
      await page.goto('http://localhost:84/#/login');
      await page.waitForLoadState('domcontentloaded');
      await page.waitForTimeout(5000);

      // 截图
      await page.screenshot({ path: 'tests/screenshots/02-login-page.png' });

      // 检查登录表单元素
      const usernameInput = page.locator('input[placeholder*="账号"], input[placeholder*="username"]');
      const passwordInput = page.locator('input[type="password"]');
      const loginButton = page.locator('button:has-text("登录")').first();

      // 检查元素是否可见
      const usernameVisible = await usernameInput.isVisible().catch(() => false);
      const passwordVisible = await passwordInput.isVisible().catch(() => false);
      const loginButtonVisible = await loginButton.isVisible().catch(() => false);

      console.log('用户名输入框可见:', usernameVisible);
      console.log('密码输入框可见:', passwordVisible);
      console.log('登录按钮可见:', loginButtonVisible);

      // 至少应该有一个元素可见
      const hasLoginForm = usernameVisible || passwordVisible || loginButtonVisible;
      expect(hasLoginForm).toBeTruthy();
    } catch (error) {
      console.error('登录页面测试失败:', error);
      throw error;
    }
  });

  test('文档列表页面检查', async ({ page }) => {
    console.log('测试文档列表页面...');

    try {
      // 访问文档列表页面
      await page.goto('http://localhost:84/#/document/list');
      await page.waitForLoadState('domcontentloaded');
      await page.waitForTimeout(5000);

      // 截图
      await page.screenshot({ path: 'tests/screenshots/03-document-list.png' });

      // 检查页面内容
      const content = await page.content();
      const pageText = await page.textContent('body');

      console.log('页面文本内容长度:', pageText ? pageText.length : 0);
      console.log('页面内容预览:', pageText ? pageText.substring(0, 200) : '无法获取');

      // 检查是否有404错误
      const has404 = content.includes('404');
      const hasError = content.includes('Error') || content.includes('error');
      const isEmpty = pageText === null || (pageText && pageText.trim().length === 0);

      console.log('页面是否包含404:', has404);
      console.log('页面是否包含Error:', hasError);
      console.log('页面是否为空:', isEmpty);

      // 如果页面为空，说明Vue未正确加载
      if (isEmpty) {
        console.log('⚠️ 页面为空，可能Vue应用未正确加载');
      }

      expect(!has404).toBeTruthy();
    } catch (error) {
      console.error('文档列表页面测试失败:', error);
      throw error;
    }
  });

  test('文档上传页面检查', async ({ page }) => {
    console.log('测试文档上传页面...');

    try {
      // 访问文档上传页面
      await page.goto('http://localhost:84/#/document/upload');
      await page.waitForLoadState('domcontentloaded');
      await page.waitForTimeout(5000);

      // 截图
      await page.screenshot({ path: 'tests/screenshots/04-document-upload.png' });

      // 检查页面内容
      const content = await page.content();
      const pageText = await page.textContent('body');

      console.log('页面文本内容长度:', pageText ? pageText.length : 0);
      console.log('页面内容预览:', pageText ? pageText.substring(0, 200) : '无法获取');

      // 检查是否有404错误
      const has404 = content.includes('404');
      const hasError = content.includes('Error') || content.includes('error');
      const isEmpty = pageText === null || (pageText && pageText.trim().length === 0);

      console.log('页面是否包含404:', has404);
      console.log('页面是否包含Error:', hasError);
      console.log('页面是否为空:', isEmpty);

      // 如果页面为空，说明Vue未正确加载
      if (isEmpty) {
        console.log('⚠️ 页面为空，可能Vue应用未正确加载');
      }

      expect(!has404).toBeTruthy();
    } catch (error) {
      console.error('文档上传页面测试失败:', error);
      throw error;
    }
  });

  test('后端API检查', async ({ request }) => {
    console.log('测试后端API...');

    try {
      // 测试验证码API
      const captchaResponse = await request.post('http://localhost:48080/admin-api/system/captcha/get', {
        data: {
          captchaType: 'blockPuzzle'
        },
        headers: {
          'Content-Type': 'application/json'
        }
      });

      console.log('验证码API响应状态:', captchaResponse.status());
      console.log('验证码API响应headers:', captchaResponse.headers());

      const captchaData = await captchaResponse.json();
      console.log('验证码API响应数据:', JSON.stringify(captchaData));

      expect(captchaResponse.ok()).toBeTruthy();
      expect(captchaData.repCode).toBe('0000');
      expect(captchaData.repData).toBeDefined();
    } catch (error) {
      console.error('后端API测试失败:', error);
      throw error;
    }
  });
});
