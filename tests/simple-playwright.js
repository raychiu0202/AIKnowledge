const { chromium } = require("playwright");

(async () => {
  const browser = await chromium.launch({ headless: false, slowMo: 1000 });
  const page = await browser.newPage();
  
  try {
    console.log("开始Playwright测试");
    
    // 测试1: 首页
    await page.goto("http://localhost:84/");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/1-home.png" });
    const html1 = await page.content();
    console.log("首页内容长度:", html1.length);
    
    // 测试2: 文档列表
    await page.goto("http://localhost:84/#/document/list");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/2-doc-list.png" });
    const html2 = await page.content();
    const text2 = await page.textContent("body");
    console.log("文档列表文本:", text2 ? text2.substring(0, 100) : "无");
    
    // 测试3: 文档上传
    await page.goto("http://localhost:84/#/document/upload");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/3-doc-upload.png" });
    const html3 = await page.content();
    const text3 = await page.textContent("body");
    console.log("文档上传文本:", text3 ? text3.substring(0, 100) : "无");
    
    await browser.close();
    console.log("测试完成");
    
  } catch (error) {
    console.error("测试失败:", error);
    await browser.close();
  }
})();
