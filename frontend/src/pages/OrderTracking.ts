import type { Order, OrderStatus } from '../domain/Order'
import { getOrder } from '../services/OrderService'

interface StatusStep {
  status: OrderStatus
  label: string
  icon: string
  description: string
}

const ORDER_STEPS: StatusStep[] = [
  {
    status: 'DRAFT',
    label: 'Draft',
    icon: '📝',
    description: 'Order is being created'
  },
  {
    status: 'PLACED',
    label: 'Placed',
    icon: '📋',
    description: 'Order has been placed'
  },
  {
    status: 'CONFIRMED',
    label: 'Confirmed',
    icon: '✅',
    description: 'Payment confirmed'
  },
  {
    status: 'ACCEPTED',
    label: 'Accepted',
    icon: '👨‍🍳',
    description: 'Restaurant is preparing your order'
  },
  {
    status: 'READY_FOR_PICKUP',
    label: 'Ready',
    icon: '📦',
    description: 'Your order is ready for pickup!'
  },
  {
    status: 'PICKED_UP',
    label: 'Picked Up',
    icon: '🚚',
    description: 'Order has been picked up for delivery'
  },
  {
    status: 'DELIVERED',
    label: 'Delivered',
    icon: '🎉',
    description: 'Order has been delivered!'
  }
]

function getStatusIndex(status: OrderStatus): number {
  return ORDER_STEPS.findIndex(step => step.status === status)
}

function renderStatusStep(step: StatusStep, currentStatus: OrderStatus, isRejected: boolean): string {
  const currentIndex = getStatusIndex(currentStatus)
  const stepIndex = getStatusIndex(step.status)
  
  let statusClass = ''
  
  if (isRejected && step.status === currentStatus) {
    statusClass = 'rejected'
  } else if (stepIndex <= currentIndex) {
    statusClass = stepIndex === currentIndex ? 'active' : 'completed'
  } else {
    statusClass = 'pending'
  }

  return `
    <div class="status-step ${statusClass}">
      <div class="step-marker">
        <div class="step-dot"></div>
        ${stepIndex < ORDER_STEPS.length - 1 ? '<div class="step-line"></div>' : ''}
      </div>
      <div class="step-content">
        <div class="step-icon-img">${step.icon}</div>
        <div class="step-text">
          <h4 class="step-label">${step.label}</h4>
          <p class="step-description">${step.description}</p>
        </div>
      </div>
    </div>
  `
}

export function renderOrderTracking(orderId: string): string {
  return `
    <div class="order-tracking-container">
      <div class="tracking-header">
        <h1>📦 Order Tracking</h1>
        <p class="order-id">Order ID: ${orderId}</p>
      </div>
      
      <div id="order-status-container">
        <div class="loading-spinner"></div>
        <p>Loading order status...</p>
      </div>

      <div class="tracking-actions">
        <button id="refresh-status" class="btn-secondary">🔄 Refresh Status</button>
        <button id="back-home" class="btn-primary">← Back to Restaurants</button>
      </div>
    </div>
  `
}

export function renderOrderStatusSteps(order: Order): string {
  // Support both 'orderStatus' and 'state' from backend
  const currentStatus = order.orderStatus || (order as any).state || 'DRAFT'
  const isRejected = currentStatus === 'REJECTED'

  console.log('🔍 Current order status:', currentStatus) // Debug

  if (isRejected) {
    return `
      <div class="order-status-rejected">
        <div class="status-icon-large">❌</div>
        <h2>Order Rejected</h2>
        <p>Unfortunately, the restaurant could not accept your order.</p>
        <p class="status-detail">Current status: ${currentStatus}</p>
        ${order.rejectionReason ? `<p class="status-detail">Reason: ${order.rejectionReason}</p>` : ''}
      </div>
    `
  }

  const customerDataJson = sessionStorage.getItem('customerData')
  const customerData = customerDataJson ? JSON.parse(customerDataJson) : null
  const dishes = order.dishes || order.lineItems || []

  return `
    <div class="order-status-timeline">
      <div class="status-progress">
        <h3 style="margin-top: 0; color: #1f2937; margin-bottom: 1.5rem;">Current Status: ${currentStatus}</h3>
        <div class="status-steps-vertical">
          ${ORDER_STEPS.map(step => renderStatusStep(step, currentStatus, isRejected)).join('')}
        </div>
      </div>

      ${customerData ? `
        <div class="delivery-info">
          <h3>📍 Delivery Information</h3>
          <div class="info-grid">
            <div class="info-item">
              <strong>Name:</strong>
              <span>${customerData.name}</span>
            </div>
            <div class="info-item">
              <strong>Email:</strong>
              <span>${customerData.email}</span>
            </div>
            <div class="info-item">
              <strong>Address:</strong>
              <span>${customerData.street} ${customerData.number}, ${customerData.postalCode} ${customerData.city}</span>
            </div>
            <div class="info-item">
              <strong>Country:</strong>
              <span>${customerData.country}</span>
            </div>
          </div>
        </div>
      ` : ''}

      ${dishes.length > 0 ? `
        <div class="order-items">
          <h3>🍽️ Order Items</h3>
          <div class="items-list">
            ${dishes.map(item => {
              const price = (item as any).unitPrice || (item as any).price || 0
              return `
                <div class="order-item">
                  <span class="item-name">Dish ID: ${item.dishId}</span>
                  <span class="item-quantity">×${item.quantity}</span>
                  <span class="item-price">€${price.toFixed(2)}</span>
                </div>
              `
            }).join('')}
          </div>
        </div>
      ` : ''}
    </div>
  `
}

export function attachTrackingHandlers(container: HTMLElement, orderId: string): void {
  let pollingInterval: number | null = null

  const loadOrderStatus = async () => {
    const statusContainer = container.querySelector('#order-status-container')
    if (!statusContainer) return

    try {
      const order = await getOrder(orderId)
      
      console.log('📦 Full order data received:', JSON.stringify(order, null, 2))
      
      if (order) {
        statusContainer.innerHTML = renderOrderStatusSteps(order)

        const currentStatus = order.orderStatus || (order as any).state
        
        // Stop polling als order rejected, picked up of delivered is
        if (currentStatus === 'REJECTED' || 
            currentStatus === 'PICKED_UP' || 
            currentStatus === 'DELIVERED') {
          if (pollingInterval) {
            clearInterval(pollingInterval)
            pollingInterval = null
          }
        }
      } else {
        statusContainer.innerHTML = `
          <div class="error-msg">
            <p>Could not load order status</p>
          </div>
        `
      }
    } catch (error) {
      console.error('Failed to load order:', error)
      statusContainer.innerHTML = `
        <div class="error-msg">
          <p>Error loading order status</p>
          <button id="retry-load" class="btn-secondary">Retry</button>
        </div>
      `
      
      const retryBtn = statusContainer.querySelector('#retry-load')
      retryBtn?.addEventListener('click', () => void loadOrderStatus())
    }
  }

  // Initial load
  void loadOrderStatus()

  // Start polling elke 5 seconden
  pollingInterval = window.setInterval(() => {
    void loadOrderStatus()
  }, 5000)

  // Refresh button
  const refreshBtn = container.querySelector('#refresh-status')
  if (refreshBtn) {
    refreshBtn.addEventListener('click', () => {
      void loadOrderStatus()
    })
  }

  // Back button
  const backBtn = container.querySelector('#back-home')
  if (backBtn) {
    backBtn.addEventListener('click', () => {
      if (pollingInterval) {
        clearInterval(pollingInterval)
      }
      window.location.href = '/'
    })
  }

  // Cleanup on page unload
  window.addEventListener('beforeunload', () => {
    if (pollingInterval) {
      clearInterval(pollingInterval)
    }
  })
}
