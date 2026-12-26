<%@ include file="/pages/common/init.jspf" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>Thông báo thanh toán — NEWSPORTS</title>

    <link rel="stylesheet"
          href="${ctx}/css/base.css">

    <link rel="stylesheet"
          href="${ctx}/css/pages/jsp.css">
</head>

<body>

<main class="page-main">

    <section class="panel stack">

        <h1>Thanh toán đang gặp sự cố</h1>

        <p role="alert">
            <c:out value="${dataMessage}"/>
        </p>

        <c:if test="${placingOrder}">
            <a class="btn primary"
               href="${ctx}/orders">
                Kiểm tra đơn hàng của tôi
            </a>
        </c:if>

        <a class="btn" href="${ctx}/cart">
            Quay lại giỏ hàng
        </a>

        <a class="btn" href="${ctx}/home">
            Về trang chủ
        </a>

    </section>

</main>

</body>
</html>