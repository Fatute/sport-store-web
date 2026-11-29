/* NEWSPORTS — Admin Revenue Analytics Interactions */
(function (window) {
  'use strict';

  var TOP_PRODUCTS = [
    { name: 'PACE Dry-fit · Xanh rêu / M',   price: 349000,  sold: 90, revenue: 31410000, share: '24,5%', stock: 110 },
    { name: 'PACE Runner 01 · Xanh rêu / 41', price: 1290000, sold: 60, revenue: 77400000, share: '60,4%', stock: 80 },
    { name: 'PACE Court · Size 7',            price: 459000,  sold: 24, revenue: 11016000, share: '8,6%',  stock: 56 },
    { name: 'PACE Dry-fit · Kem / M',         price: 349000,  sold: 24, revenue: 8376000,  share: '6,5%',  stock: 6 }
  ];

  document.addEventListener('DOMContentLoaded', function () {
    var tbody = document.getElementById('rev-tbody');
    var sortSelect = document.getElementById('rev-sort-select');
    var exportBtn = document.getElementById('rev-export-btn');

    function renderTable(sortBy) {
      var rows = TOP_PRODUCTS.slice();
      if (sortBy === 'revenue') {
        rows.sort(function (a, b) { return b.revenue - a.revenue; });
      } else if (sortBy === 'stock') {
        rows.sort(function (a, b) { return b.stock - a.stock; });
      } else {
        rows.sort(function (a, b) { return b.sold - a.sold || b.revenue - a.revenue; });
      }

      tbody.innerHTML = '';
      rows.forEach(function (item, index) {
        var rank = '0' + (index + 1);
        var tr = document.createElement('tr');
        tr.innerHTML =
          '<td class="rev-col-rank">' + rank + '</td>' +
          '<td class="rev-col-name">' + item.name + '</td>' +
          '<td class="rev-col-price">' + window.NewSports.formatVND(item.price) + '</td>' +
          '<td class="rev-col-sold">' + item.sold + '</td>' +
          '<td class="rev-col-rev">' + window.NewSports.formatVND(item.revenue) + '</td>' +
          '<td class="rev-col-share">' + item.share + '</td>' +
          '<td class="rev-col-stock">' + item.stock + '</td>';
        tbody.appendChild(tr);
      });
    }

    sortSelect.addEventListener('change', function () {
      renderTable(sortSelect.value);
    });

    exportBtn.addEventListener('click', function () {
      var csvLines = ['Hang,San pham / Bien the,Don gia,Da ban,Doanh thu,Ty trong DT,Ton hien tai'];
      TOP_PRODUCTS.forEach(function (item, idx) {
        csvLines.push([
          '0' + (idx + 1),
          '"' + item.name + '"',
          item.price,
          item.sold,
          item.revenue,
          '"' + item.share + '"',
          item.stock
        ].join(','));
      });
      var blob = new Blob(['\uFEFF' + csvLines.join('\n')], { type: 'text/csv;charset=utf-8;' });
      var url = URL.createObjectURL(blob);
      var a = document.createElement('a');
      a.href = url;
      a.download = 'newsports-bao-cao-doanh-thu.csv';
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
      window.NewSports.showToast('Đã xuất báo cáo doanh thu CSV.');
    });

    renderTable('sold');
  });
})(window);
