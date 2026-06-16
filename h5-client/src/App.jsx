import { useMemo, useState } from "react";
import { renderPage, trackEvent } from "./api";
import { VenuePage } from "./venueRenderer";

function detectChannel() {
  const ua = navigator.userAgent.toLowerCase();
  if (/iphone|ipad|ipod|ios/.test(ua)) {
    return "ios";
  }
  if (/android/.test(ua)) {
    return "android";
  }
  return "h5";
}

function makeUserId() {
  const key = "promo_h5_uid";
  const old = localStorage.getItem(key);
  if (old) {
    return old;
  }
  const value = `u_${Math.random().toString(36).slice(2, 10)}`;
  localStorage.setItem(key, value);
  return value;
}

export default function App() {
  const [form, setForm] = useState({
    pageId: "",
    userId: makeUserId(),
    channel: detectChannel(),
    appVersion: "1.0.0"
  });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [renderData, setRenderData] = useState(null);
  const [lastEventResult, setLastEventResult] = useState("暂无");

  const dsl = useMemo(() => renderData?.dsl || null, [renderData]);

  function setField(key, value) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  async function onRender() {
    if (!form.pageId) {
      setError("请填写 pageId");
      return;
    }
    setBusy(true);
    setError("");
    try {
      const data = await renderPage(form.pageId, form.userId, form.channel, form.appVersion);
      setRenderData(data);
      setLastEventResult("已自动记录 IMPRESSION");
    } catch (err) {
      setError(err.message || "渲染失败");
    } finally {
      setBusy(false);
    }
  }

  async function onTrack(eventType) {
    if (!renderData?.pageId || !renderData?.versionId) {
      setError("请先完成渲染");
      return;
    }
    setBusy(true);
    setError("");
    try {
      await trackEvent(renderData.pageId, {
        userId: form.userId,
        versionId: renderData.versionId,
        eventType
      });
      setLastEventResult(`${eventType} 上报成功`);
    } catch (err) {
      setError(err.message || `${eventType} 上报失败`);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="app">
      <header className="top">
        <h1>Promotion Venue H5</h1>
        <p>C端渲染页（iOS/Android WebView 自适配）</p>
      </header>

      <section className="panel">
        <label>
          pageId
          <input value={form.pageId} onChange={(e) => setField("pageId", e.target.value)} placeholder="PAGE2001" />
        </label>
        <label>
          userId
          <input value={form.userId} onChange={(e) => setField("userId", e.target.value)} />
        </label>
        <label>
          channel
          <select value={form.channel} onChange={(e) => setField("channel", e.target.value)}>
            <option value="ios">ios</option>
            <option value="android">android</option>
            <option value="h5">h5</option>
          </select>
        </label>
        <label>
          appVersion
          <input value={form.appVersion} onChange={(e) => setField("appVersion", e.target.value)} />
        </label>
        <button disabled={busy} onClick={onRender}>
          拉取渲染数据
        </button>
        <div className="events">
          <button disabled={busy || !renderData} onClick={() => onTrack("CLICK")}>
            上报 CLICK
          </button>
          <button disabled={busy || !renderData} onClick={() => onTrack("CONVERSION")}>
            上报 CONVERSION
          </button>
        </div>
        {error ? <p className="error">{error}</p> : null}
        <p className="event-msg">{lastEventResult}</p>
      </section>

      {renderData ? (
        <section className="result">
          <div className="page-info">
            <p>pageId: {renderData.pageId}</p>
            <p>versionId: {renderData.versionId}</p>
            <p>stageCode: {renderData.stageCode}</p>
          </div>
          <VenuePage dsl={dsl} onTrackClick={() => onTrack("CLICK")} />
        </section>
      ) : (
        <section className="placeholder">暂无渲染结果，请先拉取页面。</section>
      )}
    </div>
  );
}
