<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1"/>
  <title>Thanh toán VietQR — NEWSPORTS</title>
  <link rel="stylesheet" href="${ctx}/css/base.css"/>
  <link rel="stylesheet" href="${ctx}/css/pages/payment-qr.css"/>
</head>
<body class="page-shell">
  <%@ include file="/pages/common/header.jspf" %>
  <main class="transfer">
    <h1>Thanh toán qua VietQR</h1>
    <c:choose>
      <c:when test="${not empty qrImage}">
        <section class="transfer-card">
          <figure>
            <img src="<c:out value='${qrImage}'/>" alt="Không tải được QR. Bạn có thể chuyển khoản theo thông tin bên cạnh."
                 width="280" height="280" referrerpolicy="no-referrer"/>
            <figcaption>Quét mã bằng ứng dụng ngân hàng</figcaption>
          </figure>
          <div>
            <p>Chờ xác nhận thanh toán</p>
            <strong><fmt:formatNumber value="${order.total()}" maxFractionDigits="0"/> đ</strong>
            <dl>
              <dt>Ngân hàng</dt><dd><c:out value="${bank}"/></dd>
              <dt>Số tài khoản</dt><dd><c:out value="${account}"/></dd>
              <dt>Người nhận</dt><dd><c:out value="${recipient}"/></dd>
              <dt>Nội dung chuyển khoản</dt><dd><c:out value="${reference}"/></dd>
            </dl>
          </div>
        </section>
        <p>Kiểm tra người nhận, số tiền và nội dung trước khi chuyển. Nếu đã chuyển tiền, vui lòng chờ cửa hàng xác nhận và tránh chuyển lần nữa.</p>
      </c:when>
      <c:otherwise><p>VietQR tạm thời chưa khả dụng. Vui lòng liên hệ cửa hàng để được hỗ trợ.</p></c:otherwise>
    </c:choose>
    <c:url var="detail" value="/order-detail"><c:param name="orderId" value="${order.orderId()}"/></c:url>
    <a href="${detail}">Xem trạng thái đơn hàng →</a>
  </main>
  <%@ include file="/pages/common/footer.jspf" %>
</body>
</html>
