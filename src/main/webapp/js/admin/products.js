const adding = location.pathname.endsWith('product-add.html');
const key = 'newsports_demo_products';
const products = shop.loadJSON(key, [
  {code: 'R01', name: 'Giày chạy bộ PACE Runner 01', category: 'Giày thể thao', price: 1290000,
    description: 'Giày chạy bộ thoáng khí, phù hợp luyện tập hằng ngày.', status: 'Hiển thị',
    variants: [['R01-GR-41', 'Xanh rêu', '41', 80]]},
  {code: 'DRY', name: 'Áo thể thao PACE Dry-fit', category: 'Quần áo', price: 349000, status: 'Hiển thị',
    variants: [['DRY-GR-M', 'Xanh rêu', 'M', 60], ['DRY-CR-M', 'Kem', 'M', 56]]},
  {code: 'COURT-7', name: 'Bóng rổ PACE Court 7', category: 'Dụng cụ', price: 459000, status: 'Hiển thị',
    variants: [['COURT-7', 'Cam', '7', 56]]},
  {code: 'BAG-BK', name: 'Túi thể thao PACE Daily', category: 'Phụ kiện', price: 499000, status: 'Ẩn',
    variants: [['BAG-BK', 'Đen', 'One size', 0]]}
]);
const current = adding ? null : products.find(p => p.code === query.get('id')) || products[0];
const form = find('#editor');

function save() {
  shop.saveJSON(key, products);
  location.href = 'products.html';
}

function renderTable() {
  const search = find('#search').value.toLowerCase();
  const body = find('tbody');
  body.replaceChildren();
  for (const p of products) {
    if (!(p.name + ' ' + p.code).toLowerCase().includes(search)) continue;
    const stock = p.variants.reduce((sum, v) => sum + Number(v[3]), 0);
    const row = body.insertRow();
    row.innerHTML = `<td><b>${escapeText(p.name)}</b><br><small>${escapeText(p.code)} · ${p.variants.length} biến thể</small></td>
      <td>${shop.formatVND(p.price)}</td><td>${stock}</td><td>${escapeText(p.status)}</td>
      <td><a href="product-edit.html?id=${encodeURIComponent(p.code)}">Sửa</a>　<button class="danger">Xóa</button></td>`;
    row.querySelector('button').onclick = () => {
      if (confirm('Xóa sản phẩm mẫu ' + p.name + '?')) {
        products.splice(products.indexOf(p), 1);
        save();
      }
    };
  }
}

if (find('tbody')) {
  const visible = products.filter(p => p.status === 'Hiển thị').length;
  find('.stats').innerHTML = [['Sản phẩm', products.length], ['Hiển thị', visible], ['Đã ẩn', products.length - visible],
    ['Biến thể', products.reduce((sum, p) => sum + p.variants.length, 0)]]
    .map(([label, n]) => `<div class="panel">${label}<strong>${n}</strong></div>`).join('');
  find('#search').oninput = renderTable;
  renderTable();
}

function addVariant(values = ['', '', '', 0]) {
  const row = document.createElement('div');
  row.className = 'variants';
  row.innerHTML = ['SKU', 'Màu sắc', 'Kích cỡ', 'Tồn kho'].map((label, i) =>
    `<label>${label}<input required value="${escapeText(values[i])}" ${i === 3 ? 'type="number" min="0"' : ''}></label>`
  ).join('') + '<button type="button" aria-label="Bỏ biến thể">×</button>';
  row.querySelector('button').onclick = () => {
    if (find('#variants').children.length > 1) row.remove();
  };
  find('#variants').append(row);
}

if (current) {
  for (const input of form.querySelectorAll('[name]')) input.value = current[input.name] ?? '';
  form.elements.code.readOnly = true;
  form.elements.brand.value = current.brand ?? 'PACE';
  current.variants.forEach(addVariant);
  const images = {'DRY': 'shirt-green', 'COURT-7': 'basketball', 'BAG-BK': 'duffel-bag'};
  if (current.code === 'R01') find('.preview').innerHTML = '<div class="shoe">' + shop.renderSneakerMarkup() + '</div>';
  else if (Object.hasOwn(images, current.code)) find('.preview').innerHTML = '<img alt="" src="../../images/' + images[current.code] + '.svg">';
} else addVariant();

find('#variant').onclick = () => addVariant();
find('#image').onchange = event => {
  const file = event.target.files[0];
  if (!file) return;
  if (file.size > 5 * 1024 * 1024 || !['image/png', 'image/jpeg'].includes(file.type)) {
    event.target.value = '';
    return shop.showToast('Chọn ảnh PNG hoặc JPG tối đa 5 MB.');
  }
  const image = new Image();
  image.src = URL.createObjectURL(file);
  image.onload = () => URL.revokeObjectURL(image.src);
  find('.preview').replaceChildren(image);
};

form.onsubmit = event => {
  event.preventDefault();
  const data = Object.fromEntries(new FormData(form));
  data.price = Number(data.price);
  const others = products.filter(p => p !== current);
  if (others.some(p => p.code === data.code)) return shop.showToast('Mã sản phẩm đã tồn tại.');
  const skus = new Set(others.flatMap(p => p.variants.map(v => v[0])));
  data.variants = [];
  for (const row of document.querySelectorAll('.variants')) {
    const variant = Array.from(row.querySelectorAll('input'), input => input.value.trim());
    if (!variant[0] || skus.has(variant[0])) return shop.showToast('Kiểm tra lại mã SKU.');
    skus.add(variant[0]);
    data.variants.push(variant);
  }
  if (current) Object.assign(current, data);
  else products.push(data);
  save();
};
