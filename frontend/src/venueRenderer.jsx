import { useMemo, useState } from "react";

export const DEFAULT_VENUE_DSL = {
  schemaVersion: "2.0.0",
  pageMeta: {
    title: "父亲节会场",
    themeColor: "#ff2d55"
  },
  floors: [
    {
      floorId: "hero_banner",
      type: "IMAGE_HOTZONE_FLOOR",
      config: {
        title: "致敬奋斗的你",
        subTitle: "父亲节品质礼赠",
        visible: true,
        style: {
          bgColor: "",
          textColor: "",
          padding: 10,
          radius: 12,
          bgImage: ""
        },
        tags: ["低至5折", "限时加码", "爆款直降"]
      }
    },
    {
      floorId: "category_quick",
      type: "MULTI_TAB_FLOOR",
      config: {
        title: "精选会场",
        visible: true,
        style: {
          bgColor: "",
          textColor: "",
          padding: 10,
          radius: 12,
          bgImage: ""
        },
        tabs: [
          { name: "服饰", items: ["男装", "衬衫", "T恤", "鞋靴"] },
          { name: "数码", items: ["耳机", "手机", "平板", "配件"] },
          { name: "日百", items: ["纸品", "家清", "粮油", "零食"] }
        ]
      }
    },
    {
      floorId: "coupon_boost",
      type: "COUPON_FLOOR",
      config: {
        title: "优惠好券",
        visible: true,
        style: {
          bgColor: "",
          textColor: "",
          padding: 10,
          radius: 12,
          bgImage: ""
        },
        coupons: [
          { label: "满99减20", threshold: 99, discount: 20, startTime: "2026-06-16 00:00:00", endTime: "2026-06-30 23:59:59", desc: "全场通用" },
          { label: "满199减30", threshold: 199, discount: 30, startTime: "2026-06-16 00:00:00", endTime: "2026-06-30 23:59:59", desc: "父亲节专享" },
          { label: "满299减60", threshold: 299, discount: 60, startTime: "2026-06-16 00:00:00", endTime: "2026-06-30 23:59:59", desc: "品牌爆品" }
        ]
      }
    },
    {
      floorId: "hot_products",
      type: "PRODUCT_FLOOR",
      config: {
        title: "超市爆款",
        visible: true,
        style: {
          bgColor: "",
          textColor: "",
          padding: 10,
          radius: 12,
          bgImage: ""
        },
        items: [
          {
            skuId: "SKU10001",
            name: "父亲节礼盒",
            imageUrl: "https://dummyimage.com/240x240/ffd6de/111827&text=Gift",
            jumpUrl: "https://example.com/p/sku10001",
            tag: "节日礼赠",
            price: "￥88.8"
          },
          {
            skuId: "SKU10002",
            name: "男士T恤",
            imageUrl: "https://dummyimage.com/240x240/dbeafe/111827&text=Tee",
            jumpUrl: "https://example.com/p/sku10002",
            tag: "热销",
            price: "￥129"
          },
          {
            skuId: "SKU10003",
            name: "无线耳机",
            imageUrl: "https://dummyimage.com/240x240/e2e8f0/111827&text=Audio",
            jumpUrl: "https://example.com/p/sku10003",
            tag: "新品",
            price: "￥299"
          },
          {
            skuId: "SKU10004",
            name: "剃须刀",
            imageUrl: "https://dummyimage.com/240x240/fef3c7/111827&text=Shaver",
            jumpUrl: "https://example.com/p/sku10004",
            tag: "品牌爆款",
            price: "￥199"
          }
        ]
      }
    }
  ]
};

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
          <span key={`${tag}-${idx}`} className="venue-chip">
            {tag}
          </span>
        ))}
      </div>
    </section>
  );
}

function CouponFloor({ config, onTrackClick }) {
  return (
    <section className="venue-floor" style={floorStyle(config)}>
      <div className="venue-floor-head">
        <h4>{config.title || "优惠券楼层"}</h4>
      </div>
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
      <div className="venue-floor-head">
        <h4>{config.title || "商品楼层"}</h4>
      </div>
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
      <div className="venue-floor-head">
        <h4>{config.title || "Tab楼层"}</h4>
      </div>
      <div className="venue-tab-bar" data-floor={floorId}>
        {tabs.map((tab) => (
          <button
            key={tab.name}
            className={tab.name === selected.name ? "active" : ""}
            onClick={() => setActive(tab.name)}
          >
            {tab.name}
          </button>
        ))}
      </div>
      <div className="venue-tab-items">
        {(selected.items || []).map((item, idx) => (
          <button key={`${item}-${idx}`} onClick={onTrackClick}>
            {item}
          </button>
        ))}
      </div>
    </section>
  );
}

function RichTextFloor({ config }) {
  return (
    <section className="venue-floor venue-note" style={floorStyle(config)}>
      {config.title || "活动说明"}
    </section>
  );
}

export function VenuePage({ dsl, onTrackClick }) {
  const data = dsl || DEFAULT_VENUE_DSL;
  const floors = (data.floors || []).filter((item) => item?.config?.visible !== false);
  return (
    <div className="venue-shell">
      <header className="venue-top" style={{ background: data.pageMeta?.themeColor || "#ff2d55" }}>
        <h3>{data.pageMeta?.title || "会场首页"}</h3>
      </header>
      <main className="venue-content">
        {floors.map((floor) => {
          const config = floor.config || {};
          if (floor.type === "IMAGE_HOTZONE_FLOOR") {
            return <HeroFloor key={floor.floorId} config={config} />;
          }
          if (floor.type === "COUPON_FLOOR") {
            return <CouponFloor key={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          }
          if (floor.type === "PRODUCT_FLOOR") {
            return <ProductFloor key={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          }
          if (floor.type === "MULTI_TAB_FLOOR") {
            return <TabFloor key={floor.floorId} floorId={floor.floorId} config={config} onTrackClick={onTrackClick} />;
          }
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

export function buildFloorTemplate(type, index) {
  const baseStyle = {
    bgColor: "",
    textColor: "",
    padding: 10,
    radius: 12,
    bgImage: ""
  };
  if (type === "IMAGE_HOTZONE_FLOOR") {
    return {
      floorId: `hero_${index}`,
      type,
      config: { title: "主视觉楼层", subTitle: "请编辑文案", visible: true, style: baseStyle, tags: ["新品", "折扣", "精选"] }
    };
  }
  if (type === "COUPON_FLOOR") {
    return {
      floorId: `coupon_${index}`,
      type,
      config: {
        title: "优惠券楼层",
        visible: true,
        style: baseStyle,
        coupons: [
          { label: "满99减10", threshold: 99, discount: 10, startTime: "2026-06-16 00:00:00", endTime: "2026-06-30 23:59:59", desc: "新人券" },
          { label: "满199减30", threshold: 199, discount: 30, startTime: "2026-06-16 00:00:00", endTime: "2026-06-30 23:59:59", desc: "活动券" }
        ]
      }
    };
  }
  if (type === "MULTI_TAB_FLOOR") {
    return {
      floorId: `tab_${index}`,
      type,
      config: {
        title: "分类楼层",
        visible: true,
        style: baseStyle,
        tabs: [
          { name: "Tab1", items: ["商品A", "商品B", "商品C"] },
          { name: "Tab2", items: ["商品D", "商品E", "商品F"] }
        ]
      }
    };
  }
  return {
    floorId: `product_${index}`,
    type: "PRODUCT_FLOOR",
      config: {
      title: "商品楼层",
        visible: true,
        style: baseStyle,
      items: [
          { skuId: "SKU2001", name: "商品1", imageUrl: "", jumpUrl: "https://example.com/p/sku2001", tag: "推荐", price: "￥99" },
          { skuId: "SKU2002", name: "商品2", imageUrl: "", jumpUrl: "https://example.com/p/sku2002", tag: "热销", price: "￥129" },
          { skuId: "SKU2003", name: "商品3", imageUrl: "", jumpUrl: "https://example.com/p/sku2003", tag: "新品", price: "￥159" },
          { skuId: "SKU2004", name: "商品4", imageUrl: "", jumpUrl: "https://example.com/p/sku2004", tag: "折扣", price: "￥199" }
      ]
    }
  };
}
