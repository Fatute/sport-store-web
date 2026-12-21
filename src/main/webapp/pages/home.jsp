<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Trang chủ — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/home.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="page-main">
        <!-- Hero Banner -->
        <section aria-label="Bộ sưu tập mới 2026" class="home-hero-section">
          <div class="hero-banner">
            <p class="hero-banner__eyebrow">BỘ SƯU TẬP MỚI / 2026</p>
            <h1 class="hero-banner__title">BỨT PHÁ<br/>GIỚI HẠN.</h1>
            <p class="hero-banner__subtitle">Đồ thể thao cho mọi mục tiêu.<br/>Sẵn sàng từ đường chạy đến phòng tập.</p>
            <a class="hero-banner__cta" href="#section-bestseller">Khám phá ngay  ↗</a>
            <p class="hero-banner__motto">MOVE MORE. LIVE MORE.</p>
            <img alt="" class="hero-visual__circle" src="${ctx}/images/hero-circle.svg"/>
            <img alt="" class="hero-visual__motion-1" src="${ctx}/images/hero-motion-1.svg"/>
            <img alt="" class="hero-visual__motion-2" src="${ctx}/images/hero-motion-2.svg"/>
            <img alt="" class="hero-visual__motion-3" src="${ctx}/images/hero-motion-3.svg"/>
            <div aria-hidden="true" class="hero-visual__sneaker">
              <%@ include file="/pages/common/sneaker.jspf" %>
            </div>
            <a class="hero-floating-tag" href="${ctx}/product-detail?productId=pace-runner-01">
            <p class="hero-floating-tag__name">PACE RUNNER 01</p>
            <p class="hero-floating-tag__desc">Êm từng bước. Nhẹ từng nhịp.</p>
            </a>
          </div>
        </section>
        <!-- Section 1: Sản phẩm bán chạy -->
        <section aria-labelledby="title-bestseller" class="home-section" id="section-bestseller">
          <div class="home-section__header">
            <h2 class="home-section__title" id="title-bestseller">Sản phẩm bán chạy</h2>
            <p class="home-section__subtitle">Những lựa chọn được yêu thích nhất tại NEWSPORTS.</p>
            <div class="row-actions">
              <a class="show-all" href="${ctx}/products?group=bestseller">Xem tất cả ↗</a>
            </div>
          </div>
          <div class="product-grid">
            <c:set var="cards" value="${bestsellers}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
        </section>
        <!-- Section 2: Sản phẩm được quan tâm -->
        <section aria-labelledby="title-for-you" class="home-section" id="section-for-you">
          <div class="home-section__header">
            <h2 class="home-section__title" id="title-for-you">Sản phẩm được quan tâm</h2>
            <p class="home-section__subtitle" id="home-prefs-subtitle">Ưu tiên cho bạn yêu chạy bộ và tập luyện.</p>
            <div class="row-actions">
              <a href="${ctx}/preferences">Điều chỉnh sở thích ↗</a>
              <a class="show-all" href="${ctx}/products?group=for-you">Xem tất cả ↗</a>
            </div>
          </div>
          <div class="product-grid">
            <c:set var="cards" value="${recommendations}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
        </section>
        <!-- Section 3: Sản phẩm khác -->
        <section aria-labelledby="title-other" class="home-section" id="section-other">
          <div class="home-section__header">
            <h2 class="home-section__title" id="title-other">Sản phẩm khác</h2>
            <p class="home-section__subtitle">Khám phá thêm trang bị cho những trải nghiệm mới.</p>
            <div class="row-actions">
              <a class="show-all" href="${ctx}/products?group=other">Xem tất cả ↗</a>
            </div>
          </div>
          <div class="product-grid">
            <c:set var="cards" value="${products}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
        </section>
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
