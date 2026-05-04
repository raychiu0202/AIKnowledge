import { test, expect } from "@playwright/test";

test.describe("详细功能测试", () => {
  test("首页检查", async ({ page }) => {
    console.log("测试首页...");
    await page.goto("http://localhost:84/");
    await page.waitForLoadState("domcontentloaded");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/01-home.png", fullPage: true });

    const content = await page.content();
    const text = await page.textContent("body");
    console.log("页面文本:", text ? text.substring(0, 200) : "无");
    console.log("页面长度:", content.length);

    const hasVueApp = content.includes("<div id=\"app\">");
    const isLoading = content.includes("app-loading");
    console.log("有Vue容器:", hasVueApp);
    console.log("加载中:", isLoading);

    expect(content.length).toBeGreaterThan(100);
  });

  test("登录页面检查", async ({ page }) => {
    console.log("测试登录页面...");
    await page.goto("http://localhost:84/#/login");
    await page.waitForLoadState("domcontentloaded");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/02-login.png", fullPage: true });

    const hasInput = await page.locator("input").count() > 0;
    const hasButton = await page.locator("button").count() > 0;
    console.log("输入框数量:", await page.locator("input").count());
    console.log("按钮数量:", await page.locator("button").count());
    console.log("有输入框:", hasInput);
    console.log("有按钮:", hasButton);

    expect(hasInput || hasButton).toBeTruthy();
  });

  test("文档列表页面检查", async ({ page }) => {
    console.log("测试文档列表...");
    await page.goto("http://localhost:84/#/document/list");
    await page.waitForLoadState("domcontentloaded");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/03-doc-list.png", fullPage: true });

    const content = await page.content();
    const text = await page.textContent("body");
    console.log("页面文本:", text ? text.substring(0, 100) : "无");
    console.log("页面长度:", content.length);

    const has404 = content.includes("404");
    const isEmpty = text === null || (text && text.trim().length === 0);
    console.log("有404:", has404);
    console.log("页面为空:", isEmpty);

    if (isEmpty) {
      console.log("警告: 页面为空，Vue未加载");
    }

    expect(!has404).toBeTruthy();
  });

  test("文档上传页面检查", async ({ page }) => {
    console.log("测试文档上传...");
    await page.goto("http://localhost:84/#/document/upload");
    await page.waitForLoadState("domcontentloaded");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/04-doc-upload.png", fullPage: true });

    const content = await page.content();
    const text = await page.textContent("body");
    console.log("页面文本:", text ? text.substring(0, 100) : "无");

    const has404 = content.includes("404");
    const isEmpty = text === null || (text && text.trim().length === 0);
    const hasUploadArea = content.includes("upload") || content.includes("上传");
    console.log("有404:", has404);
    console.log("页面为空:", isEmpty);
    console.log("有上传元素:", hasUploadArea);

    if (isEmpty) {
      console.log("警告: 页面为空，Vue未加载");
    }

    expect(!has404).toBeTruthy();
  });
});
