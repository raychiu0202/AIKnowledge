import { test, expect } from "@playwright/test";

test.describe("Test", () => {
  test("test", async ({ page }) => {
    await page.goto("http://localhost:84/");
    await page.waitForTimeout(5000);
    await page.screenshot({ path: "tests/screenshots/test.png" });
    console.log("测试完成");
  });
});
