export function renderPaymentSuccess(sessionId: string): string {
  return `
    <div class="payment-result success">
      <h1>✅ Payment Successful!</h1>
      <p>Your order has been confirmed.</p>
      <p class="session-id">Session ID: ${sessionId}</p>
      <div id="confirmation-status">Confirming your order...</div>
      <button id="back-home" class="btn-primary">Back to Restaurants</button>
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
  
  // Auto-confirm order after successful payment
  confirmOrderFromSession()
}

async function confirmOrderFromSession(): Promise<void> {
  const statusDiv = document.querySelector('#confirmation-status')
  
  try {
    // Get session_id from URL
    const params = new URLSearchParams(window.location.search)
    const sessionId = params.get('session_id')
    
    if (!sessionId) {
      console.error('No session_id found')
      return
    }
    
    console.log('🔵 Confirming order for session:', sessionId)
    
    // Call webhook endpoint to confirm order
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
        statusDiv.style.color = '#4ade80'
      }
    } else {
      throw new Error('Failed to confirm order')
    }
    
  } catch (error) {
    console.error('❌ Failed to confirm order:', error)
    if (statusDiv) {
      statusDiv.textContent = '⚠️ Order confirmation pending...'
      statusDiv.style.color = '#f59e0b'
    }
  }
}

function getOrderIdFromSessionStorage(): string {
  // We need to store orderId in sessionStorage before redirect
  return sessionStorage.getItem('lastOrderId') || ''
}
