import type { Order, OrderStatus } from '../domain/Order'
import { getOrder } from '../services/OrderService'

interface StatusStep {
  status: OrderStatus
  label: string
  icon: string
  description: string
}

interface TimeoutInfo {
  startTime: number
  timeoutMinutes: number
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

function calculateRemainingTime(startTime: number, timeoutMinutes: number): { minutes: number; seconds: number; expired: boolean } {
  const now = Date.now()
  const elapsed = now - startTime
  const totalTimeout = timeoutMinutes * 60 * 1000
  const remaining = totalTimeout - elapsed
  
  if (remaining <= 0) {
    return { minutes: 0, seconds: 0, expired: true }
  }
  
  const minutes = Math.floor(remaining / 60000)
  const seconds = Math.floor((remaining % 60000) / 1000)
  
  return { minutes, seconds, expired: false }
}

function renderCountdownTimer(currentStatus: OrderStatus): string {
  // Only show timer when order is CONFIRMED (waiting for restaurant acceptance)
  if (currentStatus !== 'CONFIRMED') {
    return ''
  }
  
  return `
    <div class="countdown-timer-container" id="countdown-container">
      <div class="countdown-warning">
        <span class="warning-icon">⏰</span>
        <div class="countdown-text">
          <h4>Restaurant Acceptance Pending</h4>
          <p>The restaurant has <strong><span id="countdown-display">5:00</span></strong> to accept your order</p>
          <p class="countdown-hint">If not accepted within this time, your order will be automatically rejected and refunded.</p>
        </div>
      </div>
      <div class="countdown-bar">
        <div class="countdown-progress" id="countdown-progress" style="width: 100%"></div>
      </div>
    </div>
  `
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
  const currentStatus = order.orderStatus || (order as any).state || 'DRAFT'
  const isRejected = currentStatus === 'REJECTED'

  console.log('🔍 Current order status:', currentStatus)

  if (isRejected) {
    const reason = order.rejectionReason || 'No reason provided'
    
    return `
      <div class="order-status-rejected">
        <div class="status-icon-large">❌</div>
        <h2>Order Rejected</h2>
        <p>Unfortunately, the restaurant could not accept your order.</p>
        <p class="status-detail">Current status: <strong>${currentStatus}</strong></p>
        <div class="rejection-reason">
          <strong>Reason:</strong>
          <div>${reason}</div>
        </div>
        <p class="refund-info">💰 Your payment will be refunded within 3-5 business days.</p>
      </div>
    `
  }

  const customerDataJson = sessionStorage.getItem('customerData')
  const customerData = customerDataJson ? JSON.parse(customerDataJson) : null
  const dishes = order.dishes || order.lineItems || []

  return `
    <div class="order-status-timeline">
      ${renderCountdownTimer(currentStatus)}
      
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
  let countdownInterval: number | null = null
  let timeoutInfo: TimeoutInfo | null = null

  const startCountdown = () => {
    if (!timeoutInfo) {
      // Start countdown: 5 minutes from now
      timeoutInfo = {
        startTime: Date.now(),
        timeoutMinutes: 5
      }
      sessionStorage.setItem(`order-timeout-${orderId}`, JSON.stringify(timeoutInfo))
    }

    if (countdownInterval) {
      clearInterval(countdownInterval)
    }

    countdownInterval = window.setInterval(() => {
      const display = container.querySelector<HTMLSpanElement>('#countdown-display')
      const progressBar = container.querySelector<HTMLDivElement>('#countdown-progress')
      
      if (!display || !progressBar || !timeoutInfo) return

      const { minutes, seconds, expired } = calculateRemainingTime(
        timeoutInfo.startTime, 
        timeoutInfo.timeoutMinutes
      )

      if (expired) {
        display.textContent = '0:00'
        display.style.color = '#ef4444'
        progressBar.style.width = '0%'
        progressBar.style.backgroundColor = '#ef4444'
        
        if (countdownInterval) {
          clearInterval(countdownInterval)
          countdownInterval = null
        }
        
        // Force reload to show rejection
        void loadOrderStatus()
      } else {
        const timeString = `${minutes}:${seconds.toString().padStart(2, '0')}`
        display.textContent = timeString
        
        // Calculate progress percentage
        const totalMs = timeoutInfo.timeoutMinutes * 60 * 1000
        const elapsedMs = Date.now() - timeoutInfo.startTime
        const progressPercent = Math.max(0, ((totalMs - elapsedMs) / totalMs) * 100)
        progressBar.style.width = `${progressPercent}%`
        
        // Change color based on remaining time
        if (minutes < 1) {
          display.style.color = '#ef4444'
          progressBar.style.backgroundColor = '#ef4444'
        } else if (minutes < 2) {
          display.style.color = '#f59e0b'
          progressBar.style.backgroundColor = '#f59e0b'
        } else {
          display.style.color = '#10b981'
          progressBar.style.backgroundColor = '#10b981'
        }
      }
    }, 1000)
  }

  const loadOrderStatus = async () => {
    const statusContainer = container.querySelector('#order-status-container')
    if (!statusContainer) return

    try {
      const order = await getOrder(orderId)
      
      console.log('📦 Full order data received:', JSON.stringify(order, null, 2))
      
      if (order) {
        const currentStatus = order.orderStatus || (order as any).state
        
        // Load saved timeout info
        const savedTimeout = sessionStorage.getItem(`order-timeout-${orderId}`)
        if (savedTimeout && !timeoutInfo) {
          timeoutInfo = JSON.parse(savedTimeout)
        }

        statusContainer.innerHTML = renderOrderStatusSteps(order)

        // Start countdown if order is CONFIRMED
        if (currentStatus === 'CONFIRMED') {
          startCountdown()
        } else {
          // Stop countdown for other statuses
          if (countdownInterval) {
            clearInterval(countdownInterval)
            countdownInterval = null
          }
          // Clear saved timeout info if order moved past CONFIRMED
          if (currentStatus !== 'DRAFT' && currentStatus !== 'PLACED') {
            sessionStorage.removeItem(`order-timeout-${orderId}`)
            timeoutInfo = null
          }
        }
        
        // Stop polling if order is in terminal state
        if (currentStatus === 'REJECTED' || 
            currentStatus === 'PICKED_UP' || 
            currentStatus === 'DELIVERED') {
          if (pollingInterval) {
            clearInterval(pollingInterval)
            pollingInterval = null
          }
          if (countdownInterval) {
            clearInterval(countdownInterval)
            countdownInterval = null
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

  // Start polling every 5 seconds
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
    if (countdownInterval) {
      clearInterval(countdownInterval)
    }
  })
}
