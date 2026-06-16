import { useMemo, useState } from "react";

function floorStyle(config) {
  const styleCfg = config.style || {};
  const style = {
    padding: `${Number(styleCfg.padding || 10)}px`,
    borderRadius: `${Number(styleCfg.radius || 12)}px`
  };
  if (styleCfg.bgColor) {
    style.background = styleCfg.bgColor;
  }
  if (styleCfg.textColor) {
    style.color = styleCfg.textColor;
  }
  if (styleCfg.bgImage) {
    style.backgroundImage = `url(${styleCfg.bgImage})`;
    style.backgroundSize = "cover";
    style.backgroundPosition = "center";
  }
  return style;
}

function HeroFloor({ config }) {
  return (
    <section className="venue-floor venue-hero" style={floorStyle(config)}>
      <div className="venue-hero-title">{config.title || "会场主视觉"}</div>
      <div className="venue-hero-sub">{config.subTitle || "主题活动"}</div>
      <div className="venue-chip-row">
        {(config.tags || []).map((tag, idx) => (
          <span key={`${tag}-${idx}`} className="venue-chip">{tag}</span>
        ))}
      </div>
    </section>
  );
}

function CouponFloor({ config, onTrackClick }) {
  return (
    <section className="venue-floor" style={floorStyle(config)}>
      <div className="venue-floor-head"><h4>{config.title || "优惠券楼层"}</h4></div>
      <div className="venue-coupon-list">
        {(config.coupons || []).map((coupon, idx) => (
          <button key={`${coupon.label}-${idx}`} className="venue-coupon" onClick={onTrackClick}>
            <strong>{coupon.label}</strong>
            <em>{`满${coupon.threshold || 0}减${coupon.discount || 0}`}</em>
            <span>{coupon.desc}</span>
            <small>{`${coupon.startTime || ""} ~ ${coupon.endTime || ""}`}</small>
          </button>
        ))}
      </div>
    </section>
  );
}

function ProductFloor({ config, onTrackClick }) {
  return (
    <section className="venue-floor" style={floorStyle(config)}>
      <div className="venue-floor-head"><h4>{config.title || "商品楼层"}</h4></div>
      <div className="venue-grid">
        {(config.items || []).map((item, idx) => (
          <button key={`${item.name}-${idx}`} className="venue-product-card" onClick={onTrackClick}>
            <div
              className="venue-thumb"
              style={
                item.imageUrl
                  ? { backgroundImage: `url(${item.imageUrl})`, backgroundSize: "cover", backgroundPosition: "center" }
                  : undefined
              }
            />
            <div className="venue-item-tag">{item.tag || "推荐"}</div>
            <p>{item.name}</p>
            <span className="venue-item-sku">{item.skuId || "-"}</span>
            <span className="venue-item-url">{item.jumpUrl || "-"}</span>
            <strong>{item.price}</strong>
          </button>
        ))}
      </div>
    </section>
  );
}

function TabFloor({ config, floorId, onTrackClick }) {
  const initial = config.tabs?.[0]?.name || "";
  const [active, setActive] = useState(initial);
  const tabs = config.tabs || [];
  const selected = useMemo(
    () => tabs.find((item) => item.name === active) || tabs[0] || { items: [] },
    [tabs, active]
  );
  return (
    <section className="venue-floor" style={floorStyle(config)}>
      <div className="venue-floor-head"><h4>{config.title || "分类楼层"}</h4></div>
      <div className="venue-tab-bar" data-floor={floorId}>
        {tabs.map((tab) => (
          <button key={tab.name} className={tab.name === selected.name ? "active" : ""} onClick={() => setActive(tab.name)}>
            {tab.name}
          </button>
        ))}
      </div>
      <div className="venue-tab-items">
        {(selected.items || []).map((item, idx) => (
          <button key={`${item}-${idx}`} onClick={onTrackClick}>{item}</button>
        ))}
      </div>
    </section>
  );
}

function RichTextFloor({ config }) {
  return <section className="venue-floor venue-note" style={floorStyle(config)}>{config.title || "活动说明"}</section>;
}

export function VenuePage({ dsl, onTrackClick }) {
  const data = dsl || { floors: [] };
  const floors = (data.floors || []).filter((item) => item?.config?.visible !== false);
  return (
    <div className="venue-shell">
      <header className="venue-top" style={{ background: data.pageMeta?.themeColor || "#ff2d55" }}>
        <h3>{data.pageMeta?.title || "会场首页"}</h3>
      </header>
      <main className="venue-content">
        {floors.map((floor) => {
          const config = floor.config || {};
          if (floor.type === "IMAGE_HOTZONE_FLOOR") return <HeroFloor key={floor.floorId} config={config} />;
          if (floor.type === "COUPON_FLOOR") return <CouponFloor key={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          if (floor.type === "PRODUCT_FLOOR") return <ProductFloor key={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          if (floor.type === "MULTI_TAB_FLOOR") return <TabFloor key={floor.floorId} floorId={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          return <RichTextFloor key={floor.floorId} config={config} />;
        })}
      </main>
      <footer className="venue-bottom">
        <span>首页</span>
        <span>分类</span>
        <span>购物车</span>
        <span>我的</span>
      </footer>
    </div>
  );
}
