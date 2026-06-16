import { useMemo, useState } from "react";
import { api } from "./api";
import { DEFAULT_VENUE_DSL, VenuePage, buildFloorTemplate } from "./venueRenderer";

const FLOOR_TYPES = ["IMAGE_HOTZONE_FLOOR", "MULTI_TAB_FLOOR", "COUPON_FLOOR", "PRODUCT_FLOOR", "RICH_TEXT_FLOOR"];
const DEFAULT_ACTIVITY = {
  name: "父亲节营销会场",
  bizLine: "ECOM",
  startTime: "2026-06-16 10:00:00",
  endTime: "2026-06-30 23:59:59"
};
const DEFAULT_PAGE = {
  activityId: "",
  pageName: "父亲节主会场",
  stageCode: "S1",
  stageName: "预热期",
  startTime: "2026-06-16 10:00:00",
  endTime: "2026-06-30 23:59:59"
};

export default function App() {
  const [busy, setBusy] = useState(false);
  const [lastResult, setLastResult] = useState({});
  const [error, setError] = useState("");
  const [activityForm, setActivityForm] = useState(DEFAULT_ACTIVITY);
  const [pageForm, setPageForm] = useState(DEFAULT_PAGE);
  const [draftForm, setDraftForm] = useState({ pageId: "", operator: "alice" });
  const [dsl, setDsl] = useState(DEFAULT_VENUE_DSL);
  const [selectedFloorId, setSelectedFloorId] = useState(DEFAULT_VENUE_DSL.floors[0].floorId);
  const [newFloorType, setNewFloorType] = useState("PRODUCT_FLOOR");
  const [draggingFloorId, setDraggingFloorId] = useState("");
  const [previewMode, setPreviewMode] = useState(false);
  const [configError, setConfigError] = useState("");
  const [productBulkText, setProductBulkText] = useState("");
  const [smartForm, setSmartForm] = useState({
    pageId: "",
    operator: "alice",
    prompt: "做一个父亲节会场，偏品质礼赠，商品以男装和数码为主",
    category: "男装",
    theme: "父亲节礼赠",
    festival: "父亲节",
    audience: "男性用户",
    targetConversionRate: "0.1",
    saveAsDraft: true
  });
  const selectedFloor = useMemo(
    () => dsl.floors.find((item) => item.floorId === selectedFloorId) || dsl.floors[0],
    [dsl, selectedFloorId]
  );

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      const result = await action();
      setLastResult(result || {});
    } catch (err) {
      setError(err.message || "请求失败");
    } finally {
      setBusy(false);
    }
  }

  function bindValue(setter, key) {
    return (event) => setter((prev) => ({ ...prev, [key]: event.target.value }));
  }

  function updateDslFloor(nextFloor) {
    setDsl((prev) => ({
      ...prev,
      floors: prev.floors.map((item) => (item.floorId === nextFloor.floorId ? nextFloor : item))
    }));
  }

  function reorderFloors(sourceId, targetId) {
    if (!sourceId || !targetId || sourceId === targetId) {
      return;
    }
    setDsl((prev) => {
      const list = [...prev.floors];
      const sourceIndex = list.findIndex((item) => item.floorId === sourceId);
      const targetIndex = list.findIndex((item) => item.floorId === targetId);
      if (sourceIndex < 0 || targetIndex < 0) {
        return prev;
      }
      const [row] = list.splice(sourceIndex, 1);
      list.splice(targetIndex, 0, row);
      return { ...prev, floors: list };
    });
  }

  function duplicateFloor(floorId) {
    setDsl((prev) => {
      const source = prev.floors.find((item) => item.floorId === floorId);
      if (!source) {
        return prev;
      }
      const copy = structuredClone(source);
      copy.floorId = `${source.floorId}_copy_${Date.now().toString().slice(-4)}`;
      return { ...prev, floors: [...prev.floors, copy] };
    });
  }

  function toggleFloorVisible(floorId) {
    setDsl((prev) => ({
      ...prev,
      floors: prev.floors.map((item) => {
        if (item.floorId !== floorId) {
          return item;
        }
        const config = item.config || {};
        return { ...item, config: { ...config, visible: config.visible === false } };
      })
    }));
  }

  function moveFloor(offset) {
    setDsl((prev) => {
      const index = prev.floors.findIndex((item) => item.floorId === selectedFloorId);
      const target = index + offset;
      if (index < 0 || target < 0 || target >= prev.floors.length) {
        return prev;
      }
      const list = [...prev.floors];
      const [row] = list.splice(index, 1);
      list.splice(target, 0, row);
      return { ...prev, floors: list };
    });
  }

  function addFloor() {
    setDsl((prev) => {
      const floor = buildFloorTemplate(newFloorType, prev.floors.length + 1);
      setSelectedFloorId(floor.floorId);
      return { ...prev, floors: [...prev.floors, floor] };
    });
  }

  function removeFloor() {
    setDsl((prev) => {
      if (prev.floors.length <= 1) {
        return prev;
      }
      const list = prev.floors.filter((item) => item.floorId !== selectedFloorId);
      if (!list.some((item) => item.floorId === selectedFloorId)) {
        setSelectedFloorId(list[0].floorId);
      }
      return { ...prev, floors: list };
    });
  }

  function setStyleField(key, value) {
    if (!selectedFloor) {
      return;
    }
    const config = selectedFloor.config || {};
    const style = config.style || {};
    const normalized = key === "padding" || key === "radius" ? Number(value || 0) : value;
    updateDslFloor({
      ...selectedFloor,
      config: {
        ...config,
        style: {
          ...style,
          [key]: normalized
        }
      }
    });
  }

  function updateSelectedConfig(configPatch) {
    if (!selectedFloor) {
      return;
    }
    updateDslFloor({
      ...selectedFloor,
      config: {
        ...(selectedFloor.config || {}),
        ...configPatch
      }
    });
  }

  function updateCoupon(index, key, value) {
    const coupons = [...(selectedFloor.config?.coupons || [])];
    coupons[index] = { ...(coupons[index] || {}), [key]: value };
    updateSelectedConfig({ coupons });
    setConfigError("");
  }

  function addCoupon() {
    const coupons = [...(selectedFloor.config?.coupons || [])];
    coupons.push({
      label: "满99减10",
      threshold: 99,
      discount: 10,
      startTime: "2026-06-16 00:00:00",
      endTime: "2026-06-30 23:59:59",
      desc: "活动券"
    });
    updateSelectedConfig({ coupons });
    setConfigError("");
  }

  function removeCoupon(index) {
    const coupons = [...(selectedFloor.config?.coupons || [])];
    coupons.splice(index, 1);
    updateSelectedConfig({ coupons });
    setConfigError("");
  }

  function updateProduct(index, key, value) {
    const items = [...(selectedFloor.config?.items || [])];
    items[index] = { ...(items[index] || {}), [key]: value };
    updateSelectedConfig({ items });
    setConfigError("");
  }

  function addProduct() {
    const items = [...(selectedFloor.config?.items || [])];
    items.push({
      skuId: `SKU${Date.now().toString().slice(-6)}`,
      name: "新商品",
      imageUrl: "",
      jumpUrl: "https://example.com/p/new-sku",
      tag: "推荐",
      price: "￥99"
    });
    updateSelectedConfig({ items });
    setConfigError("");
  }

  function removeProduct(index) {
    const items = [...(selectedFloor.config?.items || [])];
    items.splice(index, 1);
    updateSelectedConfig({ items });
    setConfigError("");
  }

  function toInputDateTime(value) {
    if (!value) return "";
    return String(value).replace(" ", "T").slice(0, 16);
  }

  function fromInputDateTime(value) {
    if (!value) return "";
    return `${value.replace("T", " ")}:00`;
  }

  function isValidImageUrl(url) {
    if (!url) return false;
    try {
      const parsed = new URL(url);
      return parsed.protocol === "http:" || parsed.protocol === "https:";
    } catch (e) {
      return false;
    }
  }

  function normalizeProduct(row) {
    return {
      skuId: row.skuId || "",
      name: row.name || "",
      imageUrl: row.imageUrl || "",
      jumpUrl: row.jumpUrl || "",
      tag: row.tag || "",
      price: row.price || "",
      imageValid: isValidImageUrl(row.imageUrl || "")
    };
  }

  function parseProductCsv(text) {
    const lines = text
      .split(/\r?\n/)
      .map((line) => line.trim())
      .filter(Boolean);
    if (lines.length < 2) {
      throw new Error("CSV 至少需要表头和一行数据");
    }
    const headers = lines[0].split(",").map((x) => x.trim());
    const required = ["skuId", "name", "imageUrl", "jumpUrl", "tag", "price"];
    const missed = required.filter((k) => !headers.includes(k));
    if (missed.length > 0) {
      throw new Error(`CSV 表头缺少字段: ${missed.join(", ")}`);
    }
    return lines.slice(1).map((line) => {
      const cols = line.split(",").map((x) => x.trim());
      const obj = {};
      headers.forEach((h, idx) => {
        obj[h] = cols[idx] || "";
      });
      return normalizeProduct(obj);
    });
  }

  function importProductsBulk() {
    if (selectedFloor?.type !== "PRODUCT_FLOOR") {
      return;
    }
    if (!productBulkText.trim()) {
      setConfigError("请先粘贴 CSV 或 JSON 内容");
      return;
    }
    try {
      let items = [];
      const raw = productBulkText.trim();
      if (raw.startsWith("[")) {
        const parsed = JSON.parse(raw);
        if (!Array.isArray(parsed)) {
          throw new Error("JSON 必须是数组");
        }
        items = parsed.map((row) => normalizeProduct(row || {}));
      } else {
        items = parseProductCsv(raw);
      }
      if (items.length === 0) {
        throw new Error("未解析到商品数据");
      }
      updateSelectedConfig({ items });
      const invalidCount = items.filter((it) => !it.imageValid).length;
      setConfigError(invalidCount > 0 ? `已导入 ${items.length} 条，发现 ${invalidCount} 条图片URL无效` : "");
    } catch (e) {
      setConfigError(e.message || "批量导入失败");
    }
  }

  function validateBusinessConfig(currentDsl) {
    const floors = currentDsl?.floors || [];
    for (const floor of floors) {
      if (floor.type === "COUPON_FLOOR") {
        const coupons = floor.config?.coupons || [];
        for (let i = 0; i < coupons.length; i += 1) {
          const c = coupons[i];
          const threshold = Number(c.threshold);
          const discount = Number(c.discount);
          if (!Number.isFinite(threshold) || !Number.isFinite(discount)) {
            return `${floor.floorId} 第${i + 1}张券门槛/优惠必须是数值`;
          }
          if (threshold <= 0 || discount <= 0) {
            return `${floor.floorId} 第${i + 1}张券门槛/优惠必须大于0`;
          }
          if (threshold < discount) {
            return `${floor.floorId} 第${i + 1}张券门槛不能小于优惠`;
          }
          if (!c.startTime || !c.endTime) {
            return `${floor.floorId} 第${i + 1}张券必须填写生效时间`;
          }
          if (c.startTime >= c.endTime) {
            return `${floor.floorId} 第${i + 1}张券开始时间必须早于结束时间`;
          }
        }
      }
      if (floor.type === "PRODUCT_FLOOR") {
        const items = floor.config?.items || [];
        for (let i = 0; i < items.length; i += 1) {
          const it = items[i];
          if (!it.skuId || !it.name) {
            return `${floor.floorId} 第${i + 1}个商品缺少 skuId 或 name`;
          }
          if (!isValidImageUrl(it.imageUrl || "")) {
            return `${floor.floorId} 第${i + 1}个商品图片URL不合法`;
          }
        }
      }
    }
    return "";
  }

  function updateTab(index, key, value) {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    tabs[index] = { ...(tabs[index] || { items: [] }), [key]: value };
    updateSelectedConfig({ tabs });
  }

  function addTab() {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    tabs.push({ name: `Tab${tabs.length + 1}`, items: ["商品A", "商品B"] });
    updateSelectedConfig({ tabs });
  }

  function removeTab(index) {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    tabs.splice(index, 1);
    updateSelectedConfig({ tabs });
  }

  function updateTabItem(tabIndex, itemIndex, value) {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    const items = [...(tabs[tabIndex]?.items || [])];
    items[itemIndex] = value;
    tabs[tabIndex] = { ...(tabs[tabIndex] || {}), items };
    updateSelectedConfig({ tabs });
  }

  function addTabItem(tabIndex) {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    const items = [...(tabs[tabIndex]?.items || [])];
    items.push("新条目");
    tabs[tabIndex] = { ...(tabs[tabIndex] || {}), items };
    updateSelectedConfig({ tabs });
  }

  function removeTabItem(tabIndex, itemIndex) {
    const tabs = [...(selectedFloor.config?.tabs || [])];
    const items = [...(tabs[tabIndex]?.items || [])];
    items.splice(itemIndex, 1);
    tabs[tabIndex] = { ...(tabs[tabIndex] || {}), items };
    updateSelectedConfig({ tabs });
  }

  async function createActivityAndUse() {
    const created = await api.createActivity(activityForm);
    setPageForm((prev) => ({ ...prev, activityId: created.activityId }));
    return created;
  }

  async function createPageAndUse() {
    const created = await api.createPage(pageForm);
    setDraftForm((prev) => ({ ...prev, pageId: created.pageId }));
    setSmartForm((prev) => ({ ...prev, pageId: created.pageId }));
    return created;
  }

  const prettyResult = useMemo(() => JSON.stringify(lastResult, null, 2), [lastResult]);
  const pageTheme = dsl.pageMeta?.themeColor || "#ff2d55";

  return (
    <div className="studio-page">
      <header className="studio-header">
        <h1>会场智能搭建 Studio</h1>
        <p>左侧搭建配置，右侧实时预览（与 H5 渲染同组件）。</p>
      </header>
      <div className="studio-layout">
        <section className="studio-left">
          <div className="panel">
            <h3>步骤 1：创建活动和页面</h3>
            <label>活动名称<input value={activityForm.name} onChange={bindValue(setActivityForm, "name")} /></label>
            <label>业务线<input value={activityForm.bizLine} onChange={bindValue(setActivityForm, "bizLine")} /></label>
            <button disabled={busy} onClick={() => run(createActivityAndUse)}>创建活动并回填ID</button>
            <label>activityId<input value={pageForm.activityId} onChange={bindValue(setPageForm, "activityId")} /></label>
            <label>页面名<input value={pageForm.pageName} onChange={bindValue(setPageForm, "pageName")} /></label>
            <button disabled={busy} onClick={() => run(createPageAndUse)}>创建页面并回填pageId</button>
          </div>

          <div className="panel">
            <h3>步骤 2：手动搭建</h3>
            <div className="row">
              <select value={newFloorType} onChange={(e) => setNewFloorType(e.target.value)}>
                {FLOOR_TYPES.map((type) => (
                  <option key={type} value={type}>{type}</option>
                ))}
              </select>
              <button onClick={addFloor}>新增楼层</button>
            </div>
            <div className="canvas-head">
              <strong>拖拽画布区</strong>
              <button onClick={() => setPreviewMode((v) => !v)}>{previewMode ? "退出预览" : "预览模式"}</button>
            </div>
            <div className={`floor-list canvas ${previewMode ? "preview" : ""}`}>
              {dsl.floors.map((item) => (
                <div
                  key={item.floorId}
                  draggable
                  onDragStart={() => setDraggingFloorId(item.floorId)}
                  onDragOver={(event) => event.preventDefault()}
                  onDrop={() => reorderFloors(draggingFloorId, item.floorId)}
                  className={`canvas-floor ${item.floorId === selectedFloorId ? "active" : ""} ${
                    item.config?.visible === false ? "hidden" : ""
                  }`}
                >
                  <button
                    className="canvas-floor-main"
                    onClick={() => setSelectedFloorId(item.floorId)}
                    title={item.floorId}
                  >
                    <span>{item.floorId}</span>
                    <small>{item.type}</small>
                  </button>
                  {!previewMode ? (
                    <div className="canvas-floor-actions">
                      <button onClick={() => duplicateFloor(item.floorId)}>复制</button>
                      <button onClick={() => toggleFloorVisible(item.floorId)}>
                        {item.config?.visible === false ? "显示" : "隐藏"}
                      </button>
                    </div>
                  ) : null}
                </div>
              ))}
            </div>
            {selectedFloor && !previewMode ? (
              <div className="floor-form">
                <label>floorId<input value={selectedFloor.floorId} onChange={(e) => updateDslFloor({ ...selectedFloor, floorId: e.target.value })} /></label>
                <label>
                  type
                  <select value={selectedFloor.type} onChange={(e) => updateDslFloor({ ...selectedFloor, type: e.target.value })}>
                    {FLOOR_TYPES.map((type) => (
                      <option key={type} value={type}>{type}</option>
                    ))}
                  </select>
                </label>
                <label>config.title
                  <input
                    value={selectedFloor.config?.title || ""}
                    onChange={(e) =>
                      updateDslFloor({
                        ...selectedFloor,
                        config: { ...(selectedFloor.config || {}), title: e.target.value }
                      })
                    }
                  />
                </label>
                {selectedFloor.type === "COUPON_FLOOR" ? (
                  <div className="typed-editor">
                    <div className="typed-head">
                      <strong>券楼层专属配置</strong>
                      <button onClick={addCoupon}>新增券</button>
                    </div>
                    {(selectedFloor.config?.coupons || []).map((coupon, idx) => (
                      <div className="typed-row coupon-row" key={`coupon-${idx}`}>
                        <input
                          value={coupon.label || ""}
                          onChange={(e) => updateCoupon(idx, "label", e.target.value)}
                          placeholder="券标题"
                        />
                        <input
                          value={coupon.threshold ?? ""}
                          onChange={(e) => updateCoupon(idx, "threshold", Number(e.target.value || 0))}
                          placeholder="门槛 threshold"
                        />
                        <input
                          value={coupon.discount ?? ""}
                          onChange={(e) => updateCoupon(idx, "discount", Number(e.target.value || 0))}
                          placeholder="优惠 discount"
                        />
                        <input
                          type="datetime-local"
                          value={toInputDateTime(coupon.startTime)}
                          onChange={(e) => updateCoupon(idx, "startTime", fromInputDateTime(e.target.value))}
                          placeholder="开始时间"
                        />
                        <input
                          type="datetime-local"
                          value={toInputDateTime(coupon.endTime)}
                          onChange={(e) => updateCoupon(idx, "endTime", fromInputDateTime(e.target.value))}
                          placeholder="结束时间"
                        />
                        <input
                          value={coupon.desc || ""}
                          onChange={(e) => updateCoupon(idx, "desc", e.target.value)}
                          placeholder="券说明"
                        />
                        <button className="danger" onClick={() => removeCoupon(idx)}>删</button>
                      </div>
                    ))}
                  </div>
                ) : null}
                {selectedFloor.type === "PRODUCT_FLOOR" ? (
                  <div className="typed-editor">
                    <div className="typed-head">
                      <strong>商品楼层专属配置</strong>
                      <button onClick={addProduct}>新增商品</button>
                    </div>
                    <label>批量导入（CSV 或 JSON 数组）</label>
                    <textarea
                      rows={5}
                      value={productBulkText}
                      onChange={(e) => setProductBulkText(e.target.value)}
                      placeholder={"CSV示例: skuId,name,imageUrl,jumpUrl,tag,price\nSKU1,商品A,https://img.com/a.png,https://x.com/a,热销,￥99"}
                    />
                    <button onClick={importProductsBulk}>导入到商品列表</button>
                    {(selectedFloor.config?.items || []).map((item, idx) => (
                      <div className="typed-row product-row" key={`item-${idx}`}>
                        <input
                          value={item.skuId || ""}
                          onChange={(e) => updateProduct(idx, "skuId", e.target.value)}
                          placeholder="skuId"
                        />
                        <input
                          value={item.name || ""}
                          onChange={(e) => updateProduct(idx, "name", e.target.value)}
                          placeholder="商品名"
                        />
                        <input
                          value={item.price || ""}
                          onChange={(e) => updateProduct(idx, "price", e.target.value)}
                          placeholder="价格"
                        />
                        <input
                          value={item.tag || ""}
                          onChange={(e) => updateProduct(idx, "tag", e.target.value)}
                          placeholder="标签 tag"
                        />
                        <input
                          value={item.imageUrl || ""}
                          onChange={(e) => updateProduct(idx, "imageUrl", e.target.value.trim())}
                          placeholder="图片地址 imageUrl"
                        />
                        <input
                          value={item.jumpUrl || ""}
                          onChange={(e) => updateProduct(idx, "jumpUrl", e.target.value)}
                          placeholder="跳转地址 jumpUrl"
                        />
                        <button className="danger" onClick={() => removeProduct(idx)}>删</button>
                        <span className={`url-state ${isValidImageUrl(item.imageUrl || "") ? "ok" : "bad"}`}>
                          {isValidImageUrl(item.imageUrl || "") ? "图片URL有效" : "图片URL无效"}
                        </span>
                      </div>
                    ))}
                  </div>
                ) : null}
                {selectedFloor.type === "MULTI_TAB_FLOOR" ? (
                  <div className="typed-editor">
                    <div className="typed-head">
                      <strong>Tab楼层专属配置</strong>
                      <button onClick={addTab}>新增Tab</button>
                    </div>
                    {(selectedFloor.config?.tabs || []).map((tab, tabIdx) => (
                      <div className="tab-editor" key={`tab-${tabIdx}`}>
                        <div className="typed-row">
                          <input
                            value={tab.name || ""}
                            onChange={(e) => updateTab(tabIdx, "name", e.target.value)}
                            placeholder="Tab名称"
                          />
                          <button className="danger" onClick={() => removeTab(tabIdx)}>删除Tab</button>
                        </div>
                        <div className="tab-items">
                          {(tab.items || []).map((it, itemIdx) => (
                            <div className="typed-row" key={`tab-item-${tabIdx}-${itemIdx}`}>
                              <input
                                value={it}
                                onChange={(e) => updateTabItem(tabIdx, itemIdx, e.target.value)}
                                placeholder="Tab条目"
                              />
                              <button className="danger" onClick={() => removeTabItem(tabIdx, itemIdx)}>删</button>
                            </div>
                          ))}
                        </div>
                        <button onClick={() => addTabItem(tabIdx)}>新增Tab条目</button>
                      </div>
                    ))}
                  </div>
                ) : null}
                <h4>装修参数面板</h4>
                <label>背景色<input type="color" value={selectedFloor.config?.style?.bgColor || "#ffffff"} onChange={(e) => setStyleField("bgColor", e.target.value)} /></label>
                <label>文字色<input type="color" value={selectedFloor.config?.style?.textColor || "#0f172a"} onChange={(e) => setStyleField("textColor", e.target.value)} /></label>
                <label>内边距 <input type="range" min="0" max="32" value={selectedFloor.config?.style?.padding ?? 10} onChange={(e) => setStyleField("padding", e.target.value)} /></label>
                <label>圆角 <input type="range" min="0" max="28" value={selectedFloor.config?.style?.radius ?? 12} onChange={(e) => setStyleField("radius", e.target.value)} /></label>
                <label>背景图URL <input value={selectedFloor.config?.style?.bgImage || ""} onChange={(e) => setStyleField("bgImage", e.target.value)} /></label>
                <div className="row">
                  <button onClick={() => moveFloor(-1)}>上移</button>
                  <button onClick={() => moveFloor(1)}>下移</button>
                  <button className="danger" onClick={removeFloor}>删除</button>
                </div>
              </div>
            ) : null}
            <label>pageId<input value={draftForm.pageId} onChange={bindValue(setDraftForm, "pageId")} /></label>
            <label>operator<input value={draftForm.operator} onChange={bindValue(setDraftForm, "operator")} /></label>
            <button
              disabled={busy || !draftForm.pageId}
              onClick={() =>
                run(async () => {
                  const message = validateBusinessConfig(dsl);
                  if (message) {
                    setConfigError(message);
                    throw new Error(message);
                  }
                  setConfigError("");
                  return api.saveDraft(draftForm.pageId, { operator: draftForm.operator, pageDsl: dsl });
                })
              }
            >
              保存手动草稿
            </button>
          </div>

          <div className="panel">
            <h3>步骤 3：智能搭建</h3>
            <label>pageId<input value={smartForm.pageId} onChange={bindValue(setSmartForm, "pageId")} /></label>
            <label>提示词<textarea rows={3} value={smartForm.prompt} onChange={bindValue(setSmartForm, "prompt")} /></label>
            <label>主题<input value={smartForm.theme} onChange={bindValue(setSmartForm, "theme")} /></label>
            <button
              disabled={busy || !smartForm.pageId}
              onClick={() =>
                run(async () => {
                  const result = await api.smartBuild(smartForm.pageId, {
                    ...smartForm,
                    targetConversionRate: Number(smartForm.targetConversionRate)
                  });
                  if (result.generatedDsl) {
                    setDsl(result.generatedDsl);
                    setSelectedFloorId(result.generatedDsl.floors?.[0]?.floorId || "");
                  }
                  return result;
                })
              }
            >
              生成智能会场并同步预览
            </button>
          </div>

          {error ? <p className="error">{error}</p> : null}
          {configError ? <p className="warn">{configError}</p> : null}
          <pre>{prettyResult}</pre>
        </section>

        <section className="studio-right">
          <div className="phone-frame">
            <VenuePage dsl={{ ...dsl, pageMeta: { ...(dsl.pageMeta || {}), themeColor: pageTheme } }} />
          </div>
        </section>
      </div>
    </div>
  );
}
