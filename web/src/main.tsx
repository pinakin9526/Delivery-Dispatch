import React, { useEffect, useMemo, useState } from 'react';
import ReactDOM from 'react-dom/client';
import QRCode from 'qrcode';
import {
  AnalyticsSummary,
  AppRole,
  AuthResponse,
  AuthUser,
  Branch,
  CreateOrderPayload,
  InventoryItem,
  Invoice,
  MapConfig,
  NotificationTemplate,
  OrderStatus,
  OrderSummary,
  PublicAccessSettings,
  PublicTracking,
  SystemStatus,
  Tenant,
  TenantUser,
  Vehicle,
  WarehouseScan,
  Warehouse,
  WebhookSubscription,
  createInventoryItem,
  createInvoice,
  createNotificationTemplate,
  createOrderFromPayload,
  createTrackingLink,
  createVehicle,
  createWebhook,
  getAnalytics,
  getBranches,
  getInventoryItems,
  getInvoices,
  getMapConfig,
  getMe,
  getNotificationTemplates,
  getOrders,
  getStoredAuth,
  getSystemStatus,
  getTenant,
  getTenantUsers,
  getVehicles,
  getWarehouseScans,
  getWarehouses,
  getWebhooks,
  login,
  oauth,
  publicTracking,
  pushSyncEvent,
  recordTrackingEvent,
  storeAuth,
  submitCheckpoint,
  submitWarehouseScan,
  updateOrderStatus,
  updatePublicAccess,
} from './api';
import './styles.css';

const roleModules: Record<AppRole, string[]> = {
  SUPER_ADMIN: ['Tenants', 'Dispatch', 'Tracking', 'Warehouse', 'Inventory', 'Fleet', 'Billing', 'Notifications', 'Integrations', 'Analytics', 'Settings'],
  ORG_ADMIN: ['Tenants', 'Dispatch', 'Tracking', 'Warehouse', 'Inventory', 'Fleet', 'Billing', 'Notifications', 'Integrations', 'Analytics', 'Settings'],
  DISPATCHER: ['Dispatch', 'Tracking', 'Analytics'],
  WAREHOUSE_STAFF: ['Warehouse', 'Tracking'],
  FLEET_MANAGER: ['Fleet', 'Dispatch', 'Analytics'],
  BILLING_MANAGER: ['Billing', 'Dispatch', 'Analytics'],
  SUPPORT_AGENT: ['Dispatch', 'Tracking'],
  DRIVER: ['Tracking'],
  CUSTOMER: ['Tracking'],
};

type AppData = {
  system: SystemStatus | null;
  tenant: Tenant | null;
  branches: Branch[];
  warehouses: Warehouse[];
  users: TenantUser[];
  analytics: AnalyticsSummary | null;
  mapConfig: MapConfig | null;
  orders: OrderSummary[];
  scans: WarehouseScan[];
  inventory: InventoryItem[];
  vehicles: Vehicle[];
  invoices: Invoice[];
  templates: NotificationTemplate[];
  webhooks: WebhookSubscription[];
};

const emptyData: AppData = {
  system: null,
  tenant: null,
  branches: [],
  warehouses: [],
  users: [],
  analytics: null,
  mapConfig: null,
  orders: [],
  scans: [],
  inventory: [],
  vehicles: [],
  invoices: [],
  templates: [],
  webhooks: [],
};

function App() {
  const path = window.location.pathname;
  if (path.startsWith('/track/')) return <PublicTrackingPage mode="track" token={path.replace('/track/', '')} />;
  if (path.startsWith('/checkpoint/')) return <PublicTrackingPage mode="checkpoint" token={path.replace('/checkpoint/', '')} />;
  return <AuthenticatedConsole />;
}

function AuthenticatedConsole() {
  const [auth, setAuth] = useState<AuthResponse | null>(() => getStoredAuth());
  const [message, setMessage] = useState('Sign in to continue.');

  useEffect(() => {
    if (!auth?.token) return;
    getMe(auth.token)
      .then((user) => {
        const next = { ...auth, user };
        setAuth(next);
        storeAuth(next);
      })
      .catch(() => {
        storeAuth(null);
        setAuth(null);
      });
  }, []);

  if (!auth) {
    return <LoginPage message={message} setMessage={setMessage} onLogin={(next) => { storeAuth(next); setAuth(next); }} />;
  }

  return <ConsoleShell auth={auth} onLogout={() => { storeAuth(null); setAuth(null); }} />;
}

function LoginPage({ onLogin, message, setMessage }: { onLogin: (auth: AuthResponse) => void; message: string; setMessage: (message: string) => void }) {
  const [email, setEmail] = useState('admin@delivery.local');
  const [password, setPassword] = useState('admin123');
  const [role, setRole] = useState<AppRole>('DISPATCHER');

  async function submit(action: () => Promise<AuthResponse>) {
    try {
      onLogin(await action());
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Login failed.');
    }
  }

  return (
    <main className="login-shell">
      <section className="login-panel">
        <p className="eyebrow">Delivery Dispatch</p>
        <h1>Role-Based Login</h1>
        <p className="login-copy">Use the seeded local admin or create a Google/Apple test identity mapped to a role.</p>
        <label>Email<input value={email} onChange={(event) => setEmail(event.target.value)} /></label>
        <label>Password<input type="password" value={password} onChange={(event) => setPassword(event.target.value)} /></label>
        <label>OAuth role<select value={role} onChange={(event) => setRole(event.target.value as AppRole)}>{Object.keys(roleModules).map((candidate) => <option key={candidate} value={candidate}>{candidate}</option>)}</select></label>
        <div className="action-grid">
          <button onClick={() => submit(() => login(email, password))}>Password Login</button>
          <button onClick={() => submit(() => oauth('google', email, 'Google Test User', role))}>Google</button>
          <button onClick={() => submit(() => oauth('apple', email, 'Apple Test User', role))}>Apple</button>
        </div>
        <p className="message-text">{message}</p>
      </section>
    </main>
  );
}

function ConsoleShell({ auth, onLogout }: { auth: AuthResponse; onLogout: () => void }) {
  const modules = roleModules[auth.user.role] ?? [];
  const [activeModule, setActiveModule] = useState(modules.includes('Dispatch') ? 'Dispatch' : modules[0] ?? 'Tracking');
  const [data, setData] = useState<AppData>(emptyData);
  const [selectedOrderId, setSelectedOrderId] = useState('');
  const [message, setMessage] = useState('Loading console...');
  const [loading, setLoading] = useState(false);
  const [trackingLink, setTrackingLink] = useState('');
  const [settings, setSettings] = useState<PublicAccessSettings>({ publicBaseUrl: 'http://localhost:8080', mapProvider: 'osm', publicCheckpointLinksEnabled: true });

  const selectedOrder = useMemo(() => data.orders.find((order) => order.id === selectedOrderId) ?? data.orders[0], [data.orders, selectedOrderId]);

  useEffect(() => {
    void refreshAll();
  }, []);

  async function refreshAll() {
    setLoading(true);
    try {
      const [system, tenant, branches, warehouses, users, mapConfig, analytics, orders, scans, inventory, vehicles, invoices, templates, webhooks] = await Promise.all([
        getSystemStatus(auth.token),
        getTenant(auth.token),
        getBranches(auth.token),
        getWarehouses(auth.token),
        getTenantUsers(auth.token).catch(() => []),
        getMapConfig(auth.token),
        getAnalytics(auth.token),
        getOrders(auth.token),
        getWarehouseScans(auth.token),
        getInventoryItems(auth.token),
        getVehicles(auth.token),
        getInvoices(auth.token),
        getNotificationTemplates(auth.token),
        getWebhooks(auth.token),
      ]);
      setData({ system, tenant, branches, warehouses, users, mapConfig, analytics, orders, scans, inventory, vehicles, invoices, templates, webhooks });
      setSettings({ publicBaseUrl: system.publicBaseUrl, mapProvider: system.mapProvider, publicCheckpointLinksEnabled: true });
      setSelectedOrderId((current) => current || orders[0]?.id || '');
      setMessage(`Signed in as ${auth.user.displayName} (${auth.user.role}).`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Unable to load console.');
    } finally {
      setLoading(false);
    }
  }

  async function runAction(label: string, action: () => Promise<unknown>, refresh = true) {
    setLoading(true);
    try {
      await action();
      if (refresh) await refreshAll();
      setMessage(`${label} completed.`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : `${label} failed.`);
    } finally {
      setLoading(false);
    }
  }

  async function handleTrackingLink() {
    if (!selectedOrder) {
      setMessage('Create or select an order first.');
      return;
    }
    setLoading(true);
    try {
      const link = await createTrackingLink(selectedOrder.id, auth.token);
      setTrackingLink(link.checkpointUrl);
      setMessage('Checkpoint QR link generated.');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Unable to generate tracking link.');
    } finally {
      setLoading(false);
    }
  }

  const pageProps = { auth, data, selectedOrder, selectedOrderId, setSelectedOrderId, loading, trackingLink, settings, setSettings, refreshAll, runAction, handleTrackingLink };

  return (
    <main className="app-shell">
      <aside className="sidebar">
        <div>
          <p className="eyebrow">Delivery Dispatch</p>
          <h1>Master Console</h1>
          <small>{auth.user.email}</small>
        </div>
        <nav aria-label="Modules">
          {modules.map((module) => (
            <button className={activeModule === module ? 'active' : ''} key={module} onClick={() => setActiveModule(module)}>
              <span>{module}</span>
            </button>
          ))}
        </nav>
        <button className="logout-button" onClick={onLogout}>Logout</button>
      </aside>

      <section className="workspace">
        <header className="topbar">
          <div>
            <p className="eyebrow">{data.tenant?.name ?? 'Tenant loading'}</p>
            <h2>{activeModule}</h2>
          </div>
          <div className="status-strip">
            <span>{data.system?.deploymentMode ?? 'unknown'} profile</span>
            <span>{data.mapConfig?.provider ?? 'osm'} map</span>
            <span>{loading ? 'Working' : 'Ready'}</span>
          </div>
        </header>
        <section className="message-bar" role="status"><span>{message}</span><button onClick={refreshAll} disabled={loading}>Refresh</button></section>
        {renderModule(activeModule, pageProps)}
      </section>
    </main>
  );
}

type PageProps = {
  auth: AuthResponse;
  data: AppData;
  selectedOrder?: OrderSummary;
  selectedOrderId: string;
  setSelectedOrderId: (id: string) => void;
  loading: boolean;
  trackingLink: string;
  settings: PublicAccessSettings;
  setSettings: (settings: PublicAccessSettings) => void;
  refreshAll: () => Promise<void>;
  runAction: (label: string, action: () => Promise<unknown>, refresh?: boolean) => Promise<void>;
  handleTrackingLink: () => Promise<void>;
};

function renderModule(module: string, props: PageProps) {
  switch (module) {
    case 'Tenants': return <TenantsPage {...props} />;
    case 'Tracking': return <TrackingPage {...props} />;
    case 'Warehouse': return <WarehousePage {...props} />;
    case 'Inventory': return <InventoryPage {...props} />;
    case 'Fleet': return <FleetPage {...props} />;
    case 'Billing': return <BillingPage {...props} />;
    case 'Notifications': return <NotificationsPage {...props} />;
    case 'Integrations': return <IntegrationsPage {...props} />;
    case 'Analytics': return <AnalyticsPage {...props} />;
    case 'Settings': return <SettingsPage {...props} />;
    default: return <DispatchPage {...props} />;
  }
}

function TenantsPage({ auth, data }: PageProps) {
  return (
    <>
      <section className="metrics-grid">
        <Metric label="Organization" value={data.tenant?.name ?? '-'} trend={data.tenant?.slug ?? 'tenant'} />
        <Metric label="Currency" value={data.tenant?.currency ?? '-'} trend={data.tenant?.timezone ?? 'timezone'} />
        <Metric label="Role" value={auth.user.role.replaceAll('_', ' ')} trend="current user" />
        <Metric label="Modules" value={String(data.system?.modules.length ?? 0)} trend="backend modules" />
      </section>
      <section className="lower-grid">
        <InfoPanel title="Tenant Profile" rows={[
          ['Tenant ID', data.tenant?.id ?? '-'],
          ['Deployment', data.tenant?.deploymentMode ?? '-'],
          ['Public URL', data.system?.publicBaseUrl ?? '-'],
        ]} />
        <InfoPanel title="Branches" rows={(data.branches.length ? data.branches : [{ name: 'No branch', code: '-', address: '-' } as Branch]).map((branch) => [branch.code, `${branch.name} - ${branch.address ?? '-'}`])} />
        <InfoPanel title="Warehouses" rows={(data.warehouses.length ? data.warehouses : [{ name: 'No warehouse', code: '-', address: '-' } as Warehouse]).map((warehouse) => [warehouse.code, `${warehouse.name} - ${warehouse.address ?? '-'}`])} />
      </section>
      <div className="panel"><div className="panel-heading"><h3>Users</h3><span>{data.users.length} users</span></div><SimpleTable headers={['Name', 'Email', 'Role', 'Active']} rows={(data.users.length ? data.users : [{ displayName: auth.user.displayName, email: auth.user.email, role: auth.user.role, active: true } as TenantUser]).map((user) => [user.displayName, user.email, user.role, user.active ? 'Yes' : 'No'])} emptyText="No users found." /></div>
    </>
  );
}

function DispatchPage({ auth, data, selectedOrder, setSelectedOrderId, loading, trackingLink, runAction, handleTrackingLink }: PageProps) {
  return (
    <>
      <section className="metrics-grid">
        <Metric label="Orders" value={String(data.orders.length)} trend="persistent API" />
        <Metric label="Active" value={String(data.orders.filter((order) => !['DELIVERED', 'CANCELLED'].includes(order.status)).length)} trend="open work" />
        <Metric label="Delivered" value={String(data.orders.filter((order) => order.status === 'DELIVERED').length)} trend="completed" />
        <Metric label="COD" value={`INR ${sum(data.orders.map((order) => Number(order.codAmount))).toFixed(0)}`} trend="order value" />
      </section>
      <section className="main-grid">
          <div className="panel dispatch-panel">
            <div className="panel-heading"><h3>Dispatcher Board</h3><span>{data.orders.length} orders</span></div>
            <OrdersTable orders={data.orders} selectedOrder={selectedOrder} setSelectedOrderId={setSelectedOrderId} />
          </div>
        <div className="panel map-panel">
          <div className="panel-heading"><h3>Selected Work</h3><span>{selectedOrder?.orderNumber ?? 'No order'}</span></div>
          <MapPreview provider={data.system?.mapProvider ?? 'osm'} order={selectedOrder} googleKey={data.mapConfig?.googleMapsApiKey ?? ''} />
          <OrderActions auth={auth} order={selectedOrder} loading={loading} runAction={runAction} handleTrackingLink={handleTrackingLink} />
          {trackingLink && <QrLinkPanel url={trackingLink} />}
          </div>
        </section>
        {can(auth.user, 'dispatch') && <CreateOrderPanel loading={loading} onCreate={(payload) => runAction('Create order', () => createOrderFromPayload(payload, auth.token))} />}
      </>
    );
  }

function TrackingPage({ auth, data, selectedOrder, trackingLink, loading, runAction, handleTrackingLink }: PageProps) {
  return (
    <section className="main-grid">
      <div className="panel">
        <div className="panel-heading"><h3>No-App Tracking</h3><span>{selectedOrder?.orderNumber ?? 'No order selected'}</span></div>
        <div className="detail-stack">
          <Detail label="Selected status" value={selectedOrder ? formatStatus(selectedOrder.status) : '-'} />
          <Detail label="Checkpoint link" value={trackingLink || 'Generate a link from this page'} />
          <Detail label="Public route" value="/track/{token} and /checkpoint/{token}" />
        </div>
        {trackingLink && <QrLinkPanel url={trackingLink} />}
        <div className="action-grid">
          <button onClick={handleTrackingLink} disabled={!selectedOrder || loading}>Generate Link</button>
          <button onClick={() => runAction('GPS point', () => recordTrackingEvent(selectedOrder?.id, auth.token))} disabled={!selectedOrder || loading}>Record GPS Point</button>
          <button onClick={() => runAction('Sync replay', () => pushSyncEvent(auth.token), false)} disabled={loading}>Push Sync Event</button>
        </div>
      </div>
      <div className="panel"><div className="panel-heading"><h3>Map</h3><span>{data.system?.mapProvider ?? 'osm'}</span></div><MapPreview provider={data.system?.mapProvider ?? 'osm'} order={selectedOrder} googleKey={data.mapConfig?.googleMapsApiKey ?? ''} /></div>
    </section>
  );
}

function WarehousePage({ auth, data, selectedOrder, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Warehouse Scans" actionLabel="Receive Package" onAction={() => runAction('Warehouse scan', () => submitWarehouseScan(selectedOrder?.id, auth.token))} loading={loading} headers={['Package', 'Action', 'Bin', 'Note']} rows={data.scans.map((scan) => [scan.packageCode, scan.action, scan.binCode ?? '-', scan.note ?? '-'])} />;
}

function InventoryPage({ auth, data, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Inventory" actionLabel="Create SKU" onAction={() => runAction('Create inventory item', () => createInventoryItem(auth.token))} loading={loading} headers={['SKU', 'Name', 'Warehouse', 'Qty', 'Reorder']} rows={data.inventory.map((item) => [item.sku, item.name, item.warehouseCode, String(item.quantityOnHand), String(item.reorderThreshold)])} />;
}

function FleetPage({ auth, data, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Fleet" actionLabel="Add Vehicle" onAction={() => runAction('Create vehicle', () => createVehicle(auth.token))} loading={loading} headers={['Registration', 'Type', 'Driver', 'Status']} rows={data.vehicles.map((vehicle) => [vehicle.registrationNumber, vehicle.vehicleType, vehicle.assignedDriverName ?? '-', vehicle.availabilityStatus])} />;
}

function BillingPage({ auth, data, selectedOrder, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Billing" actionLabel="Draft Invoice" onAction={() => runAction('Draft invoice', () => createInvoice(selectedOrder?.id, auth.token))} loading={loading} headers={['Customer', 'Charge', 'COD', 'Currency', 'Status']} rows={data.invoices.map((invoice) => [invoice.customerName, String(invoice.deliveryCharge), String(invoice.codAmount), invoice.currency, invoice.status])} />;
}

function NotificationsPage({ auth, data, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Notification Templates" actionLabel="Create SMS Template" onAction={() => runAction('Create template', () => createNotificationTemplate(auth.token))} loading={loading} headers={['Key', 'Channel', 'Subject', 'Body']} rows={data.templates.map((template) => [template.templateKey, template.channel, template.subject, template.body])} />;
}

function IntegrationsPage({ auth, data, loading, runAction }: PageProps) {
  return <ModuleTablePage title="Webhook Subscriptions" actionLabel="Create Webhook" onAction={() => runAction('Create webhook', () => createWebhook(auth.token))} loading={loading} headers={['Event', 'Target URL', 'Signed', 'Active']} rows={data.webhooks.map((hook) => [hook.eventType, hook.targetUrl, hook.signingEnabled ? 'Yes' : 'No', hook.active ? 'Yes' : 'No'])} />;
}

function AnalyticsPage({ data }: PageProps) {
  return (
    <>
      <section className="metrics-grid">
        <Metric label="Active orders" value={String(data.analytics?.activeOrders ?? 0)} trend="analytics API" />
        <Metric label="Drivers online" value={String(data.analytics?.driversOnline ?? 0)} trend="tracking sessions" />
        <Metric label="Warehouse queue" value={String(data.analytics?.warehouseQueue ?? 0)} trend="scan backlog" />
        <Metric label="SLA risks" value={String(data.analytics?.slaRisks ?? 0)} trend="exceptions" />
      </section>
      <div className="panel compact"><h3>Available Reports</h3><ol>{(data.analytics?.availableReports ?? []).map((report) => <li key={report}>{report.replaceAll('_', ' ')}</li>)}</ol></div>
    </>
  );
}

function SettingsPage({ settings, setSettings, runAction, auth, data }: PageProps) {
  return (
    <section className="main-grid">
      <SettingsPanel settings={settings} setSettings={setSettings} save={() => runAction('Save settings', () => updatePublicAccess(settings, auth.token), true)} />
      <InfoPanel title="Installer / Host" rows={[
        ['Spring profile', data.system?.deploymentMode ?? '-'],
        ['Server URL', settings.publicBaseUrl],
        ['Map provider', settings.mapProvider],
        ['Windows installer', 'packaging/windows'],
      ]} />
    </section>
  );
}

function ModuleTablePage({ title, actionLabel, onAction, loading, headers, rows }: { title: string; actionLabel: string; onAction: () => void; loading: boolean; headers: string[]; rows: string[][] }) {
  return (
    <div className="panel">
      <div className="panel-heading"><h3>{title}</h3><button className="wide-button" onClick={onAction} disabled={loading}>{actionLabel}</button></div>
      <SimpleTable headers={headers} rows={rows} emptyText={`No ${title.toLowerCase()} records yet.`} />
    </div>
  );
}

function CreateOrderPanel({ loading, onCreate }: { loading: boolean; onCreate: (payload: CreateOrderPayload) => void }) {
  const [form, setForm] = useState<CreateOrderPayload>({
    orderNumber: `DL-${Date.now().toString().slice(-6)}`,
    customerName: '',
    customerPhone: '',
    pickupAddress: 'Main warehouse',
    deliveryAddress: '',
    priority: 'NORMAL',
    codAmount: 0,
  });

  function update<K extends keyof CreateOrderPayload>(key: K, value: CreateOrderPayload[K]) {
    setForm((current) => ({ ...current, [key]: value }));
  }

  const valid = Boolean(form.orderNumber.trim() && form.customerName.trim() && form.pickupAddress.trim() && form.deliveryAddress.trim());

  return (
    <div className="panel">
      <div className="panel-heading"><h3>Create Order</h3><span>Dispatch workflow</span></div>
      <div className="form-grid">
        <label>Order Number<input value={form.orderNumber} onChange={(event) => update('orderNumber', event.target.value)} /></label>
        <label>Customer<input value={form.customerName} onChange={(event) => update('customerName', event.target.value)} /></label>
        <label>Phone<input value={form.customerPhone} onChange={(event) => update('customerPhone', event.target.value)} /></label>
        <label>Priority<select value={form.priority} onChange={(event) => update('priority', event.target.value as CreateOrderPayload['priority'])}><option value="NORMAL">Normal</option><option value="HIGH">High</option><option value="URGENT">Urgent</option></select></label>
        <label>Pickup Address<input value={form.pickupAddress} onChange={(event) => update('pickupAddress', event.target.value)} /></label>
        <label>Delivery Address<input value={form.deliveryAddress} onChange={(event) => update('deliveryAddress', event.target.value)} /></label>
        <label>COD Amount<input type="number" min="0" value={form.codAmount} onChange={(event) => update('codAmount', Number(event.target.value))} /></label>
      </div>
      <div className="action-grid"><button disabled={loading || !valid} onClick={() => onCreate(form)}>Create Order</button></div>
    </div>
  );
}

function OrdersTable({ orders, selectedOrder, setSelectedOrderId }: { orders: OrderSummary[]; selectedOrder?: OrderSummary; setSelectedOrderId: (id: string) => void }) {
  return <SimpleTable headers={['Order', 'Customer', 'Status', 'Priority', 'COD']} rows={orders.map((order) => [order.orderNumber, order.customerName, formatStatus(order.status), order.priority, `INR ${Number(order.codAmount).toFixed(2)}`])} rowKeys={orders.map((order) => order.id)} selectedKey={selectedOrder?.id} onRowClick={setSelectedOrderId} emptyText="No orders yet. Create one from the plus button." />;
}

function SimpleTable({ headers, rows, rowKeys, selectedKey, onRowClick, emptyText }: { headers: string[]; rows: string[][]; rowKeys?: string[]; selectedKey?: string; onRowClick?: (id: string) => void; emptyText: string }) {
  return (
    <table>
      <thead><tr>{headers.map((header) => <th key={header}>{header}</th>)}</tr></thead>
      <tbody>
        {rows.length === 0 ? <tr><td colSpan={headers.length}>{emptyText}</td></tr> : rows.map((row, index) => {
          const key = rowKeys?.[index] ?? `${index}`;
          return <tr className={selectedKey === key ? 'selected-row' : ''} key={key} onClick={() => onRowClick?.(key)}>{row.map((cell, cellIndex) => <td key={`${key}-${cellIndex}`}>{cell}</td>)}</tr>;
        })}
      </tbody>
    </table>
  );
}

function OrderActions({ auth, order, loading, runAction, handleTrackingLink }: { auth: AuthResponse; order?: OrderSummary; loading: boolean; runAction: PageProps['runAction']; handleTrackingLink: () => Promise<void> }) {
  return (
    <>
      <div className="detail-stack">
        <Detail label="Pickup" value={order?.pickupAddress ?? '-'} />
        <Detail label="Delivery" value={order?.deliveryAddress ?? '-'} />
      </div>
      <div className="action-grid">
        <button onClick={() => order && runAction('Assign pickup', () => updateOrderStatus(order.id, 'PICKUP_ASSIGNED', auth.token))} disabled={!order || loading}>Assign Pickup</button>
        <button onClick={() => order && runAction('Out for delivery', () => updateOrderStatus(order.id, 'OUT_FOR_DELIVERY', auth.token))} disabled={!order || loading}>Out For Delivery</button>
        <button onClick={() => order && runAction('Delivered', () => updateOrderStatus(order.id, 'DELIVERED', auth.token))} disabled={!order || loading}>Delivered</button>
        <button onClick={handleTrackingLink} disabled={!order || loading}>Generate Link</button>
      </div>
    </>
  );
}

function PublicTrackingPage({ token, mode }: { token: string; mode: 'track' | 'checkpoint' }) {
  const [data, setData] = useState<PublicTracking | null>(null);
  const [message, setMessage] = useState('Loading tracking link...');
  const [action, setAction] = useState('DELIVERED');
  const [otp, setOtp] = useState('');
  const [note, setNote] = useState('');

  useEffect(() => {
    publicTracking(token)
      .then((next) => {
        setData(next);
        setAction(next.allowedActions.includes('DELIVERED') ? 'DELIVERED' : next.allowedActions[0]);
        setMessage('Tracking link loaded.');
      })
      .catch((error) => setMessage(error instanceof Error ? error.message : 'Invalid tracking link.'));
  }, [token]);

  async function submit() {
    try {
      await submitCheckpoint(token, action, note, otp);
      setData(await publicTracking(token));
      setMessage('Checkpoint submitted.');
    } catch (error) {
      setMessage(error instanceof Error ? error.message : 'Checkpoint failed.');
    }
  }

  return (
    <main className="public-shell">
      <section className="public-panel">
        <p className="eyebrow">Delivery Tracking</p>
        <h1>{data?.orderNumber ?? 'Tracking link'}</h1>
        <p className="message-text">{message}</p>
        {data && <>
          <div className="detail-stack"><Detail label="Status" value={formatStatus(data.status)} /><Detail label="Customer" value={data.customerName} /><Detail label="Delivery" value={data.deliveryAddress} /></div>
          <MapPreview provider="osm" order={publicToOrder(data)} googleKey="" />
          {mode === 'checkpoint' && <div className="checkpoint-form"><label>Action<select value={action} onChange={(event) => setAction(event.target.value)}>{data.allowedActions.map((item) => <option key={item}>{item}</option>)}</select></label><label>OTP<input value={otp} onChange={(event) => setOtp(event.target.value)} /></label><label>Note<textarea value={note} onChange={(event) => setNote(event.target.value)} /></label><button onClick={submit}>Submit Checkpoint</button></div>}
        </>}
      </section>
    </main>
  );
}

function MapPreview({ provider, order, googleKey }: { provider: string; order?: OrderSummary; googleKey: string }) {
  const lat = order?.deliveryLatitude ?? 12.9716;
  const lon = order?.deliveryLongitude ?? 77.5946;
  if (provider === 'google' && googleKey) return <iframe className="map-frame" title="Google map" src={`https://www.google.com/maps/embed/v1/place?key=${googleKey}&q=${lat},${lon}`} />;
  return <iframe className="map-frame" title="OpenStreetMap" src={`https://www.openstreetmap.org/export/embed.html?bbox=${lon - 0.04}%2C${lat - 0.04}%2C${lon + 0.04}%2C${lat + 0.04}&layer=mapnik&marker=${lat}%2C${lon}`} />;
}

function QrLinkPanel({ url }: { url: string }) {
  const [qrDataUrl, setQrDataUrl] = useState('');

  useEffect(() => {
    let mounted = true;
    QRCode.toDataURL(url, { width: 220, margin: 2, errorCorrectionLevel: 'M' })
      .then((next) => {
        if (mounted) setQrDataUrl(next);
      })
      .catch(() => {
        if (mounted) setQrDataUrl('');
      });
    return () => {
      mounted = false;
    };
  }, [url]);

  return (
    <div className="qr-card">
      <div>
        <span>Phone checkpoint QR</span>
        <strong>{url}</strong>
      </div>
      {qrDataUrl ? <img src={qrDataUrl} alt="Checkpoint link QR code" /> : <div className="qr-placeholder">QR loading</div>}
      <div className="action-grid">
        <a href={url} target="_blank" rel="noreferrer">Open link</a>
        <button onClick={() => void navigator.clipboard?.writeText(url)}>Copy link</button>
      </div>
    </div>
  );
}

function SettingsPanel({ settings, setSettings, save }: { settings: PublicAccessSettings; setSettings: (settings: PublicAccessSettings) => void; save: () => void }) {
  return <div className="panel compact"><h3>Settings</h3><p>Public IP and map provider for no-app testing.</p><label>Public base URL<input value={settings.publicBaseUrl} onChange={(event) => setSettings({ ...settings, publicBaseUrl: event.target.value })} /></label><label>Map provider<select value={settings.mapProvider} onChange={(event) => setSettings({ ...settings, mapProvider: event.target.value })}><option value="osm">OpenStreetMap</option><option value="google">Google Maps</option></select></label><button onClick={save}>Save Settings</button></div>;
}

function InfoPanel({ title, rows }: { title: string; rows: Array<[string, string]> }) {
  return <div className="panel"><div className="panel-heading"><h3>{title}</h3></div><div className="detail-stack">{rows.map(([label, value]) => <Detail key={label} label={label} value={value} />)}</div></div>;
}

function Metric({ label, value, trend }: { label: string; value: string; trend: string }) {
  return <div className="metric"><span>{label}</span><strong>{value}</strong><small>{trend}</small></div>;
}

function Detail({ label, value }: { label: string; value: string }) {
  return <div className="detail"><span>{label}</span><strong>{value}</strong></div>;
}

function can(user: AuthUser, permission: string) {
  return user.permissions.includes('manage_all') || user.permissions.includes(permission);
}

function publicToOrder(data: PublicTracking): OrderSummary {
  return { id: data.orderId, orderNumber: data.orderNumber, status: data.status, customerName: data.customerName, pickupAddress: data.pickupAddress, deliveryAddress: data.deliveryAddress, pickupLatitude: data.pickupLatitude, pickupLongitude: data.pickupLongitude, deliveryLatitude: data.deliveryLatitude, deliveryLongitude: data.deliveryLongitude, priority: 'NORMAL', codAmount: 0, createdAt: '', updatedAt: '' };
}

function sum(values: number[]) {
  return values.reduce((total, value) => total + value, 0);
}

function formatStatus(status: string) {
  return status.toLowerCase().split('_').map((part) => part.charAt(0).toUpperCase() + part.slice(1)).join(' ');
}

ReactDOM.createRoot(document.getElementById('root')!).render(<App />);
