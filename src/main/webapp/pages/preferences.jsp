<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Cá nhân hóa sở thích — NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/preferences.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <form action="${ctx}/preferences" method="post">
        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>"/>
        <main class="page-main">
          <section aria-labelledby="pref-title" class="pref-header-section">
            <p class="pref-eyebrow">TÀI KHOẢN ĐÃ SẴN SÀNG</p>
            <h1 class="pref-title" id="pref-title">Bạn thích vận động như thế nào?</h1>
            <p class="pref-subtitle">Chọn sở thích để NEWSPORTS ưu tiên những sản phẩm phù hợp với bạn.</p>
            <div aria-label="Tiến trình thiết lập" class="pref-stepper">
              <span class="pref-stepper__done">01  Tạo tài khoản  ✓</span>
              <span>—</span>
              <span class="pref-stepper__active">02  Sở thích</span>
              <span>—   03  Khám phá</span>
            </div>
          </section>
          <section aria-labelledby="pref-sports-heading" class="pref-sports-section">
            <h2 class="pref-section__title" id="pref-sports-heading">01. Bộ môn yêu thích</h2>
            <p class="pref-sports-hint">Có thể chọn nhiều bộ môn</p>
            <div class="pref-sports-grid">
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="running" ${preferences.sports().contains('running') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Chạy bộ</span>
              <span class="pref-sport-card__desc">Giày chạy, trang phục chạy</span>
              <span class="pref-check-box">✓</span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="training" ${preferences.sports().contains('training') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Tập luyện</span>
              <span class="pref-sport-card__desc">Đồ tập gym, trang phục thoáng khí</span>
              <span class="pref-check-box">✓</span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="basketball" ${preferences.sports().contains('basketball') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Bóng rổ</span>
              <span class="pref-sport-card__desc">Bóng, giày và trang phục bóng rổ</span>
              <span class="pref-check-box"></span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="football" ${preferences.sports().contains('football') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Bóng đá</span>
              <span class="pref-sport-card__desc">Giày sân cỏ, bóng và phụ kiện</span>
              <span class="pref-check-box"></span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="badminton" ${preferences.sports().contains('badminton') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Cầu lông</span>
              <span class="pref-sport-card__desc">Vợt, cầu và trang phục sân đấu</span>
              <span class="pref-check-box"></span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="cycling" ${preferences.sports().contains('cycling') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Đạp xe</span>
              <span class="pref-sport-card__desc">Trang phục và phụ kiện đạp xe</span>
              <span class="pref-check-box"></span>
              </label>
              <label class="pref-sport-card"><input type="checkbox" name="sports" value="pickleball" ${preferences.sports().contains('pickleball') ? 'checked' : ''}>
              <span class="pref-sport-card__name">Pickleball</span>
              <span class="pref-sport-card__desc">Vợt, bóng và trang phục pickleball</span>
              <span class="pref-check-box"></span>
              </label>
            </div>
            <aside aria-label="Xem trước gợi ý" class="pref-preview-card">
              <h3 class="pref-preview-card__title">Gợi ý dành cho bạn</h3>
              <p class="pref-preview-card__sub" id="pref-preview-sub">Theo lựa chọn đã lưu</p>
              <div class="pref-preview-list" id="pref-preview-list">
                <c:forEach var="p" items="${recommendations}">
                  <c:url var="recUrl" value="/product-detail">
                    <c:param name="productId" value="${p.productId()}"/>
                  </c:url>
                  <p><a href="${recUrl}"><c:out value="${p.productName()}"/></a></p>
                </c:forEach>
                <c:if test="${empty recommendations}">
                  <p class="muted">Chưa có gợi ý riêng — chọn bộ môn hoặc thương hiệu để cá nhân hóa.</p>
                </c:if>
              </div>
              <p class="pref-preview-card__note">Gợi ý được ưu tiên theo sở thích đã chọn.</p>
            </aside>
          </section>
          <section aria-labelledby="pref-cats-heading" class="pref-cats-section">
            <h2 class="pref-section__title" id="pref-cats-heading">Thương hiệu yêu thích</h2>
            <p class="pref-cats-subtitle">Chọn những thương hiệu bạn muốn ưu tiên khi xem gợi ý.</p>
            <div class="pref-cats-row">
              <c:forEach var="brand" items="${brands}">
                <label class="pref-cat-chip">
                <input type="checkbox" name="brands" value="<c:out value='${brand.brandId()}'/>"
                ${preferences.brands().contains(brand.brandId()) ? 'checked' : ''}>
                <c:out value="${brand.brandName()}"/>
                </label>
              </c:forEach>
              <c:if test="${empty brands}">Chưa có thương hiệu để chọn.</c:if>
            </div>
          </section>
          <section aria-label="Lưu sở thích" class="pref-actions-section">
            <div class="pref-actions-divider">
            </div>
            <p class="pref-summary-title" id="pref-summary-title">Sở thích của bạn</p>
            <p class="pref-summary-note1">Bạn có thể đổi lựa chọn bất cứ lúc nào trong Tài khoản &gt; Sở thích.</p>
            <p class="pref-summary-note2">Chọn ít nhất 1 bộ môn hoặc bỏ qua để khám phá tất cả.</p>
            <a class="pref-skip-link" href="${ctx}/home">Bỏ qua lúc này</a>
            <button class="btn-primary pref-save-btn" id="pref-save-btn" type="submit">Lưu sở thích &amp; khám phá  →</button>
          </section>
        </main>
      </form>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
