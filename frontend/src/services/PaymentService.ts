const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:9090/api' // Changed!

export interface CheckoutSessionResponse {
  sessionId: string
  url: string
}

export async function createCheckoutSession(orderId: string): Promise<CheckoutSessionResponse> {
  console.log('🔵 Creating checkout session for order:', orderId)
  console.log('🔵 API URL:', `${API_BASE}/payments/create-checkout-session/${orderId}`)
  
  const response = await fetch(`${API_BASE}/payments/create-checkout-session/${orderId}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
  })

  console.log('🔵 Response status:', response.status)

  if (!response.ok) {
    const errorText = await response.text()
    console.error('❌ Checkout session failed:', response.status, errorText)
    throw new Error(`Failed to create checkout session: ${response.statusText} - ${errorText}`)
  }

  const data = await response.json()
  console.log('✅ Checkout session created:', data)
  return data
}

export function redirectToCheckout(checkoutUrl: string): void {
  console.log('🔵 Redirecting to checkout:', checkoutUrl)
  window.location.href = checkoutUrl
}
