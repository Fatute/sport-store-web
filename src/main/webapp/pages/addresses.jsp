<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Địa chỉ giao hàng — NEWSPORTS</title>

    <link rel="stylesheet" href="${ctx}/css/base.css">
    <link rel="stylesheet" href="${ctx}/css/pages/store.css">
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css?v=address-2">
</head>

<body>
    <%@ include file="/pages/common/header.jspf" %>
    <c:set var="from" value="${param.from eq 'checkout' ? 'checkout' : ''}"/>

    <p class="crumb">
        <a href="${ctx}/home">Trang chủ</a> / Địa chỉ giao hàng
    </p>

    <main>
        <div class="bar">
            <h1>Địa chỉ giao hàng</h1>
            <a class="btn primary"
               href="${ctx}/addresses?from=${from}#address">
                + Thêm địa chỉ
            </a>
        </div>

        <div class="account">

            <aside class="panel stack menu">
                <%@ include file="/pages/common/menu.jspf" %>
            </aside>

            <section id="addresses">

                <c:forEach var="a" items="${addresses}">
                    <article class="panel">

                        <b><c:out value="${a.recipientName()}"/></b>
                        · <c:out value="${a.phone()}"/>

                        <p>
                            <c:out value="${a.streetAddress()}"/>,
                            <c:out value="${a.city()}"/>
                        </p>

                        <c:if test="${a.isDefault()}">
                            <p><b>Mặc định</b></p>
                        </c:if>

                        <div class="actions address-actions">

                            <%-- Nút sửa --%>
                            <c:url var="editUrl" value="/addresses">
                                <c:param name="editId" value="${a.addressId()}"/>
                                <c:param name="from" value="${from}"/>
                            </c:url>

                            <a class="btn"
                               href="<c:out value='${editUrl}'/>#address">
                                Sửa
                            </a>

                            <%-- Nút xóa --%>
                            <form class="address-delete-form" action="${ctx}/addresses" method="post">

                                <input type="hidden" name="csrf" value="${sessionScope.addressCsrf}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="addressId"
                                       value="${a.addressId()}">
                                <input type="hidden" name="from"
                                       value="${from}">

                                <details class="address-delete">
                                    <summary class="btn">Xóa</summary>
                                    <div class="address-delete__confirm">
                                        <p>Bạn muốn xóa địa chỉ này?</p>
                                        <button class="address-delete__submit" type="submit">Xác nhận xóa</button>
                                    </div>
                                </details>
                            </form>

                            <%-- Nút mặc định --%>
                            <c:if test="${not a.isDefault()}">
                                <form action="${ctx}/addresses" method="post">
                                    <input type="hidden" name="csrf" value="${sessionScope.addressCsrf}">
                                    <input type="hidden" name="action" value="default">
                                    <input type="hidden" name="addressId"
                                           value="${a.addressId()}">
                                    <input type="hidden" name="from"
                                           value="${from}">

                                    <button type="submit">
                                        Đặt mặc định
                                    </button>
                                </form>
                            </c:if>

                        </div>
                    </article>
                </c:forEach>

                <c:if test="${empty addresses}">
                    <p>Chưa có địa chỉ giao hàng.</p>
                </c:if>

            </section>
        </div>

        <%-- Form thêm hoặc sửa --%>
        <section>
            <form action="${ctx}/addresses"
                  class="stack"
                  id="address"
                  method="post">

                <c:choose>
                    <c:when test="${not empty addressForm.addressId()}">
                        <h2>Sửa địa chỉ giao hàng</h2>
                    </c:when>
                    <c:otherwise>
                        <h2>Thêm địa chỉ giao hàng</h2>
                    </c:otherwise>
                </c:choose>

                <input type="hidden" name="csrf" value="${sessionScope.addressCsrf}">
                <input type="hidden" name="action" value="save">

                <input type="hidden" name="addressId"
                       value="<c:out value='${addressForm.addressId()}'/>">

                <c:if test="${param.from eq 'checkout'}">
                    <input type="hidden" name="from" value="checkout">
                </c:if>

                <label>
                    Tỉnh / Thành phố
                    <input type="text" name="city" maxlength="100"
                           value="<c:out value='${addressForm.city()}'/>"
                           required>
                </label>

                <label>
                    Người nhận
                    <input type="text" name="recipientName" maxlength="150"
                           value="<c:out value='${addressForm.recipientName()}'/>"
                           required>
                </label>

                <label>
                    Số điện thoại
                    <input type="tel" name="phone" maxlength="20"
                           value="<c:out value='${addressForm.phone()}'/>"
                           required>
                </label>

                <label>
                    Địa chỉ cụ thể
                    <textarea name="streetAddress" maxlength="255" required><c:out value="${addressForm.streetAddress()}"/></textarea>
                </label>

                <label class="address-default-check">
                    <input type="checkbox" name="isDefault" value="true"
                           ${addressForm.isDefault() ? 'checked' : ''}>
                    Đặt làm địa chỉ mặc định
                </label>

                <div class="actions">
                    <button class="primary" type="submit">
                        Lưu địa chỉ
                    </button>

                    <c:if test="${not empty addressForm.addressId()}">
                        <a class="btn" href="${ctx}/addresses?from=${from}">
                            Hủy sửa
                        </a>
                    </c:if>
                </div>
            </form>
        </section>

        <c:if test="${param.from eq 'checkout'}">
            <a href="${ctx}/checkout?resume=1">← Quay lại thanh toán</a>
        </c:if>
    </main>

    <%@ include file="/pages/common/footer.jspf" %>
</body>
</html>
