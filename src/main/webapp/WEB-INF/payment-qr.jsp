<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
  <meta charset="utf-8"/>
  <meta name="viewport"
        content="width=device-width, initial-scale=1"/>

  <title>Thanh toán VietQR — NEWSPORTS</title>

  <link rel="stylesheet" href="${ctx}/css/base.css"/>
  <link rel="stylesheet" href="${ctx}/css/pages/payment-qr.css"/>
  <link rel="stylesheet" href="${ctx}/css/pages/vietqr.css"/>
</head>

<body class="page-shell">

<%@ include file="/pages/common/header.jspf" %>

<main class="transfer">

  <h1>Thanh toán qua VietQR</h1>

  <p class="transfer-status">
    Đang chờ xác nhận thanh toán
  </p>

  <c:choose>

    <c:when test="${not empty qrImage}">

      <section class="transfer-card">

        <!-- Mã QR -->
        <figure>
          <img src="<c:out value='${qrImage}'/>"
               alt="Mã QR chuyển khoản"
               width="270"
               height="320"
               referrerpolicy="no-referrer"/>

          <figcaption>
            Quét mã bằng ứng dụng ngân hàng
          </figcaption>
        </figure>

        <!-- Thông tin chuyển khoản -->
        <div class="transfer-info">

          <h2>Thông tin chuyển khoản</h2>

          <p class="transfer-amount">
            <fmt:formatNumber value="${order.total()}"
                              maxFractionDigits="0"/> đ
          </p>

          <dl>
            <dt>Ngân hàng</dt>
            <dd>
              <c:out value="${bank}"/>
            </dd>

            <dt>Số tài khoản</dt>
            <dd>
              <c:out value="${account}"/>
            </dd>

            <dt>Người nhận</dt>
            <dd>
              <c:out value="${recipient}"/>
            </dd>

            <dt>Nội dung chuyển khoản</dt>
            <dd class="transfer-reference">
              <c:out value="${reference}"/>
            </dd>
          </dl>

        </div>

      </section>

      <section class="transfer-note">

        <h3>Hướng dẫn thanh toán</h3>

        <ol>
          <li>Mở ứng dụng ngân hàng trên điện thoại.</li>

          <li>Chọn chức năng quét mã QR.</li>

          <li>Kiểm tra người nhận, số tiền và nội dung
            chuyển khoản.</li>

          <li>Xác nhận giao dịch và chờ cửa hàng
            kiểm tra thanh toán.</li>
        </ol>

        <p>
          <strong>Lưu ý:</strong>
          Không thay đổi nội dung chuyển khoản.
          Nếu đã thanh toán, vui lòng không chuyển tiền
          lần thứ hai.
        </p>

      </section>

    </c:when>

    <c:otherwise>

      <p class="notice">
        VietQR tạm thời chưa khả dụng.
        Vui lòng liên hệ cửa hàng để được hỗ trợ.
      </p>

    </c:otherwise>

  </c:choose>

  <div class="transfer-actions">

    <c:url var="detail" value="/order-detail">
      <c:param name="orderId" value="${order.orderId()}"/>
    </c:url>

    <a href="${detail}" class="transfer-btn">
      Xem trạng thái đơn hàng
    </a>

    <a href="${ctx}/home" class="transfer-btn-secondary">
      Tiếp tục mua sắm
    </a>

  </div>

</main>

<%@ include file="/pages/common/footer.jspf" %>

</body>
</html>
