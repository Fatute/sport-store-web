const profile = find('#profile');
const person = user || {name: 'Nguyễn Minh Anh', email: 'minhanh@example.com'};
if (profile) {
  for (const input of profile.querySelectorAll('input')) input.value = person[input.name] || '';
  profile.onsubmit = event => {
    event.preventDefault();
    shop.saveUser({...person, ...Object.fromEntries(new FormData(profile))});
    location.reload();
  };
} else {
  const key = 'newsports_addresses_' + person.email;
  const addresses = shop.loadJSON(key, [
    {label: 'Nhà riêng', recipient: person.name, phone: '090 ••• 3456', address: '28 Nguyễn Hữu Thọ, phường Tân Hưng, TP. Hồ Chí Minh'},
    {label: 'Văn phòng', recipient: person.name, phone: '090 ••• 3456', address: '12 Nguyễn Huệ, phường Sài Gòn, TP. Hồ Chí Minh'}
  ]);
  const dialog = find('dialog');
  const form = find('#address');
  let index;
  function edit(i) {
    index = i;
    for (const input of form.querySelectorAll('[name]')) input.value = addresses[i]?.[input.name] || '';
    dialog.showModal();
  }
  function save() {
    shop.saveJSON(key, addresses);
    location.reload();
  }
  find('#add').onclick = () => edit(addresses.length);
  find('#close').onclick = () => dialog.close();
  form.onsubmit = event => {
    event.preventDefault();
    addresses[index] = Object.fromEntries(new FormData(form));
    save();
  };
  const list = find('#addresses');
  if (!addresses.length) list.textContent = 'Chưa có địa chỉ giao hàng.';
  addresses.forEach((a, i) => {
    const card = document.createElement('article');
    card.className = 'panel stack';
    card.innerHTML = `<div class="bar"><h2>${escapeText(a.label)}</h2>
      ${i ? '<button class="default">Đặt làm mặc định</button>' : '<span class="tag">Mặc định</span>'}</div>
      <b>${escapeText(a.recipient)} · ${escapeText(a.phone)}</b>
      <p>${escapeText(a.address)}</p>
      <div class="actions"><button class="edit">Chỉnh sửa</button><button class="danger">Xóa địa chỉ</button></div>`;
    card.querySelector('.edit').onclick = () => edit(i);
    card.querySelector('.danger').onclick = () => {
      if (confirm('Xóa địa chỉ này?')) {
        addresses.splice(i, 1);
        save();
      }
    };
    if (i) card.querySelector('.default').onclick = () => {
      addresses.unshift(...addresses.splice(i, 1));
      save();
    };
    list.append(card);
  });
}
