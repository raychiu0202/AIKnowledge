const { chromium } = require("playwright");(async () => {
  const browser = await chromium.launch({ headless: false });
  const page = await browser.newPage();
  console.log("开始测试...");

  try {
    // 测试首页
    console.log("1. 测试首页");
    await page.goto("http://localhost:84/");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/01-home.png" });
    const homeContent = await page.content();
    console.log("首页长度:", homeContent.length);

    // 测试登录页面
    console.log("2. 测试登录页面");
    await page.goto("http://localhost:84/#/login");
    await page.waitForTimeout(3000);
    await page.screenshot({ path: "tests/screenshots/02-login.png" });
    const loginContent = await page.content();
    console.log("登录页面长度:", loginContent.length);

    // 测试文档列表页面
    console.log("3. 测试文档列表页面");
    await page.goto("http://localhost:84/#/document/list");
    await page.waitForTimeout(3000);
    await page.screenshot({ path: "tests/screenshots/03-document-list.png" });
    const docListContent = await page.content();
    console.log("文档列表页面长度:", docListContent.length);
    const docListText = await page.textContent("body");
    console.log("文档列表页面文本:", docListText ? docListText.substring(0, 100) : "无");

    // 测试文档上传页面
    console.log("4. 测试文档上传页面");
    await page.goto("http://localhost:84/#/document/upload");
    await page.waitForTimeout(3000);
    await page.screenshot({ path: "tests/screenshots/04-document-upload.png" });
    const docUploadContent = await page.content();
    const docUploadText = await page.textContent("body");
    console.log("文档上传页面长度:", docUploadContent.length);
    console.log("文档上传页面文本:", docUploadText ? docUploadText.substring(0, 100) : "无");

    await browser.close();
  })();
