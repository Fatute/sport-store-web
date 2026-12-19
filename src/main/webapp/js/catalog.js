const form = find('#filters');
const group = query.get('group');
const titles = new Map([['bestseller', 'Sản phẩm bán chạy'], ['for-you', 'Sản phẩm được quan tâm'], ['other', 'Sản phẩm khác']]);
if (titles.has(group)) find('h1').textContent = titles.get(group);
form.elements.q.value = query.get('q') || '';
form.elements.cat.value = query.get('cat') || '';
const cards = productCards(group);

function renderCatalog() {
  const q = form.elements.q.value.trim().toLowerCase();
  const cat = form.elements.cat.value;
  const range = form.elements.price.value;
  const result = cards.filter(card => {
    const p = card.dataset;
    const price = Number(p.price);
    if (form.elements.available.checked && !card.querySelector('.product-card__add')) return false;
    if (range === 'low' && price >= 500000) return false;
    if (range === 'mid' && (price < 500000 || price > 1000000)) return false;
    if (range === 'high' && price <= 1000000) return false;
    return (p.name + ' ' + p.meta).toLowerCase().includes(q)
      && (!cat || p.tags.split(' ').includes(cat) || p.productId.includes(cat));
  });
  const sort = find('#sort').value;
  if (sort) result.sort((a, b) => (a.dataset.price - b.dataset.price) * (sort === 'asc' ? 1 : -1));
  find('.cards').replaceChildren(...result);
  find('#count').textContent = result.length ? result.length + ' sản phẩm' : 'Không tìm thấy sản phẩm phù hợp.';
}
form.onsubmit = event => {
  event.preventDefault();
  renderCatalog();
};
find('#sort').onchange = renderCatalog;
renderCatalog();
