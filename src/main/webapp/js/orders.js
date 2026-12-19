const money = shop.formatVND;
const states = ['Chờ xác nhận', 'Đã xác nhận', 'Đang giao', 'Đã giao', 'Đã hủy'];
const steps = ['Đã tiếp nhận', ...states.slice(1, 4)];
const saved = shop.loadJSON('newsports_demo_states', {});

function sample(code, date, name, variant, price, qty, state) {
  return {
    orderCode: '#' + code, date, state, paymentMethod: 'COD',
    recipientName: 'Nguyễn Minh Anh', recipientPhone: '090 ••• 3456',
    fullAddress: '28 Nguyễn Hữu Thọ, phường Tân Hưng, TP. Hồ Chí Minh',
    items: [{name, variant, price, qty}],
    totals: {subtotal: price * qty, shipping: 0, discount: 0, total: price * qty}
  };
}

const orders = [
  sample('NS261118001', '18/11/2026', 'Giày chạy bộ PACE Runner 01', 'Xanh rêu / Size 41', 1290000, 2, 0),
  sample('NS261115006', '15/11/2026', 'Áo thể thao PACE Dry-fit', 'Kem / Size M', 349000, 1, 2),
  sample('NS261109003', '09/11/2026', 'Bóng rổ PACE Court 7', 'Size 7', 459000, 1, 3),
  sample('NS261102007', '02/11/2026', 'Áo thể thao PACE Dry-fit', 'Xanh rêu / Size M', 349000, 2, 4)
];
const last = shop.getLastOrder();
if (last) {
  const index = orders.findIndex(o => o.orderCode === last.orderCode);
  if (index >= 0) orders.splice(index, 1);
  orders.unshift({...last, state: 0});
}
for (const order of orders) order.state = saved[order.orderCode] ?? order.state;

function payment(order) {
  if (order.state === 4) return 'Đã hủy';
  if (order.paymentMethod !== 'COD') return 'Chờ đối soát';
  return order.state === 3 ? 'Đã thu' : 'Chưa thu';
}

function showList() {
  const keyword = find('#keyword');
  const status = find('#status');
  const month = find('#month');
  states.forEach(s => status.add(new Option(s, s)));
  for (const date of new Set(orders.map(o => o.date.slice(3)))) month.add(new Option(date, date));
  if (admin) {
    find('.stats').innerHTML = ['Tất cả đơn', ...states].map((s, i) => {
      const count = i ? orders.filter(o => o.state === i - 1).length : orders.length;
      return `<div class="panel">${s}<strong>${count}</strong></div>`;
    }).join('');
  }

  function render() {
    const rows = orders.filter(o => {
      const text = o.orderCode + (admin ? ' ' + o.recipientName : '');
      return text.toLowerCase().includes(keyword.value.trim().toLowerCase())
        && (!status.value || states[o.state] === status.value) && o.date.endsWith(month.value);
    });
    find('tbody').innerHTML = rows.map(o => `<tr>
      <td><b>${escapeText(o.orderCode)}</b></td>
      ${admin ? '<td>' + escapeText(o.recipientName) + '</td>' : ''}
      <td>${escapeText(o.date)}</td><td>${money(o.totals.total)}</td>
      ${admin ? '<td>' + payment(o) + '</td>' : ''}
      <td><span class="tag ${!o.state ? 'pending' : ''}">${states[o.state]}</span></td>
      <td><a href="order-detail.html?id=${encodeURIComponent(o.orderCode)}">Chi tiết →</a></td></tr>`).join('');
    find('#count').textContent = 'Hiển thị ' + rows.length + ' / ' + orders.length + ' đơn hàng';
  }
  keyword.oninput = status.onchange = month.onchange = render;
  render();
}

function showDetail() {
  const id = query.get('id') || orders[0].orderCode;
  const order = orders.find(o => o.orderCode === id);
  if (!order) {
    find('#detail').textContent = 'Không tìm thấy đơn hàng.';
    return;
  }
  find('#code').textContent = id + ' · ' + order.date;
  find('#state').textContent = states[order.state];
  if (order.state !== 4) {
    find('.steps').innerHTML = steps.map((s, i) =>
      `<span class="${i <= order.state ? 'tag' : 'muted'}">0${i + 1}　${s}</span>`).join('');
  }
  find('#recipient').textContent = order.recipientName + ' · ' + order.recipientPhone;
  find('#address').textContent = order.fullAddress;
  for (const item of order.items) {
    find('#items').insertAdjacentHTML('beforeend', `<div class="bar"><div>
      <b>${escapeText(item.name)}</b><p>${escapeText(item.variant)} · ${Number(item.qty)} × ${money(item.price)}</p>
      </div><b>${money(item.qty * item.price)}</b></div>`);
  }
  const t = order.totals;
  for (const [label, value] of [['Tạm tính', t.subtotal], ['Phí vận chuyển', t.shipping], ['Giảm giá', -t.discount], ['Tổng cộng', t.total]]) {
    find('#bill').insertAdjacentHTML('beforeend', `<div class="steps">${label}<b>${money(value)}</b></div>`);
  }
  const info = document.createElement('p');
  info.className = 'tag';
  info.textContent = order.paymentMethod + ' · ' + payment(order);
  find('#bill').append(info);

  function action(label, state) {
    const button = document.createElement('button');
    button.textContent = label;
    button.className = state === 4 ? 'danger' : 'primary';
    button.onclick = () => {
      if (!confirm(label + ' ' + id + '?')) return;
      saved[id] = state;
      shop.saveJSON('newsports_demo_states', saved);
      location.reload();
    };
    find('#controls').append(button);
  }
  if (order.state === 0 || (admin && order.state === 1)) action('Hủy đơn hàng', 4);
  if (admin && order.state < 3) action(['Xác nhận đơn hàng', 'Bắt đầu giao', 'Xác nhận đã giao'][order.state], order.state + 1);
}

if (find('#detail')) showDetail();
else showList();
