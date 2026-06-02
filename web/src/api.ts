const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '';

export type ApiEnvelope<T> = { data: T; timestamp: string };

export type AppRole =
  | 'SUPER_ADMIN'
  | 'ORG_ADMIN'
  | 'DISPATCHER'
  | 'WAREHOUSE_STAFF'
  | 'FLEET_MANAGER'
  | 'BILLING_MANAGER'
  | 'SUPPORT_AGENT'
  | 'DRIVER'
  | 'CUSTOMER';

export type AuthUser = {
  id: string;
  organizationId: string;
  email: string;
  displayName: string;
  role: AppRole;
  permissions: string[];
};

export type AuthResponse = { token: string; user: AuthUser };

export type SystemStatus = {
  service: string;
  deploymentMode: string;
  profiles: string[];
  modules: string[];
  publicBaseUrl: string;
  mapProvider: string;
};

export type Tenant = {
  id: string;
  name: string;
  slug: string;
  timezone: string;
  currency: string;
  deploymentMode: string;
};

export type Branch = {
  id: string;
  name: string;
  code: string;
  address?: string;
};

export type Warehouse = {
  id: string;
  branchId?: string;
  name: string;
  code: string;
  address?: string;
};

export type TenantUser = {
  id: string;
  email: string;
  displayName: string;
  role: AppRole;
  active: boolean;
};

export type AnalyticsSummary = {
  activeOrders: number;
  driversOnline: number;
  warehouseQueue: number;
  slaRisks: number;
  availableReports: string[];
};

export type OrderStatus =
  | 'DRAFT'
  | 'CREATED'
  | 'PICKUP_ASSIGNED'
  | 'PICKED_UP'
  | 'WAREHOUSE_RECEIVED'
  | 'SORTED'
  | 'LOADED'
  | 'OUT_FOR_DELIVERY'
  | 'FAILED_ATTEMPT'
  | 'DELIVERED'
  | 'RETURNED'
  | 'CANCELLED';

export type OrderSummary = {
  id: string;
  orderNumber: string;
  status: OrderStatus;
  customerName: string;
  customerPhone?: string;
  pickupAddress: string;
  deliveryAddress: string;
  pickupLatitude?: number;
  pickupLongitude?: number;
  deliveryLatitude?: number;
  deliveryLongitude?: number;
  priority: 'NORMAL' | 'HIGH' | 'URGENT';
  codAmount: number;
  createdAt: string;
  updatedAt: string;
};

export type CreateOrderPayload = {
  orderNumber: string;
  customerName: string;
  customerPhone?: string;
  pickupAddress: string;
  deliveryAddress: string;
  priority: 'NORMAL' | 'HIGH' | 'URGENT';
  codAmount: number;
};

export type TrackingLink = {
  id: string;
  orderId: string;
  token: string;
  trackingUrl: string;
  checkpointUrl: string;
  allowedActions: string[];
  expiresAt: string;
};

export type PublicTracking = {
  orderId: string;
  orderNumber: string;
  status: OrderStatus;
  customerName: string;
  pickupAddress: string;
  deliveryAddress: string;
  pickupLatitude?: number;
  pickupLongitude?: number;
  deliveryLatitude?: number;
  deliveryLongitude?: number;
  allowedActions: string[];
  expiresAt: string;
};

export type MapConfig = {
  provider: 'osm' | 'google' | string;
  tileUrlTemplate: string;
  googleMapsApiKey: string;
  googleEnabled: boolean;
};

export type WarehouseScan = {
  id: string;
  orderId?: string;
  packageCode: string;
  action: string;
  binCode?: string;
  note?: string;
  scannedAt: string;
};

export type InventoryItem = {
  id: string;
  sku: string;
  name: string;
  warehouseCode: string;
  quantityOnHand: number;
  reorderThreshold: number;
};

export type Vehicle = {
  id: string;
  registrationNumber: string;
  vehicleType: string;
  assignedDriverName?: string;
  availabilityStatus: string;
};

export type Invoice = {
  id: string;
  orderId?: string;
  customerName: string;
  deliveryCharge: number;
  codAmount: number;
  currency: string;
  status: string;
  createdAt: string;
};

export type NotificationTemplate = {
  id: string;
  templateKey: string;
  channel: string;
  subject: string;
  body: string;
};

export type WebhookSubscription = {
  id: string;
  eventType: string;
  targetUrl: string;
  signingEnabled: boolean;
  active: boolean;
};

export type PublicAccessSettings = {
  publicBaseUrl: string;
  mapProvider: string;
  publicCheckpointLinksEnabled: boolean;
};

export function getStoredAuth(): AuthResponse | null {
  const raw = localStorage.getItem('deliveryDispatchAuth');
  return raw ? (JSON.parse(raw) as AuthResponse) : null;
}

export function storeAuth(auth: AuthResponse | null) {
  if (auth) {
    localStorage.setItem('deliveryDispatchAuth', JSON.stringify(auth));
  } else {
    localStorage.removeItem('deliveryDispatchAuth');
  }
}

export async function login(email: string, password: string) {
  return request<AuthResponse>('/api/v1/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });
}

export async function oauth(provider: 'google' | 'apple', email: string, displayName: string, role: AppRole) {
  return request<AuthResponse>(`/api/v1/auth/oauth/${provider}`, {
    method: 'POST',
    body: JSON.stringify({
      email,
      displayName,
      providerSubject: `${provider}:${email}`,
      requestedRole: role,
    }),
  });
}

export async function getMe(token: string) {
  return request<AuthUser>('/api/v1/auth/me', {}, token);
}

export async function getSystemStatus(token?: string) {
  return request<SystemStatus>('/api/v1/system', {}, token);
}

export async function updatePublicAccess(settings: PublicAccessSettings, token: string) {
  return request<PublicAccessSettings>(
    '/api/v1/system/public-access',
    { method: 'PUT', body: JSON.stringify(settings) },
    token,
  );
}

export async function getMapConfig(token: string) {
  return request<MapConfig>('/api/v1/maps/config', {}, token);
}

export async function getTenant(token: string) {
  return request<Tenant>('/api/v1/tenants/current', {}, token);
}

export async function getBranches(token: string) {
  return request<Branch[]>('/api/v1/tenants/branches', {}, token);
}

export async function getWarehouses(token: string) {
  return request<Warehouse[]>('/api/v1/tenants/warehouses', {}, token);
}

export async function getTenantUsers(token: string) {
  return request<TenantUser[]>('/api/v1/tenants/users', {}, token);
}

export async function getAnalytics(token: string) {
  return request<AnalyticsSummary>('/api/v1/analytics/summary', {}, token);
}

export async function getOrders(token: string) {
  return request<OrderSummary[]>('/api/v1/orders', {}, token);
}

export async function createOrder(orderNumber: string, token: string) {
  return createOrderFromPayload(
    {
      orderNumber,
      customerName: 'Walk-in Customer',
      customerPhone: '+91 90000 00000',
      pickupAddress: 'Main warehouse',
      deliveryAddress: 'Customer doorstep',
      priority: 'NORMAL',
      codAmount: 0,
    },
    token,
  );
}

export async function createOrderFromPayload(payload: CreateOrderPayload, token: string) {
  return request<OrderSummary>(
    '/api/v1/orders',
    {
      method: 'POST',
      body: JSON.stringify(payload),
    },
    token,
  );
}

export async function updateOrderStatus(orderId: string, status: OrderStatus, token: string) {
  return request<OrderSummary>(`/api/v1/orders/${orderId}/status/${status}`, { method: 'PATCH' }, token);
}

export async function createTrackingLink(orderId: string, token: string) {
  return request<TrackingLink>(
    `/api/v1/orders/${orderId}/tracking-links`,
    {
      method: 'POST',
      body: JSON.stringify({
        allowedActions: ['PICKUP', 'WAREHOUSE_SCAN', 'OUT_FOR_DELIVERY', 'FAILED_ATTEMPT', 'DELIVERED', 'RETURN'],
        replayPolicy: 'ALLOW_MULTIPLE',
        ttlMinutes: 10080,
      }),
    },
    token,
  );
}

export async function recordTrackingEvent(orderId: string | undefined, token: string) {
  return request(
    '/api/v1/tracking/events',
    {
      method: 'POST',
      body: JSON.stringify({
        orderId,
        eventType: 'GPS_POINT_RECORDED',
        idempotencyKey: `web-${Date.now()}`,
        latitude: 12.9716,
        longitude: 77.5946,
        occurredAt: new Date().toISOString(),
        payload: { source: 'web-console', accuracyMeters: 25 },
      }),
    },
    token,
  );
}

export async function submitWarehouseScan(orderId: string | undefined, token: string) {
  return request<WarehouseScan>(
    '/api/v1/warehouse/scans',
    {
      method: 'POST',
      body: JSON.stringify({
        orderId,
        packageCode: `PKG-${Date.now()}`,
        action: 'RECEIVE',
        binCode: 'A-01',
        note: 'Created from web console',
      }),
    },
    token,
  );
}

export async function getWarehouseScans(token: string) {
  return request<WarehouseScan[]>('/api/v1/warehouse/scans', {}, token);
}

export async function getInventoryItems(token: string) {
  return request<InventoryItem[]>('/api/v1/inventory/items', {}, token);
}

export async function createInventoryItem(token: string) {
  return request<InventoryItem>(
    '/api/v1/inventory/items',
    {
      method: 'POST',
      body: JSON.stringify({
        sku: `SKU-${Date.now().toString().slice(-5)}`,
        name: 'Demo delivery supply',
        warehouseCode: 'WH-01',
        quantityOnHand: 25,
        reorderThreshold: 10,
      }),
    },
    token,
  );
}

export async function getVehicles(token: string) {
  return request<Vehicle[]>('/api/v1/fleet/vehicles', {}, token);
}

export async function createVehicle(token: string) {
  return request<Vehicle>(
    '/api/v1/fleet/vehicles',
    {
      method: 'POST',
      body: JSON.stringify({
        registrationNumber: `KA-${Date.now().toString().slice(-4)}`,
        vehicleType: 'Bike',
        assignedDriverName: 'Demo Driver',
        availabilityStatus: 'AVAILABLE',
      }),
    },
    token,
  );
}

export async function createInvoice(orderId: string | undefined, token: string) {
  return request<Invoice>(
    '/api/v1/billing/invoices',
    {
      method: 'POST',
      body: JSON.stringify({ orderId, customerName: 'Walk-in Customer', deliveryCharge: 75, codAmount: 0, currency: 'INR' }),
    },
    token,
  );
}

export async function getInvoices(token: string) {
  return request<Invoice[]>('/api/v1/billing/invoices', {}, token);
}

export async function getNotificationTemplates(token: string) {
  return request<NotificationTemplate[]>('/api/v1/notifications/templates', {}, token);
}

export async function createNotificationTemplate(token: string) {
  return request<NotificationTemplate>(
    '/api/v1/notifications/templates',
    {
      method: 'POST',
      body: JSON.stringify({
        templateKey: `delivery_update_${Date.now()}`,
        channel: 'SMS',
        subject: 'Delivery update',
        body: 'Your delivery status has changed.',
      }),
    },
    token,
  );
}

export async function getWebhooks(token: string) {
  return request<WebhookSubscription[]>('/api/v1/integrations/webhooks', {}, token);
}

export async function createWebhook(token: string) {
  return request<WebhookSubscription>(
    '/api/v1/integrations/webhooks',
    {
      method: 'POST',
      body: JSON.stringify({
        eventType: 'order.delivered',
        targetUrl: 'https://example.com/webhooks/delivery',
        signingSecret: 'demo-secret',
      }),
    },
    token,
  );
}

export async function publicTracking(token: string) {
  return request<PublicTracking>(`/api/v1/public/tracking/${token}`);
}

export async function submitCheckpoint(token: string, action: string, note: string, otp: string) {
  return request(`/api/v1/public/checkpoints/${token}`, {
    method: 'POST',
    body: JSON.stringify({
      token,
      action,
      otp,
      note,
      latitude: 12.9716,
      longitude: 77.5946,
      proof: { channel: 'web-public', signature: 'placeholder', photo: 'placeholder' },
    }),
  });
}

export async function pushSyncEvent(token: string) {
  return request(
    '/api/v1/sync/events',
    {
      method: 'POST',
      body: JSON.stringify({
        events: [{ sourceDeviceId: 'web-console', stream: 'dispatch', sequenceNumber: Date.now(), payload: { action: 'manual-sync-test' } }],
      }),
    },
    token,
  );
}

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers,
    },
    ...init,
  });

  if (!response.ok) {
    const detail = await response.text();
    throw new Error(detail || `Request failed with ${response.status}`);
  }

  const envelope = (await response.json()) as ApiEnvelope<T>;
  return envelope.data;
}
