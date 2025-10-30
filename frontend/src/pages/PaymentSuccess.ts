export function renderPaymentSuccess(sessionId: string): string {
  const customerDataJson = sessionStorage.getItem('customerData')
  const customerData = customerDataJson ? JSON.parse(customerDataJson) : null

  return `
    <div class="payment-result success">
      <h1>✅ Payment Successful!</h1>
      <p>Your order has been confirmed and will be delivered to:</p>
      
      ${customerData ? `
        <div class="customer-info">
          <h3>📋 Order Details</h3>
          <p><strong>Name:</strong> ${customerData.name}</p>
          <p><strong>Email:</strong> ${customerData.email}</p>
          <p><strong>Delivery Address:</strong><br/>
            ${customerData.street} ${customerData.number}<br/>
            ${customerData.postalCode} ${customerData.city}<br/>
            ${customerData.country}
          </p>
        </div>
      ` : ''}
      
      <p class="session-id">Session ID: ${sessionId}</p>
      <div id="confirmation-status">Confirming your order...</div>
      
      <div style="margin-top: 2rem; display: flex; gap: 1rem; justify-content: center;">
        <button id="track-order" class="btn-primary">📦 Track My Order</button>
        <button id="back-home" class="btn-secondary">Back to Restaurants</button>
      </div>
    </div>
  `
}

export function attachSuccessHandlers(container: HTMLElement): void {
  const backBtn = container.querySelector('#back-home')
  if (backBtn) {
    backBtn.addEventListener('click', () => {
      window.location.href = '/'
    })
  }

  const trackBtn = container.querySelector('#track-order')
  if (trackBtn) {
    trackBtn.addEventListener('click', () => {
      const orderId = sessionStorage.getItem('lastOrderId')
      if (orderId) {
        window.location.href = `/tracking/${orderId}`
      }
    })
  }
  
  // Auto-confirm order after successful payment
  void confirmOrderFromSession()
}

async function confirmOrderFromSession(): Promise<void> {
  const statusDiv = document.querySelector('#confirmation-status')
  
  try {
    const params = new URLSearchParams(window.location.search)
    const sessionId = params.get('session_id')
    
    if (!sessionId) {
      console.error('No session_id found')
      return
    }
    
    console.log('🔵 Confirming order for session:', sessionId)
    
    const response = await fetch('http://localhost:9090/api/payments/webhook', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        type: 'checkout.session.completed',
        data: {
          object: {
            id: sessionId,
            metadata: {
              orderId: getOrderIdFromSessionStorage()
            }
          }
        }
      })
    })
    
    if (response.ok) {
      console.log('✅ Order confirmed!')
      if (statusDiv) {
        statusDiv.textContent = '✅ Order confirmed successfully!'
        statusDiv.setAttribute('style', 'color: #4ade80')
      }
    } else {
      throw new Error('Failed to confirm order')
    }
    
  } catch (error) {
    console.error('❌ Failed to confirm order:', error)
    if (statusDiv) {
      statusDiv.textContent = '⚠️ Order confirmation pending...'
      statusDiv.setAttribute('style', 'color: #f59e0b')
    }
  }
}

function getOrderIdFromSessionStorage(): string {
  return sessionStorage.getItem('lastOrderId') || ''
}
