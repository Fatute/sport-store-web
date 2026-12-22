<%@ include file="/pages/common/init.jspf" %>
<!DOCTYPE html>
<html lang="vi">
  <head>
    <meta charset="utf-8"/>
    <meta content="width=device-width, initial-scale=1.0" name="viewport"/>
    <title>Quản lý kho — Quản trị NEWSPORTS</title>
    <link href="${ctx}/css/base.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/admin-common.css" rel="stylesheet"/>
    <link href="${ctx}/css/pages/admin-inventory.css" rel="stylesheet"/>
    <link rel="stylesheet" href="${ctx}/css/pages/jsp.css">
  </head>
  <body>
    <div class="page-shell">
      <%@ include file="/pages/common/header.jspf" %>
      <main class="page-main">
        <!-- Admin Sub-nav -->
        <div class="admin-subnav">
          <p class="admin-subnav__eyebrow">QUẢN TRỊ</p>
          <a class="admin-subnav__tab admin-subnav__tab--inventory is-active" href="${ctx}/admin/inventory">Quản lý kho</a>
          <a class="admin-subnav__tab admin-subnav__tab--revenue" href="${ctx}/admin/revenue">Thống kê doanh thu</a>
          <a class="admin-subnav__tab admin-products" href="${ctx}/admin/products">Sản phẩm</a>
          <a class="admin-subnav__tab admin-orders" href="${ctx}/admin/orders">Đơn hàng</a>
          <p class="admin-subnav__account">Quản trị</p>
          <div class="admin-subnav__divider">
          </div>
        </div>
        <!-- Page Header -->
        <section aria-labelledby="inv-title" class="admin-head">
          <h1 class="admin-head__title" id="inv-title">Quản lý kho</h1>
          <p class="admin-head__subtitle">Tổng quan toàn kho · Tồn hiện tại và biến động trong kỳ đã chọn</p>
        </section>
        <!-- KPI Cards -->
        <section aria-label="Chỉ số kho" class="admin-kpi-section">
          <div class="admin-kpi-grid">
            <div class="admin-kpi-card admin-kpi-card--primary">
              <p class="admin-kpi-card__label">Tổng số lượng tồn</p>
              <p class="admin-kpi-card__value" id="kpi-total-stock"><c:out value="${report.totalStock()}" default="—"/>
              </p>
            </div>
            <div class="admin-kpi-card">
              <p class="admin-kpi-card__label">Nhập trong kỳ</p>
              <p class="admin-kpi-card__value" id="kpi-total-in"><c:out value="${report.totalImported()}" default="—"/>
              </p>
            </div>
            <div class="admin-kpi-card">
              <p class="admin-kpi-card__label">Xuất bán trong kỳ</p>
              <p class="admin-kpi-card__value" id="kpi-total-out"><c:out value="${report.totalExported()}" default="—"/>
              </p>
            </div>
            <div class="admin-kpi-card">
              <p class="admin-kpi-card__label">Cần bổ sung (kể cả hết hàng)</p>
              <p class="admin-kpi-card__value" id="kpi-need-restock"><c:out value="${report.lowStockCount()}" default="—"/>
              </p>
            </div>
          </div>
        </section>
        <!-- Inventory Table -->
        <section aria-label="Danh sách tồn kho" class="inv-table-section">
          <div class="inv-table-card">
            <form action="${ctx}/admin/inventory" class="inv-table-toolbar" method="get">
              <h2 class="inv-table-toolbar__title">Tồn kho theo sản phẩm</h2>
              <label>Từ <input type="date" name="from" value="${from}" required></label>
              <label>Đến <input type="date" name="to" value="${to}" required></label>
              <input value="<c:out value='${param.keyword}'/>" aria-label="Tìm tên sản phẩm, mã SKU" class="inv-search-input" id="inv-search-input" name="keyword" placeholder="Tìm tên sản phẩm, mã SKU..." type="search"/>
              <select aria-label="Lọc trạng thái" class="inv-status-select" id="inv-status-select" name="status">
                <option value="">Tất cả</option>
                <option value="IN_STOCK" ${param.status eq 'IN_STOCK' ? 'selected' : ''}>Còn hàng</option>
                <option value="LOW" ${param.status eq 'LOW' ? 'selected' : ''}>Sắp hết</option>
                <option value="OUT_OF_STOCK" ${param.status eq 'OUT_OF_STOCK' ? 'selected' : ''}>Hết hàng</option>
              </select>
              <button class="jsp-btn">Lọc</button>
            </form>
            <table class="inv-table">
              <thead>
                <tr>
                  <th>SKU</th>
                  <th>Sản phẩm</th>
                  <th>Size</th>
                  <th>Màu</th>
                  <th>Nhập trong kỳ</th>
                  <th>Xuất bán trong kỳ</th>
                  <th>Tồn hiện tại</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody id="inv-tbody">
                <c:forEach var="v" items="${stocks}">
                  <tr>
                    <td><c:out value="${v.sku()}"/>
                    </td>
                    <td><c:out value="${v.productName()}"/>
                    </td>
                    <td><c:out value="${v.size()}"/>
                    </td>
                    <td><c:out value="${v.color()}"/>
                    </td>
                    <td><c:out value="${report.imported()[v.variantId()]}" default="0"/></td>
                    <td><c:out value="${report.sold()[v.variantId()]}" default="0"/></td>
                    <td><c:out value="${v.stock()}"/>
                    </td>
                    <td><c:out value="${v.status()}"/>
                    </td>
                  </tr>
                </c:forEach>
                <c:if test="${empty stocks}">
                  <tr>
                    <td colspan="8">Chưa có dữ liệu.</td>
                  </tr>
                </c:if>
              </tbody>
            </table>
            <p class="inv-table-foot">Nhập thủ công và xuất theo đơn trước hoàn trả. Bộ lọc SKU và trạng thái chỉ áp dụng cho bảng.</p>
          </div>
        </section>
        <!-- Import/Export Slip & Recent Transactions -->
        <section aria-label="Phiếu nhập xuất và lịch sử giao dịch" class="inv-bottom-section">
          <form action="${ctx}/admin/inventory" class="inv-slip-card" method="post">
            <input type="hidden" name="csrf" value="${sessionScope.inventoryToken}">
            <h2 class="inv-card-title">Tạo phiếu nhập / xuất</h2>
            <label class="inv-mode-btn inv-mode-btn--in" id="inv-mode-in"><input type="radio" name="action" value="IMPORT" checked>↓  Nhập kho</label>
            <label class="inv-mode-btn inv-mode-btn--out" id="inv-mode-out"><input type="radio" name="action" value="EXPORT" >↑  Xuất kho</label>
            <label class="inv-form-label inv-lbl-sku" for="inv-slip-sku">Sản phẩm / SKU</label>
            <select class="inv-form-control inv-ctrl-sku" id="inv-slip-sku" name="variantId" required>
              <option value="">Chọn biến thể</option>
              <c:forEach var="v" items="${report.variants()}">
                <option value="<c:out value='${v.variantId()}'/>"><c:out value="${v.sku()}"/> · <c:out value="${v.productName()}"/>
                </option>
              </c:forEach>
            </select>
            <label class="inv-form-label inv-lbl-qty" for="inv-slip-qty">Số lượng</label>
            <input class="inv-form-control inv-ctrl-qty" id="inv-slip-qty" min="1" name="quantity" required type="number" value="1"/>
            <label class="inv-form-label inv-lbl-reason" for="inv-slip-reason">Lý do / Ghi chú</label>
            <input class="inv-form-control inv-ctrl-reason" id="inv-slip-reason" name="note">
            <p class="inv-slip-status-note">Chưa ghi sổ · Tồn kho chưa thay đổi</p>
            <button class="btn-primary inv-slip-submit" id="inv-slip-submit" type="submit">Xác nhận phiếu</button>
          </form>
          <div class="inv-tx-card">
            <h2 class="inv-card-title">Giao dịch gần đây</h2>
            <div class="inv-tx-list" id="inv-tx-list">
              <c:forEach var="log" items="${logs}">
                <p class="jsp-row"><c:out value="${log.variantId()}"/> · <c:out value="${log.actionType()}"/> · <c:out value="${log.quantityChange()}"/> · <c:out value="${log.note()}"/>
                </p>
              </c:forEach>
              <c:if test="${empty logs}">
                Chưa có giao dịch.
              </c:if>
            </div>
            <p class="inv-tx-foot">Mọi giao dịch được lưu mã phiếu để đối soát.</p>
          </div>
        </section>
      </main>
      <%@ include file="/pages/common/footer.jspf" %>
    </div>
  </body>
</html>
