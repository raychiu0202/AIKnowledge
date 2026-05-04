import { test, expect } from "@playwright/test";

test("直接URL访问测试", async ({ page }) => {
  console.log("直接访问文档页面URL...");

  try {
    // 直接访问文档列表URL
    await page.goto("http://localhost:84/#/document/list");
    await page.waitForTimeout(3000);
    await page.screenshot({ path: "tests/screenshots/direct-url-test.png" });

    const content = await page.content();
    const text = await page.textContent("body");
    
    console.log("页面内容长度:", content.length);
    console.log("页面文本:", text ? text.substring(0, 100) : "无");
    console.log("是否有文档列表:", text ? text.includes("文档") : false);
    console.log("是否有上传:", text ? text.includes("上传") : false);
    console.log("是否有表格:", text ? text.includes("table") : false);
    
    // 检查路由相关
    const hasRouteContent = text && (text.includes("/document/list") || text.includes("document/list"));
    console.log("是否有路由内容:", hasRouteContent);

    expect(content.length).toBeGreaterThan(0);
  } catch (error) {
    console.error("测试失败:", error);
    throw error;
  }
});
