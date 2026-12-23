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
            <c:choose>
              <c:when test="${not empty heroProduct}">
                <c:url var="heroProductUrl" value="/product-detail">
                  <c:param name="productId" value="${heroProduct.productId()}"/>
                </c:url>
                <a class="hero-floating-tag" href="${heroProductUrl}">
                  <p class="hero-floating-tag__name"><c:out value="${heroProduct.productName()}"/></p>
                  <p class="hero-floating-tag__desc"><fmt:formatNumber value="${heroProduct.basePrice()}" maxFractionDigits="0"/> đ</p>
                </a>
              </c:when>
              <c:otherwise>
                <a class="hero-floating-tag" href="${ctx}/products">
                  <p class="hero-floating-tag__name">NEWSPORTS 2026</p>
                  <p class="hero-floating-tag__desc">Khám phá toàn bộ sản phẩm</p>
                </a>
              </c:otherwise>
            </c:choose>
          </div>
        </section>
        <!-- Section 1: Bán chạy thực tế hoặc Sản phẩm nổi bật -->
        <section aria-labelledby="title-bestseller" class="home-section" id="section-bestseller">
          <div class="home-section__header">
            <h2 class="home-section__title" id="title-bestseller">${hasRealBestsellers ? 'Sản phẩm bán chạy' : 'Sản phẩm nổi bật'}</h2>
            <p class="home-section__subtitle">${hasRealBestsellers ? 'Những lựa chọn có lượt mua nhiều nhất tại NEWSPORTS.' : 'Những lựa chọn nổi bật đang có tại NEWSPORTS.'}</p>
            <div class="row-actions">
              <a class="show-all" href="${ctx}/products">Xem tất cả ↗</a>
            </div>
          </div>
          <div class="product-grid">
            <c:set var="cards" value="${bestsellers}"/>
            <%@ include file="/pages/common/cards.jspf" %>
          </div>
        </section>
        <!-- Section 2: Gợi ý theo sở thích hoặc Sản phẩm nổi bật -->
        <section aria-labelledby="title-for-you" class="home-section" id="section-for-you">
          <div class="home-section__header">
            <h2 class="home-section__title" id="title-for-you">${hasPersonalizedRecommendations ? 'Gợi ý dành cho bạn' : 'Sản phẩm được quan tâm'}</h2>
            <p class="home-section__subtitle" id="home-prefs-subtitle">${hasPersonalizedRecommendations ? 'Ưu tiên theo thương hiệu và bộ môn bạn đã chọn.' : 'Khám phá sản phẩm nổi bật hoặc thiết lập sở thích riêng.'}</p>
            <div class="row-actions">
              <a href="${ctx}/preferences">Điều chỉnh sở thích ↗</a>
              <a class="show-all" href="${ctx}/products">Xem tất cả ↗</a>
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
              <a class="show-all" href="${ctx}/products">Xem tất cả ↗</a>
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
