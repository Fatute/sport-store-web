/* NEWSPORTS — Admin Inventory Management Interactions */
(function (window) {
  'use strict';

  var DEFAULT_INVENTORY = [
    { sku: 'R01-GR-41', name: 'PACE Runner 01 · Xanh rêu / 41', unit: 'Đôi', open: 100, inQty: 40, outQty: 60, threshold: 10 },
    { sku: 'DRY-GR-M',  name: 'PACE Dry-fit · Xanh rêu / M',   unit: 'Áo',  open: 120, inQty: 80, outQty: 90, threshold: 10 },
    { sku: 'COURT-7',   name: 'PACE Court · Size 7',           unit: 'Quả', open: 50,  inQty: 30, outQty: 24, threshold: 10 },
    { sku: 'DRY-CR-M',  name: 'PACE Dry-fit · Kem / M',        unit: 'Áo',  open: 30,  inQty: 0,  outQty: 24, threshold: 10 },
    { sku: 'BAG-BK',    name: 'Túi thể thao · Đen',            unit: 'Túi', open: 0,   inQty: 0,  outQty: 0,  threshold: 10 }
  ];

  var DEFAULT_TX = [
    { code: 'NK-0015', item: 'PACE Runner 01 · Xanh rêu / 41', meta: '18/11/2026 · Admin',       delta: '+40', typeLabel: 'Nhập kho', kind: 'in' },
    { code: 'XK-0028', item: 'PACE Dry-fit · Xanh rêu / M',   meta: '17/11/2026 · Đơn BH-0126', delta: '−12', typeLabel: 'Xuất bán', kind: 'out' },
    { code: 'NK-0014', item: 'PACE Court · Size 7',           meta: '16/11/2026 · Admin',       delta: '+30', typeLabel: 'Nhập kho', kind: 'in' }
  ];

  function getStatus(closing, threshold) {
    if (closing <= 0) return { key: 'out', label: 'Hết hàng', cls: 'inv-status-badge--out' };
    if (closing < threshold) return { key: 'low', label: 'Sắp hết', cls: 'inv-status-badge--low' };
    return { key: 'ok', label: 'Còn hàng', cls: 'inv-status-badge--ok' };
  }

  document.addEventListener('DOMContentLoaded', function () {
    var inventory = window.NewSports.loadJSON(window.NewSports.STORAGE_KEYS.INVENTORY, DEFAULT_INVENTORY);
    var transactions = window.NewSports.loadJSON(window.NewSports.STORAGE_KEYS.TRANSACTIONS, DEFAULT_TX);

    var slipMode = 'in';
    var txFilter = 'all';

    var tbody = document.getElementById('inv-tbody');
    var searchInput = document.getElementById('inv-search-input');
    var statusSelect = document.getElementById('inv-status-select');
    var skuSelect = document.getElementById('inv-slip-sku');
    var qtyInput = document.getElementById('inv-slip-qty');
    var unitInput = document.getElementById('inv-slip-unit');
    var dateInput = document.getElementById('inv-slip-date');
    var reasonSelect = document.getElementById('inv-slip-reason');
    var previewEl = document.getElementById('inv-slip-preview');
    var submitBtn = document.getElementById('inv-slip-submit');
    var txListEl = document.getElementById('inv-tx-list');

    function populateSkuSelect() {
      skuSelect.innerHTML = '';
      inventory.forEach(function (row) {
        var opt = document.createElement('option');
        opt.value = row.sku;
        var shortLabel = row.name.replace(' · ', ' / ').replace('PACE Runner 01 / Xanh rêu / 41', 'PACE Runner 01 / 41');
        opt.textContent = row.sku + ' · ' + shortLabel;
        skuSelect.appendChild(opt);
      });
    }

    function updateKPIs() {
      var totalClose = 0;
      var totalIn = 0;
      var totalOut = 0;
      var lowCount = 0;
      var outCount = 0;

      inventory.forEach(function (r) {
        var close = r.open + r.inQty - r.outQty;
        totalClose += close;
        totalIn += r.inQty;
        totalOut += r.outQty;
        if (close <= 0) outCount++;
        else if (close < r.threshold) lowCount++;
      });

      document.getElementById('kpi-total-stock').textContent = totalClose;
      document.getElementById('kpi-total-in').textContent = totalIn;
      document.getElementById('kpi-total-out').textContent = totalOut;
      document.getElementById('kpi-need-restock').textContent = (lowCount + outCount) + ' biến thể';
      document.getElementById('kpi-need-note').textContent = lowCount + ' sắp hết hàng · ' + outCount + ' hết hàng';
    }

    function renderTable() {
      var q = searchInput.value.trim().toLowerCase();
      var stFilter = statusSelect.value;
      tbody.innerHTML = '';

      inventory.forEach(function (row) {
        var closing = row.open + row.inQty - row.outQty;
        var status = getStatus(closing, row.threshold);
        if (q && row.sku.toLowerCase().indexOf(q) === -1 && row.name.toLowerCase().indexOf(q) === -1) return;
        if (stFilter !== 'all' && status.key !== stFilter) return;

        var tr = document.createElement('tr');
        tr.innerHTML =
          '<td class="inv-col-sku">' + row.sku + '</td>' +
          '<td class="inv-col-name">' + row.name + '</td>' +
          '<td class="inv-col-open">' + row.open + '</td>' +
          '<td class="inv-col-in">' + row.inQty + '</td>' +
          '<td class="inv-col-out">' + row.outQty + '</td>' +
          '<td class="inv-col-close">' + closing + '</td>' +
          '<td class="inv-col-thresh">' + row.threshold + '</td>' +
          '<td class="inv-col-status"><span class="inv-status-badge ' + status.cls + '">' + status.label + '</span></td>' +
          '<td class="inv-col-action"><button type="button" class="inv-detail-btn">Chi tiết</button></td>';

        tr.querySelector('.inv-detail-btn').addEventListener('click', function () {
          skuSelect.value = row.sku;
          syncSlipPreview();
          window.NewSports.showToast('Đã chọn SKU ' + row.sku + ' vào phiếu nhập/xuất.');
        });

        tbody.appendChild(tr);
      });
    }

    function syncSlipPreview() {
      var item = inventory.find(function (r) { return r.sku === skuSelect.value; }) || inventory[0];
      var currentClose = item.open + item.inQty - item.outQty;
      var qty = Math.max(0, parseInt(qtyInput.value, 10) || 0);
      unitInput.value = item.unit;

      if (slipMode === 'in') {
        previewEl.textContent = 'Tồn hiện tại: ' + currentClose + '   →   Sau nhập: ' + (currentClose + qty);
        submitBtn.textContent = 'Xác nhận nhập kho';
      } else {
        var after = Math.max(0, currentClose - qty);
        previewEl.textContent = 'Tồn hiện tại: ' + currentClose + '   →   Sau xuất: ' + after;
        submitBtn.textContent = 'Xác nhận xuất kho';
      }
    }

    function renderTransactions() {
      txListEl.innerHTML = '';
      var filtered = transactions.filter(function (t) {
        return txFilter === 'all' || t.kind === txFilter;
      });
      filtered.forEach(function (tx) {
        var row = document.createElement('div');
        row.className = 'inv-tx-row';
        row.innerHTML =
          '<div class="inv-tx-row__left">' +
            '<span class="inv-tx-row__code">' + tx.code + '</span>' +
            '<div>' +
              '<p class="inv-tx-row__item">' + tx.item + '</p>' +
              '<p class="inv-tx-row__meta">' + tx.meta + '</p>' +
            '</div>' +
          '</div>' +
          '<div class="inv-tx-row__right">' +
            '<p class="inv-tx-row__delta">' + tx.delta + '</p>' +
            '<p class="inv-tx-row__type">' + tx.typeLabel + '</p>' +
          '</div>';
        txListEl.appendChild(row);
      });
    }

    // Mode buttons
    var btnIn = document.getElementById('inv-mode-in');
    var btnOut = document.getElementById('inv-mode-out');
    function setMode(mode) {
      slipMode = mode;
      btnIn.classList.toggle('is-active', mode === 'in');
      btnOut.classList.toggle('is-active', mode === 'out');
      reasonSelect.innerHTML = mode === 'in'
        ? '<option>Nhập hàng từ nhà cung cấp</option><option>Nhập hoàn trả từ khách</option><option>Điều chỉnh kiểm kê (+)</option>'
        : '<option>Xuất bán đơn hàng</option><option>Xuất chuyển kho</option><option>Điều chỉnh kiểm kê (−)</option>';
      syncSlipPreview();
    }

    btnIn.addEventListener('click', function () { setMode('in'); });
    btnOut.addEventListener('click', function () { setMode('out'); });

    skuSelect.addEventListener('change', syncSlipPreview);
    qtyInput.addEventListener('input', syncSlipPreview);
    searchInput.addEventListener('input', renderTable);
    statusSelect.addEventListener('change', renderTable);

    // Transaction filter tabs
    document.querySelectorAll('.inv-tx-tab').forEach(function (tab) {
      tab.addEventListener('click', function () {
        txFilter = tab.getAttribute('data-tx-filter');
        document.querySelectorAll('.inv-tx-tab').forEach(function (other) {
          other.classList.toggle('is-active', other === tab);
        });
        renderTransactions();
      });
    });

    // Submit slip
    submitBtn.addEventListener('click', function () {
      var item = inventory.find(function (r) { return r.sku === skuSelect.value; });
      var qty = parseInt(qtyInput.value, 10) || 0;
      if (!item || qty <= 0) {
        window.NewSports.showToast('Vui lòng nhập số lượng lớn hơn 0.');
        return;
      }
      var currentClose = item.open + item.inQty - item.outQty;
      if (slipMode === 'out' && qty > currentClose) {
        window.NewSports.showToast('Số lượng xuất vượt quá tồn kho hiện tại (' + currentClose + ').');
        return;
      }

      if (slipMode === 'in') item.inQty += qty;
      else item.outQty += qty;

      var nextNum = transactions.length + 13;
      var code = (slipMode === 'in' ? 'NK-00' : 'XK-00') + nextNum;
      transactions.unshift({
        code: code,
        item: item.name,
        meta: (dateInput.value.trim() || '18/11/2026') + ' · Admin',
        delta: (slipMode === 'in' ? '+' : '−') + qty,
        typeLabel: slipMode === 'in' ? 'Nhập kho' : 'Xuất kho',
        kind: slipMode
      });

      window.NewSports.saveJSON(window.NewSports.STORAGE_KEYS.INVENTORY, inventory);
      window.NewSports.saveJSON(window.NewSports.STORAGE_KEYS.TRANSACTIONS, transactions);

      updateKPIs();
      renderTable();
      renderTransactions();
      syncSlipPreview();
      window.NewSports.showToast('Đã ghi sổ phiếu ' + code + ' thành công!');
    });

    populateSkuSelect();
    updateKPIs();
    renderTable();
    renderTransactions();
    syncSlipPreview();
  });
})(window);
