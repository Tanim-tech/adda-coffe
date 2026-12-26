// Shows the menu from the Java server, keeps the cart, and sends the order.
const $ = id => document.getElementById(id);
const cart = {};                       // item id -> quantity
let menu = [], filter = 'All';

function el(tag, text, cls) {          // textContent keeps text from running as HTML
  const node = document.createElement(tag);
  if (text) node.textContent = text;
  if (cls) node.className = cls;
  return node;
}
function button(text, onClick) {
  const b = el('button', text);
  b.type = 'button';
  b.onclick = onClick;
  return b;
}
function change(id, step) {
  cart[id] = Math.min(20, Math.max(0, (cart[id] || 0) + step));
  $('status').textContent = step > 0 ? 'Added to your order.' : '';
  drawCart();
}
function drawMenu() {
  $('filters').replaceChildren(...['All', ...new Set(menu.map(m => m.category))].map(c => {
    const b = button(c, () => { filter = c; drawMenu(); });
    b.setAttribute('aria-pressed', c === filter);
    return b;
  }));
  $('items').replaceChildren(...menu.filter(m => filter === 'All' || m.category === filter).map(m => {
    const card = el('article', '', 'card'), row = el('div', '', 'row');
    row.append(el('strong', '৳' + m.price), button('Add', () => change(m.id, 1)));
    card.append(el('h3', m.name), el('p', m.description), row);
    return card;
  }));
}
function drawCart() {
  const chosen = menu.filter(m => cart[m.id] > 0);
  $('cart').replaceChildren(...chosen.map(m => {
    const line = el('div', '', 'line'), tools = el('span');
    tools.append(button('−', () => change(m.id, -1)), ` ${cart[m.id]} `, button('+', () => change(m.id, 1)));
    line.append(el('span', m.name), tools, el('span', '৳' + m.price * cart[m.id]));
    return line;
  }));
  if (!chosen.length) $('cart').append(el('p', 'Nothing added yet.'));
  $('total').textContent = chosen.reduce((sum, m) => sum + m.price * cart[m.id], 0);
}
$('form').onsubmit = async event => {
  event.preventDefault();
  const data = new URLSearchParams(new FormData(event.target));
  Object.entries(cart).forEach(([id, q]) => data.set('qty.' + id, q));
  const send = event.target.querySelector('button');
  send.disabled = true;                // stops a double click making two orders
  try {
    const res = await fetch('/api/orders', { method: 'POST', body: data });
    const message = await res.text();
    if (res.ok) {
      Object.keys(cart).forEach(id => delete cart[id]);
      event.target.reset();
      drawCart();
    }
    $('status').textContent = message;
  } catch (e) {
    $('status').textContent = 'Could not reach the shop. Please try again.';
  } finally {
    send.disabled = false;
  }
};
fetch('/api/menu').then(r => r.json()).then(items => { menu = items; drawMenu(); drawCart(); })
  .catch(() => { $('items').textContent = 'The menu could not be loaded. Start the Java server and open http://localhost:8080'; });
