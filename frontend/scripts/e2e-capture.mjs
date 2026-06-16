import { chromium, devices } from "playwright";
import fs from "fs/promises";

const idsRaw = await fs.readFile(new URL("../../docs/e2e/ids.env", import.meta.url), "utf-8");
const ids = Object.fromEntries(
  idsRaw
    .trim()
    .split("\n")
    .map((line) => line.split("="))
);

const browser = await chromium.launch();

try {
  const desktop = await browser.newContext({
    ...devices["Desktop Chrome"]
  });
  const bPage = await desktop.newPage();
  await bPage.goto("http://localhost:5173", { waitUntil: "networkidle" });
  await bPage.fill('input[value=""][placeholder=""]', ids.PAGE_ID).catch(() => {});
  await bPage.screenshot({
    path: new URL("../../docs/e2e/b_console_home.png", import.meta.url).pathname,
    fullPage: true
  });
  await desktop.close();

  const mobile = await browser.newContext({
    ...devices["iPhone 13"]
  });
  const h5Page = await mobile.newPage();
  await h5Page.goto("http://localhost:5174", { waitUntil: "networkidle" });
  await h5Page.fill('input[placeholder="PAGE2001"]', ids.PAGE_ID);
  await h5Page.click("button:has-text('拉取渲染数据')");
  await h5Page.waitForTimeout(1200);
  await h5Page.screenshot({
    path: new URL("../../docs/e2e/h5_render.png", import.meta.url).pathname,
    fullPage: true
  });
  await h5Page.click("button:has-text('上报 CLICK')");
  await h5Page.waitForTimeout(500);
  await h5Page.screenshot({
    path: new URL("../../docs/e2e/h5_event.png", import.meta.url).pathname,
    fullPage: true
  });
  await mobile.close();
} finally {
  await browser.close();
}
