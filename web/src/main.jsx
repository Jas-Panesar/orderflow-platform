import React, { useCallback, useEffect, useMemo, useState } from 'react';
import { createRoot } from 'react-dom/client';
import { Activity, ArrowDownRight, ArrowUpRight, Check, CheckCircle2, ChevronRight, CircleAlert, Clock3, Database, Layers3, LoaderCircle, PackageCheck, Plus, RefreshCw, Search, Server, ShoppingBag, Sparkles, X } from 'lucide-react';
import './styles.css';

const API = 'https://order-service-production-a68c8c6e.up.railway.app';
const presets = [
  { sku: 'COFFEE-MUG', label: 'Coffee mug', stock: 'Everyday ceramic' },
  { sku: 'KEYBOARD-01', label: 'Mechanical keyboard', stock: 'Wireless · 84 keys' },
  { sku: 'MONITOR-27', label: 'Studio monitor', stock: '4K · 27 inch' },
  { sku: 'HEADPHONES-01', label: 'Studio headphones', stock: 'Over-ear · noise cancelling' },
  { sku: 'MOUSE-01', label: 'Wireless mouse', stock: 'Ergonomic · Bluetooth' },
  { sku: 'WEBCAM-4K', label: '4K webcam', stock: 'Ultra HD · autofocus' },
  { sku: 'USB-HUB-07', label: 'USB-C hub', stock: '7-in-1 · compact' },
];

const formatTime = (value) => new Intl.DateTimeFormat(undefined, { hour: 'numeric', minute: '2-digit' }).format(new Date(value));
const formatDate = (value) => new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value));
const shortId = (id) => id ? id.slice(0, 8).toUpperCase() : '—';

function StatusPill({ status }) {
  const kind = status === 'CONFIRMED' ? 'confirmed' : status === 'REJECTED' ? 'rejected' : 'processing';
  const Icon = status === 'CONFIRMED' ? CheckCircle2 : status === 'REJECTED' ? CircleAlert : LoaderCircle;
  return <span className={`status-pill ${kind}`}><Icon size={13} className={kind === 'processing' ? 'spin' : ''} />{status || 'PROCESSING'}</span>;
}

function App() {
  const [orders, setOrders] = useState([]);
  const [selected, setSelected] = useState(null);
  const [sku, setSku] = useState('COFFEE-MUG');
  const [quantity, setQuantity] = useState(1);
  const [submitting, setSubmitting] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [lastUpdated, setLastUpdated] = useState(null);

  const loadOrders = useCallback(async () => {
    try {
      const response = await fetch(`${API}/api/orders`);
      if (!response.ok) throw new Error(`Order service returned ${response.status}`);
      const data = await response.json();
      setOrders(data);
      setLastUpdated(new Date());
      setError('');
    } catch (e) {
      setError(e.message || 'Could not reach the Order Service.');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadOrders();
    const timer = window.setInterval(loadOrders, 4000);
    return () => window.clearInterval(timer);
  }, [loadOrders]);

  const stats = useMemo(() => ({
    total: orders.length,
    processing: orders.filter((o) => o.status === 'PROCESSING').length,
    confirmed: orders.filter((o) => o.status === 'CONFIRMED').length,
    rejected: orders.filter((o) => o.status === 'REJECTED').length,
  }), [orders]);

  const filteredOrders = useMemo(() => orders.filter((order) =>
    `${order.sku} ${order.id} ${order.status}`.toLowerCase().includes(query.toLowerCase())), [orders, query]);

  const submitOrder = async (event) => {
    event.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      const response = await fetch(`${API}/api/orders`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ sku: sku.trim().toUpperCase(), quantity: Number(quantity) }),
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.message || `Order request failed (${response.status}).`);
      setSelected(data.id);
      setQuantity(1);
      await loadOrders();
    } catch (e) {
      setError(e.message || 'Order could not be submitted.');
    } finally {
      setSubmitting(false);
    }
  };

  const selectedOrder = orders.find((o) => o.id === selected) || null;

  return <div className="shell">
    <header className="topbar">
      <a className="brand" href="#top" aria-label="OrderFlow home"><span className="brand-mark"><Layers3 size={17} strokeWidth={2.4} /></span><span>orderflow<span className="brand-dot">.</span></span></a>
      <div className="top-meta"><span className="env-tag"><i />PRODUCTION</span><span className="top-divider" /><span className="architecture"><span>JAVA 21</span><b>·</b><span>SPRING BOOT</span><b>·</b><span>REDPANDA</span></span><a className="github-link" href="https://github.com/Jas-Panesar/orderflow-platform" target="_blank" rel="noreferrer">SOURCE <ArrowUpRight size={13} /></a></div>
    </header>

    <main id="top" className="main">
      <section className="intro">
        <div>
          <div className="eyebrow"><span className="eyebrow-line" />OPERATIONS CONSOLE</div>
          <h1>Order <span>control room</span></h1>
          <p className="intro-copy">Place an order and follow it as events move through inventory and fulfillment.</p>
        </div>
        <button className="refresh-button" onClick={loadOrders} disabled={loading} title="Refresh orders"><RefreshCw size={15} className={loading ? 'spin' : ''} /><span>{lastUpdated ? `Updated ${formatTime(lastUpdated)}` : 'Refresh data'}</span></button>
      </section>

      <section className="stats" aria-label="Order summary">
        <article className="stat-card"><div className="stat-top"><span className="stat-label">TOTAL ORDERS</span><span className="stat-icon"><ShoppingBag size={16} /></span></div><div className="stat-value">{stats.total}<span className="stat-caption">all time</span></div><div className="stat-foot"><span className="stat-dot neutral" />Orders received</div></article>
        <article className="stat-card"><div className="stat-top"><span className="stat-label">IN FLIGHT</span><span className="stat-icon amber"><Activity size={16} /></span></div><div className="stat-value">{stats.processing}<span className="stat-caption">active</span></div><div className="stat-foot"><span className="stat-dot amber-dot" />Awaiting outcome</div></article>
        <article className="stat-card"><div className="stat-top"><span className="stat-label">CONFIRMED</span><span className="stat-icon green"><Check size={17} /></span></div><div className="stat-value">{stats.confirmed}<span className="stat-caption">fulfilled</span></div><div className="stat-foot"><span className="stat-dot green-dot" />Reservation successful</div></article>
        <article className="stat-card"><div className="stat-top"><span className="stat-label">REJECTED</span><span className="stat-icon red"><CircleAlert size={16} /></span></div><div className="stat-value">{stats.rejected}<span className="stat-caption">unable to fulfill</span></div><div className="stat-foot"><span className="stat-dot red-dot" />Inventory unavailable</div></article>
      </section>

      <section className="content-grid">
        <div className="panel create-panel">
          <div className="panel-heading"><div><div className="section-kicker">NEW REQUEST</div><h2>Place an order</h2></div><span className="heading-glyph"><Plus size={18} /></span></div>
          <p className="panel-copy">Choose an item and quantity. The order will be processed asynchronously.</p>
          <form onSubmit={submitOrder}>
            <label className="field-label" htmlFor="sku">PRODUCT SKU</label>
            <div className="select-wrap"><PackageCheck size={16} /><select id="sku" value={sku} onChange={(e) => setSku(e.target.value)}>{presets.map((p) => <option value={p.sku} key={p.sku}>{p.sku}</option>)}</select><ChevronRight size={15} className="select-chevron" /></div>
            <div className="product-hint"><span className="hint-dot" />{presets.find((p) => p.sku === sku)?.label}<span className="hint-separator">/</span>{presets.find((p) => p.sku === sku)?.stock}</div>
            <label className="field-label quantity-label" htmlFor="quantity">QUANTITY</label>
            <div className="quantity-control"><button type="button" aria-label="Decrease quantity" onClick={() => setQuantity(Math.max(1, Number(quantity) - 1))}>−</button><input id="quantity" type="number" min="1" max="1000" value={quantity} onChange={(e) => setQuantity(e.target.value)} /><button type="button" aria-label="Increase quantity" onClick={() => setQuantity(Math.min(1000, Number(quantity) + 1))}>+</button></div>
            <button className="submit-button" type="submit" disabled={submitting || !sku || quantity < 1}><span>{submitting ? 'Submitting order…' : 'Submit order'}</span>{submitting ? <LoaderCircle size={16} className="spin" /> : <ArrowUpRight size={16} />}</button>
          </form>
          {error && <div className="error-message"><CircleAlert size={15} />{error}</div>}
          {selectedOrder && <div className="success-message"><CheckCircle2 size={16} /><span>Order <b>#{shortId(selectedOrder.id)}</b> accepted. Tracking its status below.</span></div>}
          <div className="flow-note"><span className="flow-icon"><Sparkles size={14} /></span><span>Each request is saved first, then delivered through the transactional outbox.</span></div>
        </div>

        <div className="panel events-panel">
          <div className="panel-heading list-heading"><div><div className="section-kicker">LIVE ACTIVITY</div><h2>Recent orders <span className="count-pill">{orders.length}</span></h2></div><span className="live-indicator"><i />LIVE</span></div>
          <div className="search-box"><Search size={15} /><input aria-label="Filter orders" placeholder="Filter by SKU, ID, or status…" value={query} onChange={(e) => setQuery(e.target.value)} /><kbd>⌘ K</kbd></div>
          <div className="order-table-wrap">
            <table className="order-table"><thead><tr><th>ORDER</th><th>PRODUCT</th><th>CREATED</th><th>STATUS</th><th /></tr></thead>
              <tbody>{loading && orders.length === 0 ? <tr><td colSpan="5" className="empty-state"><LoaderCircle size={18} className="spin" />Loading live orders…</td></tr> : filteredOrders.length === 0 ? <tr><td colSpan="5" className="empty-state"><ShoppingBag size={18} />{query ? 'No matching orders.' : 'No orders yet. Submit one to see it here.'}</td></tr> : filteredOrders.slice(0, 10).map((order) => <tr key={order.id} className={selected === order.id ? 'selected-row' : ''} onClick={() => setSelected(order.id)}><td><button className="order-id" onClick={() => setSelected(order.id)}>#{shortId(order.id)}</button><span className="quantity-inline">Qty {order.quantity}</span></td><td><span className="sku-name">{order.sku}</span></td><td className="date-cell">{formatDate(order.createdAt)}</td><td><StatusPill status={order.status} /></td><td><ChevronRight size={15} className="row-chevron" /></td></tr>)}</tbody>
            </table>
          </div>
          {selectedOrder && <div className="detail-strip"><div className="detail-title"><span className="detail-mark"><Activity size={14} /></span><div><b>Order #{shortId(selectedOrder.id)}</b><span>{selectedOrder.sku} · quantity {selectedOrder.quantity}</span></div></div><div className="mini-timeline"><div className="timeline-step complete"><i><Check size={10} /></i><span>Received</span></div><div className={`timeline-connector ${selectedOrder.status !== 'PROCESSING' ? 'complete' : ''}`} /><div className={`timeline-step ${selectedOrder.status !== 'PROCESSING' ? 'complete' : 'active'}`}><i>{selectedOrder.status !== 'PROCESSING' ? <Check size={10} /> : <LoaderCircle size={10} className="spin" />}</i><span>Inventory</span></div><div className={`timeline-connector ${selectedOrder.status !== 'PROCESSING' ? 'complete' : ''}`} /><div className={`timeline-step ${selectedOrder.status !== 'PROCESSING' ? (selectedOrder.status === 'CONFIRMED' ? 'complete' : 'failed') : ''}`}><i>{selectedOrder.status === 'CONFIRMED' ? <Check size={10} /> : selectedOrder.status === 'REJECTED' ? <X size={10} /> : <Clock3 size={10} />}</i><span>Outcome</span></div></div><StatusPill status={selectedOrder.status} /></div>}
          {!selectedOrder && <div className="table-footer"><span><span className="pulse-dot" />Polling every 4 seconds</span><span>Showing latest 10</span></div>}
        </div>
      </section>

      <section className="architecture-strip"><div className="architecture-title"><span className="section-kicker">UNDER THE HOOD</span><span>Event-driven by design</span></div><div className="architecture-flow"><div className="arch-node"><span className="arch-icon blue"><ShoppingBag size={15} /></span><span><b>Order Service</b><small>REST API · PostgreSQL</small></span></div><ArrowDownRight className="arch-arrow" size={16} /><div className="arch-node"><span className="arch-icon purple"><Activity size={15} /></span><span><b>Redpanda</b><small>Kafka-compatible events</small></span></div><ArrowDownRight className="arch-arrow" size={16} /><div className="arch-node"><span className="arch-icon green"><Database size={15} /></span><span><b>Inventory Service</b><small>Reserve stock · publish result</small></span></div><ArrowDownRight className="arch-arrow" size={16} /><div className="arch-node"><span className="arch-icon amber"><Server size={15} /></span><span><b>Notification Service</b><small>Record fulfillment outcome</small></span></div></div></section>

      <footer className="footer"><span>ORDERFLOW <i>·</i> EVENT-DRIVEN ORDER FULFILLMENT</span><span>Built with Spring Boot, Kafka & PostgreSQL <span className="footer-spark">✳</span></span></footer>
    </main>
  </div>;
}

createRoot(document.getElementById('root')).render(<App />);
